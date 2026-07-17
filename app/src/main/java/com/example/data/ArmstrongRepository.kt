package com.example.data

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.UUID
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import com.google.android.gms.tasks.Task

class ArmstrongRepository(private val database: AppDatabase) {
    private val userDao = database.userDao()
    private val requestDao = database.requestDao()
    private val messageDao = database.messageDao()
    private val adminPresenceDao = database.adminPresenceDao()

    private fun isFirebaseReady(): Boolean {
        return try {
            val app = com.google.firebase.FirebaseApp.getInstance()
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun getFirestore(): FirebaseFirestore? {
        return if (isFirebaseReady()) {
            try {
                FirebaseFirestore.getInstance()
            } catch (e: Exception) {
                null
            }
        } else {
            null
        }
    }

    // Helper to suspend and wait for an Android Task
    private suspend fun <T> Task<T>.awaitTask(): T = suspendCancellableCoroutine { continuation ->
        addOnCompleteListener { task ->
            if (task.isSuccessful) {
                continuation.resume(task.result)
            } else {
                continuation.resumeWithException(task.exception ?: RuntimeException("Task failed"))
            }
        }
    }

    // Users
    val allUsersFlow: Flow<List<UserEntity>>
        get() {
            val firestore = getFirestore()
            if (firestore != null) {
                return callbackFlow {
                    val registration = firestore.collection("users")
                        .addSnapshotListener { snapshot, error ->
                            if (snapshot != null) {
                                val users = snapshot.documents.mapNotNull { doc ->
                                    try {
                                        UserEntity(
                                            username = doc.id,
                                            password = doc.getString("password") ?: "",
                                            createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis(),
                                            unreadForAdmin = doc.getBoolean("unreadForAdmin") ?: false,
                                            unreadForUser = doc.getBoolean("unreadForUser") ?: false
                                        )
                                    } catch (e: Exception) {
                                        null
                                    }
                                }.sortedByDescending { it.createdAt }
                                trySend(users)
                            }
                        }
                    awaitClose { registration.remove() }
                }
            } else {
                return userDao.getAllUsersFlow()
            }
        }
    
    suspend fun getUserByUsername(username: String): UserEntity? {
        val firestore = getFirestore()
        if (firestore != null) {
            return try {
                val doc = firestore.collection("users").document(username).get().awaitTask()
                if (doc.exists()) {
                    UserEntity(
                        username = doc.id,
                        password = doc.getString("password") ?: "",
                        createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis(),
                        unreadForAdmin = doc.getBoolean("unreadForAdmin") ?: false,
                        unreadForUser = doc.getBoolean("unreadForUser") ?: false
                    )
                } else {
                    null
                }
            } catch (e: Exception) {
                userDao.getUserByUsername(username)
            }
        } else {
            return userDao.getUserByUsername(username)
        }
    }

    suspend fun insertUser(user: UserEntity) {
        userDao.insertUser(user)
        val firestore = getFirestore()
        if (firestore != null) {
            val data = hashMapOf(
                "password" to user.password,
                "createdAt" to user.createdAt,
                "unreadForAdmin" to user.unreadForAdmin,
                "unreadForUser" to user.unreadForUser
            )
            try {
                firestore.collection("users").document(user.username).set(data).awaitTask()
            } catch (e: Exception) {
                // Ignore or log
            }
        }
    }

    suspend fun updateUser(user: UserEntity) {
        userDao.updateUser(user)
        val firestore = getFirestore()
        if (firestore != null) {
            val data = hashMapOf(
                "password" to user.password,
                "createdAt" to user.createdAt,
                "unreadForAdmin" to user.unreadForAdmin,
                "unreadForUser" to user.unreadForUser
            )
            try {
                firestore.collection("users").document(user.username).set(data).awaitTask()
            } catch (e: Exception) {
                // Ignore or log
            }
        }
    }

    suspend fun updateUnreadForAdmin(username: String, unread: Boolean) {
        userDao.updateUnreadForAdmin(username, unread)
        val firestore = getFirestore()
        if (firestore != null) {
            try {
                firestore.collection("users").document(username).update("unreadForAdmin", unread).awaitTask()
            } catch (e: Exception) {
                // Fallback handled
            }
        }
    }

    suspend fun updateUnreadForUser(username: String, unread: Boolean) {
        userDao.updateUnreadForUser(username, unread)
        val firestore = getFirestore()
        if (firestore != null) {
            try {
                firestore.collection("users").document(username).update("unreadForUser", unread).awaitTask()
            } catch (e: Exception) {
                // Fallback handled
            }
        }
    }

    // Requests
    fun getRequestsFlowForUser(username: String): Flow<List<RequestEntity>> {
        return requestDao.getRequestsFlowForUser(username)
    }

    suspend fun insertRequest(username: String, text: String) {
        requestDao.insertRequest(RequestEntity(username = username, text = text))
    }

    // Messages with Firestore integration
    fun getMessagesFlowForUser(username: String): Flow<List<MessageEntity>> {
        val firestore = getFirestore()
        if (firestore != null) {
            return callbackFlow {
                val listenerRegistration = firestore.collection("messages")
                    .whereEqualTo("username", username)
                    .addSnapshotListener { snapshot, error ->
                        if (snapshot != null) {
                            val messages = snapshot.documents.mapNotNull { doc ->
                                try {
                                    MessageEntity(
                                        id = doc.id,
                                        username = doc.getString("username") ?: "",
                                        sender = doc.getString("sender") ?: "client",
                                        text = doc.getString("text") ?: "",
                                        createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis(),
                                        isRead = doc.getBoolean("isRead") ?: false
                                    )
                                } catch (e: Exception) {
                                    null
                                }
                            }.sortedBy { it.createdAt }
                            trySend(messages)
                        }
                    }
                awaitClose { listenerRegistration.remove() }
            }
        } else {
            return messageDao.getMessagesFlowForUser(username)
        }
    }

    suspend fun sendMessage(username: String, sender: String, text: String): MessageEntity {
        val id = "msg_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        val message = MessageEntity(
            id = id,
            username = username,
            sender = sender,
            text = text,
            createdAt = System.currentTimeMillis(),
            isRead = sender == "admin"
        )
        messageDao.insertMessage(message)

        val firestore = getFirestore()
        if (firestore != null) {
            val data = hashMapOf(
                "username" to message.username,
                "sender" to message.sender,
                "text" to message.text,
                "createdAt" to message.createdAt,
                "isRead" to message.isRead
            )
            try {
                firestore.collection("messages").document(id).set(data).awaitTask()
            } catch (e: Exception) {
                // Fallback
            }
        }

        if (sender == "client") {
            // Update client unread for admin
            updateUnreadForAdmin(username, true)
            
            // Auto reply if admin is offline
            val presence = getAdminPresence()
            if (presence != null && !presence.isOnline) {
                val autoId = "msg_${System.currentTimeMillis() + 1}_auto_${UUID.randomUUID().toString().take(6)}"
                val autoReply = MessageEntity(
                    id = autoId,
                    username = username,
                    sender = "admin",
                    text = "👋 Bonjour et merci d'avoir contacté Armstrong Tech Digital.\n\nVotre message a bien été reçu.\n\nNous vous répondrons dès notre retour.\n\nMerci pour votre confiance.",
                    createdAt = System.currentTimeMillis() + 500,
                    isRead = false
                )
                messageDao.insertMessage(autoReply)
                if (firestore != null) {
                    val autoData = hashMapOf(
                        "username" to autoReply.username,
                        "sender" to autoReply.sender,
                        "text" to autoReply.text,
                        "createdAt" to autoReply.createdAt,
                        "isRead" to autoReply.isRead
                    )
                    try {
                        firestore.collection("messages").document(autoId).set(autoData).awaitTask()
                    } catch (e: Exception) {
                        // Fallback
                    }
                }
                updateUnreadForUser(username, true)
            }
        } else if (sender == "admin") {
            updateUnreadForUser(username, true)
        }
        
        return message
    }

    suspend fun markMessagesAsRead(username: String, viewer: String) {
        if (viewer == "admin") {
            messageDao.markMessagesAsRead(username, "client")
            updateUnreadForAdmin(username, false)
            
            val firestore = getFirestore()
            if (firestore != null) {
                try {
                    val snapshot = firestore.collection("messages")
                        .whereEqualTo("username", username)
                        .whereEqualTo("sender", "client")
                        .whereEqualTo("isRead", false)
                        .get().awaitTask()
                    for (doc in snapshot.documents) {
                        firestore.collection("messages").document(doc.id).update("isRead", true)
                    }
                } catch (e: Exception) {
                    // Ignore
                }
            }
        } else {
            messageDao.markMessagesAsRead(username, "admin")
            updateUnreadForUser(username, false)
            
            val firestore = getFirestore()
            if (firestore != null) {
                try {
                    val snapshot = firestore.collection("messages")
                        .whereEqualTo("username", username)
                        .whereEqualTo("sender", "admin")
                        .whereEqualTo("isRead", false)
                        .get().awaitTask()
                    for (doc in snapshot.documents) {
                        firestore.collection("messages").document(doc.id).update("isRead", true)
                    }
                } catch (e: Exception) {
                    // Ignore
                }
            }
        }
    }

    // Unread count flow for Admin badge
    val unreadCountFlow: Flow<Int>
        get() {
            val firestore = getFirestore()
            if (firestore != null) {
                return callbackFlow {
                    val registration = firestore.collection("messages")
                        .whereEqualTo("sender", "client")
                        .whereEqualTo("isRead", false)
                        .addSnapshotListener { snapshot, error ->
                            if (snapshot != null) {
                                trySend(snapshot.size())
                            } else {
                                trySend(0)
                            }
                        }
                    awaitClose { registration.remove() }
                }
            } else {
                return messageDao.getUnreadCountFlow()
            }
        }

    // Presence in Firestore with Local Room cache fallback
    val adminPresenceFlow: Flow<AdminPresenceEntity?>
        get() {
            val firestore = getFirestore()
            if (firestore != null) {
                return callbackFlow {
                    val registration = firestore.collection("presence").document("admin")
                        .addSnapshotListener { snapshot, error ->
                            if (snapshot != null && snapshot.exists()) {
                                val entity = AdminPresenceEntity(
                                    id = 1,
                                    isOnline = snapshot.getBoolean("isOnline") ?: true,
                                    lastActiveTime = snapshot.getLong("lastActiveTime") ?: System.currentTimeMillis(),
                                    autoResponderEnabled = snapshot.getBoolean("autoResponderEnabled") ?: false
                                )
                                trySend(entity)
                            } else {
                                trySend(AdminPresenceEntity(id = 1, isOnline = true, lastActiveTime = System.currentTimeMillis()))
                            }
                        }
                    awaitClose { registration.remove() }
                }
            } else {
                return adminPresenceDao.getAdminPresenceFlow()
            }
        }

    suspend fun getAdminPresence(): AdminPresenceEntity? {
        val firestore = getFirestore()
        if (firestore != null) {
            return try {
                val doc = firestore.collection("presence").document("admin").get().awaitTask()
                if (doc.exists()) {
                    AdminPresenceEntity(
                        id = 1,
                        isOnline = doc.getBoolean("isOnline") ?: true,
                        lastActiveTime = doc.getLong("lastActiveTime") ?: System.currentTimeMillis(),
                        autoResponderEnabled = doc.getBoolean("autoResponderEnabled") ?: false
                    )
                } else {
                    AdminPresenceEntity(id = 1, isOnline = true, lastActiveTime = System.currentTimeMillis())
                }
            } catch (e: Exception) {
                adminPresenceDao.getAdminPresence()
            }
        } else {
            return adminPresenceDao.getAdminPresence()
        }
    }

    suspend fun setAdminPresence(isOnline: Boolean) {
        val newPresence = AdminPresenceEntity(
            id = 1,
            isOnline = isOnline,
            lastActiveTime = System.currentTimeMillis(),
            autoResponderEnabled = !isOnline
        )
        adminPresenceDao.insertOrUpdatePresence(newPresence)
        
        val firestore = getFirestore()
        if (firestore != null) {
            val data = hashMapOf(
                "isOnline" to newPresence.isOnline,
                "lastActiveTime" to newPresence.lastActiveTime,
                "autoResponderEnabled" to newPresence.autoResponderEnabled
            )
            try {
                firestore.collection("presence").document("admin").set(data).awaitTask()
            } catch (e: Exception) {
                // Ignore
            }
        }
    }

    suspend fun initializePresence() {
        val existing = adminPresenceDao.getAdminPresence()
        if (existing == null) {
            adminPresenceDao.insertOrUpdatePresence(
                AdminPresenceEntity(
                    id = 1,
                    isOnline = true,
                    lastActiveTime = System.currentTimeMillis(),
                    autoResponderEnabled = false
                )
            )
        }
        val firestore = getFirestore()
        if (firestore != null) {
            try {
                val doc = firestore.collection("presence").document("admin").get().awaitTask()
                if (!doc.exists()) {
                    val data = hashMapOf(
                        "isOnline" to true,
                        "lastActiveTime" to System.currentTimeMillis(),
                        "autoResponderEnabled" to false
                    )
                    firestore.collection("presence").document("admin").set(data).awaitTask()
                }
            } catch (e: Exception) {
                // Ignore
            }
        }
    }
}
