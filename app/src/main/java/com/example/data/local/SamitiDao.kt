package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MemberDao {
  @Query("SELECT * FROM members ORDER BY sortOrder ASC, id ASC")
  fun observeAllMembers(): Flow<List<MemberEntity>>

  @Query("SELECT * FROM members ORDER BY sortOrder ASC, id ASC")
  suspend fun getAllMembersOnce(): List<MemberEntity>

  @Query("SELECT COUNT(*) FROM members WHERE id = :id")
  suspend fun countById(id: String): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertMember(member: MemberEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertMembers(members: List<MemberEntity>)

  @Query("DELETE FROM members WHERE id = :id")
  suspend fun deleteMemberById(id: String)

  @Query("DELETE FROM members")
  suspend fun clearAll()
}

@Dao
interface PaymentDao {
  @Query("SELECT * FROM payments WHERE periodKey = :periodKey")
  fun observePaymentsForPeriod(periodKey: String): Flow<List<PaymentEntity>>

  @Query("SELECT * FROM payments")
  suspend fun getAllPaymentsOnce(): List<PaymentEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertPayment(payment: PaymentEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertPayments(payments: List<PaymentEntity>)

  @Query("DELETE FROM payments")
  suspend fun clearAll()
}
