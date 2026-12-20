package com.pulsechat.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pulsechat.app.model.ChatMessage
import com.pulsechat.app.model.ChatRoom
import com.pulsechat.app.model.MessagePriority

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PulseChatApp(
    rooms: List<ChatRoom>,
    selectedRoomId: String,
    onSelectRoom: (String) -> Unit,
    onToggleFocus: (String) -> Unit,
    onSendMessage: (String, MessagePriority) -> Unit
) {
    val activeRoom = rooms.firstOrNull { it.id == selectedRoomId } ?: rooms.first()
    var showRoomList by remember { mutableStateOf(true) }
    var draftText by remember { mutableStateOf("") }
    var selectedPriority by remember { mutableStateOf(MessagePriority.NORMAL) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (showRoomList) "PulseChat" else activeRoom.title,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (showRoomList) "مراسلة سريعة بوضع التركيز والغرف المؤقتة" else activeRoom.subtitle,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                },
                actions = {
                    if (!showRoomList) {
                        TextButton(onClick = { onToggleFocus(activeRoom.id) }) {
                            Text(if (activeRoom.focusMuted) "إلغاء التركيز" else "وضع التركيز")
                        }
                        TextButton(onClick = { showRoomList = true }) {
                            Text("الغرف")
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (showRoomList) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(rooms, key = { it.id }) { room ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelectRoom(room.id)
                                showRoomList = false
                            }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(room.title, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = if (room.isEphemeral) "مؤقتة" else "دائمة",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(room.subtitle, style = MaterialTheme.typography.bodySmall)
                            if (room.focusMuted) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "وضع التركيز مفعّل (العاجل فقط)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
                item {
                    Text(
                        text = "تطوير: خضر أبو صالحه\nmankhader@gmail.com",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }
        } else {
            val visibleMessages = if (activeRoom.focusMuted) {
                activeRoom.messages.filter { it.priority == MessagePriority.URGENT || it.isMe }
            } else {
                activeRoom.messages
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 12.dp)
                ) {
                    items(visibleMessages, key = { it.id }) { msg ->
                        MessageBubble(msg)
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MessagePriority.entries.forEach { priority ->
                        FilterChip(
                            selected = selectedPriority == priority,
                            onClick = { selectedPriority = priority },
                            label = { Text(priority.labelAr) }
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = draftText,
                        onValueChange = { draftText = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("اكتب رسالة...") },
                        singleLine = true
                    )
                    Button(
                        onClick = {
                            onSendMessage(draftText, selectedPriority)
                            draftText = ""
                        }
                    ) {
                        Text("إرسال")
                    }
                }
            }
        }
    }
}

@Composable
private fun MessageBubble(msg: ChatMessage) {
    val alignment = if (msg.isMe) Alignment.End else Alignment.Start
    val bubbleColor = if (msg.isMe) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }

    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = alignment) {
        Box(
            modifier = Modifier
                .widthIn(max = 300.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(bubbleColor)
                .padding(12.dp)
        ) {
            Column {
                Text(
                    text = "${msg.sender} • ${msg.priority.labelAr}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(msg.text, style = MaterialTheme.typography.bodyMedium)
                msg.ttlSeconds?.let { ttl ->
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "عمر الرسالة: ${ttl / 60} دقيقة",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}
