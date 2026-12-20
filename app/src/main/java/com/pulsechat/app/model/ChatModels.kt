package com.pulsechat.app.model

enum class MessagePriority(val labelAr: String) {
    NORMAL("عادي"),
    URGENT("عاجل"),
    CONTEXT("سياق")
}

data class ChatMessage(
    val id: String,
    val sender: String,
    val text: String,
    val isMe: Boolean,
    val priority: MessagePriority = MessagePriority.NORMAL,
    val ttlSeconds: Int? = null,
    val timestamp: String = "الآن"
)

data class ChatRoom(
    val id: String,
    val title: String,
    val subtitle: String,
    val isEphemeral: Boolean,
    val focusMuted: Boolean = false,
    val messages: List<ChatMessage>
)
