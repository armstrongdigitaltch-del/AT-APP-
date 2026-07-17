package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MessageEntity
import com.example.data.RequestEntity
import com.example.data.UserEntity
import com.example.ui.MainViewModel
import com.example.ui.theme.AppleBlue
import com.example.ui.theme.DarkBg
import com.example.ui.theme.DarkSecondaryBg
import com.example.ui.theme.MutedText
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.TextWhite
import com.example.ui.theme.AccentPink
import com.example.ui.theme.BorderLine
import androidx.compose.animation.core.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Custom glass style modifier representing "Liquid Glass" theme of iOS 26
fun Modifier.liquidGlass(
    cornerRadius: Dp = 24.dp,
    borderWidth: Dp = 1.dp,
    glowColor: Color = Color(0x00, 0xD4, 0xFF),
    glowAlpha: Float = 0.12f
) = this
    .background(
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0x14, 0xFF, 0xFF, 0xFF), // 8% white gloss
                Color(0x05, 0xFF, 0xFF, 0xFF)  // 2% white reflection
            ),
            start = Offset(0f, 0f),
            end = Offset.Infinite
        ),
        shape = RoundedCornerShape(cornerRadius)
    )
    .border(
        width = borderWidth,
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0x3B, 0xFF, 0xFF, 0xFF), // Translucent white reflection top-left
                Color(0x10, 0xFF, 0xFF, 0xFF), // Fading border sides
                Color(0x22, 0x00, 0xD4, 0xFF)  // Soft neon blue accent bottom-right
            ),
            start = Offset(0f, 0f),
            end = Offset.Infinite
        ),
        shape = RoundedCornerShape(cornerRadius)
    )
    .drawBehind {
        // Draw elegant glowing background aura/halo
        if (glowAlpha > 0f) {
            drawRoundRect(
                color = glowColor.copy(alpha = glowAlpha * 0.45f),
                size = size,
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
            )
        }
        
        // Liquid glass highlight: soft gradient on the top half
        val halfHeight = size.height / 2
        if (halfHeight > 0f) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0x1E, 0xFF, 0xFF, 0xFF),
                        Color(0x00, 0xFF, 0xFF, 0xFF)
                    ),
                    startY = 0f,
                    endY = halfHeight
                ),
                size = size.copy(height = halfHeight)
            )
        }
    }

// ------------------------------------------------------------
// PULSING ONLINE INDICATOR (VisionOS Inspired)
// ------------------------------------------------------------
@Composable
fun PulsingOnlineIndicator(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "ping")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 2.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scale"
    )
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "alpha"
    )

    Box(
        modifier = modifier.size(10.dp),
        contentAlignment = Alignment.Center
    ) {
        // Pulse background ring
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawCircle(
                        color = Color(0xFF00FF66).copy(alpha = alpha),
                        radius = (size.minDimension / 2f) * scale
                    )
                }
        )
        // Stable core dot
        Box(
            modifier = Modifier
                .size(7.dp)
                .background(Color(0xFF00FF66), CircleShape)
                .border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape)
        )
    }
}

// ------------------------------------------------------------
// PREMIUM LOGO WITH LIQUID GLASS IN SURIMPRESSION
// ------------------------------------------------------------
@Composable
fun PremiumHeaderLogo(
    modifier: Modifier = Modifier,
    size: Dp = 38.dp,
    cornerRadius: Dp = 11.dp,
    glowColor: Color = NeonBlue
) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(cornerRadius),
                clip = false,
                ambientColor = glowColor,
                spotColor = glowColor
            ),
        contentAlignment = Alignment.Center
    ) {
        // 1. Official Logo Image
        Image(
            painter = painterResource(id = R.drawable.img_logo),
            contentDescription = "Official Armstrong Tech Logo",
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(cornerRadius)),
            contentScale = ContentScale.Crop
        )

        // 2. Liquid Glass Overlay in surimpression
        Box(
            modifier = Modifier
                .fillMaxSize()
                .liquidGlass(
                    cornerRadius = cornerRadius,
                    borderWidth = 1.2.dp,
                    glowColor = glowColor,
                    glowAlpha = 0.08f
                )
        )
    }
}

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppContent(viewModel)
            }
        }
    }
}

@Composable
fun MainAppContent(viewModel: MainViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val activeAdminChatUser by viewModel.activeAdminChatUser.collectAsState()
    val unreadAdminCount by viewModel.unreadAdminMessagesCount.collectAsState()
    val hasClientUnread by viewModel.hasClientUnread.collectAsState()

    val context = LocalContext.current

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg),
        bottomBar = {
            if (currentScreen != "auth") {
                FloatingTabBar(
                    currentScreen = currentScreen,
                    isAdmin = currentUser?.username == "AT MOC",
                    unreadAdminCount = unreadAdminCount,
                    hasClientUnread = hasClientUnread,
                    onNavigate = { screen ->
                        viewModel.setScreen(screen)
                    },
                    onLogout = {
                        viewModel.logout()
                        Toast.makeText(context, "Vous avez été déconnecté.", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        },
        contentWindowInsets = WindowInsets.navigationBars
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .drawBehind {
                    // Draw futuristic premium iOS 26 ambient background glow
                    drawCircle(
                        color = Color(0x1E, 0x00, 0xD4, 0xFF), // Ambient Neon Blue top left
                        radius = size.maxDimension * 0.4f,
                        center = Offset(size.width * 0.15f, size.height * 0.05f)
                    )
                    drawCircle(
                        color = Color(0x12, 0x5A, 0xC8, 0xFA), // Ambient Apple Blue middle right
                        radius = size.maxDimension * 0.35f,
                        center = Offset(size.width * 0.9f, size.height * 0.45f)
                    )
                }
        ) {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    slideInVertically(
                        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
                        initialOffsetY = { 80 }
                    ) + fadeIn(animationSpec = spring(stiffness = Spring.StiffnessLow)) togetherWith
                    slideOutVertically(animationSpec = spring(stiffness = Spring.StiffnessLow), targetOffsetY = { -80 }) + fadeOut(animationSpec = spring(stiffness = Spring.StiffnessLow))
                },
                label = "ScreenTransition"
            ) { screen ->
                when (screen) {
                    "auth" -> AuthScreen(viewModel)
                    "client-home" -> ClientHomeScreen(viewModel)
                    "request" -> RequestScreen(viewModel)
                    "client-chat" -> ClientChatScreen(viewModel)
                    "admin-dashboard" -> AdminDashboardScreen(viewModel)
                    "admin-inbox" -> AdminInboxScreen(viewModel)
                }
            }
        }
    }
}

// ------------------------------------------------------------
// AUTH SCREEN
// ------------------------------------------------------------
@Composable
fun AuthScreen(viewModel: MainViewModel) {
    var isLogin by remember { mutableStateOf(true) }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(modifier = Modifier.height(40.dp))
        
        // Brand logo
        Image(
            painter = painterResource(id = R.drawable.img_logo),
            contentDescription = "Armstrong Tech Logo",
            modifier = Modifier
                .size(100.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(1.5.dp, NeonBlue.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                .shadow(elevation = 16.dp, shape = RoundedCornerShape(24.dp), clip = false),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Armstrong Tech",
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            color = TextWhite,
            letterSpacing = 2.sp
        )

        Spacer(modifier = Modifier.height(32.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(cornerRadius = 28.dp)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Espace privé",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = NeonBlue,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Votre technologie,\nsans friction.",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = TextWhite,
                lineHeight = 32.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Accédez à vos services Armstrong Tech depuis votre espace personnel.",
                fontSize = 13.sp,
                color = MutedText,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Sliding switch tab
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .background(Color(0xFF010814).copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                    .border(1.dp, Color(0xFF9DDDFF).copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                    .padding(4.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                val animatedOffset by animateDpAsState(
                    targetValue = if (isLogin) 0.dp else 150.dp,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
                    label = "TabOffset"
                )

                Row(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isLogin) NeonBlue else Color.Transparent)
                            .clickable { isLogin = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Connexion",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isLogin) Color(0xFF03121B) else MutedText
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (!isLogin) NeonBlue else Color.Transparent)
                            .clickable { isLogin = false },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Inscription",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (!isLogin) Color(0xFF03121B) else MutedText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Username input
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Identifiant",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD6EAFA),
                    modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
                )

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    placeholder = { Text("Votre identifiant", color = Color(0xFF62768B)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("username_input"),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedContainerColor = Color(0xFF000613).copy(alpha = 0.48f),
                        unfocusedContainerColor = Color(0xFF000613).copy(alpha = 0.48f),
                        focusedBorderColor = NeonBlue,
                        unfocusedBorderColor = Color(0xFF1688FF).copy(alpha = 0.25f)
                    ),
                    singleLine = true
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Password input
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Mot de passe",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD6EAFA),
                    modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    placeholder = { Text("Votre mot de passe", color = Color(0xFF62768B)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("password_input"),
                    shape = RoundedCornerShape(14.dp),
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedContainerColor = Color(0xFF000613).copy(alpha = 0.48f),
                        unfocusedContainerColor = Color(0xFF000613).copy(alpha = 0.48f),
                        focusedBorderColor = NeonBlue,
                        unfocusedBorderColor = Color(0xFF1688FF).copy(alpha = 0.25f)
                    ),
                    singleLine = true
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Action submit button
            Button(
                onClick = {
                    if (isLogin) {
                        viewModel.login(
                            username = username.trim(),
                            password = password,
                            onSuccess = {
                                Toast.makeText(context, "Connexion réussie.", Toast.LENGTH_SHORT).show()
                            },
                            onError = { error ->
                                Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
                            }
                        )
                    } else {
                        viewModel.register(
                            username = username.trim(),
                            password = password,
                            onSuccess = {
                                Toast.makeText(context, "Compte créé.", Toast.LENGTH_SHORT).show()
                            },
                            onError = { error ->
                                Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("auth_submit"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonBlue
                )
            ) {
                Text(
                    text = if (isLogin) "Se connecter" else "Créer mon compte",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF00191D)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Votre compte et vos échanges restent enregistrés uniquement sur cet appareil.",
                fontSize = 11.sp,
                color = Color(0xFF7F94A9),
                textAlign = TextAlign.Center,
                lineHeight = 15.sp
            )
        }
        
        Spacer(modifier = Modifier.height(60.dp))
    }
}

// ------------------------------------------------------------
// CLIENT HOME SCREEN
// ------------------------------------------------------------
@Composable
fun ClientHomeScreen(viewModel: MainViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 24.dp)
    ) {
        // Top logo and profile chip
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PremiumHeaderLogo(
                    size = 36.dp,
                    cornerRadius = 10.dp,
                    glowColor = NeonBlue
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Armstrong Tech",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextWhite,
                    letterSpacing = 1.sp
                )
            }

            Row(
                modifier = Modifier
                    .background(Color(0xFF104664).copy(alpha = 0.18f), RoundedCornerShape(99.dp))
                    .border(1.dp, BorderLine, RoundedCornerShape(99.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .background(NeonBlue, CircleShape)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = currentUser?.username ?: "Client",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFCCEEFA),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Welcome banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(cornerRadius = 25.dp)
                .padding(24.dp)
        ) {
            Column {
                Text(
                    text = "Portail client",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeonBlue,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Bonjour, ${currentUser?.username ?: "Client"}.",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextWhite
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Choisissez une expertise, ou rédigez un besoin totalement sur mesure.",
                    fontSize = 13.sp,
                    color = MutedText,
                    lineHeight = 18.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Title expertises
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Nos expertises",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextWhite
            )
            Text(
                text = "6 SERVICES",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = NeonBlue
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Service grids (6 services)
        val services = listOf(
            Triple("Assistance Informatique", "Aide & dépannage", "⌘"),
            Triple("Développement Android", "Apps sur mesure", "◉"),
            Triple("Création Sites Web", "Vitrines & e-commerce", "⌗"),
            Triple("Production Musicale", "Son & identité", "♫"),
            Triple("Montage Vidéo", "Rythme & impact", "▶"),
            Triple("Monétisation PPD", "Performance digitale", "↗")
        )

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            for (i in services.indices step 2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ServiceItemCard(
                        title = services[i].first,
                        subtitle = services[i].second,
                        icon = services[i].third,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            viewModel.sendClientMessage("🔔 Bonjour, je souhaite des informations pour le service :\n${services[i].first}")
                            viewModel.setScreen("client-chat")
                        }
                    )
                    if (i + 1 < services.size) {
                        ServiceItemCard(
                            title = services[i+1].first,
                            subtitle = services[i+1].second,
                            icon = services[i+1].third,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                viewModel.sendClientMessage("🔔 Bonjour, je souhaite des informations pour le service :\n${services[i+1].first}")
                                viewModel.setScreen("client-chat")
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
fun ServiceItemCard(
    title: String,
    subtitle: String,
    icon: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(154.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(21.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFFFFF).copy(alpha = 0.05f)
        ),
        border = BorderStroke(1.dp, Color(0xFF8BDAFF).copy(alpha = 0.15f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(Color(0xFF00D4FF).copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                    .border(1.dp, BorderLine, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = icon,
                    color = NeonBlue,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Column {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextWhite,
                    lineHeight = 16.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = Color(0xFF97B1C6),
                    lineHeight = 14.sp
                )
            }
        }
    }
}

// ------------------------------------------------------------
// REQUEST SCREEN (Demande personnalisée)
// ------------------------------------------------------------
@Composable
fun RequestScreen(viewModel: MainViewModel) {
    var requestText by remember { mutableStateOf("") }
    val requests by viewModel.currentRequests.collectAsState(initial = emptyList())
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 24.dp)
    ) {
        Button(
            onClick = { viewModel.setScreen("client-home") },
            shape = RoundedCornerShape(11.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF051D31).copy(alpha = 0.5f)
            ),
            border = BorderStroke(1.dp, BorderLine),
            modifier = Modifier.height(38.dp)
        ) {
            Text(text = "← Accueil", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD6F6FF))
        }

        Spacer(modifier = Modifier.height(18.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(cornerRadius = 25.dp)
                .padding(22.dp)
        ) {
            Text(
                text = "Demande personnalisée",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = NeonBlue,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Parlons de votre projet.",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TextWhite
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Décrivez précisément votre besoin. Votre demande sera disponible immédiatement dans votre espace.",
                fontSize = 13.sp,
                color = MutedText,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Votre besoin",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFD6EAFA),
                modifier = Modifier.padding(start = 2.dp, bottom = 6.dp)
            )

            OutlinedTextField(
                value = requestText,
                onValueChange = { requestText = it },
                placeholder = { Text("Ex. J'ai besoin d'une application de réservation...", color = Color(0xFF62768B)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(144.dp)
                    .testTag("request_input"),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite,
                    focusedContainerColor = Color(0xFF000613).copy(alpha = 0.48f),
                    unfocusedContainerColor = Color(0xFF000613).copy(alpha = 0.48f),
                    focusedBorderColor = NeonBlue,
                    unfocusedBorderColor = Color(0xFF1688FF).copy(alpha = 0.18f)
                ),
                maxLines = 10
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    viewModel.sendRequest(
                        text = requestText,
                        onSuccess = {
                            requestText = ""
                            Toast.makeText(context, "Votre demande a été enregistrée.", Toast.LENGTH_SHORT).show()
                        },
                        onError = { error ->
                            Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
                        }
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("request_submit"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonBlue
                )
            ) {
                Text(
                    text = "Envoyer ma demande",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF00191D)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // History list
            Text(
                text = "Historique des demandes",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextWhite
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (requests.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFF91D0F2).copy(alpha = 0.22f), RoundedCornerShape(15.dp))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Aucune demande envoyée pour le moment.\nVotre historique apparaîtra ici.",
                        color = Color(0xFF839BB0),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 16.sp
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    requests.forEach { req ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF021323).copy(alpha = 0.48f), RoundedCornerShape(12.dp))
                                .drawBehind {
                                    // Custom side indicator
                                    drawRect(
                                        color = NeonBlue,
                                        size = size.copy(width = 4.dp.toPx())
                                    )
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Column {
                                Text(
                                    text = req.text,
                                    fontSize = 13.sp,
                                    color = Color(0xFFC6D9E7),
                                    lineHeight = 18.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Envoyée le " + SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(req.createdAt)),
                                    fontSize = 11.sp,
                                    color = Color(0xFF708AA2)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(100.dp))
    }
}

// ------------------------------------------------------------
// CLIENT CHAT SCREEN
// ------------------------------------------------------------
@Composable
fun ClientChatScreen(viewModel: MainViewModel) {
    val messages by viewModel.currentClientMessages.collectAsState(initial = emptyList())
    val adminPresence by viewModel.adminPresence.collectAsState()
    var messageText by remember { mutableStateOf("") }
    val lazyListState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            lazyListState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 24.dp)
    ) {
        Button(
            onClick = { viewModel.setScreen("client-home") },
            shape = RoundedCornerShape(11.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF051D31).copy(alpha = 0.5f)
            ),
            border = BorderStroke(1.dp, BorderLine),
            modifier = Modifier.height(38.dp)
        ) {
            Text(text = "← Accueil", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD6F6FF))
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Liquid glass Chat Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .liquidGlass(cornerRadius = 25.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF061D32).copy(alpha = 0.4f))
                    .border(
                        BorderStroke(0.dp, Color.Transparent),
                        shape = RoundedCornerShape(topStart = 25.dp, topEnd = 25.dp)
                    )
                    .drawBehind {
                        // bottom border stroke
                        drawLine(
                            color = Color(0xFF81D4FF).copy(alpha = 0.14f),
                            start = Offset(0f, size.height),
                            end = Offset(size.width, size.height),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_logo),
                    contentDescription = "AT Logo",
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, NeonBlue.copy(alpha = 0.5f), CircleShape),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "Armstrong Tech",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    )
                    val isOnline = adminPresence?.isOnline ?: true
                    if (isOnline) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PulsingOnlineIndicator()
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "En ligne • Ultra Premium",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF00FF66)
                            )
                        }
                    } else {
                        val lastSeenStr = remember(adminPresence?.lastActiveTime) {
                            val time = adminPresence?.lastActiveTime ?: System.currentTimeMillis()
                            SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(time))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .background(Color.Gray, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Hors ligne • Vu à $lastSeenStr",
                                fontSize = 11.sp,
                                color = MutedText
                            )
                        }
                    }
                }
            }

            // Message Area
            Box(modifier = Modifier.weight(1f)) {
                if (messages.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Démarrez la discussion.\nNous vous répondrons directement ici.",
                            color = Color(0xFF7891A7),
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp
                        )
                    }
                } else {
                    LazyColumn(
                        state = lazyListState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(messages) { message ->
                            val isMine = message.sender == "client"
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(
                                            RoundedCornerShape(
                                                topStart = 16.dp,
                                                topEnd = 16.dp,
                                                bottomStart = if (isMine) 16.dp else 4.dp,
                                                bottomEnd = if (isMine) 4.dp else 16.dp
                                            )
                                        )
                                        .background(
                                            if (isMine) {
                                                Brush.linearGradient(colors = listOf(Color(0xFF7CFEFF), Color(0xFF00DDEC)))
                                            } else {
                                                Brush.linearGradient(colors = listOf(Color(0xFF1D445F).copy(alpha = 0.5f), Color(0xFF1D445F).copy(alpha = 0.2f)))
                                            }
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = if (isMine) NeonBlue.copy(alpha = 0.4f) else Color(0xFF1D445F).copy(alpha = 0.4f),
                                            shape = RoundedCornerShape(
                                                topStart = 16.dp,
                                                topEnd = 16.dp,
                                                bottomStart = if (isMine) 16.dp else 4.dp,
                                                bottomEnd = if (isMine) 4.dp else 16.dp
                                            )
                                        )
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                        .widthIn(max = 260.dp)
                                ) {
                                    Text(
                                        text = message.text,
                                        color = if (isMine) Color(0xFF002026) else TextWhite,
                                        fontSize = 14.sp,
                                        lineHeight = 18.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(message.createdAt)),
                                    fontSize = 9.sp,
                                    color = MutedText.copy(alpha = 0.7f),
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Input reply box
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF020F1D).copy(alpha = 0.64f))
                    .drawBehind {
                        // top border line
                        drawLine(
                            color = Color(0xFF81D4FF).copy(alpha = 0.14f),
                            start = Offset(0f, 0f),
                            end = Offset(size.width, 0f),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = messageText,
                    onValueChange = { messageText = it },
                    placeholder = { Text("Écrivez votre message...", color = Color(0xFF62768B), fontSize = 13.sp) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_input"),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedContainerColor = Color(0xFF000613).copy(alpha = 0.48f),
                        unfocusedContainerColor = Color(0xFF000613).copy(alpha = 0.48f),
                        focusedBorderColor = NeonBlue,
                        unfocusedBorderColor = Color(0xFF1688FF).copy(alpha = 0.18f)
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.width(8.dp))

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(NeonBlue, RoundedCornerShape(13.dp))
                        .clickable {
                            if (messageText.trim().isNotEmpty()) {
                                viewModel.sendClientMessage(messageText)
                                messageText = ""
                            }
                        }
                        .testTag("send_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "➤",
                        color = Color(0xFF001B20),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(100.dp))
    }
}

// ------------------------------------------------------------
// ADMIN DASHBOARD SCREEN
// ------------------------------------------------------------
@Composable
fun AdminDashboardScreen(viewModel: MainViewModel) {
    val users by viewModel.allRegisteredUsers.collectAsState()
    val unreadAdminCount by viewModel.unreadAdminMessagesCount.collectAsState()
    val adminPresence by viewModel.adminPresence.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 24.dp)
    ) {
        // Top Brand Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PremiumHeaderLogo(
                    size = 36.dp,
                    cornerRadius = 10.dp,
                    glowColor = AccentPink
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Armstrong Tech",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextWhite,
                    letterSpacing = 1.sp
                )
            }

            Row(
                modifier = Modifier
                    .background(AccentPink.copy(alpha = 0.11f), RoundedCornerShape(99.dp))
                    .border(1.dp, AccentPink.copy(alpha = 0.45f), RoundedCornerShape(99.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .background(AccentPink, CircleShape)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "AT MOC",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFFADD0)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Admin Console Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(cornerRadius = 25.dp, glowColor = AccentPink)
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF5C082D).copy(alpha = 0.77f), Color(0xFF270622).copy(alpha = 0.64f))
                    ),
                    shape = RoundedCornerShape(25.dp)
                )
                .border(1.dp, AccentPink.copy(alpha = 0.42f), RoundedCornerShape(25.dp))
                .padding(22.dp)
        ) {
            Column {
                Text(
                    text = "Console sécurisée",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFF78B0),
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Espace Admin",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextWhite
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Supervision locale et coffre-fort d'Armstrong Tech.",
                    fontSize = 13.sp,
                    color = Color(0xFFE9AAC6),
                    lineHeight = 18.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Live Presence Control
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(cornerRadius = 18.dp, glowColor = AccentPink)
                .padding(16.dp)
        ) {
            Text(
                text = "Statut de l'Administrateur",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFF78B0)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val isOnline = adminPresence?.isOnline ?: true
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isOnline) {
                        PulsingOnlineIndicator()
                    } else {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(Color.Gray, CircleShape)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isOnline) "En ligne (Répondeur éteint)" else "Hors ligne (Répondeur allumé)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextWhite
                    )
                }

                Switch(
                    checked = isOnline,
                    onCheckedChange = { viewModel.toggleAdminPresence(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = Color(0xFF00FF66),
                        uncheckedThumbColor = Color.LightGray,
                        uncheckedTrackColor = Color.DarkGray
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Live Stats Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(100.dp),
                shape = RoundedCornerShape(19.dp),
                border = BorderStroke(1.dp, AccentPink.copy(alpha = 0.25f)),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFFF428A).copy(alpha = 0.07f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "${users.size}",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFFF86BA)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Clients inscrits",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFB797A8)
                    )
                }
            }

            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(100.dp),
                shape = RoundedCornerShape(19.dp),
                border = BorderStroke(1.dp, AccentPink.copy(alpha = 0.25f)),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFFF428A).copy(alpha = 0.07f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "$unreadAdminCount",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFFF86BA)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Messages non lus",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFB797A8)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Access Vault panel
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(cornerRadius = 22.dp, glowColor = AccentPink)
                .background(Color(0xFF2F0622).copy(alpha = 0.32f), RoundedCornerShape(22.dp))
                .border(1.dp, AccentPink.copy(alpha = 0.24f), RoundedCornerShape(22.dp))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(AccentPink.copy(alpha = 0.1f), RoundedCornerShape(6.dp))
                        .border(1.dp, AccentPink.copy(alpha = 0.5f), RoundedCornerShape(6.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "▣", color = Color(0xFFFF87BB), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Coffre-fort des accès",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFFFD2E3)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (users.isEmpty()) {
                Text(
                    text = "Aucun compte client enregistré.",
                    color = Color(0xFFB897A8),
                    fontSize = 12.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    textAlign = TextAlign.Center
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    users.forEach { u ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White.copy(alpha = 0.02f), RoundedCornerShape(10.dp))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = "Client: ${u.username}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Créé le: " + SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(u.createdAt)),
                                    fontSize = 10.sp,
                                    color = Color(0xFFBD91A6)
                                )
                            }
                            Text(
                                text = "Code: ${u.password}",
                                fontSize = 11.sp,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                color = Color(0xFFFF94C2),
                                modifier = Modifier
                                    .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(100.dp))
    }
}

// ------------------------------------------------------------
// ADMIN INBOX SCREEN
// ------------------------------------------------------------
@Composable
fun AdminInboxScreen(viewModel: MainViewModel) {
    val users by viewModel.allRegisteredUsers.collectAsState()
    val activeChatUser by viewModel.activeAdminChatUser.collectAsState()
    val activeMessages by viewModel.currentAdminChatMessages.collectAsState(initial = emptyList())
    var replyText by remember { mutableStateOf("") }
    val lazyListState = rememberLazyListState()

    LaunchedEffect(activeMessages.size) {
        if (activeMessages.isNotEmpty()) {
            lazyListState.animateScrollToItem(activeMessages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 24.dp)
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PremiumHeaderLogo(
                    size = 36.dp,
                    cornerRadius = 10.dp,
                    glowColor = AccentPink
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Armstrong Tech",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextWhite,
                    letterSpacing = 1.sp
                )
            }

            Row(
                modifier = Modifier
                    .background(AccentPink.copy(alpha = 0.11f), RoundedCornerShape(99.dp))
                    .border(1.dp, AccentPink.copy(alpha = 0.45f), RoundedCornerShape(99.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .background(AccentPink, CircleShape)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "AT MOC",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFFADD0)
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Boîte de réception",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = TextWhite
        )
        Text(
            text = "Sélectionnez un client pour ouvrir sa conversation.",
            fontSize = 13.sp,
            color = MutedText,
            modifier = Modifier.padding(top = 2.dp, bottom = 14.dp)
        )

        // Split view list & active chat panel
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            // Horizontal list of discussions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                users.filter { it.username != "AT MOC" }.forEach { user ->
                    val isSelected = activeChatUser == user.username
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) AccentPink.copy(alpha = 0.2f) else Color(0xFF2F0622).copy(alpha = 0.32f)
                            )
                            .border(
                                1.dp,
                                if (isSelected) AccentPink else AccentPink.copy(alpha = 0.2f),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { viewModel.selectAdminChatUser(user.username) }
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = user.username,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color(0xFFFFD2E3) else TextWhite
                            )
                            if (user.unreadForAdmin) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(Color(0xFFFF3C88), CircleShape)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Active Chat Panel
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .liquidGlass(cornerRadius = 22.dp, glowColor = AccentPink)
                    .background(Color(0xFF2F0622).copy(alpha = 0.32f), RoundedCornerShape(22.dp))
                    .border(1.dp, AccentPink.copy(alpha = 0.28f), RoundedCornerShape(22.dp)),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                if (activeChatUser == null) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Aucun échange sélectionné.\nChoisissez une discussion.",
                            color = Color(0xFFFFADD0).copy(alpha = 0.6f),
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    // Chat header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF490730).copy(alpha = 0.5f))
                            .drawBehind {
                                drawLine(
                                    color = Color(0xFFFF5E9C).copy(alpha = 0.2f),
                                    start = Offset(0f, size.height),
                                    end = Offset(size.width, size.height),
                                    strokeWidth = 1.dp.toPx()
                                )
                            }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .background(AccentPink.copy(alpha = 0.1f), CircleShape)
                                .border(1.dp, AccentPink.copy(alpha = 0.5f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = activeChatUser?.take(2)?.uppercase() ?: "CL",
                                color = AccentPink,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            Text(
                                text = activeChatUser ?: "",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextWhite
                            )
                            Text(
                                text = "Conversation client",
                                fontSize = 10.sp,
                                color = Color(0xFFFF93C1)
                            )
                        }
                    }

                    // Message lists
                    Box(modifier = Modifier.weight(1f)) {
                        if (activeMessages.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Aucun message dans cette discussion.",
                                    color = Color(0xFFBD91A6),
                                    fontSize = 12.sp
                                )
                            }
                        } else {
                            LazyColumn(
                                state = lazyListState,
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(activeMessages) { message ->
                                    val isMine = message.sender == "admin"
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(
                                                    RoundedCornerShape(
                                                        topStart = 14.dp,
                                                        topEnd = 14.dp,
                                                        bottomStart = if (isMine) 14.dp else 4.dp,
                                                        bottomEnd = if (isMine) 4.dp else 14.dp
                                                    )
                                                )
                                                .background(
                                                    if (isMine) {
                                                        Brush.linearGradient(colors = listOf(Color(0xFFFFB0CF), Color(0xFFFF438B)))
                                                    } else {
                                                        Brush.linearGradient(colors = listOf(Color(0xFF2F0622).copy(alpha = 0.6f), Color(0xFF2F0622).copy(alpha = 0.2f)))
                                                    }
                                                )
                                                .border(
                                                    width = 1.dp,
                                                    color = if (isMine) AccentPink.copy(alpha = 0.4f) else Color(0xFFBD91A6).copy(alpha = 0.2f),
                                                    shape = RoundedCornerShape(
                                                        topStart = 14.dp,
                                                        topEnd = 14.dp,
                                                        bottomStart = if (isMine) 14.dp else 4.dp,
                                                        bottomEnd = if (isMine) 4.dp else 14.dp
                                                    )
                                                )
                                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                                .widthIn(max = 240.dp)
                                        ) {
                                            Text(
                                                text = message.text,
                                                color = if (isMine) Color(0xFF330016) else TextWhite,
                                                fontSize = 13.sp,
                                                lineHeight = 17.sp
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(message.createdAt)),
                                            fontSize = 9.sp,
                                            color = Color(0xFFBD91A6).copy(alpha = 0.7f),
                                            modifier = Modifier.padding(horizontal = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Composer reply input
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF020F1D).copy(alpha = 0.64f))
                            .drawBehind {
                                drawLine(
                                    color = Color(0xFFFF5E9C).copy(alpha = 0.2f),
                                    start = Offset(0f, 0f),
                                    end = Offset(size.width, 0f),
                                    strokeWidth = 1.dp.toPx()
                                )
                            }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = replyText,
                            onValueChange = { replyText = it },
                            placeholder = { Text("Répondre...", color = Color(0xFFFFBDD5).copy(alpha = 0.5f), fontSize = 13.sp) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_reply_input"),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextWhite,
                                unfocusedTextColor = TextWhite,
                                focusedContainerColor = Color(0xFF000613).copy(alpha = 0.48f),
                                unfocusedContainerColor = Color(0xFF000613).copy(alpha = 0.48f),
                                focusedBorderColor = AccentPink,
                                unfocusedBorderColor = AccentPink.copy(alpha = 0.2f)
                            ),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.width(6.dp))

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(AccentPink, RoundedCornerShape(12.dp))
                                .clickable {
                                    if (replyText.trim().isNotEmpty()) {
                                        viewModel.sendAdminMessage(replyText)
                                        replyText = ""
                                    }
                                }
                                .testTag("admin_send_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "➤",
                                color = Color(0xFF350016),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(100.dp))
    }
}

// ------------------------------------------------------------
// FLOATING TAB NAVIGATION BAR (iOS 26 Liquid Glass)
// ------------------------------------------------------------
@Composable
fun FloatingTabBar(
    currentScreen: String,
    isAdmin: Boolean,
    unreadAdminCount: Int,
    hasClientUnread: Boolean,
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit
) {
    val itemsCount = if (isAdmin) 3 else 4
    val activeIndex = when (currentScreen) {
        "admin-dashboard" -> 0
        "admin-inbox" -> 1
        "client-home" -> 0
        "request" -> 1
        "client-chat" -> 2
        else -> -1
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .liquidGlass(
                    cornerRadius = 24.dp,
                    borderWidth = 1.2.dp,
                    glowColor = if (isAdmin) AccentPink else NeonBlue,
                    glowAlpha = 0.08f
                )
                .padding(6.dp)
        ) {
            val barWidth = maxWidth
            val tabWidth = barWidth / itemsCount

            // Active sliding background capsule
            if (activeIndex >= 0) {
                val targetOffset = tabWidth * activeIndex
                val animatedOffset by animateDpAsState(
                    targetValue = targetOffset,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    ),
                    label = "TabSlider"
                )

                Box(
                    modifier = Modifier
                        .offset(x = animatedOffset)
                        .width(tabWidth)
                        .fillMaxHeight()
                        .padding(2.dp)
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    (if (isAdmin) AccentPink else NeonBlue).copy(alpha = 0.22f),
                                    (if (isAdmin) AccentPink else NeonBlue).copy(alpha = 0.04f)
                                )
                            ),
                            shape = RoundedCornerShape(18.dp)
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    (if (isAdmin) AccentPink else NeonBlue).copy(alpha = 0.65f),
                                    Color.Transparent
                                )
                            ),
                            shape = RoundedCornerShape(18.dp)
                        )
                ) {
                    // Accent halo glow under the active tab
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth(0.5f)
                            .height(4.dp)
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        if (isAdmin) AccentPink else NeonBlue,
                                        Color.Transparent
                                    )
                                ),
                                shape = CircleShape
                            )
                    )
                }
            }

            // Tabs Row
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isAdmin) {
                    // Dashboard Tab
                    TabItem(
                        label = "Tableau",
                        icon = Icons.Default.GridView,
                        isActive = currentScreen == "admin-dashboard",
                        colorActive = AccentPink,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate("admin-dashboard") }
                    )

                    // Inbox Tab
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        TabItem(
                            label = "Inbox",
                            icon = Icons.Default.Email,
                            isActive = currentScreen == "admin-inbox",
                            colorActive = AccentPink,
                            modifier = Modifier.fillMaxSize(),
                            onClick = { onNavigate("admin-inbox") }
                        )
                        if (unreadAdminCount > 0) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .background(Color.Red, CircleShape)
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-12).dp, y = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$unreadAdminCount",
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                } else {
                    // Client Home
                    TabItem(
                        label = "Accueil",
                        icon = Icons.Default.Home,
                        isActive = currentScreen == "client-home",
                        colorActive = NeonBlue,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate("client-home") }
                    )

                    // Client custom request
                    TabItem(
                        label = "Demande",
                        icon = Icons.Default.AddCircle,
                        isActive = currentScreen == "request",
                        colorActive = NeonBlue,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate("request") }
                    )

                    // Client chat
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        TabItem(
                            label = "Chat",
                            icon = Icons.Default.ChatBubble,
                            isActive = currentScreen == "client-chat",
                            colorActive = NeonBlue,
                            modifier = Modifier.fillMaxSize(),
                            onClick = { onNavigate("client-chat") }
                        )
                        if (hasClientUnread) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(Color.Red, CircleShape)
                                    .border(1.5.dp, Color.White.copy(alpha = 0.8f), CircleShape)
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-16).dp, y = 4.dp)
                            )
                        }
                    }
                }

                // Logout Tab
                TabItem(
                    label = "Quitter",
                    icon = Icons.Default.ExitToApp,
                    isActive = false,
                    colorActive = Color.Gray,
                    modifier = Modifier.weight(1f),
                    onClick = onLogout
                )
            }
        }
    }
}

@Composable
fun TabItem(
    label: String,
    icon: ImageVector,
    isActive: Boolean,
    colorActive: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (isActive) 1.05f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "TabScale"
    )

    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(18.dp))
            .clickable(
                onClick = onClick,
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            )
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isActive) colorActive else Color(0xFF90A8BD),
                modifier = Modifier.size(21.dp)
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.Bold,
                color = if (isActive) colorActive else Color(0xFF90A8BD)
            )
        }
    }
}
