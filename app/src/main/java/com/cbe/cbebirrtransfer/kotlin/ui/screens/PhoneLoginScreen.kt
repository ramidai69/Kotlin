package com.cbe.cbebirrtransfer.kotlin.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cbe.cbebirrtransfer.kotlin.data.AppLanguage
import com.cbe.cbebirrtransfer.kotlin.data.I18n
import com.cbe.cbebirrtransfer.kotlin.ui.components.CbeBrandLogo
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbeCard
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
fun PhoneLoginScreen(
    initialPhone: String,
    initialName: String,
    language: AppLanguage,
    onToggleLanguage: (AppLanguage) -> Unit,
    onContinue: (phone: String, name: String) -> Unit,
) {
    var phone by remember { mutableStateOf(initialPhone) }
    var name by remember { mutableStateOf(if (initialName == "CBEBirr Customer") "" else initialName) }
    var error by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CbeSurface)
            .verticalScroll(rememberScrollState()),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(CbePurpleDark, CbePurple, CbePurpleBright))
                )
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 24.dp, vertical = 28.dp),
        ) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White.copy(alpha = 0.2f))
                    .clickable {
                        onToggleLanguage(if (language == AppLanguage.EN) AppLanguage.AM else AppLanguage.EN)
                    }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.Language, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (language == AppLanguage.EN) "አማርኛ" else "English",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                CbeBrandLogo(size = 82.dp)
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = I18n.t(language, "Welcome to CBEBirr Plus", "እንኳን ወደ ሲቢኢ ብር ፕላስ በደህና መጡ"),
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = I18n.t(language, "The Bank You Can Always Rely On!", "ሁልጊዜ የሚታመኑበት ባንክ!"),
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 13.sp,
                )
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 22.dp),
            shape = RoundedCornerShape(18.dp),
            color = CbeCard,
            shadowElevation = 4.dp,
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = I18n.t(language, "Sign In with Phone Number", "በስልክ ቁጥርዎ ይግቡ"),
                    color = CbeInk,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = I18n.t(
                        language,
                        "Enter your mobile number and account name to continue.",
                        "ለመቀጠል ስልክ ቁጥርዎን እና ስምዎን ያስገቡ።",
                    ),
                    color = CbeMuted,
                    fontSize = 13.sp,
                )

                Spacer(modifier = Modifier.height(18.dp))

                OutlinedTextField(
                    value = phone,
                    onValueChange = {
                        phone = it.filter { ch -> ch.isDigit() || ch == '+' }.take(13)
                        error = ""
                    },
                    label = { Text(I18n.t(language, "Phone Number", "ስልክ ቁጥር")) },
                    placeholder = { Text("09XXXXXXXX") },
                    leadingIcon = {
                        Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = CbePurple)
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CbePurple,
                        unfocusedBorderColor = CbePurpleBorder,
                        focusedLabelColor = CbePurple,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(40) },
                    label = { Text(I18n.t(language, "Full Name (Optional)", "ሙሉ ስም (አማራጭ)")) },
                    placeholder = { Text(I18n.t(language, "Your display name", "ስምዎ")) },
                    leadingIcon = {
                        Icon(Icons.Rounded.Person, contentDescription = null, tint = CbePurple)
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CbePurple,
                        unfocusedBorderColor = CbePurpleBorder,
                        focusedLabelColor = CbePurple,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )

                if (error.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = error, color = CbeRed, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }

                Spacer(modifier = Modifier.height(22.dp))

                Button(
                    onClick = {
                        val digits = phone.filter { it.isDigit() }
                        if (digits.length < 9) {
                            error = I18n.t(language, "Please enter a valid Ethiopian phone number", "እባክዎ ትክክለኛ ስልክ ቁጥር ያስገቡ")
                        } else {
                            onContinue(phone, name.ifBlank { "CBEBirr Customer" })
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CbePurple),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                ) {
                    Text(
                        text = I18n.t(language, "Continue", "ቀጥል"),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = CbePurpleSoft,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = I18n.t(language, "Default PIN: 1234 (changeable in Others)", "ነባሪ ፒን፡ 1234 (በሌሎች ውስጥ መቀየር ይቻላል)"),
                            color = CbePurpleDark,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }
        }
    }
}
