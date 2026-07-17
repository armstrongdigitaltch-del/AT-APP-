package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val username: String,
    val password: String,
    val createdAt: Long = System.currentTimeMillis(),
    val unreadForAdmin: Boolean = false,
    val unreadForUser: Boolean = false
)

@Entity(tableName = "requests")
data class RequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val text: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey val id: String,
    val username: String, // Chat of this client user
    val sender: String,   // "client" or "admin"
    val text: String,
    val createdAt: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

@Entity(tableName = "admin_presence")
data class AdminPresenceEntity(
    @PrimaryKey val id: Int = 1,
    val isOnline: Boolean = true,
    val lastActiveTime: Long = System.currentTimeMillis(),
    val autoResponderEnabled: Boolean = false
)
