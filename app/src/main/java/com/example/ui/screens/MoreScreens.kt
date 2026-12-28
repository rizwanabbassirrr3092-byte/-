package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PersonOff
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.AppConfigEntity
import com.example.data.local.AuditLogEntity
import com.example.data.local.CommitteeSlotEntity
import com.example.data.local.MemberEntity
import com.example.data.local.PaymentEntity
import com.example.data.local.RuleEntity
import com.example.data.local.WithdrawalEntity
import com.example.ui.SubScreen
import com.example.ui.components.EmptyLedgerState
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.GoldSectionHeader
import com.example.ui.components.LuxuryCard
import com.example.ui.components.SecondaryGoldButton
import com.example.ui.components.UrduSubScreenTopBar
import com.example.ui.theme.DeepEmeraldBg
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldSurface
import com.example.ui.theme.EmeraldSurfaceElevated
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedSageText
import com.example.ui.theme.SilverSageText
import com.example.ui.theme.StatusLate
import com.example.ui.theme.StatusPaid
import com.example.util.PakistanTimeUtils
import com.example.util.ReportExporter

private data class MoreMenuItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val action: () -> Unit,
    val tag: String
)

@Composable
fun MoreHubScreen(
    isAdmin: Boolean,
    onOpenSubScreen: (SubScreen) -> Unit,
    onLogout: () -> Unit
) {
    val menuItems = listOf(
        MoreMenuItem("قواعد و ضوابط", "کمیٹی کے 11 سرکاری اصول (قابلِ ترمیم از ایڈمن)", Icons.Filled.Gavel, { onOpenSubScreen(SubScreen.RULES) }, "menu_rules"),
        MoreMenuItem("رپورٹس (PDF / Excel)", "ماہانہ، سالانہ، ممبر وار اور توڑنے والوں کی رپورٹس", Icons.Filled.Assessment, { onOpenSubScreen(SubScreen.REPORTS) }, "menu_reports"),
        MoreMenuItem("کمیٹی شیڈول", "تاریخیں، لوکیشن اور وصول کنندگان کی ترتیب", Icons.Filled.CalendarMonth, { onOpenSubScreen(SubScreen.COMMITTEE_SCHEDULE) }, "menu_schedule"),
        MoreMenuItem("نمبر تفویض", "1 سے کل کمیٹیوں تک نمبر ترتیب دیں", Icons.Filled.FormatListNumbered, { onOpenSubScreen(SubScreen.SLOT_ASSIGNMENT) }, "menu_slots"),
        MoreMenuItem("کمیٹی توڑنے والے ممبرز", "محفوظ رقم، تاریخ انخلا اور واپسی کا ریکارڈ", Icons.Filled.PersonOff, { onOpenSubScreen(SubScreen.WITHDRAWN_MEMBERS) }, "menu_withdrawn"),
        MoreMenuItem("ایڈمن آڈٹ لاگ", "ہر تبدیلی کا مکمل ریکارڈ (کون، کب، کیا)", Icons.Filled.History, { onOpenSubScreen(SubScreen.AUDIT_LOG) }, "menu_audit"),
        MoreMenuItem("سیٹنگز", "ماہانہ رقم، تاریخیں، یاد دہانی اور پاس ورڈ", Icons.Filled.Settings, { onOpenSubScreen(SubScreen.SETTINGS) }, "menu_settings"),
        MoreMenuItem("لاگ آؤٹ / صارف تبدیل", if (isAdmin) "ایڈمن موڈ سے باہر نکلیں" else "ایڈمن لاگ ان اسکرین کھولیں", Icons.AutoMirrored.Filled.Logout, onLogout, "menu_logout")
    )

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                GoldSectionHeader(
                    title = "مزید اختیارات",
                    subtitle = "(لاکھوں کی کمیٹی) — مکمل انتظام"
                )
                Spacer(modifier = Modifier.height(6.dp))
            }
            items(menuItems) { item ->
                LuxuryCard(
                    modifier = Modifier.fillMaxWidth().testTag(item.tag),
                    onClick = item.action
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(42.dp).background(GoldContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(item.icon, item.title, tint = GoldPrimary, modifier = Modifier.size(22.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = IvoryText)
                            Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = SilverSageText)
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, null, tint = GoldLight)
                    }
                }
            }
        }
    }
}

@Composable
fun RulesScreen(
    isAdmin: Boolean,
    rules: List<RuleEntity>,
    onBack: () -> Unit,
    onSaveRule: (RuleEntity) -> Unit,
    onDeleteRule: (RuleEntity) -> Unit
) {
    BackHandler { onBack() }
    var editingRule by remember { mutableStateOf<RuleEntity?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
        UrduSubScreenTopBar(
            title = "قواعد و ضوابط",
            isAdmin = isAdmin,
            onBack = onBack,
            trailing = {
                if (isAdmin) {
                    IconButton(onClick = { showAddDialog = true }) {
                        Icon(Icons.Filled.Add, "نیا قانون شامل کریں", tint = GoldLight)
                    }
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 840.dp).align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(rules, key = { it.id }) { rule ->
                LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier.size(34.dp).background(GoldContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${rule.ruleOrder}", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = GoldLight)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(rule.title, style = MaterialTheme.typography.titleLarge, color = GoldLight)
                            Text(rule.description, style = MaterialTheme.typography.bodyMedium, color = IvoryText)
                        }
                        if (isAdmin) {
                            Row {
                                IconButton(onClick = { editingRule = rule }) {
                                    Icon(Icons.Filled.Edit, "ترمیم", tint = GoldLight)
                                }
                                IconButton(onClick = { onDeleteRule(rule) }) {
                                    Icon(Icons.Filled.Delete, "حذف", tint = StatusLate)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog || editingRule != null) {
        val current = editingRule
        var title by remember { mutableStateOf(current?.title ?: "") }
        var desc by remember { mutableStateOf(current?.description ?: "") }
        val fieldColors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = GoldPrimary,
            unfocusedBorderColor = EmeraldBorder,
            focusedLabelColor = GoldLight,
            unfocusedLabelColor = SilverSageText,
            focusedTextColor = IvoryText,
            unfocusedTextColor = IvoryText
        )
        AlertDialog(
            onDismissRequest = { showAddDialog = false; editingRule = null },
            containerColor = EmeraldSurface,
            title = { Text(if (current == null) "نیا قانون شامل کریں" else "قانون میں ترمیم", color = GoldLight) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(title, { title = it }, label = { Text("عنوان") }, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(desc, { desc = it }, label = { Text("تفصیل") }, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (title.isNotBlank() && desc.isNotBlank()) {
                        onSaveRule(
                            current?.copy(title = title, description = desc)
                                ?: RuleEntity(ruleOrder = rules.size + 1, title = title, description = desc)
                        )
                    }
                    showAddDialog = false
                    editingRule = null
                }) { Text("محفوظ کریں", color = GoldLight, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false; editingRule = null }) { Text("منسوخ", color = SilverSageText) }
            }
        )
    }
}

@Composable
fun ReportsScreen(
    isAdmin: Boolean,
    config: AppConfigEntity,
    members: List<MemberEntity>,
    slots: List<CommitteeSlotEntity>,
    payments: List<PaymentEntity>,
    withdrawals: List<WithdrawalEntity>,
    selectedMonth: Int,
    selectedYear: Int,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    var statusText by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
        UrduSubScreenTopBar("رپورٹس (PDF / Excel)", isAdmin, onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 840.dp).align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (statusText.isNotBlank()) {
                item {
                    Surface(
                        color = GoldContainer,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(statusText, color = GoldLight, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            item {
                val (mLines, mCsv) = ReportExporter.buildMonthlyReportLines(config, selectedMonth, selectedYear, slots, payments)
                ReportExportCard(
                    title = "ماہانہ رپورٹ (${PakistanTimeUtils.monthNameUrdu(selectedMonth)} ${selectedYear}ء)",
                    subtitle = "کل کمیٹیاں: ${slots.size} | ماہانہ ہدف: ${PakistanTimeUtils.formatPkrUrdu(slots.size * config.monthlyAmount)}",
                    onPdf = {
                        val ok = ReportExporter.exportAndSharePdf(context, "ماہانہ رپورٹ", mLines)
                        statusText = if (ok) "PDF رپورٹ تیار کر کے شیئر کی گئی۔" else "PDF بنانے میں خرابی۔"
                    },
                    onCsv = {
                        val ok = ReportExporter.exportAndShareCsv(context, "ماہانہ رپورٹ", mCsv.first, mCsv.second)
                        statusText = if (ok) "Excel/CSV فائل تیار کر کے شیئر کی گئی۔" else "CSV بنانے میں خرابی۔"
                    }
                )
            }
            item {
                val (yLines, yCsv) = ReportExporter.buildYearlyScheduleLines(config, slots, payments)
                ReportExportCard(
                    title = "سالانہ / مکمل کمیٹی شیڈول رپورٹ",
                    subtitle = "کل دورانیہ: ${slots.size} مہینے | تمام تاریخیں اور مقامات",
                    onPdf = {
                        val ok = ReportExporter.exportAndSharePdf(context, "سالانہ شیڈول رپورٹ", yLines)
                        statusText = if (ok) "PDF شیڈول رپورٹ شیئر کی گئی۔" else "PDF بنانے میں خرابی۔"
                    },
                    onCsv = {
                        val ok = ReportExporter.exportAndShareCsv(context, "سالانہ شیڈول رپورٹ", yCsv.first, yCsv.second)
                        statusText = if (ok) "Excel/CSV شیڈول رپورٹ شیئر کی گئی۔" else "CSV بنانے میں خرابی۔"
                    }
                )
            }
            item {
                val (memLines, memCsv) = ReportExporter.buildMemberReportLines(members, payments)
                ReportExportCard(
                    title = "ممبر وار رپورٹ",
                    subtitle = "کل ممبرز: ${members.size} | ادا شدہ اور باقی خلاصہ",
                    onPdf = {
                        val ok = ReportExporter.exportAndSharePdf(context, "ممبر وار رپورٹ", memLines)
                        statusText = if (ok) "ممبر وار PDF شیئر کی گئی۔" else "PDF بنانے میں خرابی۔"
                    },
                    onCsv = {
                        val ok = ReportExporter.exportAndShareCsv(context, "ممبر وار رپورٹ", memCsv.first, memCsv.second)
                        statusText = if (ok) "ممبر وار Excel/CSV شیئر کی گئی۔" else "CSV بنانے میں خرابی۔"
                    }
                )
            }
            item {
                val (wLines, wCsv) = ReportExporter.buildWithdrawnReportLines(withdrawals)
                ReportExportCard(
                    title = "کمیٹی توڑنے والوں کی رپورٹ",
                    subtitle = "کل توڑنے والے ممبرز: ${withdrawals.size} | محفوظ رقم اور واپسی",
                    onPdf = {
                        val ok = ReportExporter.exportAndSharePdf(context, "کمیٹی توڑنے والوں کی رپورٹ", wLines)
                        statusText = if (ok) "PDF رپورٹ شیئر کی گئی۔" else "PDF بنانے میں خرابی۔"
                    },
                    onCsv = {
                        val ok = ReportExporter.exportAndShareCsv(context, "کمیٹی توڑنے والوں کی رپورٹ", wCsv.first, wCsv.second)
                        statusText = if (ok) "Excel/CSV رپورٹ شیئر کی گئی۔" else "CSV بنانے میں خرابی۔"
                    }
                )
            }
        }
    }
}

@Composable
private fun ReportExportCard(
    title: String,
    subtitle: String,
    onPdf: () -> Unit,
    onCsv: () -> Unit
) {
    LuxuryCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Description, null, tint = GoldPrimary)
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = GoldLight)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = SilverSageText)
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GoldPrimaryButton("PDF ڈاؤن لوڈ", icon = Icons.Filled.PictureAsPdf, onClick = onPdf, modifier = Modifier.weight(1f))
            SecondaryGoldButton("Excel / CSV", icon = Icons.Filled.TableChart, onClick = onCsv, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun SettingsScreen(
    isAdmin: Boolean,
    config: AppConfigEntity,
    onBack: () -> Unit,
    onSaveFinancials: (Long, Long, String) -> Unit,
    onSaveSchedule: (Int, Int, Int, Int, String, String) -> Unit,
    onToggleReminders: (Boolean) -> Unit,
    onTestNotification: () -> Unit,
    onChangePassword: (String, String, String) -> Unit,
    onLogout: () -> Unit
) {
    BackHandler { onBack() }
    var amountText by remember(config.monthlyAmount) { mutableStateOf(config.monthlyAmount.toString()) }
    var fineText by remember(config.lateFineAmount) { mutableStateOf(config.lateFineAmount.toString()) }
    var penaltyNote by remember(config.penaltyNote) { mutableStateOf(config.penaltyNote) }
    var collectionDayText by remember(config.collectionDay) { mutableStateOf(config.collectionDay.toString()) }
    var payoutDayText by remember(config.payoutDay) { mutableStateOf(config.payoutDay.toString()) }
    var nextLoc by remember(config.nextMeetingLocation) { mutableStateOf(config.nextMeetingLocation) }
    var nextDate by remember(config.nextMeetingDate) { mutableStateOf(config.nextMeetingDate) }

    var showPassDialog by remember { mutableStateOf(false) }

    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onTestNotification()
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = GoldPrimary,
        unfocusedBorderColor = EmeraldBorder,
        focusedLabelColor = GoldLight,
        unfocusedLabelColor = SilverSageText,
        focusedTextColor = IvoryText,
        unfocusedTextColor = IvoryText,
        focusedContainerColor = EmeraldSurfaceElevated,
        unfocusedContainerColor = EmeraldSurfaceElevated
    )

    Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
        UrduSubScreenTopBar("سیٹنگز", isAdmin, onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Financial Settings
            LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                GoldSectionHeader("مالیاتی ترتیبات", "صرف ایڈمن تبدیل کر سکتے ہیں")
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { if (isAdmin) amountText = it.filter(Char::isDigit) },
                    label = { Text("ماہانہ رقم فی ممبر (روپے)") },
                    enabled = isAdmin,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = fineText,
                    onValueChange = { if (isAdmin) fineText = it.filter(Char::isDigit) },
                    label = { Text("تاخیر پر جرمانہ (روپے)") },
                    enabled = isAdmin,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = penaltyNote,
                    onValueChange = { if (isAdmin) penaltyNote = it },
                    label = { Text("تاخیر نوٹس") },
                    enabled = isAdmin,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                if (isAdmin) {
                    Spacer(modifier = Modifier.height(10.dp))
                    GoldPrimaryButton(
                        text = "مالیاتی رقم محفوظ کریں",
                        onClick = {
                            onSaveFinancials(
                                amountText.toLongOrNull() ?: 60_000L,
                                fineText.toLongOrNull() ?: 0L,
                                penaltyNote
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Schedule Settings
            LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                GoldSectionHeader("تاریخیں اور لوکیشن")
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = collectionDayText,
                        onValueChange = { if (isAdmin) collectionDayText = it.filter(Char::isDigit) },
                        label = { Text("جمع تاریخ (5)") },
                        enabled = isAdmin,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = payoutDayText,
                        onValueChange = { if (isAdmin) payoutDayText = it.filter(Char::isDigit) },
                        label = { Text("ادائیگی تاریخ (10)") },
                        enabled = isAdmin,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = nextLoc,
                    onValueChange = { if (isAdmin) nextLoc = it },
                    label = { Text("اگلی میٹنگ کی لوکیشن") },
                    enabled = isAdmin,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = nextDate,
                    onValueChange = { if (isAdmin) nextDate = it },
                    label = { Text("اگلی میٹنگ کی تاریخ") },
                    enabled = isAdmin,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                if (isAdmin) {
                    Spacer(modifier = Modifier.height(10.dp))
                    GoldPrimaryButton(
                        text = "شیڈول محفوظ کریں",
                        onClick = {
                            onSaveSchedule(
                                config.committeeStartMonth,
                                config.committeeStartYear,
                                (collectionDayText.toIntOrNull() ?: 5).coerceIn(1, 28),
                                (payoutDayText.toIntOrNull() ?: 10).coerceIn(1, 28),
                                nextLoc,
                                nextDate
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Notifications & Security
            LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                GoldSectionHeader("نوٹیفکیشن اور سیکیورٹی")
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("یاد دہانیاں فعال کریں", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                        Text("5 اور 10 تاریخ کی یاد دہانی", style = MaterialTheme.typography.bodySmall, color = SilverSageText)
                    }
                    Switch(
                        checked = config.remindersEnabled,
                        onCheckedChange = onToggleReminders,
                        colors = SwitchDefaults.colors(checkedTrackColor = GoldPrimary, checkedThumbColor = DeepEmeraldBg)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                SecondaryGoldButton(
                    text = "ٹیسٹ یاد دہانی بھیجیں",
                    icon = Icons.Filled.Notifications,
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onTestNotification()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                if (isAdmin) {
                    Spacer(modifier = Modifier.height(8.dp))
                    SecondaryGoldButton(
                        text = "ایڈمن پاس ورڈ تبدیل کریں",
                        icon = Icons.Filled.Lock,
                        onClick = { showPassDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                SecondaryGoldButton(
                    text = "لاگ آؤٹ / صارف تبدیل کریں",
                    icon = Icons.AutoMirrored.Filled.Logout,
                    onClick = onLogout,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showPassDialog) {
        var oldP by remember { mutableStateOf("") }
        var newP by remember { mutableStateOf("") }
        var confP by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPassDialog = false },
            containerColor = EmeraldSurface,
            title = { Text("ایڈمن پاس ورڈ تبدیل کریں", color = GoldLight) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(oldP, { oldP = it }, label = { Text("پرانا پاس ورڈ") }, visualTransformation = PasswordVisualTransformation(), colors = fieldColors, singleLine = true)
                    OutlinedTextField(newP, { newP = it }, label = { Text("نیا پاس ورڈ") }, visualTransformation = PasswordVisualTransformation(), colors = fieldColors, singleLine = true)
                    OutlinedTextField(confP, { confP = it }, label = { Text("نئے پاس ورڈ کی تصدیق") }, visualTransformation = PasswordVisualTransformation(), colors = fieldColors, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onChangePassword(oldP, newP, confP)
                    showPassDialog = false
                }) { Text("تبدیل کریں", color = GoldLight, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showPassDialog = false }) { Text("منسوخ", color = SilverSageText) }
            }
        )
    }
}

@Composable
fun AuditLogScreen(
    isAdmin: Boolean,
    logs: List<AuditLogEntity>,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
        UrduSubScreenTopBar("ایڈمن آڈٹ لاگ", isAdmin, onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 840.dp).align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (logs.isEmpty()) {
                item {
                    EmptyLedgerState("کوئی ریکارڈ نہیں", "ایڈمن کی ہر ترمیم (کون، کب، کیا) یہاں محفوظ ہوگی۔")
                }
            } else {
                items(logs, key = { it.id }) { log ->
                    LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(log.actionTitle, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = GoldLight)
                            Text(log.actorName, style = MaterialTheme.typography.labelSmall, color = StatusPaid)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(log.details, style = MaterialTheme.typography.bodySmall, color = IvoryText)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(PakistanTimeUtils.formatTimestampUrdu(log.timestamp), style = MaterialTheme.typography.labelSmall, color = MutedSageText)
                    }
                }
            }
        }
    }
}
