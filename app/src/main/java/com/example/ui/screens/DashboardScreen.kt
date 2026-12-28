package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PersonOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.AppConfigEntity
import com.example.data.local.AuditLogEntity
import com.example.data.remote.BusinessInfoBundle
import com.example.data.remote.CityCoord
import com.example.data.remote.CityWeather
import com.example.data.remote.PrayerBundle
import com.example.ui.DashboardMetrics
import com.example.ui.SubScreen
import com.example.ui.components.GoldSectionHeader
import com.example.ui.components.HeroBannerImage
import com.example.ui.components.KpiTile
import com.example.ui.components.LuxuryCard
import com.example.ui.components.PaymentDonutChart
import com.example.ui.components.StatusPill
import com.example.ui.theme.DeepEmeraldBg
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldSurfaceElevated
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedSageText
import com.example.ui.theme.SilverSageText
import com.example.ui.theme.StatusLate
import com.example.ui.theme.StatusLateContainer
import com.example.ui.theme.StatusPaid
import com.example.ui.theme.StatusPaidContainer
import com.example.ui.theme.StatusPending
import com.example.ui.theme.StatusPendingContainer
import com.example.util.PakistanTimeUtils

private data class QuickAction(
    val title: String,
    val icon: ImageVector,
    val screen: SubScreen,
    val testTag: String
)

@Composable
fun DashboardScreen(
    isAdmin: Boolean,
    config: AppConfigEntity,
    metrics: DashboardMetrics,
    recentLogs: List<AuditLogEntity>,
    prayerBundle: PrayerBundle,
    weatherMap: Map<String, CityWeather>,
    businessInfo: BusinessInfoBundle,
    currentTimePkt: String,
    currentDateUrdu: String,
    isRefreshingExternal: Boolean,
    onRefreshExternal: () -> Unit,
    onOpenSubScreen: (SubScreen) -> Unit,
    onOpenMembersTab: () -> Unit,
    onOpenPaymentsTab: () -> Unit,
    onSwitchRole: () -> Unit
) {
    val quickActions = listOf(
        QuickAction("نمبر تفویض", Icons.Filled.FormatListNumbered, SubScreen.SLOT_ASSIGNMENT, "quick_slots"),
        QuickAction("کمیٹی شیڈول", Icons.Filled.CalendarMonth, SubScreen.COMMITTEE_SCHEDULE, "quick_schedule"),
        QuickAction("توڑنے والے", Icons.Filled.PersonOff, SubScreen.WITHDRAWN_MEMBERS, "quick_withdrawn"),
        QuickAction("قواعد و ضوابط", Icons.Filled.Gavel, SubScreen.RULES, "quick_rules"),
        QuickAction("رپورٹس", Icons.Filled.Assessment, SubScreen.REPORTS, "quick_reports"),
        QuickAction("نماز کے اوقات", Icons.Filled.Mosque, SubScreen.PRAYER_TIMES, "quick_prayers")
    )

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Luxury Islamic Greeting Hero Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                ) {
                    HeroBannerImage(aspectRatio = 16f / 9.2f)
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        DeepEmeraldBg.copy(alpha = 0.45f),
                                        DeepEmeraldBg.copy(alpha = 0.90f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .matchParentSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = if (isAdmin) GoldContainer.copy(alpha = 0.92f) else EmeraldSurfaceElevated.copy(alpha = 0.9f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, if (isAdmin) GoldPrimary else EmeraldBorder),
                                modifier = Modifier
                                    .clickable(onClick = onSwitchRole)
                                    .testTag("role_badge_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (isAdmin) Icons.Filled.AdminPanelSettings else Icons.Outlined.Group,
                                        contentDescription = null,
                                        tint = if (isAdmin) GoldLight else SilverSageText,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = if (isAdmin) "ایڈمن: محمد رضوان" else "ممبر (صرف دیکھیں)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isAdmin) GoldLight else IvoryText
                                    )
                                }
                            }

                            IconButton(
                                onClick = onRefreshExternal,
                                modifier = Modifier.testTag("dashboard_refresh_button")
                            ) {
                                if (isRefreshingExternal) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = GoldLight
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.Refresh,
                                        contentDescription = "تازہ کریں",
                                        tint = GoldLight
                                    )
                                }
                            }
                        }

                        Column {
                            Text(
                                text = "السلام علیکم ورحمۃ اللہ وبرکاتہ",
                                style = MaterialTheme.typography.titleLarge,
                                color = GoldLight,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "(لاکھوں کی کمیٹی)",
                                style = MaterialTheme.typography.displayMedium,
                                color = IvoryText,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$currentDateUrdu • ${prayerBundle.hijri.formattedUrdu()}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SilverSageText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Filled.Schedule,
                                        contentDescription = null,
                                        tint = GoldPrimary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = currentTimePkt,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = GoldLight
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Next Committee Payout Banner
            item {
                LuxuryCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = GoldPrimary.copy(alpha = 0.55f),
                    containerColor = GoldContainer.copy(alpha = 0.45f),
                    onClick = { onOpenSubScreen(SubScreen.COMMITTEE_SCHEDULE) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "اگلی کمیٹی کی تفصیل",
                            style = MaterialTheme.typography.titleLarge,
                            color = GoldLight
                        )
                        StatusPill(
                            label = if (metrics.nextSlot != null) "نمبر ${metrics.nextSlot.slotNumber}" else "ابتدائی مرحلہ",
                            color = GoldLight,
                            containerColor = GoldContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    if (metrics.nextSlot != null) {
                        val next = metrics.nextSlot
                        Text(
                            text = "وصول کنندہ: ${next.memberName.ifBlank { "ابھی تفویض نہیں" }}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = IvoryText
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.CalendarMonth, null, tint = GoldPrimary, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = next.payoutDate.ifBlank { config.nextMeetingDate.ifBlank { "اگلے مہینے کی ${config.payoutDay} تاریخ" } },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SilverSageText
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.LocationOn, null, tint = GoldPrimary, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = next.location.ifBlank { config.nextMeetingLocation.ifBlank { "دوسرے مہینے میں اطلاع" } },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SilverSageText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "پہلی کمیٹی ایڈمن (محمد رضوان) کے لیے مختص ہے — ممبرز شامل کر کے شیڈول شروع کریں۔",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SilverSageText
                        )
                    }
                }
            }

            // 3. KPI Grid (2x2 + Status Row)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KpiTile(
                            title = "کل ممبرز",
                            value = "${metrics.totalActiveMembers} بزنس مین",
                            icon = Icons.Filled.Groups,
                            accent = GoldPrimary,
                            modifier = Modifier.weight(1f),
                            onClick = onOpenMembersTab
                        )
                        KpiTile(
                            title = "دورانیہ / کمیٹیاں",
                            value = "${metrics.totalSlots} مہینے",
                            icon = Icons.Filled.FormatListNumbered,
                            accent = InfoBlue,
                            modifier = Modifier.weight(1f),
                            onClick = { onOpenSubScreen(SubScreen.SLOT_ASSIGNMENT) }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KpiTile(
                            title = "ماہانہ کل رقم",
                            value = PakistanTimeUtils.formatPkrUrdu(metrics.monthlyPool),
                            icon = Icons.Filled.AccountBalanceWallet,
                            accent = GoldLight,
                            modifier = Modifier.weight(1f),
                            onClick = onOpenPaymentsTab
                        )
                        KpiTile(
                            title = "کل جمع شدہ",
                            value = PakistanTimeUtils.formatPkrUrdu(metrics.totalCollected),
                            icon = Icons.Filled.Payments,
                            accent = StatusPaid,
                            modifier = Modifier.weight(1f),
                            onClick = onOpenPaymentsTab
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KpiTile(
                            title = "باقی رقم (ماہ رواں)",
                            value = PakistanTimeUtils.formatPkrUrdu(metrics.totalPendingCurrentMonth + metrics.totalLateCurrentMonth),
                            icon = Icons.Filled.Schedule,
                            accent = StatusPending,
                            modifier = Modifier.weight(1f),
                            onClick = onOpenPaymentsTab
                        )
                        KpiTile(
                            title = "توڑی گئی کمیٹیاں",
                            value = "${metrics.brokenCount} ممبر",
                            icon = Icons.Filled.PersonOff,
                            accent = StatusLate,
                            modifier = Modifier.weight(1f),
                            onClick = { onOpenSubScreen(SubScreen.WITHDRAWN_MEMBERS) }
                        )
                    }
                }
            }

            // 4. Payment Status Donut Chart
            item {
                LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                    GoldSectionHeader(
                        title = "ادائیگی اسٹیٹس چارٹ",
                        subtitle = "فی ممبر ماہانہ قسط: ${PakistanTimeUtils.formatPkrUrdu(config.monthlyAmount)} (5 تاریخ تک)"
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    PaymentDonutChart(
                        paidCount = metrics.paidCountCurrentMonth,
                        pendingCount = metrics.pendingCountCurrentMonth,
                        lateCount = metrics.lateCountCurrentMonth
                    )
                }
            }

            // 5. Quick Actions Carousel
            item {
                GoldSectionHeader(title = "فوری رسائی")
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(quickActions) { qa ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = EmeraldSurfaceElevated,
                            border = BorderStroke(1.dp, GoldBorder.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .clickable { onOpenSubScreen(qa.screen) }
                                .testTag(qa.testTag)
                        ) {
                            Column(
                                modifier = Modifier
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                                    .widthIn(min = 84.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .background(GoldContainer, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(qa.icon, contentDescription = qa.title, tint = GoldLight, modifier = Modifier.size(20.dp))
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = qa.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = IvoryText,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // 6. Prayer Times Preview (Hanafi vs Jafari — Hyderabad/Kotri)
            item {
                LuxuryCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onOpenSubScreen(SubScreen.PRAYER_TIMES) }
                ) {
                    GoldSectionHeader(
                        title = "نماز کے اوقات (حیدرآباد / کوٹری)",
                        subtitle = prayerBundle.hijri.formattedUrdu(),
                        trailing = {
                            StatusPill(
                                label = if (prayerBundle.isFallback) "بیک اپ" else "لائیو",
                                color = if (prayerBundle.isFallback) StatusPending else StatusPaid,
                                containerColor = if (prayerBundle.isFallback) StatusPendingContainer else StatusPaidContainer
                            )
                        }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PrayerMiniColumn(
                            title = "حنفی",
                            fajr = prayerBundle.hanafi.fajr,
                            dhuhr = prayerBundle.hanafi.dhuhr,
                            asr = prayerBundle.hanafi.asr,
                            maghrib = prayerBundle.hanafi.maghrib,
                            isha = prayerBundle.hanafi.isha,
                            modifier = Modifier.weight(1f)
                        )
                        PrayerMiniColumn(
                            title = "جعفری",
                            fajr = prayerBundle.jafari.fajr,
                            dhuhr = prayerBundle.jafari.dhuhr,
                            asr = prayerBundle.jafari.asr,
                            maghrib = prayerBundle.jafari.maghrib,
                            isha = prayerBundle.jafari.isha,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "ماخذ: ${prayerBundle.source} — مکمل موازنہ دیکھنے کے لیے ٹیپ کریں",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSageText
                    )
                }
            }

            // 7. Weather Strip (Karachi / Hyderabad / Kotri)
            item {
                LuxuryCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onOpenSubScreen(SubScreen.WEATHER) }
                ) {
                    GoldSectionHeader(
                        title = "موسم کی صورتحال",
                        subtitle = "ماخذ: Open-Meteo (مفت)",
                        trailing = {
                            Icon(Icons.Filled.WbSunny, null, tint = GoldPrimary, modifier = Modifier.size(22.dp))
                        }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CityCoord.ALL.forEach { city ->
                            val w = weatherMap[city.id]
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = EmeraldSurfaceElevated,
                                border = BorderStroke(1.dp, EmeraldBorder),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(city.nameUrdu, style = MaterialTheme.typography.labelMedium, color = GoldLight)
                                    Text(
                                        text = if (w != null) PakistanTimeUtils.formatTemperature(w.temperature) else "—",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = IvoryText
                                    )
                                    Text(
                                        text = w?.conditionUrdu ?: "اپڈیٹ جاری",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SilverSageText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 8. Business Reference Snapshot
            item {
                LuxuryCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onOpenSubScreen(SubScreen.BUSINESS_INFO) }
                ) {
                    GoldSectionHeader(
                        title = "کاروباری حوالہ جاتی معلومات",
                        subtitle = "سونا، پٹرول، کرنسی اور اسٹاک ایکسچینج",
                        trailing = {
                            Icon(Icons.Filled.TrendingUp, null, tint = StatusPaid, modifier = Modifier.size(22.dp))
                        }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    val usdRate = businessInfo.currencyRates.find { it.code == "USD" }
                    val sarRate = businessInfo.currencyRates.find { it.code == "SAR" }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MiniBusinessTile(
                            label = "ڈالر (USD)",
                            value = usdRate?.let { "Rs. ${String.format("%.1f", it.rateInPkr)}" } ?: "دستیاب نہیں",
                            source = "open.er-api.com",
                            modifier = Modifier.weight(1f)
                        )
                        MiniBusinessTile(
                            label = "ریال (SAR)",
                            value = sarRate?.let { "Rs. ${String.format("%.1f", it.rateInPkr)}" } ?: "دستیاب نہیں",
                            source = "open.er-api.com",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MiniBusinessTile(
                            label = "سونا 24K تولہ",
                            value = businessInfo.goldSilver.gold24kTola.ifBlank { "دیکھیں / اپڈیٹ" },
                            source = "hamariweb.com",
                            modifier = Modifier.weight(1f)
                        )
                        MiniBusinessTile(
                            label = "پٹرول فی لیٹر",
                            value = businessInfo.fuel.petrolPerLitre.ifBlank { "دیکھیں / اپڈیٹ" },
                            source = "hamariweb.com",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 9. Recent Activities Preview
            item {
                LuxuryCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onOpenSubScreen(SubScreen.AUDIT_LOG) }
                ) {
                    GoldSectionHeader(
                        title = "حالیہ سرگرمیاں",
                        subtitle = "ہر ترمیم کا مکمل ریکارڈ (کون، کب، کیا)"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    if (recentLogs.isEmpty()) {
                        Text(
                            text = "ابھی تک کوئی سرگرمی درج نہیں ہوئی۔",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSageText
                        )
                    } else {
                        recentLogs.take(4).forEachIndexed { idx, log ->
                            if (idx > 0) HorizontalDivider(color = EmeraldBorder.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(log.actionTitle, style = MaterialTheme.typography.labelLarge, color = GoldLight)
                                    Text(
                                        log.details,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SilverSageText,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    PakistanTimeUtils.formatTimestampUrdu(log.timestamp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSageText
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrayerMiniColumn(
    title: String,
    fajr: String,
    dhuhr: String,
    asr: String,
    maghrib: String,
    isha: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = EmeraldSurfaceElevated,
        border = BorderStroke(1.dp, EmeraldBorder)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = GoldLight
            )
            Spacer(modifier = Modifier.height(4.dp))
            MiniPrayerRow("فجر", fajr)
            MiniPrayerRow("ظہر", dhuhr)
            MiniPrayerRow("عصر", asr)
            MiniPrayerRow("مغرب", maghrib)
            MiniPrayerRow("عشاء", isha)
        }
    }
}

@Composable
private fun MiniPrayerRow(name: String, time: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(name, style = MaterialTheme.typography.labelMedium, color = SilverSageText)
        Text(time, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = IvoryText)
    }
}

@Composable
private fun MiniBusinessTile(
    label: String,
    value: String,
    source: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = EmeraldSurfaceElevated,
        border = BorderStroke(1.dp, EmeraldBorder)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = SilverSageText)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                value,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = GoldLight,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(source, style = MaterialTheme.typography.labelSmall, color = MutedSageText, maxLines = 1)
        }
    }
}
