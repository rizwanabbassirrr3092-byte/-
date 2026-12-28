package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.remote.BusinessInfoBundle
import com.example.data.remote.CityCoord
import com.example.data.remote.CityWeather
import com.example.data.remote.FuelRates
import com.example.data.remote.GoldSilverRates
import com.example.data.remote.PrayerBundle
import com.example.data.remote.StockIndexInfo
import com.example.ui.components.GoldSectionHeader
import com.example.ui.components.LuxuryCard
import com.example.ui.components.SecondaryGoldButton
import com.example.ui.components.StatusPill
import com.example.ui.components.UrduSubScreenTopBar
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldSurface
import com.example.ui.theme.EmeraldSurfaceElevated
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedSageText
import com.example.ui.theme.SilverSageText
import com.example.ui.theme.StatusPaid
import com.example.ui.theme.StatusPaidContainer
import com.example.ui.theme.StatusPending
import com.example.ui.theme.StatusPendingContainer
import com.example.util.PakistanTimeUtils

@Composable
fun InfoHubScreen(
    isAdmin: Boolean,
    initialSection: Int = 0,
    prayerBundle: PrayerBundle,
    weatherMap: Map<String, CityWeather>,
    selectedCity: CityCoord,
    businessInfo: BusinessInfoBundle,
    currentTimePkt: String,
    currentDateUrdu: String,
    isRefreshing: Boolean,
    onSelectCity: (CityCoord) -> Unit,
    onRefresh: () -> Unit,
    onSaveManualRates: (GoldSilverRates, FuelRates, StockIndexInfo) -> Unit,
    onBack: (() -> Unit)? = null
) {
    var section by remember(initialSection) { mutableIntStateOf(initialSection) }

    Column(modifier = Modifier.fillMaxSize().let { if (onBack != null) it.navigationBarsPadding() else it }) {
        if (onBack != null) {
            BackHandler { onBack() }
            UrduSubScreenTopBar(
                title = when (section) {
                    0 -> "نماز کے اوقات (حیدرآباد/کوٹری)"
                    1 -> "موسم کی صورتحال"
                    else -> "کاروباری معلومات"
                },
                isAdmin = isAdmin,
                onBack = onBack,
                trailing = {
                    IconButton(onClick = onRefresh) {
                        if (isRefreshing) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = GoldLight)
                        else Icon(Icons.Filled.Refresh, "اپڈیٹ کریں", tint = GoldLight)
                    }
                }
            )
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(0 to "نماز", 1 to "موسم", 2 to "کاروبار").forEach { (idx, label) ->
                            FilterChip(
                                selected = section == idx,
                                onClick = { section = idx },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoldContainer,
                                    selectedLabelColor = GoldLight,
                                    containerColor = EmeraldSurfaceElevated,
                                    labelColor = SilverSageText
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (onBack == null) {
                            IconButton(onClick = onRefresh) {
                                if (isRefreshing) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = GoldLight)
                                else Icon(Icons.Filled.Refresh, "تازہ کریں", tint = GoldLight)
                            }
                        }
                    }
                }

                when (section) {
                    0 -> item {
                        PrayerTimesContent(
                            prayerBundle = prayerBundle,
                            currentTimePkt = currentTimePkt,
                            currentDateUrdu = currentDateUrdu
                        )
                    }
                    1 -> item {
                        WeatherContent(
                            weatherMap = weatherMap,
                            selectedCity = selectedCity,
                            onSelectCity = onSelectCity,
                            onRefresh = onRefresh
                        )
                    }
                    else -> item {
                        BusinessInfoContent(
                            isAdmin = isAdmin,
                            businessInfo = businessInfo,
                            onRefresh = onRefresh,
                            onSaveManualRates = onSaveManualRates
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PrayerTimesContent(
    prayerBundle: PrayerBundle,
    currentTimePkt: String,
    currentDateUrdu: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        LuxuryCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = GoldContainer.copy(alpha = 0.45f),
            borderColor = GoldPrimary.copy(alpha = 0.55f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Mosque, null, tint = GoldPrimary, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("حیدرآباد / کوٹری", style = MaterialTheme.typography.titleLarge, color = GoldLight)
                        Text("25.3960° N, 68.3578° E • PKT (UTC+5)", style = MaterialTheme.typography.labelSmall, color = SilverSageText)
                    }
                }
                StatusPill(
                    label = if (prayerBundle.isFallback) "مقامی بیک اپ" else "لائیو API",
                    color = if (prayerBundle.isFallback) StatusPending else StatusPaid,
                    containerColor = if (prayerBundle.isFallback) StatusPendingContainer else StatusPaidContainer
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text("موجودہ وقت: $currentTimePkt", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = IvoryText)
            Text("عیسوی: $currentDateUrdu", style = MaterialTheme.typography.bodySmall, color = SilverSageText)
            Text("ہجری: ${prayerBundle.hijri.formattedUrdu()}", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = GoldLight)
        }

        // Comparison Table Card (Hanafi vs Jafari with exact diff)
        LuxuryCard(modifier = Modifier.fillMaxWidth()) {
            GoldSectionHeader(
                title = "حنفی بمقابلہ جعفری اوقات",
                subtitle = "حنفی (method=1, school=1) | جعفری (method=0, school=0)"
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("نماز", style = MaterialTheme.typography.labelLarge, color = GoldLight, modifier = Modifier.weight(1.1f))
                Text("حنفی", style = MaterialTheme.typography.labelLarge, color = StatusPaid, modifier = Modifier.weight(1f))
                Text("جعفری", style = MaterialTheme.typography.labelLarge, color = InfoBlue, modifier = Modifier.weight(1f))
                Text("فرق", style = MaterialTheme.typography.labelLarge, color = GoldPrimary, modifier = Modifier.weight(1f))
            }
            HorizontalDivider(color = EmeraldBorder)

            val rows = listOf(
                Triple("فجر", prayerBundle.hanafi.fajr, prayerBundle.jafari.fajr),
                Triple("ظہر", prayerBundle.hanafi.dhuhr, prayerBundle.jafari.dhuhr),
                Triple("عصر", prayerBundle.hanafi.asr, prayerBundle.jafari.asr),
                Triple("مغرب", prayerBundle.hanafi.maghrib, prayerBundle.jafari.maghrib),
                Triple("عشاء", prayerBundle.hanafi.isha, prayerBundle.jafari.isha)
            )
            rows.forEachIndexed { idx, (name, hanafi, jafari) ->
                if (idx > 0) HorizontalDivider(color = EmeraldBorder.copy(alpha = 0.45f))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold), color = IvoryText, modifier = Modifier.weight(1.1f))
                    Text(hanafi, style = MaterialTheme.typography.titleMedium, color = StatusPaid, modifier = Modifier.weight(1f))
                    Text(jafari, style = MaterialTheme.typography.titleMedium, color = InfoBlue, modifier = Modifier.weight(1f))
                    Text(
                        PakistanTimeUtils.minuteDiff(hanafi, jafari),
                        style = MaterialTheme.typography.labelMedium,
                        color = GoldLight,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "ماخذ: ${prayerBundle.source} | آخری اپڈیٹ: ${PakistanTimeUtils.formatTimestampUrdu(prayerBundle.updatedAt)}",
                style = MaterialTheme.typography.labelSmall,
                color = MutedSageText
            )
        }
    }
}

@Composable
private fun WeatherContent(
    weatherMap: Map<String, CityWeather>,
    selectedCity: CityCoord,
    onSelectCity: (CityCoord) -> Unit,
    onRefresh: () -> Unit
) {
    val current = weatherMap[selectedCity.id]

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CityCoord.ALL.forEach { city ->
                FilterChip(
                    selected = city.id == selectedCity.id,
                    onClick = { onSelectCity(city) },
                    label = { Text(city.nameUrdu) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GoldContainer,
                        selectedLabelColor = GoldLight,
                        containerColor = EmeraldSurfaceElevated,
                        labelColor = SilverSageText
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (current == null) {
            LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                Text("موسم کی تازہ معلومات لوڈ نہیں ہو سکیں۔ انٹرنیٹ چیک کر کے دوبارہ اپڈیٹ کریں۔", color = IvoryText)
                Spacer(modifier = Modifier.height(8.dp))
                SecondaryGoldButton("دوبارہ کوشش کریں", onClick = onRefresh, icon = Icons.Filled.Refresh)
            }
        } else {
            LuxuryCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = GoldPrimary.copy(alpha = 0.5f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(current.cityNameUrdu, style = MaterialTheme.typography.headlineLarge, color = GoldLight)
                        Text(current.conditionUrdu, style = MaterialTheme.typography.titleMedium, color = IvoryText)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.WbSunny, null, tint = GoldPrimary, modifier = Modifier.size(34.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            PakistanTimeUtils.formatTemperature(current.temperature),
                            style = MaterialTheme.typography.displayMedium,
                            color = IvoryText
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    WeatherMetricChip("محسوس", PakistanTimeUtils.formatTemperature(current.feelsLike))
                    WeatherMetricChip("نمی", "${current.humidity}%")
                    WeatherMetricChip("ہوا", "${current.windSpeed} km/h")
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "ماخذ: ${current.source} | اپڈیٹ: ${PakistanTimeUtils.formatTimestampUrdu(current.updatedAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSageText
                )
            }

            LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                GoldSectionHeader(title = "5 دن کی پیشن گوئی")
                Spacer(modifier = Modifier.height(8.dp))
                current.daily.forEachIndexed { idx, d ->
                    if (idx > 0) HorizontalDivider(color = EmeraldBorder.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1.2f)) {
                            Text(d.date, style = MaterialTheme.typography.labelLarge, color = GoldLight)
                            Text(d.conditionUrdu, style = MaterialTheme.typography.bodySmall, color = SilverSageText)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.WaterDrop, null, tint = InfoBlue, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("${d.rainProbability}%", style = MaterialTheme.typography.labelSmall, color = InfoBlue)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            "${PakistanTimeUtils.formatTemperature(d.maxTemp)} / ${PakistanTimeUtils.formatTemperature(d.minTemp)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = IvoryText
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherMetricChip(label: String, value: String) {
    Surface(
        color = EmeraldSurfaceElevated,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, EmeraldBorder)
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = SilverSageText)
            Text(value, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = GoldLight)
        }
    }
}

@Composable
private fun BusinessInfoContent(
    isAdmin: Boolean,
    businessInfo: BusinessInfoBundle,
    onRefresh: () -> Unit,
    onSaveManualRates: (GoldSilverRates, FuelRates, StockIndexInfo) -> Unit
) {
    var showEditRatesDialog by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (businessInfo.lastSyncError.isNotBlank()) {
            Surface(
                color = StatusPendingContainer,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, StatusPending.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    businessInfo.lastSyncError,
                    style = MaterialTheme.typography.bodySmall,
                    color = StatusPending,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        // 1. Currency Rates (open.er-api.com)
        LuxuryCard(modifier = Modifier.fillMaxWidth()) {
            GoldSectionHeader(
                title = "کرنسی ریٹس (PKR)",
                subtitle = "ماخذ: ${businessInfo.currencySource}",
                trailing = { Icon(Icons.Filled.CurrencyExchange, null, tint = GoldPrimary) }
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (businessInfo.currencyRates.isEmpty()) {
                Text("کرنسی ریٹس لوڈ کرنے کے لیے ریفریش بٹن دبائیں۔", style = MaterialTheme.typography.bodySmall, color = MutedSageText)
            } else {
                businessInfo.currencyRates.forEachIndexed { idx, rate ->
                    if (idx > 0) HorizontalDivider(color = EmeraldBorder.copy(alpha = 0.45f), modifier = Modifier.padding(vertical = 6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${rate.nameUrdu} (${rate.code})", style = MaterialTheme.typography.bodyMedium, color = IvoryText)
                        Text(
                            "Rs. ${String.format("%.2f", rate.rateInPkr)}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = GoldLight
                        )
                    }
                }
            }
            if (businessInfo.currencyUpdatedAt > 0L) {
                Spacer(modifier = Modifier.height(6.dp))
                Text("آخری اپڈیٹ: ${PakistanTimeUtils.formatTimestampUrdu(businessInfo.currencyUpdatedAt)}", style = MaterialTheme.typography.labelSmall, color = MutedSageText)
            }
        }

        // 2. Gold & Silver (hamariweb.com)
        LuxuryCard(modifier = Modifier.fillMaxWidth()) {
            GoldSectionHeader(
                title = "سونا اور چاندی (پاکستان)",
                subtitle = "ماخذ: ${businessInfo.goldSilver.source}",
                trailing = {
                    if (isAdmin) {
                        IconButton(onClick = { showEditRatesDialog = true }) {
                            Icon(Icons.Filled.Edit, "ریٹس اپڈیٹ کریں", tint = GoldLight)
                        }
                    }
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
            val g = businessInfo.goldSilver
            RateRow("24K سونا (فی تولہ)", g.gold24kTola)
            RateRow("24K سونا (10 گرام)", g.gold24k10g)
            RateRow("22K سونا (فی تولہ)", g.gold22kTola)
            RateRow("22K سونا (10 گرام)", g.gold22k10g)
            RateRow("21K سونا (فی تولہ)", g.gold21kTola)
            RateRow("چاندی (فی تولہ)", g.silverTola)
            if (g.updatedAt == 0L) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "ویب سائٹ بلاک ہونے کی صورت میں ایڈمن قلم آئیکن سے تازہ ریٹ محفوظ کر سکتے ہیں۔",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSageText
                )
            }
        }

        // 3. Petrol / Diesel (hamariweb.com)
        LuxuryCard(modifier = Modifier.fillMaxWidth()) {
            GoldSectionHeader(
                title = "پٹرول اور ڈیزل کی قیمتیں",
                subtitle = "ماخذ: ${businessInfo.fuel.source}",
                trailing = { Icon(Icons.Filled.LocalGasStation, null, tint = GoldPrimary) }
            )
            Spacer(modifier = Modifier.height(8.dp))
            RateRow("پٹرول (فی لیٹر)", businessInfo.fuel.petrolPerLitre)
            RateRow("ہائی اسپیڈ ڈیزل (فی لیٹر)", businessInfo.fuel.dieselPerLitre)
            RateRow("مٹی کا تیل (فی لیٹر)", businessInfo.fuel.kerosenePerLitre)
        }

        // 4. PSX Stock Index
        LuxuryCard(modifier = Modifier.fillMaxWidth()) {
            GoldSectionHeader(
                title = "پاکستان اسٹاک ایکسچینج (${businessInfo.stock.indexName})",
                subtitle = "ماخذ: ${businessInfo.stock.source}",
                trailing = { Icon(Icons.Filled.ShowChart, null, tint = StatusPaid) }
            )
            Spacer(modifier = Modifier.height(8.dp))
            RateRow("موجودہ انڈیکس", businessInfo.stock.value)
            if (businessInfo.stock.change.isNotBlank()) {
                RateRow("تبدیلی", businessInfo.stock.change)
            }
        }

        // 5. Pakistan Public Holidays (Nager.Date API)
        LuxuryCard(modifier = Modifier.fillMaxWidth()) {
            GoldSectionHeader(
                title = "پاکستان کی عوامی تعطیلات",
                subtitle = "ماخذ: ${businessInfo.holidaysSource}",
                trailing = { Icon(Icons.Filled.CalendarMonth, null, tint = GoldPrimary) }
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (businessInfo.holidays.isEmpty()) {
                Text("تعطیلات لوڈ کرنے کے لیے ریفریش کریں۔", style = MaterialTheme.typography.bodySmall, color = MutedSageText)
            } else {
                businessInfo.holidays.forEachIndexed { idx, h ->
                    if (idx > 0) HorizontalDivider(color = EmeraldBorder.copy(alpha = 0.45f), modifier = Modifier.padding(vertical = 6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(h.localName.ifBlank { h.name }, style = MaterialTheme.typography.bodyMedium, color = IvoryText, modifier = Modifier.weight(1f))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(h.date, style = MaterialTheme.typography.labelMedium, color = GoldLight)
                    }
                }
            }
        }
    }

    if (showEditRatesDialog) {
        EditManualRatesDialog(
            gold = businessInfo.goldSilver,
            fuel = businessInfo.fuel,
            stock = businessInfo.stock,
            onDismiss = { showEditRatesDialog = false },
            onSave = { g, f, s ->
                onSaveManualRates(g, f, s)
                showEditRatesDialog = false
            }
        )
    }
}

@Composable
private fun RateRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = SilverSageText)
        Text(
            value.ifBlank { "اپڈیٹ دستیاب نہیں" },
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = if (value.isBlank()) MutedSageText else GoldLight
        )
    }
}

@Composable
private fun EditManualRatesDialog(
    gold: GoldSilverRates,
    fuel: FuelRates,
    stock: StockIndexInfo,
    onDismiss: () -> Unit,
    onSave: (GoldSilverRates, FuelRates, StockIndexInfo) -> Unit
) {
    var g24Tola by remember { mutableStateOf(gold.gold24kTola) }
    var g22Tola by remember { mutableStateOf(gold.gold22kTola) }
    var g21Tola by remember { mutableStateOf(gold.gold21kTola) }
    var g2410g by remember { mutableStateOf(gold.gold24k10g) }
    var silverTola by remember { mutableStateOf(gold.silverTola) }
    var petrol by remember { mutableStateOf(fuel.petrolPerLitre) }
    var diesel by remember { mutableStateOf(fuel.dieselPerLitre) }
    var kse by remember { mutableStateOf(stock.value) }

    val colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = GoldPrimary,
        unfocusedBorderColor = EmeraldBorder,
        focusedLabelColor = GoldLight,
        unfocusedLabelColor = SilverSageText,
        focusedTextColor = IvoryText,
        unfocusedTextColor = IvoryText
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = EmeraldSurface,
        title = { Text("حوالہ جاتی ریٹس محفوظ کریں", color = GoldLight) },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                item { OutlinedTextField(g24Tola, { g24Tola = it }, label = { Text("24K سونا فی تولہ") }, colors = colors, singleLine = true) }
                item { OutlinedTextField(g2410g, { g2410g = it }, label = { Text("24K سونا 10 گرام") }, colors = colors, singleLine = true) }
                item { OutlinedTextField(g22Tola, { g22Tola = it }, label = { Text("22K سونا فی تولہ") }, colors = colors, singleLine = true) }
                item { OutlinedTextField(g21Tola, { g21Tola = it }, label = { Text("21K سونا فی تولہ") }, colors = colors, singleLine = true) }
                item { OutlinedTextField(silverTola, { silverTola = it }, label = { Text("چاندی فی تولہ") }, colors = colors, singleLine = true) }
                item { OutlinedTextField(petrol, { petrol = it }, label = { Text("پٹرول فی لیٹر") }, colors = colors, singleLine = true) }
                item { OutlinedTextField(diesel, { diesel = it }, label = { Text("ڈیزل فی لیٹر") }, colors = colors, singleLine = true) }
                item { OutlinedTextField(kse, { kse = it }, label = { Text("PSX KSE-100 انڈیکس") }, colors = colors, singleLine = true) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(
                    gold.copy(gold24kTola = g24Tola, gold24k10g = g2410g, gold22kTola = g22Tola, gold21kTola = g21Tola, silverTola = silverTola),
                    fuel.copy(petrolPerLitre = petrol, dieselPerLitre = diesel),
                    stock.copy(value = kse)
                )
            }) { Text("محفوظ کریں", color = GoldLight, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("منسوخ", color = SilverSageText) }
        }
    )
}
