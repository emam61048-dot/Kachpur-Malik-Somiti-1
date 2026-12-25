package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.data.model.STATUS_UNPAID

@Entity(tableName = "members")
data class MemberEntity(
  @PrimaryKey val id: String,
  val name: String,
  val phone: String,
  val unit: String = "",
  val role: String = "",
  val sortOrder: Long = System.currentTimeMillis(),
)

@Entity(
  tableName = "payments",
  primaryKeys = ["periodKey", "memberId"],
  foreignKeys = [
    ForeignKey(
      entity = MemberEntity::class,
      parentColumns = ["id"],
      childColumns = ["memberId"],
      onDelete = ForeignKey.CASCADE,
    )
  ],
  indices = [Index(value = ["memberId"])],
)
data class PaymentEntity(
  val periodKey: String,
  val memberId: String,
  val amount: Double = 0.0,
  val receipt: String = "",
  val status: String = STATUS_UNPAID,
  val updatedAt: Long = System.currentTimeMillis(),
)
