package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.MemberEntity
import com.example.data.local.PaymentEntity
import com.example.data.local.SamitiDatabase
import com.example.data.model.BackupMember
import com.example.data.model.BackupPayload
import com.example.data.model.BackupPayment
import com.example.data.model.Member
import com.example.data.model.OrgConfig
import com.example.data.model.PaymentRecord
import com.example.data.model.STATUS_PAID
import com.example.data.model.STATUS_UNPAID
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SamitiRepository(private val database: SamitiDatabase) {
  private val memberDao = database.memberDao()
  private val paymentDao = database.paymentDao()

  private val moshi = Moshi.Builder()
    .addLast(KotlinJsonAdapterFactory())
    .build()
  private val backupAdapter = moshi.adapter(BackupPayload::class.java).indent("  ")

  val members: Flow<List<Member>> = memberDao.observeAllMembers().map { list ->
    list.map { it.toDomain() }
  }

  fun paymentsForPeriod(periodKey: String): Flow<Map<String, PaymentRecord>> =
    paymentDao.observePaymentsForPeriod(periodKey).map { list ->
      list.associate { entity ->
        entity.memberId to entity.toDomain()
      }
    }

  suspend fun addMember(member: Member): Result<Unit> {
    val cleanId = member.id.trim()
    if (cleanId.isEmpty() || member.name.trim().isEmpty() || member.phone.trim().isEmpty()) {
      return Result.failure(IllegalArgumentException("প্রয়োজনীয় তথ্য পূরণ করুন"))
    }
    if (memberDao.countById(cleanId) > 0) {
      return Result.failure(IllegalStateException("এই আইডি নম্বরটি ইতিমধ্যেই ব্যবহৃত হচ্ছে!"))
    }
    memberDao.upsertMember(
      MemberEntity(
        id = cleanId,
        name = member.name.trim(),
        phone = member.phone.trim(),
        unit = member.unit.trim(),
        role = member.role.trim(),
        sortOrder = System.currentTimeMillis(),
      )
    )
    return Result.success(Unit)
  }

  suspend fun updateMember(member: Member): Result<Unit> {
    val cleanId = member.id.trim()
    if (cleanId.isEmpty() || member.name.trim().isEmpty() || member.phone.trim().isEmpty()) {
      return Result.failure(IllegalArgumentException("প্রয়োজনীয় তথ্য পূরণ করুন"))
    }
    val existing = memberDao.getAllMembersOnce().find { it.id == cleanId }
    memberDao.upsertMember(
      MemberEntity(
        id = cleanId,
        name = member.name.trim(),
        phone = member.phone.trim(),
        unit = member.unit.trim(),
        role = member.role.trim(),
        sortOrder = existing?.sortOrder ?: System.currentTimeMillis(),
      )
    )
    return Result.success(Unit)
  }

  suspend fun deleteMember(id: String) {
    memberDao.deleteMemberById(id)
  }

  suspend fun savePayment(record: PaymentRecord) {
    paymentDao.upsertPayment(
      PaymentEntity(
        periodKey = record.periodKey,
        memberId = record.memberId,
        amount = record.amount.coerceAtLeast(0.0),
        receipt = record.receipt.trim(),
        status = if (record.isPaid) STATUS_PAID else STATUS_UNPAID,
        updatedAt = System.currentTimeMillis(),
      )
    )
  }

  suspend fun savePayments(records: List<PaymentRecord>) {
    if (records.isEmpty()) return
    val now = System.currentTimeMillis()
    paymentDao.upsertPayments(
      records.map { record ->
        PaymentEntity(
          periodKey = record.periodKey,
          memberId = record.memberId,
          amount = record.amount.coerceAtLeast(0.0),
          receipt = record.receipt.trim(),
          status = if (record.isPaid) STATUS_PAID else STATUS_UNPAID,
          updatedAt = now,
        )
      }
    )
  }

  suspend fun buildBackupJson(orgConfig: OrgConfig): String {
    val membersList = memberDao.getAllMembersOnce().map { m ->
      BackupMember(
        id = m.id,
        name = m.name,
        phone = m.phone,
        unit = m.unit,
        role = m.role,
      )
    }
    val paymentsMap = linkedMapOf<String, MutableMap<String, BackupPayment>>()
    paymentDao.getAllPaymentsOnce().forEach { p ->
      val periodBucket = paymentsMap.getOrPut(p.periodKey) { linkedMapOf() }
      periodBucket[p.memberId] = BackupPayment(
        amount = p.amount,
        receipt = p.receipt,
        status = p.status,
      )
    }
    val payload = BackupPayload(
      members = membersList,
      payments = paymentsMap,
      orgConfig = orgConfig,
    )
    return backupAdapter.toJson(payload)
  }

  suspend fun restoreBackupJson(json: String): Result<OrgConfig?> {
    return runCatching {
      val payload = backupAdapter.fromJson(json)
        ?: throw IllegalArgumentException("ভুল ব্যাকআপ ফাইল ফরম্যাট!")

      val validMemberIds = mutableSetOf<String>()
      val memberEntities = payload.members
        .filter { it.id.isNotBlank() && it.name.isNotBlank() }
        .mapIndexed { idx, bm ->
          val id = bm.id.trim()
          validMemberIds.add(id)
          MemberEntity(
            id = id,
            name = bm.name.trim(),
            phone = bm.phone.trim(),
            unit = bm.unit.orEmpty().trim(),
            role = bm.role.orEmpty().trim(),
            sortOrder = idx.toLong() + 1L,
          )
        }

      val now = System.currentTimeMillis()
      val paymentEntities = mutableListOf<PaymentEntity>()
      payload.payments.forEach { (periodKey, entries) ->
        entries.forEach { (memberId, bp) ->
          val cleanMemberId = memberId.trim()
          if (cleanMemberId in validMemberIds) {
            paymentEntities.add(
              PaymentEntity(
                periodKey = periodKey.trim(),
                memberId = cleanMemberId,
                amount = bp.amount.coerceAtLeast(0.0),
                receipt = bp.receipt.orEmpty().trim(),
                status = if (bp.status.equals(STATUS_PAID, ignoreCase = true)) {
                  STATUS_PAID
                } else {
                  STATUS_UNPAID
                },
                updatedAt = now,
              )
            )
          }
        }
      }

      database.withTransaction {
        paymentDao.clearAll()
        memberDao.clearAll()
        if (memberEntities.isNotEmpty()) {
          memberDao.upsertMembers(memberEntities)
        }
        if (paymentEntities.isNotEmpty()) {
          paymentDao.upsertPayments(paymentEntities)
        }
      }
      payload.orgConfig
    }
  }

  private fun MemberEntity.toDomain() = Member(
    id = id,
    name = name,
    phone = phone,
    unit = unit,
    role = role,
  )

  private fun PaymentEntity.toDomain() = PaymentRecord(
    periodKey = periodKey,
    memberId = memberId,
    amount = amount,
    receipt = receipt,
    status = status,
  )
}
