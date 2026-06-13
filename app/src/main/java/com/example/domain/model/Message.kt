package com.example.domain.model

import java.util.UUID

enum class MessageStatus {
    DRAFT,
    ENQUEUED,
    SENT,
    DELIVERED,
    READ,
    FAILED
}

enum class MessageType {
    TEXT,
    IMAGE,
    VIDEO,
    AUDIO,
    DOCUMENT
}

data class Message(
    val id: String = UUID.randomUUID().toString(),
    val senderId: String,
    val receiverId: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val status: MessageStatus = MessageStatus.DRAFT,
    val type: MessageType = MessageType.TEXT,
    val mediaUrl: String? = null,
    val localFilePath: String? = null,
    val isEncrypted: Boolean = true
)
