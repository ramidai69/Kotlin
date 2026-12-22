package com.cbe.cbebirrtransfer.kotlin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cbe.cbebirrtransfer.kotlin.data.AppLanguage
import com.cbe.cbebirrtransfer.kotlin.data.I18n
import com.cbe.cbebirrtransfer.kotlin.ui.components.CbeBrandLogo
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbeCard
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbeGold
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbeInk
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbeMuted
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbePurple
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbePurpleBorder
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbePurpleBright
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbePurpleDark
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbePurpleSoft
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbeRed
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbeSurface

@Composable
fun PinEntryScreen(
    userName: String,
    phoneNumber: String,
    language: AppLanguage,
    onVerifyPin: (String) -> Boolean,
    onAuthenticated: () -> Unit,
    onSwitchAccount: () -> Unit,
) {
    var enteredPin by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf("") }

    LaunchedEffect(enteredPin) {
        if (enteredPin.length == 4) {
            if (onVerifyPin(enteredPin)) {
                errorText = ""
                onAuthenticated()
            } else {
                errorText = I18n.t(language, "Incorrect PIN. Try again.", "የተሳሳተ ፒን። እንደገና ይሞክሩ።")
                enteredPin = ""
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CbeSurface),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(CbePurpleDark, CbePurple, CbePurpleBright))
                )
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 24.dp, vertical = 26.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CbeBrandLogo(size = 72.dp)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = userName.ifBlank { "CBEBirr Customer" },
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
                if (phoneNumber.isNotBlank()) {
                    Text(
                        text = phoneNumber,
                        color = CbeGold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 28.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = CbePurple, modifier = Modifier.size(18.dp))
                    Text(
                        text = "  " + I18n.t(language, "Enter your 4-digit PIN", "ባለ 4 አሃዝ ፒንዎን ያስገቡ"),
                        color = CbeInk,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    repeat(4) { idx ->
                        val filled = idx < enteredPin.length
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(if (filled) CbePurple else Color.Transparent)
                                .border(2.dp, if (filled) CbePurple else CbePurpleBorder, CircleShape),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                if (errorText.isNotEmpty()) {
                    Text(text = errorText, color = CbeRed, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                } else {
                    Text(
                        text = I18n.t(language, "Switch Account", "ሌላ መለያ ይጠቀሙ"),
                        color = CbePurple,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.clickable(onClick = onSwitchAccount),
                    )
                }
            }

            // Numeric Keypad
            val keys = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("", "0", "DEL"),
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                keys.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        row.forEach { key ->
                            if (key.isEmpty()) {
                                Spacer(modifier = Modifier.size(72.dp))
                            } else {
                                Surface(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            if (key == "DEL") {
                                                if (enteredPin.isNotEmpty()) {
                                                    enteredPin = enteredPin.dropLast(1)
                                                }
                                            } else if (enteredPin.length < 4) {
                                                enteredPin += key
                                            }
                                        },
                                    shape = CircleShape,
                                    color = if (key == "DEL") CbePurpleSoft else CbeCard,
                                    shadowElevation = if (key == "DEL") 0.dp else 2.dp,
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (key == "DEL") {
                                            Icon(
                                                imageVector = Icons.Rounded.Backspace,
                                                contentDescription = "Delete",
                                                tint = CbePurple,
                                                modifier = Modifier.size(24.dp),
                                            )
                                        } else {
                                            Text(
                                                text = key,
                                                color = CbeInk,
                                                fontSize = 24.sp,
                                                fontWeight = FontWeight.SemiBold,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = I18n.t(language, "Default PIN: 1234", "ነባሪ ፒን፡ 1234"),
                    color = CbeMuted,
                    fontSize = 11.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )
            }
        }
    }
}
