package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PersonOff
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.CommitteeSlotEntity
import com.example.data.local.MemberEntity
import com.example.data.local.RefundStatus
import com.example.data.local.SlotStatus
import com.example.data.local.WithdrawalEntity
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
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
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
private fun urduTextFieldColors() = OutlinedTextFieldDefaults.colors(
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
fun MembersListScreen(
    isAdmin: Boolean,
    members: List<MemberEntity>,
    slots: List<CommitteeSlotEntity>,
    onAddMember: () -> Unit,
    onEditMember: (MemberEntity) -> Unit,
    onDeleteMember: (MemberEntity) -> Unit,
    onWithdrawSlot: (CommitteeSlotEntity, String, String) -> Unit,
    onOpenSubScreen: (SubScreen) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var memberToDelete by remember { mutableStateOf<MemberEntity?>(null) }
    var slotToWithdraw by remember { mutableStateOf<CommitteeSlotEntity?>(null) }

    val filtered = remember(members, search) {
        if (search.isBlank()) members
        else members.filter {
            it.name.contains(search, ignoreCase = true) ||
                it.business.contains(search, ignoreCase = true) ||
                it.phone.contains(search, ignoreCase = true)
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            if (isAdmin) {
                FloatingActionButton(
                    onClick = onAddMember,
                    containerColor = GoldPrimary,
                    contentColor = DeepEmeraldBg,
                    modifier = Modifier.testTag("add_member_fab")
                ) {
                    Icon(Icons.Filled.PersonAdd, contentDescription = "نیا ممبر شامل کریں")
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    GoldSectionHeader(
                        title = "ممبرز لسٹ",
                        subtitle = "کل فعال ممبرز: ${members.count { it.isActive }}  |  کل کمیٹیاں: ${slots.size}"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SecondaryGoldButton(
                            text = "نمبر تفویض (${slots.size})",
                            icon = Icons.Filled.FormatListNumbered,
                            onClick = { onOpenSubScreen(SubScreen.SLOT_ASSIGNMENT) },
                            modifier = Modifier.weight(1f),
                            testTag = "open_slots_btn"
                        )
                        SecondaryGoldButton(
                            text = "توڑنے والے ممبرز",
                            icon = Icons.Filled.PersonOff,
                            onClick = { onOpenSubScreen(SubScreen.WITHDRAWN_MEMBERS) },
                            modifier = Modifier.weight(1f),
                            testTag = "open_withdrawn_btn"
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        label = { Text("نام، کاروبار یا فون سے تلاش کریں") },
                        leadingIcon = { Icon(Icons.Filled.Search, null, tint = GoldPrimary) },
                        singleLine = true,
                        colors = urduTextFieldColors(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (filtered.isEmpty()) {
                    item {
                        EmptyLedgerState(
                            title = "ابھی کوئی ممبر درج نہیں",
                            subtitle = "ڈیمو ڈیٹا نہیں ڈالا گیا۔ ایڈمن جتنے چاہے بزنس مین ممبرز شامل کر سکتے ہیں۔ پہلی کمیٹی ایڈمن (محمد رضوان) کی ہے۔",
                            actionText = if (isAdmin) "پہلا ممبر شامل کریں" else null,
                            onAction = if (isAdmin) onAddMember else null
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { member ->
                        val memberSlots = slots.filter { it.memberId == member.id }
                        LuxuryCard(
                            modifier = Modifier.fillMaxWidth(),
                            borderColor = if (member.isAdmin) GoldPrimary.copy(alpha = 0.6f) else EmeraldBorder
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Photo or Initials Avatar
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(if (member.isAdmin) GoldContainer else EmeraldSurfaceElevated),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (member.photoUri.isNotBlank()) {
                                        AsyncImage(
                                            model = Uri.parse(member.photoUri),
                                            contentDescription = member.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Text(
                                            text = member.name.take(1).ifBlank { "م" },
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = GoldLight
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = member.name,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = IvoryText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (member.isAdmin) {
                                            StatusPill("ایڈمن", GoldLight, GoldContainer)
                                        }
                                        if (!member.isActive) {
                                            StatusPill("کمیٹی توڑی", StatusLate, StatusLateContainer)
                                        }
                                    }
                                    if (member.business.isNotBlank()) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Filled.Business, null, tint = GoldPrimary, modifier = Modifier.size(13.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(member.business, style = MaterialTheme.typography.bodySmall, color = SilverSageText)
                                        }
                                    }
                                    if (member.phone.isNotBlank()) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Filled.Phone, null, tint = GoldPrimary, modifier = Modifier.size(13.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(member.phone, style = MaterialTheme.typography.bodySmall, color = SilverSageText)
                                        }
                                    }
                                    if (member.address.isNotBlank()) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Filled.LocationOn, null, tint = MutedSageText, modifier = Modifier.size(13.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(member.address, style = MaterialTheme.typography.bodySmall, color = MutedSageText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val slotNums = memberSlots.joinToString("، ") { "#${it.slotNumber}" }
                                StatusPill(
                                    label = "${member.slotCount} کمیٹی" + if (slotNums.isNotEmpty()) " ($slotNums)" else "",
                                    color = GoldLight,
                                    containerColor = EmeraldSurfaceElevated
                                )

                                if (isAdmin) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                                        IconButton(onClick = { onEditMember(member) }) {
                                            Icon(Icons.Filled.Edit, "ترمیم", tint = GoldLight)
                                        }
                                        val activeSlot = memberSlots.firstOrNull { it.status == SlotStatus.ACTIVE }
                                        if (activeSlot != null && !member.isAdmin) {
                                            IconButton(onClick = { slotToWithdraw = activeSlot }) {
                                                Icon(Icons.Filled.PersonOff, "ممبر نکالیں", tint = StatusPending)
                                            }
                                        }
                                        if (!member.isAdmin) {
                                            IconButton(onClick = { memberToDelete = member }) {
                                                Icon(Icons.Filled.Delete, "حذف", tint = StatusLate)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    memberToDelete?.let { m ->
        AlertDialog(
            onDismissRequest = { memberToDelete = null },
            containerColor = EmeraldSurface,
            title = { Text("ممبر حذف کریں؟", color = GoldLight) },
            text = { Text("کیا آپ واقعی ${m.name} کا ریکارڈ حذف کرنا چاہتے ہیں؟ اگر ممبر نے ادائیگیاں کی ہیں تو 'ممبر نکالیں' آپشن استعمال کریں تاکہ پیسے محفوظ رہیں۔", color = IvoryText) },
            confirmButton = {
                TextButton(onClick = { onDeleteMember(m); memberToDelete = null }) {
                    Text("حذف کریں", color = StatusLate)
                }
            },
            dismissButton = {
                TextButton(onClick = { memberToDelete = null }) {
                    Text("منسوخ", color = SilverSageText)
                }
            }
        )
    }

    slotToWithdraw?.let { slot ->
        WithdrawMemberDialog(
            slot = slot,
            onDismiss = { slotToWithdraw = null },
            onConfirm = { reason, notes ->
                onWithdrawSlot(slot, reason, notes)
                slotToWithdraw = null
            }
        )
    }
}

@Composable
private fun WithdrawMemberDialog(
    slot: CommitteeSlotEntity,
    onDismiss: () -> Unit,
    onConfirm: (reason: String, notes: String) -> Unit
) {
    var reason by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("پیسے اختتام پر واپس ملیں گے") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = EmeraldSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Warning, null, tint = StatusPending)
                Spacer(modifier = Modifier.width(8.dp))
                Text("کمیٹی توڑنا / ممبر نکالنا", color = GoldLight)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    color = StatusPendingContainer,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, StatusPending.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = "واضح اصول: ${slot.memberName} (نمبر ${slot.slotNumber}) کے جمع شدہ پیسے محفوظ رہیں گے اور صرف کمیٹی کے اختتام پر واپس ملیں گے۔",
                        style = MaterialTheme.typography.bodySmall,
                        color = StatusPending,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("انخلا کی وجہ") },
                    colors = urduTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("اضافی نوٹس") },
                    colors = urduTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(reason, notes) }) {
                Text("تصدیق اور انخلا", color = StatusLate, fontWeight = FontWeight.Bold)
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
fun AddEditMemberScreen(
    existingMember: MemberEntity?,
    hasAdminAlready: Boolean,
    isAdmin: Boolean,
    onBack: () -> Unit,
    onSave: (MemberEntity) -> Unit
) {
    BackHandler { onBack() }

    var name by remember { mutableStateOf(existingMember?.name ?: "") }
    var phone by remember { mutableStateOf(existingMember?.phone ?: "") }
    var address by remember { mutableStateOf(existingMember?.address ?: "") }
    var business by remember { mutableStateOf(existingMember?.business ?: "") }
    var photoUri by remember { mutableStateOf(existingMember?.photoUri ?: "") }
    var slotCount by remember { mutableIntStateOf(existingMember?.slotCount ?: 1) }
    var isAdminMember by remember { mutableStateOf(existingMember?.isAdmin ?: false) }
    var notes by remember { mutableStateOf(existingMember?.notes ?: "") }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            photoUri = uri.toString()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        UrduSubScreenTopBar(
            title = if (existingMember == null) "نیا ممبر شامل کریں" else "ممبر میں ترمیم",
            isAdmin = isAdmin,
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                // Optional Photo Picker
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .background(EmeraldSurfaceElevated)
                            .clickable {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (photoUri.isNotBlank()) {
                            AsyncImage(
                                model = Uri.parse(photoUri),
                                contentDescription = "ممبر تصویر",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(Icons.Filled.AddAPhoto, "تصویر منتخب کریں", tint = GoldPrimary, modifier = Modifier.size(28.dp))
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("تصویر (اختیاری)", style = MaterialTheme.typography.titleMedium, color = GoldLight)
                        Text("تصویر منتخب کرنے کے لیے ٹیپ کریں", style = MaterialTheme.typography.bodySmall, color = SilverSageText)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("ممبر کا مکمل نام *") },
                    singleLine = true,
                    colors = urduTextFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("member_name_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("فون نمبر") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    colors = urduTextFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("member_phone_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = business,
                    onValueChange = { business = it },
                    label = { Text("کاروبار کی قسم (تمام ممبرز بزنس مین)") },
                    singleLine = true,
                    colors = urduTextFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("member_business_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("پتہ / شہر") },
                    colors = urduTextFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Multiple committees stepper
                Surface(
                    color = EmeraldSurfaceElevated,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, EmeraldBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("کمیٹیوں کی تعداد", style = MaterialTheme.typography.titleMedium, color = GoldLight)
                            Text("ایک ممبر متعدد کمیٹیاں لے سکتا ہے", style = MaterialTheme.typography.bodySmall, color = SilverSageText)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { if (slotCount > 1) slotCount-- },
                                modifier = Modifier.testTag("slot_minus_btn")
                            ) {
                                Icon(Icons.Filled.Remove, "کم کریں", tint = GoldLight)
                            }
                            Text(
                                text = "$slotCount",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = IvoryText,
                                modifier = Modifier.padding(horizontal = 10.dp)
                            )
                            IconButton(
                                onClick = { if (slotCount < 20) slotCount++ },
                                modifier = Modifier.testTag("slot_plus_btn")
                            ) {
                                Icon(Icons.Filled.Add, "بڑھائیں", tint = GoldLight)
                            }
                        }
                    }
                }

                if (!hasAdminAlready || existingMember?.isAdmin == true) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("ایڈمن (پہلی کمیٹی نمبر 1)", style = MaterialTheme.typography.labelLarge, color = GoldLight)
                            Text("پہلی کمیٹی صرف ایڈمن محمد رضوان کی ہوتی ہے", style = MaterialTheme.typography.bodySmall, color = SilverSageText)
                        }
                        Switch(
                            checked = isAdminMember,
                            onCheckedChange = {
                                isAdminMember = it
                                if (it && name.isBlank()) name = "محمد رضوان"
                            },
                            colors = SwitchDefaults.colors(checkedTrackColor = GoldPrimary, checkedThumbColor = DeepEmeraldBg)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("نوٹس (اختیاری)") },
                    colors = urduTextFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            GoldPrimaryButton(
                text = "ممبر محفوظ کریں",
                icon = Icons.Filled.CheckCircle,
                onClick = {
                    val model = (existingMember ?: MemberEntity(name = name)).copy(
                        name = name,
                        phone = phone,
                        address = address,
                        business = business,
                        photoUri = photoUri,
                        slotCount = slotCount,
                        isAdmin = isAdminMember,
                        notes = notes
                    )
                    onSave(model)
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "save_member_button"
            )
        }
    }
}

@Composable
fun SlotAssignmentScreen(
    isAdmin: Boolean,
    slots: List<CommitteeSlotEntity>,
    onBack: () -> Unit,
    onSwapSlots: (CommitteeSlotEntity, CommitteeSlotEntity) -> Unit
) {
    BackHandler { onBack() }
    var selectedForSwap by remember { mutableStateOf<CommitteeSlotEntity?>(null) }

    Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
        UrduSubScreenTopBar(
            title = "نمبر تفویض (1 سے ${slots.size})",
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
                    containerColor = GoldContainer.copy(alpha = 0.45f),
                    borderColor = GoldPrimary.copy(alpha = 0.5f)
                ) {
                    Text(
                        text = "اصول: نمبر 1 صرف ایڈمن (محمد رضوان) کی پہلی کمیٹی ہے۔ دوسری کمیٹی نمبر 2، تیسری نمبر 3، اور اسی ترتیب سے آخری نمبر تک تقسیم ہوگی۔",
                        style = MaterialTheme.typography.bodySmall,
                        color = GoldLight
                    )
                    if (isAdmin && selectedForSwap != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "تبدیل کرنے کے لیے منتخب: نمبر ${selectedForSwap!!.slotNumber} (${selectedForSwap!!.memberName}) — اب دوسرے نمبر پر ٹیپ کریں",
                            style = MaterialTheme.typography.labelMedium,
                            color = IvoryText
                        )
                    }
                }
            }

            if (slots.isEmpty()) {
                item {
                    EmptyLedgerState(
                        title = "ابھی کوئی کمیٹی نمبر نہیں",
                        subtitle = "ممبرز شامل کرنے کے بعد 1 سے کل کمیٹیوں تک نمبر خودکار بن جائیں گے۔"
                    )
                }
            } else {
                items(slots, key = { it.slotNumber }) { slot ->
                    val isSelected = selectedForSwap?.slotNumber == slot.slotNumber
                    LuxuryCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = when {
                            isSelected -> GoldLight
                            slot.slotNumber == 1 -> GoldPrimary
                            slot.status == SlotStatus.BROKEN -> StatusLate
                            else -> EmeraldBorder
                        },
                        containerColor = if (isSelected) GoldContainer else EmeraldSurface
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .background(if (slot.slotNumber == 1) GoldPrimary else EmeraldSurfaceElevated, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${slot.slotNumber}",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (slot.slotNumber == 1) DeepEmeraldBg else GoldLight
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = slot.memberName.ifBlank { "خالی جگہ" },
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = IvoryText
                                    )
                                    Text(
                                        text = "${PakistanTimeUtils.monthNameUrdu(slot.scheduledMonth)} ${slot.scheduledYear}ء • ${SlotStatus.toUrdu(slot.status)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SilverSageText
                                    )
                                }
                            }

                            if (isAdmin) {
                                if (slot.slotNumber == 1 && slot.isAdminSlot) {
                                    Icon(Icons.Filled.AdminPanelSettings, "ایڈمن کمیٹی", tint = GoldPrimary)
                                } else {
                                    IconButton(onClick = {
                                        val first = selectedForSwap
                                        if (first == null) {
                                            selectedForSwap = slot
                                        } else if (first.slotNumber == slot.slotNumber) {
                                            selectedForSwap = null
                                        } else {
                                            onSwapSlots(first, slot)
                                            selectedForSwap = null
                                        }
                                    }) {
                                        Icon(
                                            Icons.Filled.SwapVert,
                                            contentDescription = "نمبر تبدیل کریں",
                                            tint = if (isSelected) GoldLight else SilverSageText
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WithdrawnMembersScreen(
    isAdmin: Boolean,
    withdrawals: List<WithdrawalEntity>,
    slots: List<CommitteeSlotEntity>,
    activeMembers: List<MemberEntity>,
    onBack: () -> Unit,
    onMarkRefunded: (WithdrawalEntity) -> Unit,
    onAssignVacantSlot: (CommitteeSlotEntity, MemberEntity) -> Unit
) {
    BackHandler { onBack() }
    var slotForReplacement by remember { mutableStateOf<CommitteeSlotEntity?>(null) }

    Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
        UrduSubScreenTopBar(
            title = "کمیٹی توڑنے والے ممبرز",
            isAdmin = isAdmin,
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                LuxuryCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = StatusPendingContainer.copy(alpha = 0.7f),
                    borderColor = StatusPending
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Warning, null, tint = StatusPending)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "واضح پیغام: پیسے اختتام پر واپس ملیں گے",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = StatusPending
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "کمیٹی توڑنے والے ممبر کے جمع شدہ پیسے محفوظ رہتے ہیں اور دوبارہ شمولیت کی اجازت نہیں ہوتی۔ خالی جگہ پر ایڈمن نیا ممبر رکھ سکتا ہے۔",
                        style = MaterialTheme.typography.bodySmall,
                        color = IvoryText
                    )
                }
            }

            if (withdrawals.isEmpty()) {
                item {
                    EmptyLedgerState(
                        title = "کوئی کمیٹی نہیں ٹوٹی",
                        subtitle = "تمام ممبرز کی کمیٹیاں محفوظ اور فعال ہیں۔"
                    )
                }
            } else {
                items(withdrawals, key = { it.id }) { w ->
                    val matchingSlot = slots.find { it.slotNumber == w.slotNumber }
                    LuxuryCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = if (w.refundStatus == RefundStatus.REFUNDED) StatusPaid.copy(alpha = 0.5f) else StatusLate.copy(alpha = 0.6f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${w.memberName} (نمبر ${w.slotNumber})",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = IvoryText
                            )
                            StatusPill(
                                label = RefundStatus.toUrdu(w.refundStatus),
                                color = if (w.refundStatus == RefundStatus.REFUNDED) StatusPaid else StatusPending,
                                containerColor = if (w.refundStatus == RefundStatus.REFUNDED) StatusPaidContainer else StatusPendingContainer
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "محفوظ جمع رقم: ${PakistanTimeUtils.formatPkrUrdu(w.totalDeposited)}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = GoldLight
                        )
                        Text(
                            text = "تاریخِ انخلا: ${w.withdrawalDate}" + if (w.refundDate.isNotBlank()) "  |  واپسی: ${w.refundDate}" else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = SilverSageText
                        )
                        if (w.reason.isNotBlank()) {
                            Text("وجہ: ${w.reason}", style = MaterialTheme.typography.bodySmall, color = MutedSageText)
                        }
                        if (isAdmin) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (w.refundStatus != RefundStatus.REFUNDED) {
                                    GoldPrimaryButton(
                                        text = "رقم واپس کر دی",
                                        onClick = { onMarkRefunded(w) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (matchingSlot != null && matchingSlot.status == SlotStatus.BROKEN) {
                                    SecondaryGoldButton(
                                        text = "خالی جگہ پر نیا ممبر",
                                        onClick = { slotForReplacement = matchingSlot },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    slotForReplacement?.let { slot ->
        AlertDialog(
            onDismissRequest = { slotForReplacement = null },
            containerColor = EmeraldSurface,
            title = { Text("نمبر ${slot.slotNumber} پر نیا ممبر منتخب کریں", color = GoldLight) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (activeMembers.isEmpty()) {
                        Text("پہلے ممبرز لسٹ میں نیا ممبر شامل کریں۔", color = IvoryText)
                    } else {
                        activeMembers.forEach { m ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = EmeraldSurfaceElevated,
                                border = BorderStroke(1.dp, EmeraldBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onAssignVacantSlot(slot, m)
                                        slotForReplacement = null
                                    }
                            ) {
                                Text(
                                    text = "${m.name} (${m.business.ifBlank { "بزنس مین" }})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = IvoryText,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { slotForReplacement = null }) {
                    Text("بند کریں", color = SilverSageText)
                }
            }
        )
    }
}
