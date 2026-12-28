package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.remote.PrayerBundle
import com.example.ui.components.AppGradientScaffoldBackground
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.HeroBannerImage
import com.example.ui.components.LuxuryCard
import com.example.ui.components.SecondaryGoldButton
import com.example.ui.theme.DeepEmeraldBg
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldSurfaceElevated
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedSageText
import com.example.ui.theme.SilverSageText
import com.example.ui.theme.StatusLate

@Composable
fun LoginScreen(
    isPasswordConfigured: Boolean,
    authError: String,
    currentTimePkt: String,
    currentDateUrdu: String,
    prayerBundle: PrayerBundle,
    onSetupAdmin: (password: String, confirm: String) -> Unit,
    onLoginAdmin: (password: String) -> Unit,
    onEnterViewOnly: () -> Unit
) {
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }

    AppGradientScaffoldBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Hero Islamic Arch Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                ) {
                    HeroBannerImage(aspectRatio = 16f / 9f)
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        DeepEmeraldBg.copy(alpha = 0.25f),
                                        DeepEmeraldBg.copy(alpha = 0.85f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .matchParentSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "السلام علیکم ورحمۃ اللہ وبرکاتہ",
                            style = MaterialTheme.typography.headlineMedium,
                            color = GoldLight,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "(لاکھوں کی کمیٹی)",
                            style = MaterialTheme.typography.displayLarge,
                            color = IvoryText,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            color = GoldContainer.copy(alpha = 0.9f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = "بزنس کمیٹی مینجمنٹ سسٹم",
                                style = MaterialTheme.typography.labelMedium,
                                color = GoldLight,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Admin Login / First-time setup card
                LuxuryCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = GoldBorder.copy(alpha = 0.55f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(GoldContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AdminPanelSettings,
                                contentDescription = "ایڈمن",
                                tint = GoldPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (isPasswordConfigured) {
                                    "ایڈمن لاگ ان (محمد رضوان)"
                                } else {
                                    "پہلی بار ایڈمن پاس ورڈ بنائیں"
                                },
                                style = MaterialTheme.typography.titleLarge,
                                color = GoldLight
                            )
                            Text(
                                text = "مکمل اختیار صرف محمد رضوان کے پاس ہے",
                                style = MaterialTheme.typography.bodySmall,
                                color = SilverSageText
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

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

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text(if (isPasswordConfigured) "ایڈمن پاس ورڈ" else "نیا ایڈمن پاس ورڈ") },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = GoldPrimary) },
                        trailingIcon = {
                            IconButton(onClick = { showPass = !showPass }) {
                                Icon(
                                    imageVector = if (showPass) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                    contentDescription = "پاس ورڈ دکھائیں/چھپائیں",
                                    tint = SilverSageText
                                )
                            }
                        },
                        visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_password_input")
                    )

                    if (!isPasswordConfigured) {
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it },
                            label = { Text("پاس ورڈ کی تصدیق کریں") },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = GoldPrimary) },
                            visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            colors = fieldColors,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_confirm_password_input")
                        )
                    }

                    if (authError.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = authError,
                            style = MaterialTheme.typography.bodySmall,
                            color = StatusLate
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    GoldPrimaryButton(
                        text = if (isPasswordConfigured) "ایڈمن لاگ ان کریں" else "پاس ورڈ محفوظ کریں اور داخل ہوں",
                        icon = Icons.Filled.AdminPanelSettings,
                        onClick = {
                            if (isPasswordConfigured) {
                                onLoginAdmin(password)
                            } else {
                                onSetupAdmin(password, confirmPassword)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "admin_login_button"
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HorizontalDivider(modifier = Modifier.weight(1f), color = EmeraldBorder)
                        Text(
                            text = "یا",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSageText,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                        HorizontalDivider(modifier = Modifier.weight(1f), color = EmeraldBorder)
                    }
                    Spacer(modifier = Modifier.height(14.dp))

                    SecondaryGoldButton(
                        text = "ممبر کے طور پر دیکھیں (صرف پڑھیں)",
                        icon = Icons.Outlined.Group,
                        onClick = onEnterViewOnly,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "view_only_button"
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "واٹس ایپ گروپ کی طرح: ممبر صرف تمام ریکارڈ اور شیڈول دیکھ سکتا ہے، تبدیلی صرف ایڈمن کر سکتے ہیں۔",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSageText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Live PKT Clock & Hijri Date Strip
                LuxuryCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = EmeraldSurfaceElevated.copy(alpha = 0.85f),
                    borderColor = EmeraldBorder
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Schedule,
                                contentDescription = "پاکستان کا وقت",
                                tint = GoldPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "PKT (Asia/Karachi)",
                                style = MaterialTheme.typography.labelSmall,
                                color = SilverSageText
                            )
                        }
                        Text(
                            text = currentTimePkt,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = GoldLight
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "$currentDateUrdu   |   ${prayerBundle.hijri.formattedUrdu()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = IvoryText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
