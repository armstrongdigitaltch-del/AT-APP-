package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.ArmstrongRepository
import com.example.data.MessageEntity
import com.example.data.RequestEntity
import com.example.data.UserEntity
import com.example.data.AdminPresenceEntity
import android.media.ToneGenerator
import android.media.AudioManager
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    val repository = ArmstrongRepository(database)

    // Current logged-in user state
    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    // Screen State
    private val _currentScreen = MutableStateFlow("auth") // auth, client-home, request, client-chat, admin-dashboard, admin-inbox
    val currentScreen: StateFlow<String> = _currentScreen.asStateFlow()

    // Admin active chat user
    private val _activeAdminChatUser = MutableStateFlow<String?>(null)
    val activeAdminChatUser: StateFlow<String?> = _activeAdminChatUser.asStateFlow()

    // Sound alert generator
    private var toneGenerator: ToneGenerator? = null

    init {
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 80)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        viewModelScope.launch {
            repository.initializePresence()
        }
    }

    fun triggerVibration() {
        try {
            val context = getApplication<Application>()
            val vibrator = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(android.content.Context.VIBRATOR_MANAGER_SERVICE) as? android.os.VibratorManager
                vibratorManager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(android.content.Context.VIBRATOR_SERVICE) as? android.os.Vibrator
            }
            
            vibrator?.let {
                if (it.hasVibrator()) {
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                        it.vibrate(android.os.VibrationEffect.createOneShot(20, android.os.VibrationEffect.DEFAULT_AMPLITUDE))
                    } else {
                        @Suppress("DEPRECATION")
                        it.vibrate(20)
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun playBeep(isHighTone: Boolean = true) {
        try {
            val tone = if (isHighTone) ToneGenerator.TONE_PROP_BEEP else ToneGenerator.TONE_PROP_ACK
            toneGenerator?.startTone(tone, 150)
            triggerVibration()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Auth actions
    fun setScreen(screen: String) {
        _currentScreen.value = screen
        // Mark as read when entering chat
        viewModelScope.launch {
            if (screen == "client-chat") {
                val user = _currentUser.value
                if (user != null) {
                    repository.markMessagesAsRead(user.username, "client")
                }
            }
        }
    }

    fun login(username: String, password: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            if (username == "AT MOC") {
                // Admin login
                val adminUser = UserEntity(username = "AT MOC", password = "", createdAt = 0)
                _currentUser.value = adminUser
                _currentScreen.value = "admin-dashboard"
                playBeep(true)
                onSuccess()
                return@launch
            }

            val user = repository.getUserByUsername(username)
            if (user == null) {
                onError("Identifiant inconnu.")
            } else if (user.password != password) {
                onError("Mot de passe incorrect.")
            } else {
                _currentUser.value = user
                _currentScreen.value = "client-home"
                playBeep(true)
                onSuccess()
            }
        }
    }

    fun register(username: String, password: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            if (username == "AT MOC" || username.lowercase().contains("admin")) {
                onError("Cet identifiant est réservé.")
                return@launch
            }
            if (username.length < 2) {
                onError("L'identifiant doit faire au moins 2 caractères.")
                return@launch
            }
            if (password.length < 4) {
                onError("Le mot de passe doit faire au moins 4 caractères.")
                return@launch
            }

            val existing = repository.getUserByUsername(username)
            if (existing != null) {
                onError("Cet identifiant existe déjà.")
                return@launch
            }

            val newUser = UserEntity(username = username, password = password, createdAt = System.currentTimeMillis())
            repository.insertUser(newUser)
            _currentUser.value = newUser
            _currentScreen.value = "client-home"
            playBeep(true)
            onSuccess()
        }
    }

    fun logout() {
        _currentUser.value = null
        _activeAdminChatUser.value = null
        _currentScreen.value = "auth"
        playBeep(false)
    }

    // Custom requests
    val currentRequests: Flow<List<RequestEntity>> = _currentUser.flatMapLatest { user ->
        if (user != null) {
            repository.getRequestsFlowForUser(user.username)
        } else {
            flowOf(emptyList())
        }
    }

    fun sendRequest(text: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        val user = _currentUser.value
        if (user == null) {
            onError("Session expirée.")
            return
        }
        if (text.trim().isEmpty()) {
            onError("Veuillez saisir votre demande.")
            return
        }
        viewModelScope.launch {
            repository.insertRequest(user.username, text)
            playBeep(true)
            onSuccess()
        }
    }

    // Chat messages reactively
    val currentClientMessages: Flow<List<MessageEntity>> = _currentUser.flatMapLatest { user ->
        if (user != null) {
            repository.getMessagesFlowForUser(user.username).onEach { msgs ->
                // Play notification sound if the last message was sent by admin and is unread
                val lastMsg = msgs.lastOrNull()
                if (lastMsg != null && lastMsg.sender == "admin" && !lastMsg.isRead) {
                    playBeep(true)
                }
            }
        } else {
            flowOf(emptyList())
        }
    }

    // Active Admin Chat Messages Flow
    val currentAdminChatMessages: Flow<List<MessageEntity>> = _activeAdminChatUser.flatMapLatest { user ->
        if (user != null) {
            repository.getMessagesFlowForUser(user).onEach { msgs ->
                // Play notification sound if the last message was sent by client and is unread
                val lastMsg = msgs.lastOrNull()
                if (lastMsg != null && lastMsg.sender == "client" && !lastMsg.isRead) {
                    playBeep(false)
                }
            }
        } else {
            flowOf(emptyList())
        }
    }

    fun sendClientMessage(text: String) {
        val user = _currentUser.value ?: return
        if (text.trim().isEmpty()) return
        viewModelScope.launch {
            repository.sendMessage(user.username, "client", text)
            playBeep(true)
        }
    }

    fun sendAdminMessage(text: String) {
        val targetUser = _activeAdminChatUser.value ?: return
        if (text.trim().isEmpty()) return
        viewModelScope.launch {
            repository.sendMessage(targetUser, "admin", text)
            playBeep(true)
        }
    }

    fun selectAdminChatUser(username: String) {
        _activeAdminChatUser.value = username
        viewModelScope.launch {
            repository.markMessagesAsRead(username, "admin")
        }
    }

    // Admin Status presence
    val adminPresence: StateFlow<AdminPresenceEntity?> = repository.adminPresenceFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun toggleAdminPresence(isOnline: Boolean) {
        viewModelScope.launch {
            repository.setAdminPresence(isOnline)
            playBeep(true)
        }
    }

    // All registered users for the admin list and vault
    val allRegisteredUsers: StateFlow<List<UserEntity>> = repository.allUsersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All user discussions for the admin inbox list
    val allUserDiscussionsFlow: Flow<List<UserEntity>> = repository.allUsersFlow.map { users ->
        // We only want users who have sent/received at least one message
        users.filter { user ->
            // Let's check if they have messages (we can query or use a simple flag in userDao like unread counts,
            // or just list everyone and if they have requests/messages, display them)
            // To be accurate and performant, let's show all clients in the Inbox, sorted by createdAt.
            // This is exactly like the HTML app!
            true
        }
    }

    // Global Admin unread messages count
    val unreadAdminMessagesCount: StateFlow<Int> = repository.unreadCountFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // Reactive flow for client side unread message indicator
    val hasClientUnread: StateFlow<Boolean> = _currentUser.flatMapLatest { user ->
        if (user != null) {
            repository.getMessagesFlowForUser(user.username).map { msgs ->
                msgs.any { it.sender == "admin" && !it.isRead }
            }
        } else {
            flowOf(false)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    override fun onCleared() {
        super.onCleared()
        try {
            toneGenerator?.release()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
