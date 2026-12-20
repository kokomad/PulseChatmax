package com.pulsechat.app.state

import androidx.lifecycle.ViewModel
import com.pulsechat.app.model.ChatMessage
import com.pulsechat.app.model.ChatRoom
import com.pulsechat.app.model.MessagePriority
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

class ChatViewModel : ViewModel() {

    private val _rooms = MutableStateFlow(
        listOf(
            ChatRoom(
                id = "room_1",
                title = "فريق الإطلاق السريع",
                subtitle = "غرفة مؤقتة • تنتهي خلال 24 ساعة",
                isEphemeral = true,
                messages = listOf(
                    ChatMessage("1", "سارة", "هل راجعنا شاشة الدفع؟", false, MessagePriority.CONTEXT, 3600, "09:10"),
                    ChatMessage("2", "أنت", "نعم، بقي اختبار الربط الخلفي فقط.", true, MessagePriority.NORMAL, 3600, "09:12")
                )
            ),
            ChatRoom(
                id = "room_2",
                title = "طارق — تنسيق المشروع",
                subtitle = "يدعم رسائل عاجلة تتجاوز وضع التركيز",
                isEphemeral = false,
                messages = listOf(
                    ChatMessage("3", "طارق", "أرسلت لك ملف التصميم الجديد.", false, MessagePriority.URGENT, null, "أمس")
                )
            )
        )
    )
    val rooms: StateFlow<List<ChatRoom>> = _rooms.asStateFlow()

    private val _selectedRoomId = MutableStateFlow("room_1")
    val selectedRoomId: StateFlow<String> = _selectedRoomId.asStateFlow()

    fun selectRoom(roomId: String) {
        _selectedRoomId.value = roomId
    }

    fun toggleFocusMode(roomId: String) {
        _rooms.update { list ->
            list.map { room ->
                if (room.id == roomId) room.copy(focusMuted = !room.focusMuted) else room
            }
        }
    }

    fun sendMessage(text: String, priority: MessagePriority) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return

        val roomId = _selectedRoomId.value
        val newMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            sender = "أنت",
            text = trimmed,
            isMe = true,
            priority = priority,
            ttlSeconds = if (priority == MessagePriority.CONTEXT) 600 else null
        )

        _rooms.update { list ->
            list.map { room ->
                if (room.id == roomId) room.copy(messages = room.messages + newMsg) else room
            }
        }
    }
}
