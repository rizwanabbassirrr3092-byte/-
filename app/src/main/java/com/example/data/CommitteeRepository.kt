package com.example.data

import com.example.data.local.ApiCacheEntity
import com.example.data.local.AppConfigEntity
import com.example.data.local.AuditLogEntity
import com.example.data.local.CommitteeDao
import com.example.data.local.CommitteeSlotEntity
import com.example.data.local.MemberEntity
import com.example.data.local.PasswordUtils
import com.example.data.local.PaymentEntity
import com.example.data.local.PaymentStatus
import com.example.data.local.RefundStatus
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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONObject

class CommitteeRepository(
    private val dao: CommitteeDao,
    private val api: ExternalApiService
) {
    val members: Flow<List<MemberEntity>> = dao.observeMembers()
    val slots: Flow<List<CommitteeSlotEntity>> = dao.observeSlots()
    val payments: Flow<List<PaymentEntity>> = dao.observePayments()
    val withdrawals: Flow<List<WithdrawalEntity>> = dao.observeWithdrawals()
    val rules: Flow<List<RuleEntity>> = dao.observeRules()
    val auditLogs: Flow<List<AuditLogEntity>> = dao.observeAuditLogs()
    val config: Flow<AppConfigEntity> = dao.observeConfig().map { it ?: defaultConfig() }

    private fun defaultConfig(): AppConfigEntity {
        val cal = PakistanTimeUtils.currentCalendar()
        return AppConfigEntity(
            id = 1,
            monthlyAmount = 60_000L,
            adminName = "محمد رضوان",
            committeeStartMonth = cal.get(java.util.Calendar.MONTH) + 1,
            committeeStartYear = cal.get(java.util.Calendar.YEAR),
            collectionDay = 5,
            payoutDay = 10
        )
    }

    suspend fun ensureInitialized() {
        val existingConfig = dao.getConfig()
        if (existingConfig == null) {
            dao.upsertConfig(defaultConfig())
        }
        if (dao.getRulesCount() == 0) {
            dao.insertRules(defaultRules())
        }
    }

    private fun defaultRules(): List<RuleEntity> = listOf(
        RuleEntity(
            ruleOrder = 1,
            title = "ڈائنامک ممبرز اور مدت",
            description = "ممبرز کی تعداد فکس نہیں ہے۔ جتنے ممبرز (بشمول اضافی کمیٹیاں) ہوں گے اتنے ہی مہینے کمیٹی چلے گی۔"
        ),
        RuleEntity(
            ruleOrder = 2,
            title = "ماہانہ قسط کی ادائیگی",
            description = "ہر ممبر ماہانہ 60,000 روپے (یا ایڈمن کی مقرر کردہ رقم) اگلے مہینے کی 5 تاریخ تک جمع کرانے کا پابند ہوگا۔"
        ),
        RuleEntity(
            ruleOrder = 3,
            title = "تاخیر پر جرمانہ / نوٹس",
            description = "ادائیگی میں تاخیر پر جرمانہ یا نوٹس ایڈمن (محمد رضوان) طے کریں گے۔"
        ),
        RuleEntity(
            ruleOrder = 4,
            title = "پہلی کمیٹی ایڈمن کی",
            description = "پہلی کمیٹی (نمبر 1) صرف ایڈمن محمد رضوان کی ہوگی۔"
        ),
        RuleEntity(
            ruleOrder = 5,
            title = "نمبر کے مطابق تقسیم",
            description = "دوسری کمیٹی نمبر 2، تیسری نمبر 3، چوتھی نمبر 4 اور اسی ترتیب سے آخری نمبر تک اگلے مہینے کی 10 تاریخ کو دی جائے گی۔"
        ),
        RuleEntity(
            ruleOrder = 6,
            title = "لوکیشن اور تاریخ کی اطلاع",
            description = "کمیٹی کی میٹنگ، لوکیشن اور تاریخ کی اطلاع دوسرے مہینے میں تمام ممبرز کو دی جائے گی۔"
        ),
        RuleEntity(
            ruleOrder = 7,
            title = "کمیٹی توڑنے کا اصول",
            description = "کمیٹی توڑنے والے ممبر کے جمع شدہ پیسے محفوظ رہیں گے اور صرف پوری کمیٹی کے اختتام پر واپس ملیں گے۔"
        ),
        RuleEntity(
            ruleOrder = 8,
            title = "دوبارہ شمولیت پر پابندی",
            description = "کمیٹی توڑنے والا ممبر دوبارہ کمیٹی میں شامل نہیں ہو سکے گا۔ خالی جگہ ایڈمن کی اجازت سے پر کی جا سکے گی۔"
        ),
        RuleEntity(
            ruleOrder = 9,
            title = "مکمل ریکارڈ اور شفافیت",
            description = "تمام ادائیگیوں، رسید نمبروں، انخلا اور واپسی کا مکمل لین دین ایپ کے ریکارڈ میں محفوظ رکھا جائے گا۔"
        ),
        RuleEntity(
            ruleOrder = 10,
            title = "ایڈمن کا حتمی فیصلہ",
            description = "کسی بھی تنازعے یا غیر معمولی صورتحال میں ایڈمن (محمد رضوان) کا فیصلہ حتمی اور قابلِ قبول ہوگا۔"
        ),
        RuleEntity(
            ruleOrder = 11,
            title = "کاروباری ممبرز",
            description = "تمام ممبرز ذمہ دار بزنس مین ہیں اور کمیٹی کے تمام اصول و ضوابط کے پابند رہیں گے۔"
        )
    )

    // --- Authentication ---
    suspend fun isPasswordConfigured(): Boolean {
        val cfg = dao.getConfig() ?: return false
        return cfg.adminPasswordHash.isNotEmpty() && cfg.adminSalt.isNotEmpty()
    }

    suspend fun setAdminPassword(newPassword: String) {
        val cfg = dao.getConfig() ?: defaultConfig()
        val salt = PasswordUtils.generateSalt()
        val hash = PasswordUtils.hashPassword(newPassword, salt)
        dao.upsertConfig(cfg.copy(adminSalt = salt, adminPasswordHash = hash))
        logAction(cfg.adminName, "پاس ورڈ سیٹ کیا گیا", "ایڈمن سیکیورٹی پاس ورڈ محفوظ کر لیا گیا۔")
    }

    suspend fun verifyAdminPassword(password: String): Boolean {
        val cfg = dao.getConfig() ?: return false
        return PasswordUtils.verify(password, cfg.adminSalt, cfg.adminPasswordHash)
    }

    // --- Config Updates ---
    suspend fun updateMonthlyAmount(newAmount: Long, lateFine: Long, penaltyNote: String) {
        val cfg = dao.getConfig() ?: defaultConfig()
        dao.upsertConfig(
            cfg.copy(
                monthlyAmount = newAmount,
                lateFineAmount = lateFine,
                penaltyNote = penaltyNote
            )
        )
        logAction(
            cfg.adminName,
            "مالیاتی رقم میں تبدیلی",
            "ماہانہ رقم ${PakistanTimeUtils.formatPkrUrdu(newAmount)} مقرر کی گئی۔"
        )
    }

    suspend fun updateCommitteeScheduleSettings(
        startMonth: Int,
        startYear: Int,
        collectionDay: Int,
        payoutDay: Int,
        nextLocation: String,
        nextDate: String
    ) {
        val cfg = dao.getConfig() ?: defaultConfig()
        dao.upsertConfig(
            cfg.copy(
                committeeStartMonth = startMonth,
                committeeStartYear = startYear,
                collectionDay = collectionDay,
                payoutDay = payoutDay,
                nextMeetingLocation = nextLocation,
                nextMeetingDate = nextDate
            )
        )
        resyncSlotsWithMembers(cfg.copy(committeeStartMonth = startMonth, committeeStartYear = startYear))
        logAction(
            cfg.adminName,
            "شیڈول کی سیٹنگز اپڈیٹ",
            "شروع: ${PakistanTimeUtils.monthNameUrdu(startMonth)} ${startYear}ء | لوکیشن: ${nextLocation.ifBlank { "بعد میں اطلاع" }}"
        )
    }

    suspend fun updateRemindersEnabled(enabled: Boolean) {
        val cfg = dao.getConfig() ?: defaultConfig()
        dao.upsertConfig(cfg.copy(remindersEnabled = enabled))
        logAction(
            cfg.adminName,
            "یاد دہانی سیٹنگ",
            if (enabled) "یاد دہانیاں فعال کی گئیں" else "یاد دہانیاں بند کی گئیں"
        )
    }

    // --- Members & Dynamic Slots ---
    suspend fun addOrUpdateMember(member: MemberEntity): Long {
        val cfg = dao.getConfig() ?: defaultConfig()
        val isNew = member.id == 0L
        val cleanMember = member.copy(
            name = member.name.trim(),
            phone = member.phone.trim(),
            address = member.address.trim(),
            business = member.business.trim(),
            slotCount = member.slotCount.coerceAtLeast(1),
            joinedDate = member.joinedDate.ifBlank { PakistanTimeUtils.currentDateIso() }
        )
        val id = if (isNew) {
            dao.insertMember(cleanMember)
        } else {
            dao.updateMember(cleanMember)
            cleanMember.id
        }
        resyncSlotsWithMembers(cfg)
        logAction(
            cfg.adminName,
            if (isNew) "نیا ممبر شامل کیا گیا" else "ممبر ریکارڈ اپڈیٹ ہوا",
            "${cleanMember.name} (${cleanMember.slotCount} کمیٹی)"
        )
        return id
    }

    suspend fun deleteMember(member: MemberEntity) {
        val cfg = dao.getConfig() ?: defaultConfig()
        dao.deleteMember(member)
        resyncSlotsWithMembers(cfg)
        logAction(cfg.adminName, "ممبر حذف کیا گیا", member.name)
    }

    /**
     * Rebuilds/aligns committee slots so:
     * - Total slots = sum of active members' slotCounts (plus any preserved BROKEN/VACANT slots)
     * - Slot #1 is reserved for Admin (محمد رضوان)
     * - Existing slot assignments, dates, locations, notes are preserved wherever possible.
     */
    suspend fun resyncSlotsWithMembers(cfgOverride: AppConfigEntity? = null) {
        val cfg = cfgOverride ?: dao.getConfig() ?: defaultConfig()
        val activeMembers = dao.getActiveMembers()
        val existingSlots = dao.getAllSlots().associateBy { it.slotNumber }.toMutableMap()

        if (activeMembers.isEmpty() && existingSlots.isEmpty()) return

        // Calculate needed total slots (including preserved vacant/broken slots)
        val requiredMemberSlots = mutableListOf<MemberEntity>()
        // Admin always first if present
        val admins = activeMembers.filter { it.isAdmin }
        val others = activeMembers.filter { !it.isAdmin }
        (admins + others).forEach { m ->
            repeat(m.slotCount.coerceAtLeast(1)) { requiredMemberSlots.add(m) }
        }

        val brokenOrVacantCount = existingSlots.values.count {
            it.status == SlotStatus.BROKEN || it.status == SlotStatus.VACANT
        }
        val assignedExistingCount = mutableMapOf<Long, Int>()
        existingSlots.values.forEach { slot ->
            val mid = slot.memberId
            if (mid != null && slot.status != SlotStatus.BROKEN && slot.status != SlotStatus.VACANT) {
                assignedExistingCount[mid] = (assignedExistingCount[mid] ?: 0) + 1
            }
        }

        // First, keep existing valid assignments intact (remove stale inactive members if not broken)
        val updatedSlots = mutableListOf<CommitteeSlotEntity>()
        val activeIds = activeMembers.map { it.id }.toSet()
        val targetTotalSlots = (requiredMemberSlots.size + brokenOrVacantCount)
            .coerceAtLeast(existingSlots.keys.maxOrNull() ?: 0)

        // Track remaining quota per active member
        val memberQuota = activeMembers.associate { it.id to it.slotCount.coerceAtLeast(1) }.toMutableMap()
        val preservedBySlotNum = mutableMapOf<Int, CommitteeSlotEntity>()

        for (slotNum in 1..targetTotalSlots) {
            val prev = existingSlots[slotNum]
            if (prev != null) {
                if (prev.status == SlotStatus.BROKEN || prev.status == SlotStatus.VACANT) {
                    preservedBySlotNum[slotNum] = prev
                } else if (prev.memberId != null && prev.memberId in activeIds) {
                    val left = memberQuota[prev.memberId] ?: 0
                    if (left > 0) {
                        val m = activeMembers.first { it.id == prev.memberId }
                        memberQuota[prev.memberId] = left - 1
                        preservedBySlotNum[slotNum] = prev.copy(
                            memberName = m.name,
                            isAdminSlot = (slotNum == 1 && m.isAdmin)
                        )
                    }
                }
            }
        }

        // Build queue of remaining unassigned member slots (admin first!)
        val unassignedQueue = ArrayDeque<MemberEntity>()
        (admins + others).forEach { m ->
            val rem = memberQuota[m.id] ?: 0
            repeat(rem) { unassignedQueue.addLast(m) }
        }

        val finalCount = preservedBySlotNum.size + unassignedQueue.size
        val maxSlots = finalCount.coerceAtLeast(preservedBySlotNum.keys.maxOrNull() ?: 0)

        // If slot 1 is unassigned and an admin exists in queue, place admin in slot 1
        var slotNumber = 1
        while (slotNumber <= maxSlots || unassignedQueue.isNotEmpty()) {
            val (sMonth, sYear) = PakistanTimeUtils.addMonths(
                cfg.committeeStartMonth,
                cfg.committeeStartYear,
                slotNumber - 1
            )
            val prev = existingSlots[slotNumber]
            val preserved = preservedBySlotNum[slotNumber]
            if (preserved != null) {
                updatedSlots.add(
                    preserved.copy(
                        slotNumber = slotNumber,
                        scheduledMonth = sMonth,
                        scheduledYear = sYear,
                        payoutDate = preserved.payoutDate.ifBlank {
                            val (pMonth, pYear) = PakistanTimeUtils.addMonths(sMonth, sYear, 1)
                            "${cfg.payoutDay} ${PakistanTimeUtils.monthNameUrdu(pMonth)} ${pYear}ء"
                        }
                    )
                )
            } else if (unassignedQueue.isNotEmpty()) {
                val m = unassignedQueue.removeFirst()
                val (pMonth, pYear) = PakistanTimeUtils.addMonths(sMonth, sYear, 1)
                updatedSlots.add(
                    CommitteeSlotEntity(
                        id = prev?.id ?: 0L,
                        slotNumber = slotNumber,
                        memberId = m.id,
                        memberName = m.name,
                        scheduledMonth = sMonth,
                        scheduledYear = sYear,
                        payoutDate = prev?.payoutDate?.ifBlank {
                            "${cfg.payoutDay} ${PakistanTimeUtils.monthNameUrdu(pMonth)} ${pYear}ء"
                        } ?: "${cfg.payoutDay} ${PakistanTimeUtils.monthNameUrdu(pMonth)} ${pYear}ء",
                        location = prev?.location ?: "",
                        status = prev?.status?.takeIf { it == SlotStatus.COMPLETED } ?: SlotStatus.ACTIVE,
                        isAdminSlot = (slotNumber == 1 && m.isAdmin),
                        notes = prev?.notes ?: ""
                    )
                )
            }
            slotNumber++
        }

        dao.clearSlots()
        if (updatedSlots.isNotEmpty()) {
            dao.insertSlots(updatedSlots)
        }
    }

    suspend fun swapSlotNumbers(slotA: CommitteeSlotEntity, slotB: CommitteeSlotEntity) {
        val cfg = dao.getConfig() ?: defaultConfig()
        val updatedA = slotA.copy(
            memberId = slotB.memberId,
            memberName = slotB.memberName,
            status = slotB.status,
            isAdminSlot = slotA.slotNumber == 1 && slotB.isAdminSlot,
            notes = slotB.notes
        )
        val updatedB = slotB.copy(
            memberId = slotA.memberId,
            memberName = slotA.memberName,
            status = slotA.status,
            isAdminSlot = slotB.slotNumber == 1 && slotA.isAdminSlot,
            notes = slotA.notes
        )
        dao.updateSlot(updatedA)
        dao.updateSlot(updatedB)
        logAction(
            cfg.adminName,
            "کمیٹی نمبر تبدیل",
            "نمبر ${slotA.slotNumber} (${slotA.memberName}) ⇄ نمبر ${slotB.slotNumber} (${slotB.memberName})"
        )
    }

    suspend fun updateSlotDetails(
        slot: CommitteeSlotEntity,
        payoutDate: String,
        location: String,
        status: String,
        notes: String
    ) {
        val cfg = dao.getConfig() ?: defaultConfig()
        dao.updateSlot(
            slot.copy(
                payoutDate = payoutDate.trim(),
                location = location.trim(),
                status = status,
                notes = notes.trim()
            )
        )
        logAction(
            cfg.adminName,
            "کمیٹی شیڈول اپڈیٹ",
            "نمبر ${slot.slotNumber}: لوکیشن ${location.ifBlank { "—" }}، تاریخ ${payoutDate.ifBlank { "—" }}"
        )
    }

    suspend fun assignMemberToVacantSlot(slot: CommitteeSlotEntity, newMember: MemberEntity) {
        val cfg = dao.getConfig() ?: defaultConfig()
        dao.updateSlot(
            slot.copy(
                memberId = newMember.id,
                memberName = newMember.name,
                status = SlotStatus.ACTIVE,
                notes = "خالی نمبر پر ایڈمن کی اجازت سے ${newMember.name} کو شامل کیا گیا۔"
            )
        )
        logAction(
            cfg.adminName,
            "خالی نمبر پر نیا ممبر",
            "نمبر ${slot.slotNumber} پر ${newMember.name} کو تفویض کیا گیا۔"
        )
    }

    // --- Committee Withdrawal ("کمیٹی توڑنے کا اصول") ---
    suspend fun withdrawMemberFromSlot(
        slot: CommitteeSlotEntity,
        reason: String,
        notes: String
    ) {
        val cfg = dao.getConfig() ?: defaultConfig()
        val mid = slot.memberId ?: return
        val paidSum = dao.getPaymentsForMemberSlot(mid, slot.slotNumber)
            .filter { it.status == PaymentStatus.PAID }
            .sumOf { it.amount }

        val withdrawal = WithdrawalEntity(
            memberId = mid,
            memberName = slot.memberName,
            slotNumber = slot.slotNumber,
            totalDeposited = paidSum,
            withdrawalDate = PakistanTimeUtils.currentDateIso(),
            refundStatus = RefundStatus.PENDING_END,
            reason = reason.trim(),
            notes = notes.trim().ifBlank { "پیسے اختتام پر واپس ملیں گے۔" }
        )
        dao.insertWithdrawal(withdrawal)

        dao.updateSlot(
            slot.copy(
                status = SlotStatus.BROKEN,
                notes = "کمیٹی ٹوٹ گئی (${slot.memberName}) - جمع رقم اختتام پر واپس ہوگی"
            )
        )

        // Check if member has any remaining active slots
        val allSlots = dao.getAllSlots()
        val remainingActive = allSlots.any {
            it.memberId == mid && it.slotNumber != slot.slotNumber && it.status == SlotStatus.ACTIVE
        }
        if (!remainingActive) {
            dao.getMemberById(mid)?.let { m ->
                dao.updateMember(m.copy(isActive = false))
            }
        }

        logAction(
            cfg.adminName,
            "کمیٹی توڑی گئی / ممبر انخلا",
            "${slot.memberName} (نمبر ${slot.slotNumber}) — محفوظ رقم: ${PakistanTimeUtils.formatPkrUrdu(paidSum)} (اختتام پر واپسی)"
        )
    }

    suspend fun markWithdrawalRefunded(withdrawal: WithdrawalEntity) {
        val cfg = dao.getConfig() ?: defaultConfig()
        dao.updateWithdrawal(
            withdrawal.copy(
                refundStatus = RefundStatus.REFUNDED,
                refundDate = PakistanTimeUtils.currentDateIso()
            )
        )
        logAction(
            cfg.adminName,
            "رقم واپس کر دی گئی",
            "${withdrawal.memberName} (نمبر ${withdrawal.slotNumber}) کو ${PakistanTimeUtils.formatPkrUrdu(withdrawal.totalDeposited)} واپس کر دیے گئے۔"
        )
    }

    // --- Payments ---
    suspend fun recordPayment(
        slot: CommitteeSlotEntity,
        month: Int,
        year: Int,
        amount: Long,
        status: String,
        paymentDate: String,
        receiptNumber: String,
        notes: String
    ) {
        val cfg = dao.getConfig() ?: defaultConfig()
        val mid = slot.memberId ?: return
        val existing = dao.findPayment(slot.slotNumber, month, year)
        val finalReceipt = receiptNumber.trim().ifBlank {
            "LKC-${year}${String.format("%02d", month)}-${String.format("%02d", slot.slotNumber)}"
        }
        val payment = PaymentEntity(
            id = existing?.id ?: 0L,
            memberId = mid,
            memberName = slot.memberName,
            slotNumber = slot.slotNumber,
            month = month,
            year = year,
            amount = amount,
            status = status,
            paymentDate = paymentDate.ifBlank { PakistanTimeUtils.currentDateIso() },
            receiptNumber = finalReceipt,
            notes = notes.trim(),
            updatedAt = System.currentTimeMillis()
        )
        if (existing == null) {
            dao.insertPayment(payment)
        } else {
            dao.updatePayment(payment)
        }
        logAction(
            cfg.adminName,
            "ادائیگی کا اندراج (${PaymentStatus.toUrdu(status)})",
            "${slot.memberName} (نمبر ${slot.slotNumber}) — ${PakistanTimeUtils.monthNameUrdu(month)} ${year}ء — ${PakistanTimeUtils.formatPkrUrdu(amount)} (رسید: $finalReceipt)"
        )
    }

    // --- Rules ---
    suspend fun saveRule(rule: RuleEntity) {
        val cfg = dao.getConfig() ?: defaultConfig()
        if (rule.id == 0L) {
            dao.insertRule(rule)
            logAction(cfg.adminName, "نیا قانون شامل", rule.title)
        } else {
            dao.updateRule(rule.copy(updatedAt = System.currentTimeMillis()))
            logAction(cfg.adminName, "قانون میں ترمیم", rule.title)
        }
    }

    suspend fun deleteRule(rule: RuleEntity) {
        val cfg = dao.getConfig() ?: defaultConfig()
        dao.deleteRule(rule)
        logAction(cfg.adminName, "قانون حذف", rule.title)
    }

    // --- Audit Log ---
    suspend fun logAction(actor: String, title: String, details: String) {
        dao.insertAuditLog(
            AuditLogEntity(
                actorName = actor,
                actionTitle = title,
                details = details,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    // --- External APIs with Room Caching ---
    suspend fun getCachedPrayerTimes(): PrayerBundle {
        val cached = dao.getCache("prayer_times")
        if (cached != null) {
            api.decodePrayerBundle(cached.jsonPayload)?.let { return it }
        }
        return ExternalApiService.fallbackPrayerBundle()
    }

    suspend fun refreshPrayerTimes(): PrayerBundle {
        val (bundle, encoded) = api.fetchPrayerTimes()
        if (encoded != null) {
            dao.upsertCache(
                ApiCacheEntity(
                    cacheKey = "prayer_times",
                    jsonPayload = encoded,
                    source = bundle.source,
                    updatedAt = bundle.updatedAt
                )
            )
            return bundle
        }
        return getCachedPrayerTimes()
    }

    suspend fun getCachedWeatherMap(): Map<String, CityWeather> {
        val map = mutableMapOf<String, CityWeather>()
        CityCoord.ALL.forEach { city ->
            val cached = dao.getCache("weather_${city.id}")
            if (cached != null) {
                api.decodeWeather(cached.jsonPayload)?.let { map[city.id] = it }
            }
        }
        return map
    }

    suspend fun refreshAllWeather(): Map<String, CityWeather> {
        val result = getCachedWeatherMap().toMutableMap()
        CityCoord.ALL.forEach { city ->
            val (weather, encoded) = api.fetchCityWeather(city)
            if (weather != null && encoded != null) {
                dao.upsertCache(
                    ApiCacheEntity(
                        cacheKey = "weather_${city.id}",
                        jsonPayload = encoded,
                        source = weather.source,
                        updatedAt = weather.updatedAt
                    )
                )
                result[city.id] = weather
            }
        }
        return result
    }

    suspend fun getCachedBusinessInfo(): BusinessInfoBundle {
        val currCache = dao.getCache("currency_rates")
        val (currList, currAt) = if (currCache != null) {
            api.decodeCurrencyRates(currCache.jsonPayload)
        } else {
            emptyList<com.example.data.remote.CurrencyRate>() to 0L
        }

        val holidayCache = dao.getCache("pk_holidays")
        val holidays = if (holidayCache != null) api.decodeHolidays(holidayCache.jsonPayload) else emptyList()

        val goldCache = dao.getCache("gold_silver")?.let { decodeGold(it.jsonPayload) } ?: GoldSilverRates()
        val fuelCache = dao.getCache("fuel_rates")?.let { decodeFuel(it.jsonPayload) } ?: FuelRates()
        val stockCache = dao.getCache("psx_stock")?.let { decodeStock(it.jsonPayload) } ?: StockIndexInfo()

        return BusinessInfoBundle(
            currencyRates = currList,
            currencyUpdatedAt = currAt,
            holidays = holidays,
            goldSilver = goldCache,
            fuel = fuelCache,
            stock = stockCache
        )
    }

    suspend fun refreshBusinessInfo(): BusinessInfoBundle {
        val errors = mutableListOf<String>()

        val (rates, ratesJson) = api.fetchCurrencyRates()
        if (rates != null && ratesJson != null) {
            dao.upsertCache(ApiCacheEntity("currency_rates", ratesJson, "open.er-api.com"))
        } else {
            errors.add("کرنسی ریٹس")
        }

        val year = PakistanTimeUtils.currentCalendar().get(java.util.Calendar.YEAR)
        val (holidays, holidaysJson) = api.fetchPakistanHolidays(year)
        if (holidays != null && holidaysJson != null) {
            dao.upsertCache(ApiCacheEntity("pk_holidays", holidaysJson, "Nager.Date API"))
        }

        api.fetchGoldSilverFromHamariweb()?.let { gold ->
            dao.upsertCache(ApiCacheEntity("gold_silver", encodeGold(gold), gold.source, gold.updatedAt))
        }
        api.fetchFuelFromHamariweb()?.let { fuel ->
            dao.upsertCache(ApiCacheEntity("fuel_rates", encodeFuel(fuel), fuel.source, fuel.updatedAt))
        }
        api.fetchPsxIndex()?.let { stock ->
            dao.upsertCache(ApiCacheEntity("psx_stock", encodeStock(stock), stock.source, stock.updatedAt))
        }

        val updated = getCachedBusinessInfo()
        return if (errors.isNotEmpty()) {
            updated.copy(lastSyncError = "کچھ تازہ معلومات نہ مل سکیں، پرانا ڈیٹا محفوظ ہے")
        } else {
            updated
        }
    }

    suspend fun saveManualMarketRates(gold: GoldSilverRates, fuel: FuelRates, stock: StockIndexInfo) {
        val now = System.currentTimeMillis()
        dao.upsertCache(
            ApiCacheEntity(
                "gold_silver",
                encodeGold(gold.copy(updatedAt = now, source = "hamariweb.com / ایڈمن اپڈیٹ")),
                "ایڈمن اپڈیٹ",
                now
            )
        )
        dao.upsertCache(
            ApiCacheEntity(
                "fuel_rates",
                encodeFuel(fuel.copy(updatedAt = now, source = "hamariweb.com / ایڈمن اپڈیٹ")),
                "ایڈمن اپڈیٹ",
                now
            )
        )
        dao.upsertCache(
            ApiCacheEntity(
                "psx_stock",
                encodeStock(stock.copy(updatedAt = now, source = "psx.com.pk / ایڈمن اپڈیٹ")),
                "ایڈمن اپڈیٹ",
                now
            )
        )
        val cfg = dao.getConfig() ?: defaultConfig()
        logAction(cfg.adminName, "کاروباری حوالہ جاتی ریٹس اپڈیٹ", "سونا، پٹرول اور اسٹاک انڈیکس کے تازہ ریٹس محفوظ کیے گئے۔")
    }

    private fun encodeGold(g: GoldSilverRates): String = JSONObject().apply {
        put("gold24kTola", g.gold24kTola)
        put("gold22kTola", g.gold22kTola)
        put("gold21kTola", g.gold21kTola)
        put("gold24k10g", g.gold24k10g)
        put("gold22k10g", g.gold22k10g)
        put("gold21k10g", g.gold21k10g)
        put("silverTola", g.silverTola)
        put("silver10g", g.silver10g)
        put("source", g.source)
        put("note", g.note)
        put("updatedAt", g.updatedAt)
    }.toString()

    private fun decodeGold(json: String): GoldSilverRates = try {
        val o = JSONObject(json)
        GoldSilverRates(
            gold24kTola = o.optString("gold24kTola"),
            gold22kTola = o.optString("gold22kTola"),
            gold21kTola = o.optString("gold21kTola"),
            gold24k10g = o.optString("gold24k10g"),
            gold22k10g = o.optString("gold22k10g"),
            gold21k10g = o.optString("gold21k10g"),
            silverTola = o.optString("silverTola"),
            silver10g = o.optString("silver10g"),
            source = o.optString("source", "hamariweb.com"),
            note = o.optString("note"),
            updatedAt = o.optLong("updatedAt", 0L)
        )
    } catch (_: Exception) {
        GoldSilverRates()
    }

    private fun encodeFuel(f: FuelRates): String = JSONObject().apply {
        put("petrolPerLitre", f.petrolPerLitre)
        put("dieselPerLitre", f.dieselPerLitre)
        put("kerosenePerLitre", f.kerosenePerLitre)
        put("source", f.source)
        put("note", f.note)
        put("updatedAt", f.updatedAt)
    }.toString()

    private fun decodeFuel(json: String): FuelRates = try {
        val o = JSONObject(json)
        FuelRates(
            petrolPerLitre = o.optString("petrolPerLitre"),
            dieselPerLitre = o.optString("dieselPerLitre"),
            kerosenePerLitre = o.optString("kerosenePerLitre"),
            source = o.optString("source", "hamariweb.com"),
            note = o.optString("note"),
            updatedAt = o.optLong("updatedAt", 0L)
        )
    } catch (_: Exception) {
        FuelRates()
    }

    private fun encodeStock(s: StockIndexInfo): String = JSONObject().apply {
        put("indexName", s.indexName)
        put("value", s.value)
        put("change", s.change)
        put("source", s.source)
        put("note", s.note)
        put("updatedAt", s.updatedAt)
    }.toString()

    private fun decodeStock(json: String): StockIndexInfo = try {
        val o = JSONObject(json)
        StockIndexInfo(
            indexName = o.optString("indexName", "KSE-100"),
            value = o.optString("value"),
            change = o.optString("change"),
            source = o.optString("source", "psx.com.pk"),
            note = o.optString("note"),
            updatedAt = o.optLong("updatedAt", 0L)
        )
    } catch (_: Exception) {
        StockIndexInfo()
    }
}
