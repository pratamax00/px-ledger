package com.pratamax.pxledger.ui.screens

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pratamax.pxledger.ui.components.PxSplashLogo
import com.pratamax.pxledger.ui.theme.PxColors
import com.pratamax.pxledger.ui.theme.PxFonts
import com.pratamax.pxledger.ui.theme.PxStr

@Composable
fun LoginScreen(
    serverUrl: String,
    isLoading: Boolean,
    errorText: String?,
    onSubmit: (username: String, password: String) -> Unit
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = PxColors.Primary,
        unfocusedBorderColor = PxColors.Border,
        focusedTextColor = PxColors.TextPrimary,
        unfocusedTextColor = PxColors.TextPrimary,
        focusedLabelColor = PxColors.TextSecondary,
        unfocusedLabelColor = PxColors.TextMuted,
        cursorColor = PxColors.Primary
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PxColors.Background)
            .imePadding()
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PxSplashLogo()
            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = PxStr.loginTitle,
                color = PxColors.TextPrimary,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = PxStr.loginSubtitle,
                color = PxColors.TextSecondary,
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = PxColors.Surface,
                border = BorderStroke(1.dp, PxColors.Border)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = PxStr.serverLabel,
                        color = PxColors.TextMuted,
                        fontSize = 12.sp
                    )
                    Text(
                        text = serverUrl.removePrefix("https://"),
                        color = PxColors.RunningGreen,
                        fontSize = 12.5.sp,
                        fontFamily = PxFonts.Mono,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text(PxStr.usernameLabel) },
                singleLine = true,
                enabled = !isLoading,
                colors = fieldColors,
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text(PxStr.passwordLabel) },
                singleLine = true,
                enabled = !isLoading,
                colors = fieldColors,
                shape = RoundedCornerShape(12.dp),
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (username.isNotBlank() && password.isNotBlank() && !isLoading) {
                            onSubmit(username, password)
                        }
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            )

            if (!errorText.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = errorText,
                    color = PxColors.Destructive,
                    fontSize = 12.5.sp,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = { onSubmit(username, password) },
                enabled = !isLoading && username.isNotBlank() && password.isNotBlank(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PxColors.Primary,
                    contentColor = PxColors.OnPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = PxColors.OnPrimary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(PxStr.signingIn, fontWeight = FontWeight.SemiBold)
                } else {
                    Text(PxStr.signIn, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                }
            }
        }
    }
}