package com.pratamax.pxledger.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pratamax.pxledger.BuildConfig
import com.pratamax.pxledger.ui.components.PxIcons
import com.pratamax.pxledger.ui.theme.PxColors
import com.pratamax.pxledger.ui.theme.PxFonts
import com.pratamax.pxledger.ui.theme.PxStr

@Composable
fun SettingsScreen(
    themeMode: String,
    language: String,
    username: String,
    serverUrl: String,
    dueSoonDays: Int,
    lockEnabled: Boolean,
    biometricEnabled: Boolean,
    recoveryWaPhone: String,
    onOpenPinSetup: () -> Unit,
    onDisableLock: () -> Unit,
    onToggleBiometric: (Boolean) -> Unit,
    onSaveRecoveryWa: (String) -> Unit,
    onSelectTheme: (String) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onSaveDueSoonDays: (Int) -> Unit,
    onExportCsv: () -> Unit,
    onCheckUpdate: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var dueInput by remember(dueSoonDays) { mutableStateOf(dueSoonDays.toString()) }
    var waInput by remember(recoveryWaPhone) { mutableStateOf(recoveryWaPhone) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        item {
            SettingsCard(title = PxStr.appLockTitle) {
                Text(
                    text = PxStr.appLockDesc,
                    color = PxColors.TextMuted,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onOpenPinSetup,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PxColors.Primary,
                            contentColor = PxColors.OnPrimary
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (lockEnabled) PxStr.changePinLabel else PxStr.setPinLabel,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (lockEnabled) {
                        OutlinedButton(
                            onClick = onDisableLock,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, PxColors.Destructive.copy(alpha = 0.5f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = PxStr.disableLockLabel,
                                color = PxColors.Destructive,
                                fontSize = 12.5.sp
                            )
                        }
                    }
                }
                if (lockEnabled) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = PxStr.biometricLabel,
                            color = PxColors.TextPrimary,
                            fontSize = 12.5.sp,
                            modifier = Modifier.weight(1f)
                        )
                        androidx.compose.material3.Switch(
                            checked = biometricEnabled,
                            onCheckedChange = onToggleBiometric
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = waInput,
                            onValueChange = { waInput = it },
                            label = { Text(PxStr.recoveryWaLabel) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = { onSaveRecoveryWa(waInput.trim()) },
                            enabled = waInput.isNotBlank(),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PxColors.Primary,
                                contentColor = PxColors.OnPrimary
                            )
                        ) {
                            Text(PxStr.save, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        item {
            SettingsCard(title = PxStr.settingsTheme) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("AMOLED", "DARK", "LIGHT", "SYSTEM").forEach { mode ->
                        val active = themeMode.equals(mode, ignoreCase = true)
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onSelectTheme(mode) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) PxColors.Primary else PxColors.SurfaceElevated,
                            border = BorderStroke(1.dp, if (active) PxColors.Primary else PxColors.Border)
                        ) {
                            Text(
                                text = mode,
                                color = if (active) PxColors.OnPrimary else PxColors.TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(vertical = 9.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        item {
            SettingsCard(title = PxStr.settingsLanguage) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("id" to "Indonesia", "en" to "English").forEach { (code, label) ->
                        val active = language.equals(code, ignoreCase = true)
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onSelectLanguage(code) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) PxColors.Primary else PxColors.SurfaceElevated,
                            border = BorderStroke(1.dp, if (active) PxColors.Primary else PxColors.Border)
                        ) {
                            Text(
                                text = label,
                                color = if (active) PxColors.OnPrimary else PxColors.TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(vertical = 9.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        item {
            SettingsCard(title = PxStr.settingsDueSoon) {
                Text(
                    text = PxStr.settingsDueSoonDesc,
                    color = PxColors.TextMuted,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = dueInput,
                        onValueChange = { dueInput = it.filter { ch -> ch.isDigit() }.take(3) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PxColors.Primary,
                            unfocusedBorderColor = PxColors.Border,
                            focusedTextColor = PxColors.TextPrimary,
                            unfocusedTextColor = PxColors.TextPrimary
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            val parsed = dueInput.toIntOrNull()?.coerceIn(1, 90) ?: 3
                            onSaveDueSoonDays(parsed)
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PxColors.Primary,
                            contentColor = PxColors.OnPrimary
                        ),
                        modifier = Modifier.height(50.dp)
                    ) {
                        Text(PxStr.save, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        item {
            SettingsCard(title = PxStr.settingsServer) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("URL", color = PxColors.TextMuted, fontSize = 12.sp)
                    Text(
                        text = serverUrl,
                        color = PxColors.RunningGreen,
                        fontSize = 12.sp,
                        fontFamily = PxFonts.Mono
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(PxStr.usernameLabel, color = PxColors.TextMuted, fontSize = 12.sp)
                    Text(
                        text = username.ifBlank { "—" },
                        color = PxColors.TextPrimary,
                        fontSize = 12.sp,
                        fontFamily = PxFonts.Mono
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Versi", color = PxColors.TextMuted, fontSize = 12.sp)
                    Text(
                        text = "v${BuildConfig.VERSION_NAME}",
                        color = PxColors.TextSecondary,
                        fontSize = 12.sp,
                        fontFamily = PxFonts.Mono
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onExportCsv,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, PxColors.Border),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = PxIcons.Download,
                            contentDescription = null,
                            tint = PxColors.TextPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(PxStr.settingsExportCsv, color = PxColors.TextPrimary, fontSize = 12.sp)
                    }

                    OutlinedButton(
                        onClick = onCheckUpdate,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, PxColors.Border),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(PxStr.settingsCheckUpdate, color = PxColors.TextPrimary, fontSize = 12.sp)
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onLogout,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, PxColors.Destructive.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                Icon(
                    imageVector = PxIcons.Logout,
                    contentDescription = null,
                    tint = PxColors.Destructive,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = PxStr.settingsLogout,
                    color = PxColors.Destructive,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.5.sp
                )
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = PxColors.Surface,
        border = BorderStroke(1.dp, PxColors.Border)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                color = PxColors.TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}