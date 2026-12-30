package com.pratamax.pxledger.ui.components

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.pratamax.pxledger.core.AppLockHelper
import com.pratamax.pxledger.ui.theme.PxColors
import com.pratamax.pxledger.ui.theme.PxFonts
import com.pratamax.pxledger.ui.theme.PxStr

@Composable
fun AppLockScreen(
    username: String,
    pinHash: String,
    biometricEnabled: Boolean,
    recoveryWaPhone: String,
    onUnlocked: () -> Unit,
    onResetViaCode: (String) -> Unit
) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val canBiometric = remember(context) { AppLockHelper.canUseBiometric(context) }
    val strings = PxStr

    var pinInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var resetCode by remember { mutableStateOf<String?>(null) }
    var resetInput by remember { mutableStateOf("") }

    fun triggerBiometric() {
        if (activity != null && biometricEnabled && canBiometric) {
            AppLockHelper.promptBiometric(
                activity = activity,
                title = strings.unlockTitle,
                subtitle = strings.useBiometricLabel,
                cancelText = strings.cancel,
                onSuccess = onUnlocked,
                onError = { errorMsg = it }
            )
        }
    }

    LaunchedEffect(biometricEnabled, canBiometric) {
        if (biometricEnabled && canBiometric) {
            triggerBiometric()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PxColors.Background)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = PxColors.Surface,
            border = BorderStroke(1.dp, PxColors.Border)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PxCompactLogo()
                Text(
                    text = PxStr.unlockTitle,
                    color = PxColors.TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = username.ifBlank { "PX-Ledger" },
                    color = PxColors.TextMuted,
                    fontSize = 12.5.sp,
                    fontFamily = PxFonts.Mono
                )

                OutlinedTextField(
                    value = pinInput,
                    onValueChange = {
                        pinInput = it.filter { ch -> ch.isDigit() }.take(6)
                        errorMsg = null
                    },
                    label = { Text(PxStr.enterPinHint) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PxColors.Primary,
                        unfocusedBorderColor = PxColors.Border,
                        focusedContainerColor = PxColors.SurfaceElevated,
                        unfocusedContainerColor = PxColors.SurfaceElevated,
                        focusedTextColor = PxColors.TextPrimary,
                        unfocusedTextColor = PxColors.TextPrimary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        color = PxColors.Destructive,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }

                Button(
                    onClick = {
                        if (AppLockHelper.verifyPin(pinInput, pinHash)) {
                            onUnlocked()
                        } else {
                            errorMsg = strings.wrongPinMsg
                        }
                    },
                    enabled = pinInput.length >= 4,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PxColors.Primary,
                        contentColor = PxColors.OnPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(PxStr.signIn, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                }

                if (biometricEnabled && canBiometric) {
                    OutlinedButton(
                        onClick = { triggerBiometric() },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, PxColors.Border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                    ) {
                        Text(PxStr.useBiometricLabel, color = PxColors.TextPrimary, fontSize = 13.sp)
                    }
                }

                TextButton(
                    onClick = {
                        val code = (100000..999999).random().toString()
                        resetCode = code
                        AppLockHelper.openResetPinWa(context, recoveryWaPhone, username, code)
                    }
                ) {
                    Text(PxStr.forgotPinLabel, color = PxColors.TextSecondary, fontSize = 12.5.sp)
                }

                if (resetCode != null) {
                    OutlinedTextField(
                        value = resetInput,
                        onValueChange = { resetInput = it.filter { ch -> ch.isDigit() }.take(6) },
                        label = { Text(PxStr.resetCodeLabel) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            if (resetInput == resetCode) {
                                resetCode = null
                                onResetViaCode(resetInput)
                            } else {
                                errorMsg = strings.wrongPinMsg
                            }
                        },
                        enabled = resetInput.length == 6,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(PxStr.confirmProceed)
                    }
                }
            }
        }
    }
}

@Composable
fun SetupPinDialog(
    initialBiometric: Boolean,
    onDismiss: () -> Unit,
    onSave: (pin: String, biometric: Boolean) -> Unit
) {
    val context = LocalContext.current
    val canBiometric = remember(context) { AppLockHelper.canUseBiometric(context) }
    var pin by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf(initialBiometric && canBiometric) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PxColors.Surface,
        title = { Text(PxStr.appLockTitle, color = PxColors.TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(PxStr.appLockDesc, color = PxColors.TextSecondary, fontSize = 13.sp)
                OutlinedTextField(
                    value = pin,
                    onValueChange = { pin = it.filter { ch -> ch.isDigit() }.take(6) },
                    label = { Text(PxStr.pinLabel) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                if (canBiometric) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(PxStr.biometricLabel, color = PxColors.TextPrimary, fontSize = 12.5.sp, modifier = Modifier.weight(1f))
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(checked = bio, onCheckedChange = { bio = it })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(pin, bio) },
                enabled = pin.length in 4..6,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PxColors.Primary,
                    contentColor = PxColors.OnPrimary
                )
            ) { Text(PxStr.save) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(PxStr.cancel, color = PxColors.TextSecondary) }
        }
    )
}
