package com.cbe.cbebirrtransfer.kotlin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cbe.cbebirrtransfer.kotlin.data.AppLanguage
import com.cbe.cbebirrtransfer.kotlin.data.I18n
import com.cbe.cbebirrtransfer.kotlin.data.SmsItem
import com.cbe.cbebirrtransfer.kotlin.ui.components.CbeHeaderBar
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbeCard
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbeInk
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbeMuted
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbePurple
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbePurpleDark
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbePurpleSoft
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbeSurface

@Composable
fun MessagesScreen(
    messages: List<SmsItem>,
    language: AppLanguage,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
) {
    var activeConversationId by remember { mutableStateOf<String?>(null) }

    val threads = remember(messages) {
        messages.groupBy { it.conversationId.ifBlank { it.sender.ifBlank { "CBEBirr" } } }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CbeSurface),
    ) {
        CbeHeaderBar(
            title = if (activeConversationId == null) {
                I18n.t(language, "Messages", "መልዕክቶች")
            } else {
                threads[activeConversationId]?.firstOrNull()?.senderName ?: activeConversationId.orEmpty()
            },
            subtitle = if (activeConversationId == null) {
                "${threads.size} ${I18n.t(language, "conversations", "ውይይቶች")}"
            } else {
                null
            },
            onBack = {
                if (activeConversationId != null) activeConversationId = null else onBack()
            },
            actions = {
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh", tint = Color.White)
                }
            },
        )

        if (activeConversationId != null) {
            val threadMsgs = threads[activeConversationId].orEmpty()
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(threadMsgs, key = { it.id.ifBlank { it.hashCode().toString() } }) { msg ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.isOutgoing) Arrangement.End else Arrangement.Start,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (msg.isOutgoing) CbePurple else CbeCard,
                            shadowElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth(0.86f),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = msg.text,
                                    color = if (msg.isOutgoing) Color.White else CbeInk,
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "${msg.date} ${msg.timestamp}".trim(),
                                    color = if (msg.isOutgoing) Color.White.copy(alpha = 0.78f) else CbeMuted,
                                    fontSize = 10.sp,
                                )
                            }
                        }
                    }
                }
            }
        } else if (threads.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(CbePurpleSoft),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Sms, contentDescription = null, tint = CbePurple, modifier = Modifier.size(30.dp))
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = I18n.t(language, "No messages yet", "ምንም መልዕክት የለም"),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = CbeInk,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = I18n.t(
                            language,
                            "Bank alerts synced from the server will appear here.",
                            "ከሰርቨር የሚመጡ የባንክ መልዕክቶች እዚህ ይታያሉ።",
                        ),
                        fontSize = 13.sp,
                        color = CbeMuted,
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(threads.entries.toList(), key = { it.key }) { (convId, list) ->
                    val latest = list.last()
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CbeCard,
                        shadowElevation = 1.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { activeConversationId = convId },
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(CbePurpleSoft),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = latest.senderName.take(2).uppercase(),
                                    color = CbePurpleDark,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = latest.senderName.ifBlank { latest.sender },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = CbeInk,
                                    )
                                    Text(
                                        text = latest.timestamp.ifBlank { latest.date },
                                        fontSize = 11.sp,
                                        color = CbeMuted,
                                    )
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = latest.text,
                                    fontSize = 12.sp,
                                    color = CbeMuted,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
