package com.example.data.model

import com.squareup.moshi.JsonClass

const val STATUS_PAID = "Paid"
const val STATUS_UNPAID = "Unpaid"

@JsonClass(generateAdapter = true)
data class OrgConfig(
  val title: String = "কাঁচপুর মালিক সমিতি-১",
  val subtitle: String = "কাঁচপুর, সোনারগাঁও, নারায়ণগঞ্জ",
  val sig1: String = "ক্যাশিয়ার",
  val sig2: String = "সাধারণ সম্পাদক",
  val sig3: String = "সভাপতি",
)

data class Member(
  val id: String,
  val name: String,
  val phone: String,
  val unit: String = "",
  val role: String = "",
)

data class PaymentRecord(
  val periodKey: String,
  val memberId: String,
  val amount: Double = 0.0,
  val receipt: String = "",
  val status: String = STATUS_UNPAID,
) {
  val isPaid: Boolean get() = status == STATUS_PAID
}

data class MemberPaymentRow(
  val member: Member,
  val payment: PaymentRecord,
)

@JsonClass(generateAdapter = true)
data class BackupMember(
  val id: String,
  val name: String,
  val phone: String,
  val unit: String? = "",
  val role: String? = "",
)

@JsonClass(generateAdapter = true)
data class BackupPayment(
  val amount: Double = 0.0,
  val receipt: String? = "",
  val status: String = STATUS_UNPAID,
)

@JsonClass(generateAdapter = true)
data class BackupPayload(
  val members: List<BackupMember> = emptyList(),
  val payments: Map<String, Map<String, BackupPayment>> = emptyMap(),
  val orgConfig: OrgConfig? = null,
)
