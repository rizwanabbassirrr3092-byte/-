package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CommitteeRepository
import com.example.data.local.AppConfigEntity
import com.example.data.local.AuditLogEntity
import com.example.data.local.CommitteeDatabase
import com.example.data.local.CommitteeSlotEntity
import com.example.data.local.MemberEntity
import com.example.data.local.PaymentEntity
import com.example.data.local.PaymentStatus
import com.example.data.local.RuleEntity
import com.example.data.local.SlotStatus
import com.example.data.local.WithdrawalEntity
import com.example.data.remote.BusinessInfoBundle
import com.example.data.remote.CityCoord
import com.example.data.remote.CityWeather
import com.example.data.remote.ExternalApiService
import com.example.data.remote.FuelRates
import com.example.data.remote.GoldSilverRates
import com.example.data.remote.PrayerBundle
import com.example.data.remote.StockIndexInfo
import com.example.util.PakistanTimeUtils
import com.example.util.ReminderHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

enum class UserRole {
    LOCKED,
    ADMIN,
    VIEW_ONLY
}

enum class MainTab(val titleUrdu: String) {
    DASHBOARD("ڈیش بورڈ"),
    MEMBERS("ممبرز"),
    PAYMENTS("ادائیگی"),
    INFO("اسلامی/مارکیٹ"),
    MORE("مزید")
}

enum class SubScreen {
    NONE,
    ADD_MEMBER,
    SLOT_ASSIGNMENT,
    WITHDRAWN_MEMBERS,
    COMMITTEE_SCHEDULE,
    RULES,
    PRAYER_TIMES,
    WEATHER,
    BUSINESS_INFO,
    REPORTS,
    SETTINGS,
    AUDIT_LOG
}

data class DashboardMetrics(
    val totalActiveMembers: Int = 0,
    val totalSlots: Int = 0,
    val monthlyPool: Long = 0L,
    val totalCollected: Long = 0L,
    val totalPendingCurrentMonth: Long = 0L,
    val totalLateCurrentMonth: Long = 0L,
    val paidCountCurrentMonth: Int = 0,
    val pendingCountCurrentMonth: Int = 0,
    val lateCountCurrentMonth: Int = 0,
    val brokenCount: Int = 0,
    val nextSlot: CommitteeSlotEntity? = null
)

class CommitteeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CommitteeRepository = CommitteeRepository(
        dao = CommitteeDatabase.getInstance(application).committeeDao(),
        api = ExternalApiService()
    )

    private val _userRole = MutableStateFlow(UserRole.LOCKED)
    val userRole: StateFlow<UserRole> = _userRole.asStateFlow()

    private val _isPasswordConfigured = MutableStateFlow(false)
    val isPasswordConfigured: StateFlow<Boolean> = _isPasswordConfigured.asStateFlow()

    private val _authError = MutableStateFlow("")
    val authError: StateFlow<String> = _authError.asStateFlow()

    private val _activeTab = MutableStateFlow(MainTab.DASHBOARD)
    val activeTab: StateFlow<MainTab> = _activeTab.asStateFlow()

    private val _subScreen = MutableStateFlow(SubScreen.NONE)
    val subScreen: StateFlow<SubScreen> = _subScreen.asStateFlow()

    private val _editingMember = MutableStateFlow<MemberEntity?>(null)
    val editingMember: StateFlow<MemberEntity?> = _editingMember.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val cal = PakistanTimeUtils.currentCalendar()
    private val _selectedMonth = MutableStateFlow(cal.get(Calendar.MONTH) + 1)
    val selectedMonth: StateFlow<Int> = _selectedMonth.asStateFlow()

    private val _selectedYear = MutableStateFlow(cal.get(Calendar.YEAR))
    val selectedYear: StateFlow<Int> = _selectedYear.asStateFlow()

    private val _currentTimePkt = MutableStateFlow(PakistanTimeUtils.currentTimeFormatted())
    val currentTimePkt: StateFlow<String> = _currentTimePkt.asStateFlow()

    private val _currentDateUrdu = MutableStateFlow(PakistanTimeUtils.currentDateUrdu())
    val currentDateUrdu: StateFlow<String> = _currentDateUrdu.asStateFlow()

    private val _prayerBundle = MutableStateFlow(ExternalApiService.fallbackPrayerBundle())
    val prayerBundle: StateFlow<PrayerBundle> = _prayerBundle.asStateFlow()

    private val _weatherMap = MutableStateFlow<Map<String, CityWeather>>(emptyMap())
    val weatherMap: StateFlow<Map<String, CityWeather>> = _weatherMap.asStateFlow()

    private val _selectedWeatherCity = MutableStateFlow(CityCoord.HYDERABAD)
    val selectedWeatherCity: StateFlow<CityCoord> = _selectedWeatherCity.asStateFlow()

    private val _businessInfo = MutableStateFlow(BusinessInfoBundle())
    val businessInfo: StateFlow<BusinessInfoBundle> = _businessInfo.asStateFlow()

    private val _isRefreshingExternal = MutableStateFlow(false)
    val isRefreshingExternal: StateFlow<Boolean> = _isRefreshingExternal.asStateFlow()

    val members: StateFlow<List<MemberEntity>> = repository.members
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val slots: StateFlow<List<CommitteeSlotEntity>> = repository.slots
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val payments: StateFlow<List<PaymentEntity>> = repository.payments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val withdrawals: StateFlow<List<WithdrawalEntity>> = repository.withdrawals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val rules: StateFlow<List<RuleEntity>> = repository.rules
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val auditLogs: StateFlow<List<AuditLogEntity>> = repository.auditLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val config: StateFlow<AppConfigEntity> = repository.config
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppConfigEntity())

    val dashboardMetrics: StateFlow<DashboardMetrics> = combine(
        members, slots, payments, withdrawals, config
    ) { memList, slotList, payList, wList, cfg ->
        val activeMembers = memList.count { it.isActive }
        val totalSlots = slotList.size
        val monthlyPool = totalSlots * cfg.monthlyAmount
        val totalCollected = payList.filter { it.status == PaymentStatus.PAID }.sumOf { it.amount }

        val curMonth = _selectedMonth.value
        val curYear = _selectedYear.value
        val curPayments = payList.filter { it.month == curMonth && it.year == curYear }

        val activePayableSlots = slotList.filter { it.status != SlotStatus.BROKEN && it.status != SlotStatus.VACANT }
        var paidCount = 0
        var lateCount = 0
        var pendingCount = 0
        var pendingAmount = 0L
        var lateAmount = 0L

        activePayableSlots.forEach { slot ->
            val p = curPayments.find { it.slotNumber == slot.slotNumber }
            when (p?.status) {
                PaymentStatus.PAID -> paidCount++
                PaymentStatus.LATE -> {
                    lateCount++
                    lateAmount += p.amount
                }
                else -> {
                    pendingCount++
                    pendingAmount += (p?.amount ?: cfg.monthlyAmount)
                }
            }
        }

        val nextSlot = slotList.firstOrNull { it.status == SlotStatus.ACTIVE }
        DashboardMetrics(
            totalActiveMembers = activeMembers,
            totalSlots = totalSlots,
            monthlyPool = monthlyPool,
            totalCollected = totalCollected,
            totalPendingCurrentMonth = pendingAmount,
            totalLateCurrentMonth = lateAmount,
            paidCountCurrentMonth = paidCount,
            pendingCountCurrentMonth = pendingCount,
            lateCountCurrentMonth = lateCount,
            brokenCount = wList.size,
            nextSlot = nextSlot
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardMetrics())

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
            _isPasswordConfigured.value = repository.isPasswordConfigured()
            // Load cached external data immediately so UI never starts blank
            _prayerBundle.value = repository.getCachedPrayerTimes()
            _weatherMap.value = repository.getCachedWeatherMap()
            _businessInfo.value = repository.getCachedBusinessInfo()
            // Refresh live free APIs in background
            refreshExternalData(silent = true)
        }
        // Tick Pakistan Standard Time clock every second
        viewModelScope.launch {
            while (true) {
                _currentTimePkt.value = PakistanTimeUtils.currentTimeFormatted()
                _currentDateUrdu.value = PakistanTimeUtils.currentDateUrdu()
                delay(1000L)
            }
        }
    }

    // --- Navigation ---
    fun selectTab(tab: MainTab) {
        _activeTab.value = tab
        _subScreen.value = SubScreen.NONE
    }

    fun openSubScreen(screen: SubScreen) {
        _subScreen.value = screen
    }

    fun openAddMember(member: MemberEntity? = null) {
        _editingMember.value = member
        _subScreen.value = SubScreen.ADD_MEMBER
    }

    fun closeSubScreen() {
        _editingMember.value = null
        _subScreen.value = SubScreen.NONE
    }

    fun clearMessage() {
        _message.value = null
    }

    private fun showToast(text: String) {
        _message.value = text
    }

    // --- Authentication ---
    fun setupAdminPassword(password: String, confirm: String) {
        if (password.length < 4) {
            _authError.value = "پاس ورڈ کم از کم 4 حروف یا ہندسوں کا ہونا چاہیے۔"
            return
        }
        if (password != confirm) {
            _authError.value = "دونوں پاس ورڈ آپس میں مطابقت نہیں رکھتے۔"
            return
        }
        viewModelScope.launch {
            repository.setAdminPassword(password)
            _isPasswordConfigured.value = true
            _authError.value = ""
            _userRole.value = UserRole.ADMIN
            showToast("خوش آمدید محمد رضوان! ایڈمن اختیارات فعال ہو گئے۔")
        }
    }

    fun loginAsAdmin(password: String) {
        if (password.isBlank()) {
            _authError.value = "براہ کرم ایڈمن پاس ورڈ درج کریں۔"
            return
        }
        viewModelScope.launch {
            val ok = repository.verifyAdminPassword(password)
            if (ok) {
                _authError.value = ""
                _userRole.value = UserRole.ADMIN
                showToast("ایڈمن لاگ ان کامیاب! خوش آمدید محمد رضوان۔")
            } else {
                _authError.value = "غلط پاس ورڈ! دوبارہ کوشش کریں۔"
            }
        }
    }

    fun changeAdminPassword(oldPassword: String, newPassword: String, confirmPassword: String) {
        if (newPassword.length < 4) {
            showToast("نیا پاس ورڈ کم از کم 4 حروف کا ہو۔")
            return
        }
        if (newPassword != confirmPassword) {
            showToast("نئے پاس ورڈ آپس میں نہیں ملتے۔")
            return
        }
        viewModelScope.launch {
            val ok = repository.verifyAdminPassword(oldPassword)
            if (!ok) {
                showToast("پرانا پاس ورڈ غلط ہے۔")
                return@launch
            }
            repository.setAdminPassword(newPassword)
            showToast("ایڈمن پاس ورڈ کامیابی سے تبدیل ہو گیا۔")
        }
    }

    fun enterViewOnlyMode() {
        _authError.value = ""
        _userRole.value = UserRole.VIEW_ONLY
        showToast("آپ صرف دیکھنے کے موڈ (View Only) میں ہیں۔")
    }

    fun lockAndGoToLogin() {
        _userRole.value = UserRole.LOCKED
        _subScreen.value = SubScreen.NONE
        _activeTab.value = MainTab.DASHBOARD
    }

    // --- Month Selection ---
    fun shiftSelectedMonth(delta: Int) {
        val (newM, newY) = PakistanTimeUtils.addMonths(_selectedMonth.value, _selectedYear.value, delta)
        _selectedMonth.value = newM
        _selectedYear.value = newY
    }

    fun selectWeatherCity(city: CityCoord) {
        _selectedWeatherCity.value = city
    }

    // --- Committee Actions (Admin Protected) ---
    fun saveMember(member: MemberEntity) {
        if (_userRole.value != UserRole.ADMIN) return
        if (member.name.isBlank()) {
            showToast("براہ کرم ممبر کا نام درج کریں۔")
            return
        }
        viewModelScope.launch {
            repository.addOrUpdateMember(member)
            closeSubScreen()
            showToast("ممبر ریکارڈ محفوظ ہو گیا اور شیڈول خودکار اپڈیٹ کر دیا گیا۔")
        }
    }

    fun deleteMember(member: MemberEntity) {
        if (_userRole.value != UserRole.ADMIN) return
        viewModelScope.launch {
            repository.deleteMember(member)
            showToast("${member.name} کو حذف کر دیا گیا۔")
        }
    }

    fun swapSlots(slotA: CommitteeSlotEntity, slotB: CommitteeSlotEntity) {
        if (_userRole.value != UserRole.ADMIN) return
        viewModelScope.launch {
            repository.swapSlotNumbers(slotA, slotB)
            showToast("نمبر ${slotA.slotNumber} اور نمبر ${slotB.slotNumber} تبدیل کر دیے گئے۔")
        }
    }

    fun updateSlot(
        slot: CommitteeSlotEntity,
        payoutDate: String,
        location: String,
        status: String,
        notes: String
    ) {
        if (_userRole.value != UserRole.ADMIN) return
        viewModelScope.launch {
            repository.updateSlotDetails(slot, payoutDate, location, status, notes)
            showToast("کمیٹی نمبر ${slot.slotNumber} کا ریکارڈ اپڈیٹ ہو گیا۔")
        }
    }

    fun assignVacantSlot(slot: CommitteeSlotEntity, newMember: MemberEntity) {
        if (_userRole.value != UserRole.ADMIN) return
        viewModelScope.launch {
            repository.assignMemberToVacantSlot(slot, newMember)
            showToast("خالی نمبر ${slot.slotNumber} پر ${newMember.name} کو رکھ دیا گیا۔")
        }
    }

    fun withdrawMember(slot: CommitteeSlotEntity, reason: String, notes: String) {
        if (_userRole.value != UserRole.ADMIN) return
        viewModelScope.launch {
            repository.withdrawMemberFromSlot(slot, reason, notes)
            showToast("ممبر نکال دیا گیا۔ جمع شدہ پیسے اختتام پر واپس ملیں گے۔")
        }
    }

    fun markRefunded(withdrawal: WithdrawalEntity) {
        if (_userRole.value != UserRole.ADMIN) return
        viewModelScope.launch {
            repository.markWithdrawalRefunded(withdrawal)
            showToast("رقم واپسی کا ریکارڈ محفوظ کر لیا گیا۔")
        }
    }

    fun recordPayment(
        slot: CommitteeSlotEntity,
        month: Int,
        year: Int,
        amount: Long,
        status: String,
        paymentDate: String,
        receiptNumber: String,
        notes: String
    ) {
        if (_userRole.value != UserRole.ADMIN) return
        viewModelScope.launch {
            repository.recordPayment(slot, month, year, amount, status, paymentDate, receiptNumber, notes)
            showToast("ادائیگی درج ہو گئی (${PaymentStatus.toUrdu(status)})۔")
        }
    }

    fun saveRule(rule: RuleEntity) {
        if (_userRole.value != UserRole.ADMIN) return
        viewModelScope.launch {
            repository.saveRule(rule)
            showToast("قانون محفوظ کر لیا گیا۔")
        }
    }

    fun deleteRule(rule: RuleEntity) {
        if (_userRole.value != UserRole.ADMIN) return
        viewModelScope.launch {
            repository.deleteRule(rule)
            showToast("قانون حذف کر دیا گیا۔")
        }
    }

    fun updateFinancialSettings(amount: Long, lateFine: Long, penaltyNote: String) {
        if (_userRole.value != UserRole.ADMIN) return
        if (amount <= 0L) {
            showToast("ماہانہ رقم صفر سے زیادہ ہونی چاہیے۔")
            return
        }
        viewModelScope.launch {
            repository.updateMonthlyAmount(amount, lateFine, penaltyNote)
            showToast("ماہانہ رقم ${PakistanTimeUtils.formatPkrUrdu(amount)} مقرر کر دی گئی۔")
        }
    }

    fun updateScheduleSettings(
        startMonth: Int,
        startYear: Int,
        collectionDay: Int,
        payoutDay: Int,
        nextLocation: String,
        nextDate: String
    ) {
        if (_userRole.value != UserRole.ADMIN) return
        viewModelScope.launch {
            repository.updateCommitteeScheduleSettings(
                startMonth, startYear, collectionDay, payoutDay, nextLocation, nextDate
            )
            showToast("شیڈول اور لوکیشن محفوظ کر دیے گئے۔")
        }
    }

    fun setRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateRemindersEnabled(enabled)
            showToast(if (enabled) "یاد دہانیاں فعال ہو گئیں۔" else "یاد دہانیاں بند کر دی گئیں۔")
        }
    }

    fun sendTestReminderNotification() {
        val cfg = config.value
        val sent = ReminderHelper.sendReminderNotification(
            getApplication(),
            "(لاکھوں کی کمیٹی) یاد دہانی",
            "تمام ممبران ${cfg.collectionDay} تاریخ تک ${PakistanTimeUtils.formatPkrUrdu(cfg.monthlyAmount)} جمع کرائیں۔ اگلی کمیٹی ${cfg.payoutDay} تاریخ کو ہوگی۔"
        )
        showToast(if (sent) "یاد دہانی نوٹیفکیشن بھیج دیا گیا۔" else "براہ کرم نوٹیفکیشن کی اجازت دیں۔")
    }

    // --- External APIs ---
    fun refreshExternalData(silent: Boolean = false) {
        viewModelScope.launch {
            _isRefreshingExternal.value = true
            try {
                _prayerBundle.value = repository.refreshPrayerTimes()
                _weatherMap.value = repository.refreshAllWeather()
                _businessInfo.value = repository.refreshBusinessInfo()
                if (!silent) showToast("نماز، موسم اور کاروباری معلومات اپڈیٹ کر دی گئیں۔")
            } catch (_: Exception) {
                if (!silent) showToast("انٹرنیٹ دستیاب نہیں، محفوظ شدہ پرانا ڈیٹا دکھایا جا رہا ہے۔")
            } finally {
                _isRefreshingExternal.value = false
            }
        }
    }

    fun saveManualBusinessRates(gold: GoldSilverRates, fuel: FuelRates, stock: StockIndexInfo) {
        if (_userRole.value != UserRole.ADMIN) return
        viewModelScope.launch {
            repository.saveManualMarketRates(gold, fuel, stock)
            _businessInfo.value = repository.getCachedBusinessInfo()
            showToast("تازہ کاروباری ریٹس محفوظ کر دیے گئے۔")
        }
    }
}
