package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    fun getAllUsersFlow(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    suspend fun getAllUsers(): List<UserEntity>

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("UPDATE users SET unreadForAdmin = :unread WHERE username = :username")
    suspend fun updateUnreadForAdmin(username: String, unread: Boolean)

    @Query("UPDATE users SET unreadForUser = :unread WHERE username = :username")
    suspend fun updateUnreadForUser(username: String, unread: Boolean)
}

@Dao
interface RequestDao {
    @Query("SELECT * FROM requests WHERE username = :username ORDER BY createdAt DESC")
    fun getRequestsFlowForUser(username: String): Flow<List<RequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequest(request: RequestEntity)
}

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages WHERE username = :username ORDER BY createdAt ASC")
    fun getMessagesFlowForUser(username: String): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE username = :username ORDER BY createdAt ASC")
    suspend fun getMessagesForUser(username: String): List<MessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    @Query("UPDATE messages SET isRead = 1 WHERE username = :username AND sender = :sender")
    suspend fun markMessagesAsRead(username: String, sender: String)

    @Query("SELECT COUNT(*) FROM messages WHERE sender = 'client' AND isRead = 0")
    fun getUnreadCountFlow(): Flow<Int>
}

@Dao
interface AdminPresenceDao {
    @Query("SELECT * FROM admin_presence WHERE id = 1 LIMIT 1")
    fun getAdminPresenceFlow(): Flow<AdminPresenceEntity?>

    @Query("SELECT * FROM admin_presence WHERE id = 1 LIMIT 1")
    suspend fun getAdminPresence(): AdminPresenceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdatePresence(presence: AdminPresenceEntity)
}
