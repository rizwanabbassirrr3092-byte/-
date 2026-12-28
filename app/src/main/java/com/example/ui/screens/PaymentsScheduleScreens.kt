package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.AppConfigEntity
import com.example.data.local.CommitteeSlotEntity
import com.example.data.local.PaymentEntity
import com.example.data.local.PaymentStatus
import com.example.data.local.SlotStatus
import com.example.ui.SubScreen
import com.example.ui.components.EmptyLedgerState
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.GoldSectionHeader
import com.example.ui.components.LuxuryCard
import com.example.ui.components.SecondaryGoldButton
import com.example.ui.components.StatusPill
import com.example.ui.components.UrduSubScreenTopBar
import com.example.ui.theme.DeepEmeraldBg
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldSurface
import com.example.ui.theme.EmeraldSurfaceElevated
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.InfoBlueContainer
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

@Composable
private fun payFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = GoldPrimary,
    unfocusedBorderColor = EmeraldBorder,
    focusedLabelColor = GoldLight,
    unfocusedLabelColor = SilverSageText,
    focusedTextColor = IvoryText,
    unfocusedTextColor = IvoryText,
    focusedContainerColor = EmeraldSurfaceElevated,
    unfocusedContainerColor = EmeraldSurfaceElevated
)

@Composable
fun PaymentsScreen(
    isAdmin: Boolean,
    config: AppConfigEntity,
    slots: List<CommitteeSlotEntity>,
    payments: List<PaymentEntity>,
    selectedMonth: Int,
    selectedYear: Int,
    onShiftMonth: (Int) -> Unit,
    onRecordPayment: (
        slot: CommitteeSlotEntity,
        month: Int,
        year: Int,
        amount: Long,
        status: String,
        date: String,
        receipt: String,
        notes: String
    ) -> Unit,
    onOpenSchedule: () -> Unit
) {
    var statusFilter by remember { mutableStateOf("ALL") }
    var editingSlot by remember { mutableStateOf<Pair<CommitteeSlotEntity, PaymentEntity?>?>(null) }

    val activeSlots = remember(slots) {
        slots.filter { it.status != SlotStatus.BROKEN && it.status != SlotStatus.VACANT }
    }
    val monthPayments = remember(payments, selectedMonth, selectedYear) {
        payments.filter { it.month == selectedMonth && it.year == selectedYear }
    }
    val paidTotal = monthPayments.filter { it.status == PaymentStatus.PAID }.sumOf { it.amount }
    val targetTotal = activeSlots.size * config.monthlyAmount
    val progress = if (targetTotal > 0) (paidTotal.toFloat() / targetTotal).coerceIn(0f, 1f) else 0f

    val filteredSlots = remember(activeSlots, monthPayments, statusFilter) {
        activeSlots.filter { slot ->
            val st = monthPayments.find { it.slotNumber == slot.slotNumber }?.status ?: PaymentStatus.PENDING
            statusFilter == "ALL" || st == statusFilter
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GoldSectionHeader(
                    title = "ماہانہ ادائیگی",
                    subtitle = "ہر مہینے کی 1 تا آخری تاریخ | جمع کرانے کی تاریخ: ${config.collectionDay}",
                    trailing = {
                        SecondaryGoldButton(
                            text = "شیڈول",
                            icon = Icons.Filled.CalendarMonth,
                            onClick = onOpenSchedule
                        )
                    }
                )
            }

            // Month Switcher & Summary Card
            item {
                LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = { onShiftMonth(-1) }) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "پچھلا مہینہ", tint = GoldLight)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${PakistanTimeUtils.monthNameUrdu(selectedMonth)} ${selectedYear}ء",
                                style = MaterialTheme.typography.headlineMedium,
                                color = GoldLight
                            )
                            Text(
                                text = "فی ممبر: ${PakistanTimeUtils.formatPkrUrdu(config.monthlyAmount)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SilverSageText
                            )
                        }
                        IconButton(onClick = { onShiftMonth(1) }) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "اگلا مہینہ", tint = GoldLight)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50)),
                        color = StatusPaid,
                        trackColor = EmeraldSurfaceElevated
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("وصول شدہ: ${PakistanTimeUtils.formatPkrUrdu(paidTotal)}", style = MaterialTheme.typography.labelMedium, color = StatusPaid)
                        Text("ہدف: ${PakistanTimeUtils.formatPkrUrdu(targetTotal)}", style = MaterialTheme.typography.labelMedium, color = GoldLight)
                    }
                }
            }

            // Status Filter Chips
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "ALL" to "سب",
                        PaymentStatus.PAID to "ادا شدہ",
                        PaymentStatus.PENDING to "باقی",
                        PaymentStatus.LATE to "تاخیر"
                    ).forEach { (code, label) ->
                        FilterChip(
                            selected = statusFilter == code,
                            onClick = { statusFilter = code },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldContainer,
                                selectedLabelColor = GoldLight,
                                containerColor = EmeraldSurfaceElevated,
                                labelColor = SilverSageText
                            )
                        )
                    }
                }
            }

            if (filteredSlots.isEmpty()) {
                item {
                    EmptyLedgerState(
                        title = "کوئی ادائیگی ریکارڈ دستیاب نہیں",
                        subtitle = "ممبرز شامل کرنے پر ہر مہینے کی ادائیگی فہرست یہاں ظاہر ہوگی۔"
                    )
                }
            } else {
                items(filteredSlots, key = { it.slotNumber }) { slot ->
                    val payment = monthPayments.find { it.slotNumber == slot.slotNumber }
                    val status = payment?.status ?: PaymentStatus.PENDING
                    val (stColor, stBg) = when (status) {
                        PaymentStatus.PAID -> StatusPaid to StatusPaidContainer
                        PaymentStatus.LATE -> StatusLate to StatusLateContainer
                        else -> StatusPending to StatusPendingContainer
                    }
                    LuxuryCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = if (isAdmin) {
                            { editingSlot = slot to payment }
                        } else null
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .background(EmeraldSurfaceElevated, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("${slot.slotNumber}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = GoldLight)
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = slot.memberName.ifBlank { "خالی" },
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = IvoryText
                                    )
                                    Text(
                                        text = PakistanTimeUtils.formatPkrUrdu(payment?.amount ?: config.monthlyAmount),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = GoldPrimary
                                    )
                                }
                            }
                            StatusPill(PaymentStatus.toUrdu(status), stColor, stBg)
                        }
                        if (payment != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("رسید: ${payment.receiptNumber.ifBlank { "—" }}", style = MaterialTheme.typography.labelSmall, color = SilverSageText)
                                Text("تاریخ: ${payment.paymentDate.ifBlank { "—" }}", style = MaterialTheme.typography.labelSmall, color = SilverSageText)
                            }
                            if (payment.notes.isNotBlank()) {
                                Text("نوٹس: ${payment.notes}", style = MaterialTheme.typography.bodySmall, color = MutedSageText)
                            }
                        } else if (isAdmin) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("ادائیگی درج کرنے کے لیے ٹیپ کریں", style = MaterialTheme.typography.labelSmall, color = GoldLight)
                        }
                    }
                }
            }
        }
    }

    editingSlot?.let { (slot, existing) ->
        RecordPaymentDialog(
            slot = slot,
            month = selectedMonth,
            year = selectedYear,
            defaultAmount = existing?.amount ?: config.monthlyAmount,
            existing = existing,
            onDismiss = { editingSlot = null },
            onSave = { amount, status, date, receipt, notes ->
                onRecordPayment(slot, selectedMonth, selectedYear, amount, status, date, receipt, notes)
                editingSlot = null
            }
        )
    }
}

@Composable
private fun RecordPaymentDialog(
    slot: CommitteeSlotEntity,
    month: Int,
    year: Int,
    defaultAmount: Long,
    existing: PaymentEntity?,
    onDismiss: () -> Unit,
    onSave: (Long, String, String, String, String) -> Unit
) {
    var amountText by remember { mutableStateOf(defaultAmount.toString()) }
    var status by remember { mutableStateOf(existing?.status ?: PaymentStatus.PAID) }
    var payDate by remember { mutableStateOf(existing?.paymentDate?.ifBlank { PakistanTimeUtils.currentDateIso() } ?: PakistanTimeUtils.currentDateIso()) }
    var receipt by remember {
        mutableStateOf(
            existing?.receiptNumber?.ifBlank {
                "LKC-${year}${String.format("%02d", month)}-${String.format("%02d", slot.slotNumber)}"
            } ?: "LKC-${year}${String.format("%02d", month)}-${String.format("%02d", slot.slotNumber)}"
        )
    }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = EmeraldSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Receipt, null, tint = GoldPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("${slot.memberName} (نمبر ${slot.slotNumber})", color = GoldLight)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${PakistanTimeUtils.monthNameUrdu(month)} ${year}ء", style = MaterialTheme.typography.bodySmall, color = SilverSageText)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(PaymentStatus.PAID, PaymentStatus.PENDING, PaymentStatus.LATE).forEach { st ->
                        FilterChip(
                            selected = status == st,
                            onClick = { status = st },
                            label = { Text(PaymentStatus.toUrdu(st)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldContainer,
                                selectedLabelColor = GoldLight,
                                containerColor = EmeraldSurfaceElevated,
                                labelColor = SilverSageText
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("رقم (روپے)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = payFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = payDate,
                    onValueChange = { payDate = it },
                    label = { Text("ادائیگی کی تاریخ") },
                    colors = payFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = receipt,
                    onValueChange = { receipt = it },
                    label = { Text("رسید نمبر") },
                    colors = payFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("نوٹس") },
                    colors = payFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(amountText.toLongOrNull() ?: defaultAmount, status, payDate, receipt, notes)
            }) {
                Text("محفوظ کریں", color = GoldLight, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("منسوخ", color = SilverSageText)
            }
        }
    )
}

@Composable
fun CommitteeScheduleScreen(
    isAdmin: Boolean,
    config: AppConfigEntity,
    slots: List<CommitteeSlotEntity>,
    onBack: () -> Unit,
    onUpdateSlot: (CommitteeSlotEntity, String, String, String, String) -> Unit
) {
    BackHandler { onBack() }
    var editingSlot by remember { mutableStateOf<CommitteeSlotEntity?>(null) }

    Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
        UrduSubScreenTopBar(
            title = "کمیٹی شیڈول (${slots.size} مہینے)",
            isAdmin = isAdmin,
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                LuxuryCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = GoldContainer.copy(alpha = 0.4f),
                    borderColor = GoldPrimary.copy(alpha = 0.45f)
                ) {
                    Text(
                        text = "ادائیگی شیڈول اصول",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = GoldLight
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "• مدت: ہر مہینے کی 1 سے آخری تاریخ\n• رقم جمع کرانے کی تاریخ: اگلے مہینے کی ${config.collectionDay} تاریخ\n• کمیٹی دینے کی تاریخ: اگلے مہینے کی ${config.payoutDay} تاریخ\n• لوکیشن/تاریخ: دوسرے مہینے میں اطلاع دی جائے گی",
                        style = MaterialTheme.typography.bodySmall,
                        color = IvoryText
                    )
                }
            }

            if (slots.isEmpty()) {
                item {
                    EmptyLedgerState(
                        title = "شیڈول ابھی خالی ہے",
                        subtitle = "ممبرز شامل ہوتے ہی پہلی کمیٹی (ایڈمن محمد رضوان) سے آخری نمبر تک مکمل شیڈول بن جائے گا۔"
                    )
                }
            } else {
                items(slots, key = { it.slotNumber }) { slot ->
                    val (stColor, stBg) = when (slot.status) {
                        SlotStatus.COMPLETED -> StatusPaid to StatusPaidContainer
                        SlotStatus.BROKEN -> StatusLate to StatusLateContainer
                        SlotStatus.VACANT -> StatusPending to StatusPendingContainer
                        else -> InfoBlue to InfoBlueContainer
                    }
                    LuxuryCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = if (slot.slotNumber == 1) GoldPrimary else EmeraldBorder
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .background(if (slot.slotNumber == 1) GoldPrimary else EmeraldSurfaceElevated, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "${slot.slotNumber}",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (slot.slotNumber == 1) DeepEmeraldBg else GoldLight
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = slot.memberName.ifBlank { "خالی" } + if (slot.slotNumber == 1) " (ایڈمن)" else "",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = IvoryText
                                    )
                                    Text(
                                        text = "${PakistanTimeUtils.monthNameUrdu(slot.scheduledMonth)} ${slot.scheduledYear}ء",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = GoldPrimary
                                    )
                                }
                            }
                            StatusPill(SlotStatus.toUrdu(slot.status), stColor, stBg)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.CalendarMonth, null, tint = GoldPrimary, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        "ادائیگی: ${slot.payoutDate.ifBlank { "دوسرے مہینے میں اطلاع" }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SilverSageText
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.LocationOn, null, tint = GoldPrimary, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        "مقام: ${slot.location.ifBlank { "دوسرے مہینے میں اطلاع" }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SilverSageText
                                    )
                                }
                            }
                            if (isAdmin) {
                                IconButton(onClick = { editingSlot = slot }) {
                                    Icon(Icons.Filled.Edit, "لوکیشن/تاریخ تبدیل کریں", tint = GoldLight)
                                }
                            }
                        }
                        if (slot.notes.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("نوٹس: ${slot.notes}", style = MaterialTheme.typography.bodySmall, color = MutedSageText)
                        }
                    }
                }
            }
        }
    }

    editingSlot?.let { slot ->
        var date by remember { mutableStateOf(slot.payoutDate) }
        var loc by remember { mutableStateOf(slot.location) }
        var status by remember { mutableStateOf(slot.status) }
        var notes by remember { mutableStateOf(slot.notes) }

        AlertDialog(
            onDismissRequest = { editingSlot = null },
            containerColor = EmeraldSurface,
            title = { Text("کمیٹی نمبر ${slot.slotNumber} اپڈیٹ کریں", color = GoldLight) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(SlotStatus.ACTIVE, SlotStatus.COMPLETED, SlotStatus.VACANT).forEach { st ->
                            FilterChip(
                                selected = status == st,
                                onClick = { status = st },
                                label = { Text(SlotStatus.toUrdu(st)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoldContainer,
                                    selectedLabelColor = GoldLight,
                                    containerColor = EmeraldSurfaceElevated,
                                    labelColor = SilverSageText
                                )
                            )
                        }
                    }
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        label = { Text("ادائیگی کی تاریخ") },
                        colors = payFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = loc,
                        onValueChange = { loc = it },
                        label = { Text("لوکیشن / مقام") },
                        colors = payFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("نوٹس") },
                        colors = payFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateSlot(slot, date, loc, status, notes)
                    editingSlot = null
                }) {
                    Text("محفوظ کریں", color = GoldLight, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingSlot = null }) {
                    Text("منسوخ", color = SilverSageText)
                }
            }
        )
    }
}
