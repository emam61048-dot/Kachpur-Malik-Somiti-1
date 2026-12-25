package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.Member
import com.example.data.model.MemberPaymentRow
import com.example.data.model.OrgConfig
import com.example.data.model.PaymentRecord
import com.example.data.model.STATUS_PAID
import com.example.data.model.STATUS_UNPAID
import com.example.data.repository.SamitiRepository
import com.example.data.repository.SettingsRepository
import com.example.util.BengaliUtils
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class SamitiTab {
  DASHBOARD,
  MEMBERS,
  PAYMENTS,
  REPORTS,
  SETTINGS,
}

enum class PaymentFilter {
  ALL,
  PAID,
  UNPAID,
}

data class PaymentDraft(
  val amountText: String,
  val receipt: String,
  val status: String,
) {
  val isPaid: Boolean get() = status == STATUS_PAID
}

data class SamitiUiState(
  val isAuthenticated: Boolean = false,
  val loginError: String? = null,
  val isCheckingPassword: Boolean = false,
  val currentTab: SamitiTab = SamitiTab.DASHBOARD,
  val selectedMonth: String = BengaliUtils.currentBengaliMonth(),
  val selectedYear: String = BengaliUtils.currentBengaliYear(),
  val orgConfig: OrgConfig = OrgConfig(),
  val members: List<Member> = emptyList(),
  val rows: List<MemberPaymentRow> = emptyList(),
  val memberSearchQuery: String = "",
  val paymentFilter: PaymentFilter = PaymentFilter.ALL,
  val totalMembers: Int = 0,
  val totalCollected: Double = 0.0,
  val paidCount: Int = 0,
  val unpaidCount: Int = 0,
  val paymentDrafts: Map<String, PaymentDraft> = emptyMap(),
  val generatedDate: String = BengaliUtils.todayBengaliDate(),
  val isMemberDialogVisible: Boolean = false,
  val editingMember: Member? = null,
  val memberDialogError: String? = null,
  val pendingDeleteMember: Member? = null,
) {
  val periodKey: String get() = BengaliUtils.periodKey(selectedMonth, selectedYear)
  val periodDisplay: String get() = BengaliUtils.periodDisplay(selectedMonth, selectedYear)

  val filteredMembers: List<Member>
    get() {
      val q = memberSearchQuery.trim().lowercase()
      if (q.isEmpty()) return members
      return members.filter { m ->
        m.name.lowercase().contains(q) ||
          m.phone.lowercase().contains(q) ||
          m.id.lowercase().contains(q) ||
          m.unit.lowercase().contains(q) ||
          m.role.lowercase().contains(q)
      }
    }

  val filteredPaymentRows: List<MemberPaymentRow>
    get() = when (paymentFilter) {
      PaymentFilter.ALL -> rows
      PaymentFilter.PAID -> rows.filter { it.payment.isPaid }
      PaymentFilter.UNPAID -> rows.filter { !it.payment.isPaid }
    }
}

sealed interface SamitiMessage {
  data class Info(val text: String) : SamitiMessage
  data class Error(val text: String) : SamitiMessage
}

@OptIn(ExperimentalCoroutinesApi::class)
class SamitiViewModel(
  private val samitiRepository: SamitiRepository,
  private val settingsRepository: SettingsRepository,
) : ViewModel() {

  private val _isAuthenticated = MutableStateFlow(false)
  private val _loginError = MutableStateFlow<String?>(null)
  private val _isCheckingPassword = MutableStateFlow(false)
  private val _currentTab = MutableStateFlow(SamitiTab.DASHBOARD)
  private val _selectedMonth = MutableStateFlow(BengaliUtils.currentBengaliMonth())
  private val _selectedYear = MutableStateFlow(BengaliUtils.currentBengaliYear())
  private val _memberSearchQuery = MutableStateFlow("")
  private val _paymentFilter = MutableStateFlow(PaymentFilter.ALL)
  private val _draftEdits = MutableStateFlow<Map<String, Map<String, PaymentDraft>>>(emptyMap())
  private val _isMemberDialogVisible = MutableStateFlow(false)
  private val _editingMember = MutableStateFlow<Member?>(null)
  private val _memberDialogError = MutableStateFlow<String?>(null)
  private val _pendingDeleteMember = MutableStateFlow<Member?>(null)

  private val _messages = MutableSharedFlow<SamitiMessage>()
  val messages = _messages.asSharedFlow()

  private val periodKeyFlow = combine(_selectedMonth, _selectedYear) { m, y ->
    BengaliUtils.periodKey(m, y)
  }

  private val paymentsFlow = periodKeyFlow.flatMapLatest { key ->
    samitiRepository.paymentsForPeriod(key)
  }

  private val dataBundle = combine(
    samitiRepository.members,
    paymentsFlow,
    settingsRepository.orgConfig,
    periodKeyFlow,
    _draftEdits,
  ) { members, paymentsMap, orgConfig, periodKey, allDrafts ->
    val rows = members.map { member ->
      val payment = paymentsMap[member.id] ?: PaymentRecord(periodKey = periodKey, memberId = member.id)
      MemberPaymentRow(member = member, payment = payment)
    }
    val periodDrafts = allDrafts[periodKey].orEmpty()
    val mergedDrafts = rows.associate { row ->
      val draft = periodDrafts[row.member.id] ?: PaymentDraft(
        amountText = if (row.payment.amount > 0.0) {
          if (row.payment.amount % 1.0 == 0.0) row.payment.amount.toLong().toString()
          else row.payment.amount.toString()
        } else "",
        receipt = row.payment.receipt,
        status = row.payment.status,
      )
      row.member.id to draft
    }
    DataSnapshot(
      members = members,
      rows = rows,
      orgConfig = orgConfig,
      drafts = mergedDrafts,
    )
  }

  private val authAndNavBundle = combine(
    _isAuthenticated,
    _loginError,
    _isCheckingPassword,
    _currentTab,
    periodKeyFlow,
  ) { auth, err, checking, tab, _ ->
    AuthNavSnapshot(auth, err, checking, tab)
  }

  private val dialogBundle = combine(
    _isMemberDialogVisible,
    _editingMember,
    _memberDialogError,
    _pendingDeleteMember,
    _memberSearchQuery,
  ) { showDialog, editing, dialogError, pendingDelete, query ->
    DialogSnapshot(showDialog, editing, dialogError, pendingDelete, query)
  }

  val uiState: StateFlow<SamitiUiState> = combine(
    dataBundle,
    authAndNavBundle,
    dialogBundle,
    _selectedMonth,
    _selectedYear,
  ) { data, authNav, dialog, month, year ->
    var totalCollected = 0.0
    var paidCount = 0
    var unpaidCount = 0
    data.rows.forEach { row ->
      if (row.payment.isPaid) {
        totalCollected += row.payment.amount
        paidCount++
      } else {
        unpaidCount++
      }
    }
    SamitiUiState(
      isAuthenticated = authNav.isAuthenticated,
      loginError = authNav.loginError,
      isCheckingPassword = authNav.isCheckingPassword,
      currentTab = authNav.currentTab,
      selectedMonth = month,
      selectedYear = year,
      orgConfig = data.orgConfig,
      members = data.members,
      rows = data.rows,
      memberSearchQuery = dialog.searchQuery,
      paymentFilter = _paymentFilter.value,
      totalMembers = data.members.size,
      totalCollected = totalCollected,
      paidCount = paidCount,
      unpaidCount = unpaidCount,
      paymentDrafts = data.drafts,
      generatedDate = BengaliUtils.todayBengaliDate(),
      isMemberDialogVisible = dialog.isMemberDialogVisible,
      editingMember = dialog.editingMember,
      memberDialogError = dialog.memberDialogError,
      pendingDeleteMember = dialog.pendingDeleteMember,
    )
  }.combine(_paymentFilter) { state, filter ->
    state.copy(paymentFilter = filter)
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = SamitiUiState(),
  )

  fun login(password: String) {
    if (_isCheckingPassword.value) return
    _isCheckingPassword.value = true
    _loginError.value = null
    viewModelScope.launch {
      val ok = settingsRepository.verifyPassword(password)
      _isCheckingPassword.value = false
      if (ok) {
        _isAuthenticated.value = true
        _loginError.value = null
        emitInfo("সফলভাবে প্রবেশ করেছেন")
      } else {
        _loginError.value = "ভুল পাসওয়ার্ড! আবার চেষ্টা করুন।"
      }
    }
  }

  fun clearLoginError() {
    _loginError.value = null
  }

  fun logout() {
    _isAuthenticated.value = false
    _loginError.value = null
    _currentTab.value = SamitiTab.DASHBOARD
  }

  fun selectTab(tab: SamitiTab) {
    _currentTab.value = tab
  }

  fun selectMonth(month: String) {
    _selectedMonth.value = month
  }

  fun selectYear(year: String) {
    _selectedYear.value = year
  }

  fun updateMemberSearch(query: String) {
    _memberSearchQuery.value = query
  }

  fun setPaymentFilter(filter: PaymentFilter) {
    _paymentFilter.value = filter
  }

  fun openAddMemberDialog() {
    _editingMember.value = null
    _memberDialogError.value = null
    _isMemberDialogVisible.value = true
  }

  fun openEditMemberDialog(member: Member) {
    _editingMember.value = member
    _memberDialogError.value = null
    _isMemberDialogVisible.value = true
  }

  fun dismissMemberDialog() {
    _isMemberDialogVisible.value = false
    _editingMember.value = null
    _memberDialogError.value = null
  }

  fun saveMember(id: String, name: String, phone: String, unit: String, role: String) {
    val cleanId = id.trim()
    val cleanName = name.trim()
    val cleanPhone = phone.trim()
    if (cleanId.isEmpty() || cleanName.isEmpty() || cleanPhone.isEmpty()) {
      _memberDialogError.value = "আইডি, নাম এবং মোবাইল নম্বর আবশ্যক"
      return
    }
    val member = Member(cleanId, cleanName, cleanPhone, unit.trim(), role.trim())
    val isEdit = _editingMember.value != null
    viewModelScope.launch {
      val result = if (isEdit) {
        samitiRepository.updateMember(member)
      } else {
        samitiRepository.addMember(member)
      }
      result.fold(
        onSuccess = {
          dismissMemberDialog()
          emitInfo(if (isEdit) "সদস্যের তথ্য আপডেট করা হয়েছে" else "নতুন সদস্য সফলভাবে যোগ হয়েছে")
        },
        onFailure = { error ->
          _memberDialogError.value = error.message ?: "সংরক্ষণ করা যায়নি"
        },
      )
    }
  }

  fun requestDeleteMember(member: Member) {
    _pendingDeleteMember.value = member
  }

  fun dismissDeleteMember() {
    _pendingDeleteMember.value = null
  }

  fun confirmDeleteMember() {
    val target = _pendingDeleteMember.value ?: return
    _pendingDeleteMember.value = null
    viewModelScope.launch {
      samitiRepository.deleteMember(target.id)
      emitInfo("সদস্যকে মুছে ফেলা হয়েছে")
    }
  }

  fun updatePaymentDraft(memberId: String, amountText: String, receipt: String, status: String) {
    val key = BengaliUtils.periodKey(_selectedMonth.value, _selectedYear.value)
    val sanitizedAmount = BengaliUtils.normalizeNumberInput(amountText)
    val updated = _draftEdits.value.toMutableMap()
    val periodMap = updated[key]?.toMutableMap() ?: mutableMapOf()
    periodMap[memberId] = PaymentDraft(
      amountText = sanitizedAmount,
      receipt = receipt,
      status = status,
    )
    updated[key] = periodMap
    _draftEdits.value = updated
  }

  fun saveSinglePayment(memberId: String) {
    val state = uiState.value
    val key = state.periodKey
    val draft = state.paymentDrafts[memberId] ?: return
    val amount = draft.amountText.toDoubleOrNull() ?: 0.0
    val record = PaymentRecord(
      periodKey = key,
      memberId = memberId,
      amount = amount,
      receipt = draft.receipt.trim(),
      status = draft.status,
    )
    viewModelScope.launch {
      samitiRepository.savePayment(record)
      clearDraftFor(key, memberId)
      emitInfo("চাঁদা জমার তথ্য আপডেট করা হয়েছে")
    }
  }

  fun saveAllPayments() {
    val state = uiState.value
    val key = state.periodKey
    val records = state.members.map { member ->
      val draft = state.paymentDrafts[member.id]
      val amount = draft?.amountText?.toDoubleOrNull() ?: 0.0
      PaymentRecord(
        periodKey = key,
        memberId = member.id,
        amount = amount,
        receipt = draft?.receipt?.trim().orEmpty(),
        status = draft?.status ?: STATUS_UNPAID,
      )
    }
    viewModelScope.launch {
      samitiRepository.savePayments(records)
      clearAllDraftsForPeriod(key)
      emitInfo("সকল সদস্যের চাঁদার তথ্য একসাথে সংরক্ষিত হয়েছে")
    }
  }

  private fun clearDraftFor(periodKey: String, memberId: String) {
    val updated = _draftEdits.value.toMutableMap()
    val periodMap = updated[periodKey]?.toMutableMap() ?: return
    periodMap.remove(memberId)
    if (periodMap.isEmpty()) updated.remove(periodKey) else updated[periodKey] = periodMap
    _draftEdits.value = updated
  }

  private fun clearAllDraftsForPeriod(periodKey: String) {
    val updated = _draftEdits.value.toMutableMap()
    updated.remove(periodKey)
    _draftEdits.value = updated
  }

  fun saveOrgConfig(title: String, subtitle: String, sig1: String, sig2: String, sig3: String) {
    if (title.trim().isEmpty()) {
      emitError("সমিতির নাম খালি রাখা যাবে না")
      return
    }
    viewModelScope.launch {
      settingsRepository.saveOrgConfig(
        OrgConfig(
          title = title.trim(),
          subtitle = subtitle.trim(),
          sig1 = sig1.trim().ifEmpty { "ক্যাশিয়ার" },
          sig2 = sig2.trim().ifEmpty { "সাধারণ সম্পাদক" },
          sig3 = sig3.trim().ifEmpty { "সভাপতি" },
        )
      )
      emitInfo("সমিতির তথ্য সেভ করা হয়েছে")
    }
  }

  fun changePassword(current: String, newPassword: String, confirmPassword: String, onSuccess: () -> Unit) {
    if (newPassword != confirmPassword) {
      emitError("নতুন পাসওয়ার্ড দুটি মিলছে না!")
      return
    }
    viewModelScope.launch {
      settingsRepository.changePassword(current, newPassword).fold(
        onSuccess = {
          onSuccess()
          emitInfo("পাসওয়ার্ড সফলভাবে পরিবর্তন হয়েছে")
        },
        onFailure = { error ->
          emitError(error.message ?: "পাসওয়ার্ড পরিবর্তন করা যায়নি")
        },
      )
    }
  }

  suspend fun exportBackupJson(): String {
    return samitiRepository.buildBackupJson(uiState.value.orgConfig)
  }

  fun importBackupJson(json: String) {
    viewModelScope.launch {
      samitiRepository.restoreBackupJson(json).fold(
        onSuccess = { importedConfig ->
          if (importedConfig != null) {
            settingsRepository.saveOrgConfig(importedConfig)
          }
          _draftEdits.value = emptyMap()
          emitInfo("ব্যাকআপ তথ্য সফলভাবে রিস্টোর করা হয়েছে")
        },
        onFailure = {
          emitError("ভুল ব্যাকআপ ফাইল সিলেক্ট করেছেন!")
        },
      )
    }
  }

  private fun emitInfo(text: String) {
    viewModelScope.launch { _messages.emit(SamitiMessage.Info(text)) }
  }

  private fun emitError(text: String) {
    viewModelScope.launch { _messages.emit(SamitiMessage.Error(text)) }
  }

  private data class DataSnapshot(
    val members: List<Member>,
    val rows: List<MemberPaymentRow>,
    val orgConfig: OrgConfig,
    val drafts: Map<String, PaymentDraft>,
  )

  private data class AuthNavSnapshot(
    val isAuthenticated: Boolean,
    val loginError: String?,
    val isCheckingPassword: Boolean,
    val currentTab: SamitiTab,
  )

  private data class DialogSnapshot(
    val isMemberDialogVisible: Boolean,
    val editingMember: Member?,
    val memberDialogError: String?,
    val pendingDeleteMember: Member?,
    val searchQuery: String,
  )
}

class SamitiViewModelFactory(
  private val samitiRepository: SamitiRepository,
  private val settingsRepository: SettingsRepository,
) : ViewModelProvider.Factory {
  @Suppress("UNCHECKED_CAST")
  override fun <T : ViewModel> create(modelClass: Class<T>): T {
    if (modelClass.isAssignableFrom(SamitiViewModel::class.java)) {
      return SamitiViewModel(samitiRepository, settingsRepository) as T
    }
    throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
  }
}
