package com.example

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.datasource.MockMessageLocalDataSource
import com.example.data.datasource.MockMessageRemoteDataSource
import com.example.data.model.MessageEntity
import com.example.data.repository.MessageRepositoryImpl
import com.example.domain.model.Message
import com.example.domain.model.MessageStatus
import com.example.domain.model.MessageType
import com.example.domain.usecase.SendMessageUseCase
import com.example.presentation.viewmodel.ChatViewModel
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 1. Instantiating the clean architecture layers manually (Constructor Injection)
        val mockLocalDS = MockMessageLocalDataSource()
        val mockRemoteDS = MockMessageRemoteDataSource()
        val repository = MessageRepositoryImpl(mockLocalDS, mockRemoteDS)
        val sendMessageUseCase = SendMessageUseCase(repository)
        val chatViewModel = ChatViewModel(repository, sendMessageUseCase)

        setContent {
            MyApplicationTheme(darkTheme = true) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF0B141A) // Matte dark obsidian WhatsApp palette
                ) {
                    ArchitectureDashboardScreen(
                        viewModel = chatViewModel,
                        mockRemote = mockRemoteDS,
                        mockLocal = mockLocalDS
                    )
                }
            }
        }
    }
}

// Global Dark WhatsApp Palette Tokens
val SlatedDarkBg = Color(0xFF0B141A)
val SurfaceCard = Color(0xFF111B21)
val SurfaceCardPressed = Color(0xFF222D34)
val TechGreen = Color(0xFF00A884)
val LightTealAccent = Color(0xFF056162)
val BubbleSelf = Color(0xFF005C4B)
val BubbleOther = Color(0xFF202C33)
val BorderSlate = Color(0xFF222D34)
val CodeBg = Color(0xFF010A0F)

enum class SpecTab {
    CHRONOLOGY, // Data Flow Sequence
    HIERARCHY, // Folder Tree & Separation of Concerns
    BOILERPLATE, // Use Case Code Explorer
    CRYPTOGRAPHY, // E2EE / Double Ratchet
    SYNCHRONIZER // Offline Sync / Local SQLite Cache Queue
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArchitectureDashboardScreen(
    viewModel: ChatViewModel,
    mockRemote: MockMessageRemoteDataSource,
    mockLocal: MockMessageLocalDataSource
) {
    val uiState by viewModel.uiState.collectAsState()
    var currentTab by remember { mutableStateOf(SpecTab.CHRONOLOGY) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "WhatsApp ArchSpec Studio",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color.White
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (uiState.connectionActive) TechGreen else Color.Red)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (uiState.connectionActive) "SOCKET ONLINE [E2EE RATIFIED]" else "SOCKET OFFLINE [SYNC PENDING]",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (uiState.connectionActive) TechGreen else Color.Red
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            viewModel.clearLogs()
                            Toast.makeText(context, "Terminal logs cleared", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.testTag("action_clear_logs")
                    ) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = "Clear logs", tint = Color.LightGray)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SurfaceCard,
                    titleContentColor = Color.White
                )
            )
        },
        bottomBar = {
            // Multi-tab system to jump between Spec requirements beautifully. 48dp+ interactive targets!
            NavigationBar(
                containerColor = SurfaceCard,
                tonalElevation = 8.dp,
                modifier = Modifier.navigationBarsPadding()
            ) {
                NavigationBarItem(
                    selected = currentTab == SpecTab.CHRONOLOGY,
                    onClick = { currentTab = SpecTab.CHRONOLOGY },
                    icon = { Icon(Icons.Default.Share, contentDescription = "Flux") },
                    label = { Text("Flux Data", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        unselectedIconColor = Color.Gray,
                        selectedTextColor = TechGreen,
                        indicatorColor = LightTealAccent
                    )
                )
                NavigationBarItem(
                    selected = currentTab == SpecTab.HIERARCHY,
                    onClick = { currentTab = SpecTab.HIERARCHY },
                    icon = { Icon(Icons.Default.Menu, contentDescription = "Arborescence") },
                    label = { Text("Projet", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        unselectedIconColor = Color.Gray,
                        selectedTextColor = TechGreen,
                        indicatorColor = LightTealAccent
                    )
                )
                NavigationBarItem(
                    selected = currentTab == SpecTab.BOILERPLATE,
                    onClick = { currentTab = SpecTab.BOILERPLATE },
                    icon = { Icon(Icons.Default.Info, contentDescription = "Boilerplate") },
                    label = { Text("Boilerplate", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        unselectedIconColor = Color.Gray,
                        selectedTextColor = TechGreen,
                        indicatorColor = LightTealAccent
                    )
                )
                NavigationBarItem(
                    selected = currentTab == SpecTab.CRYPTOGRAPHY,
                    onClick = { currentTab = SpecTab.CRYPTOGRAPHY },
                    icon = { Icon(Icons.Default.Lock, contentDescription = "Chiffrement") },
                    label = { Text("E2EE Sandbox", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        unselectedIconColor = Color.Gray,
                        selectedTextColor = TechGreen,
                        indicatorColor = LightTealAccent
                    )
                )
                NavigationBarItem(
                    selected = currentTab == SpecTab.SYNCHRONIZER,
                    onClick = { currentTab = SpecTab.SYNCHRONIZER },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Synchro") },
                    label = { Text("Offline Sync", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        unselectedIconColor = Color.Gray,
                        selectedTextColor = TechGreen,
                        indicatorColor = LightTealAccent
                    )
                )
            }
        },
        containerColor = SlatedDarkBg
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            // Main active tab container
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (currentTab) {
                    SpecTab.CHRONOLOGY -> RealtimeDataFlowTab(viewModel)
                    SpecTab.HIERARCHY -> FolderStructureTab()
                    SpecTab.BOILERPLATE -> BoilerplateExplorerTab()
                    SpecTab.CRYPTOGRAPHY -> E2EECryptoSandboxTab()
                    SpecTab.SYNCHRONIZER -> OfflineQueueSyncTab(viewModel, mockRemote, mockLocal)
                }
            }

            // Real-time developer terminal logger. Highly educational, showing how Clean Architecture handles events!
            TerminalSpecConsole(logs = uiState.logs)
        }
    }
}

// -------------------------------------------------------------
// TAB 1: REAL-TIME DATA FLOW SEQUENCER
// -------------------------------------------------------------
@Composable
fun RealtimeDataFlowTab(viewModel: ChatViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val scope = rememberCoroutineScope()
    var flowAnimStep by remember { mutableIntStateOf(0) }

    fun triggerDataFlowAnimation() {
        scope.launch {
            flowAnimStep = 0
            // Step 1: UI Frame Interaction
            flowAnimStep = 1
            viewModel.logArchitecture("Simulateur: UI lit l'entrée utilisateur et prépare le dispatch.")
            delay(1200)
            // Step 2: Main State / ViewModel receives binding
            flowAnimStep = 2
            viewModel.logArchitecture("Simulateur: ViewModel lie le state et appelle le UseCase 'SendMessage(...)'.")
            delay(1200)
            // Step 3: Domain Execute (UseCase validate & invoke)
            flowAnimStep = 3
            viewModel.logArchitecture("Simulateur: UseCase s'exécute, applique la validation métier et configure l'entité de domaine.")
            delay(1200)
            // Step 4: Data Layer Repository stores & schedules sync
            flowAnimStep = 4
            viewModel.logArchitecture("Simulateur: MessageRepositoryImpl chiffre localement la charge utile et appelle SQLCipher/Room LocalDataSource.")
            delay(1200)
            // Step 5: WebSocket connection dispatch
            flowAnimStep = 5
            viewModel.logArchitecture("Simulateur: RemoteDataSource transmet l'entité cryptée via un frame de message WebSocket sécurisé.")
            delay(1200)
            // Step 6: Receipt feedback return loop
            flowAnimStep = 6
            viewModel.onTextChanged("") // Reset simulation text input
            viewModel.logArchitecture("Simulateur: Transaction complète! Les statuts ENQUEUED ➔ SENT ➔ DELIVERED ➔ READ sont résolus de manière asynchrone.")
            delay(2000)
            flowAnimStep = 0
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "2. Diagramme de Flux de Données Interactif",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TechGreen
        )
        Text(
            text = "Déclenche l'envoi d'un message pour visualiser la propagation de la donnée à travers les couches de la Clean Architecture en temps réel.",
            style = MaterialTheme.typography.bodySmall,
            color = Color.LightGray,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
        )

        // Sandbox simulator inputs
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = BorderStroke(1.dp, BorderSlate)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Message d'essai :",
                    style = MaterialTheme.typography.labelSmall,
                    color = TechGreen
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = uiState.typingContent,
                    onValueChange = { viewModel.onTextChanged(it) },
                    placeholder = { Text("Saisissez votre message...", color = Color.Gray) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = TechGreen,
                        unfocusedBorderColor = BorderSlate,
                        focusedContainerColor = SlatedDarkBg,
                        unfocusedContainerColor = SlatedDarkBg
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("testing_message_input")
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        if (uiState.typingContent.isNotBlank()) {
                            viewModel.sendMessage()
                            triggerDataFlowAnimation()
                        } else {
                            viewModel.onTextChanged("Hello world! Salut l'équipe Architecture.")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("simulate_send_flow_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = TechGreen)
                ) {
                    Icon(imageVector = Icons.Default.Send, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (uiState.typingContent.isNotBlank()) "Lancer le Flux d'Envoi" else "Remplir avec Exemple & Lancer",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Visual Flow nodes diagram
        Text(
            text = "Visualisation des Couches (Flux Ascendant & Descendant)",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(12.dp))

        val stepList = listOf(
            Triple("Couche Présentation (UI Jetpack Compose)", "L'utilisateur interagit avec le Composable ChatScreen, qui capture le texte brut et émet un callback à l'architecture réactive.", 1),
            Triple("Présentation (State/ViewModel)", "Le JetViewModel régule le flux, encapsule la saisie dans un mutable StateFlow et déclenche le Use Case Domain.", 2),
            Triple("Couche Domaine (SendMessageUseCase)", "Validation des invariants d'entreprise et instanciation du Domain Model (Message, unique ID, horodatages précis). Injection inversée via interface.", 3),
            Triple("Couche Données (MessageRepositoryImpl)", "Applique le contrat d'interface de domaine. Transmet à la base locale persistante chiffrée (Room cache) et appelle la source distante WebSocket.", 4),
            Triple("Données (MessageRemoteDataSource / WebSockets)", "Configure le frame WebSocket crypté TLS, sérialise l'entité et transmet de bout en bout.", 5),
            Triple("Passerelle Réseau (WS Broker / Server Gateway)", "Le socket distant valide et distribue le paquet. Envoie en retour des callbacks d'acheminement (Receipt: Sent ➔ Delivered ➔ Read).", 6)
        )

        stepList.forEach { (title, desc, stepNum) ->
            val isActive = flowAnimStep == stepNum
            val isPassed = flowAnimStep > stepNum

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (isActive) LightTealAccent.copy(alpha = 0.3f)
                        else if (isPassed) TechGreen.copy(alpha = 0.08f)
                        else SurfaceCard
                    )
                    .border(
                        BorderStroke(
                            1.dp,
                            if (isActive) TechGreen else if (isPassed) TechGreen.copy(alpha = 0.4f) else BorderSlate
                        ),
                        RoundedCornerShape(8.dp)
                    )
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Interactive indicator
                Column(
                    modifier = Modifier.width(44.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(
                                if (isActive) TechGreen
                                else if (isPassed) TechGreen.copy(alpha = 0.6f)
                                else Color.DarkGray
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isPassed) {
                            Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        } else {
                            Text(
                                text = "$stepNum",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isActive) TechGreen else Color.White
                    )
                    Text(
                        text = desc,
                        fontSize = 12.sp,
                        color = Color.LightGray,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
            if (stepNum < 6) {
                // Visual connector line
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(16.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Box(
                        modifier = Modifier
                            .padding(start = 36.dp)
                            .width(2.dp)
                            .fillMaxHeight()
                            .background(if (flowAnimStep >= stepNum) TechGreen else BorderSlate)
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------
// TAB 2: INTERACTIVE CLEAN ARCHITECTURE PROJECT FILES
// -------------------------------------------------------------
@Composable
fun FolderStructureTab() {
    var selectedNodeInfo by remember { mutableStateOf<String?>("Cliquez sur un dossier ou fichier de l'arborescence pour analyser ses responsabilités architecturales et contraintes.") }
    var selectedNodeName by remember { mutableStateOf<String?>("Guide Architectural") }

    // Structure list mapping
    val nodes = listOf(
        // Core roots
        TreeNode("app/", isDirectory = true, depth = 0, infoTitle = "Module d'Application Android", infoText = "Contient le code de démarrage Kotlin, le manifeste de configuration principal, et l'intégration globale de l'injection des dépendances."),
        TreeNode("  src/main/AndroidManifest.xml", isDirectory = false, depth = 1, infoTitle = "AndroidManifest.xml", infoText = "Déclare les composants applicatifs, l'activity de démarrage, ainsi que les autorisations système vitales (Internet pour WebSockets, notifications)."),
        
        // Feature split: Clean Arch layers
        TreeNode("  src/main/java/com/example/", isDirectory = true, depth = 1, infoTitle = "Package Racine com.example", infoText = "Point de départ de notre architecture scindée par fonctionnalités ou par couches (Clean Architecture)."),
        
        // --- DOMAIN LAYER ---
        TreeNode("    domain/", isDirectory = true, depth = 2, infoTitle = "Couche Domaine (Cœur métier)", infoText = "Couche 100% pure Kotlin/Java, totalement isolée des frameworks (Android, Retrofit, Room). Elle formalise les briques fondamentales et les invariants du système."),
        TreeNode("      model/Message.kt", isDirectory = false, depth = 3, infoTitle = "Entity (Message.kt)", infoText = "Représente l'entité métier immuable d'un message avec son ID, type, horodatages précis et statuts d'acheminement (Sent, Delivered, Read)."),
        TreeNode("      repository/MessageRepository.kt", isDirectory = false, depth = 3, infoTitle = "Contrat d'Interface Repository", infoText = "Définit les contrats d'abstraction des données (Dependency Inversion). Le domaine réclame ces services, le fournisseur de données (Data Layer) s'y pliera."),
        TreeNode("      usecase/SendMessageUseCase.kt", isDirectory = false, depth = 3, infoTitle = "Use Case (SendMessageUseCase.kt)", infoText = "Implémente le scénario d'utilisation métier unitaire : validation du contenu, orchestration du chiffrement, et délégation de la transmission au repository."),
        
        // --- DATA LAYER ---
        TreeNode("    data/", isDirectory = true, depth = 2, infoTitle = "Couche Data (Données et Persistance)", infoText = "Gère l'approvisionnement des données depuis les sources physiques : le réseau distant (WebSocket/gRPC) ou le stockage local sécurisé (cache SQLCipher/Room)."),
        TreeNode("      model/MessageEntity.kt", isDirectory = false, depth = 3, infoTitle = "Database Entity (MessageEntity.kt)", infoText = "Modèle de données annoté pour le stockage Room/SQLite local. Permet de séparer les contraintes de base de données de notre modèle de domaine."),
        TreeNode("      datasource/MessageLocalDataSource.kt", isDirectory = false, depth = 3, infoTitle = "MessageLocalDataSource", infoText = "Contrat gérant l'accès au disque. Fait le pont vers la base SQLite locale ou le stockage de clés-valeurs chiffré."),
        TreeNode("      datasource/MessageRemoteDataSource.kt", isDirectory = false, depth = 3, infoTitle = "MessageRemoteDataSource", infoText = "Contrat d'implémentation réseau temps réel s'appuyant sur des WebSockets persistants avec TLS."),
        TreeNode("      repository/MessageRepositoryImpl.kt", isDirectory = false, depth = 3, infoTitle = "Repository Implementation", infoText = "Réalise la jonction concrète des flux de données : stocke en cache local chiffré si offline, ou diffuse via les sources distantes. Coordonne le mécanisme hors-ligne."),
        
        // --- PRESENTATION LAYER ---
        TreeNode("    presentation/", isDirectory = true, depth = 2, infoTitle = "Couche Présentation (UI & State)", infoText = "Couche de contrôle visuel gérée par UI Jetpack Compose et des ViewModels s'assurant d'appliquer l'architecture réactive unidirectionnelle (MVI/MVVM)."),
        TreeNode("      viewmodel/ChatViewModel.kt", isDirectory = false, depth = 3, infoTitle = "ChatViewModel", infoText = "Conserve l'état de l'interface utilisateur. Réagit de façon unidirectionnelle aux évènements et invoque le Use Case métier de manière asynchrone."),
        TreeNode("      ui/ChatScreen.kt", isDirectory = false, depth = 3, infoTitle = "Dynamic UI Component (ChatScreen.kt)", infoText = "Module d'affichage déclaratif Jetpack Compose. Conforme aux règles d'accessibilité Material Design 3 (touch targets > 48dp)."),
        
        // --- TECHNICAL CONSTAINTS ---
        TreeNode("app/build.gradle.kts", isDirectory = false, depth = 0, infoTitle = "Build Configuration (Gradle Kotlin DSL)", infoText = "Gère les modules et dépendances du projet Android.")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "1. Arborescence du Projet (Clean Architecture)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TechGreen
        )
        Text(
            text = "Explore la structure logicielle recommandée. Sélectionne un fichier pour visualiser ses fonctions et son utilité dans l'écosystème.",
            style = MaterialTheme.typography.bodySmall,
            color = Color.LightGray,
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
        )

        // Directory Explorer Split Panel
        Column(modifier = Modifier.fillMaxWidth()) {
            // Interactive visual tree selector
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                border = BorderStroke(1.dp, BorderSlate)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp)
                ) {
                    items(nodes) { node ->
                        val leadingSpacer = "  ".repeat(node.depth)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedNodeName = node.infoTitle
                                    selectedNodeInfo = node.infoText
                                }
                                .padding(vertical = 4.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = leadingSpacer,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 14.sp
                            )
                            Icon(
                                imageVector = if (node.isDirectory) Icons.Default.Menu else Icons.Default.Info,
                                contentDescription = null,
                                tint = if (node.isDirectory) TechGreen else Color.LightGray,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = node.name.trim(),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp,
                                fontWeight = if (node.isDirectory) FontWeight.Bold else FontWeight.Normal,
                                color = if (node.isDirectory) Color.White else Color.LightGray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Information/Explanation panel for the selected node
            AnimatedVisibility(
                visible = selectedNodeInfo != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = LightTealAccent.copy(alpha = 0.15f)),
                    border = BorderStroke(1.dp, TechGreen.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = TechGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = selectedNodeName ?: "Guide Architectural",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = TechGreen
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = selectedNodeInfo ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

data class TreeNode(
    val name: String,
    val isDirectory: Boolean,
    val depth: Int,
    val infoTitle: String,
    val infoText: String
)

// -------------------------------------------------------------
// TAB 3: BOILERPLATE CODE VIEWER
// -------------------------------------------------------------
@Composable
fun BoilerplateExplorerTab() {
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    var selectedFile by remember { mutableStateOf("SendMessageUseCase.kt") }

    val codeFiles = mapOf(
        "SendMessageUseCase.kt" to """
package com.example.domain.usecase

import com.example.domain.model.Message
import com.example.domain.model.MessageStatus
import com.example.domain.repository.MessageRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * 3. USE CASE : SendMessageUseCase (Domain Layer)
 * 
 * Contient les règles métier unitaires liées à l'envoi de messages instantanés.
 * Indépendant des frameworks, des bases de données et des protocoles réseau.
 */
class SendMessageUseCase(
    private val messageRepository: MessageRepository
) {
    operator fun invoke(
        senderId: String,
        receiverId: String,
        content: String
    ): Flow<MessageStatus> {
        val trimmed = content.trim()
        if (trimmed.isEmpty()) {
            return flowOf(MessageStatus.FAILED)
        }

        val message = Message(
            senderId = senderId,
            receiverId = receiverId,
            content = trimmed,
            status = MessageStatus.ENQUEUED,
            isEncrypted = true
        )

        return messageRepository.sendMessage(message)
    }
}
        """.trimIndent(),

        "MessageRepository.kt" to """
package com.example.domain.repository

import com.example.domain.model.Message
import com.example.domain.model.MessageStatus
import kotlinx.coroutines.flow.Flow

/**
 * 3. INTERFACE REPOSITORY (Domain Layer)
 * 
 * Applique le principe de Dependency Inversion (DIP). 
 * Se situe dans le Domain pour être accessible par les Use Cases. 
 * Son implémentation réelle est déportée dans la couche Data.
 */
interface MessageRepository {
    fun sendMessage(message: Message): Flow<MessageStatus>
    fun getMessages(chatId: String): Flow<List<Message>>
    suspend fun syncPendingMessages()
    fun observeNetworkAndSync(): Flow<Boolean>
}
        """.trimIndent(),

        "MessageRepositoryImpl.kt" to """
package com.example.data.repository

import com.example.data.datasource.MessageLocalDataSource
import com.example.data.datasource.MessageRemoteDataSource
import com.example.data.model.MessageEntity
import com.example.domain.model.Message
import com.example.domain.model.MessageStatus
import com.example.domain.repository.MessageRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * 3. REPOSITORY IMPLEMENTATION (Data Layer)
 * 
 * Orchestre les sources de données locales et distantes.
 * Gère de manière transparente le cache local hors-ligne SQLite chiffré
 * et la synchronisation automatique lors des reconnexions WebSocket.
 */
class MessageRepositoryImpl(
    private val localDataSource: MessageLocalDataSource,
    private val remoteDataSource: MessageRemoteDataSource,
    private val scope: CoroutineScope
) : MessageRepository {

    init {
        // Enregistre les accusés de réception du réseau en tâche de fond
        scope.launch {
            remoteDataSource.observeMessageReceipts().collect { (msgId, statusStr) ->
                localDataSource.updateMessageStatus(msgId, statusStr)
            }
        }
    }

    override fun sendMessage(message: Message): Flow<MessageStatus> = flow {
        // 1. Sauvegarde instantanée en cache local (Room SQLCipher)
        val entity = MessageEntity.fromDomain(message.copy(status = MessageStatus.ENQUEUED))
        localDataSource.saveMessage(entity)
        emit(MessageStatus.ENQUEUED)

        // 2. Tente un envoi WebSocket direct si la connexion est active
        val success = remoteDataSource.sendMessage(entity)
        if (success) {
            localDataSource.updateMessageStatus(message.id, MessageStatus.SENT.name)
            emit(MessageStatus.SENT)
        } else {
            // Reste marqué en file d'attente (ENQUEUED) pour envoi ultérieur
            emit(MessageStatus.ENQUEUED)
        }
    }

    override fun getMessages(chatId: String): Flow<List<Message>> {
        return localDataSource.getMessages(chatId).map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun syncPendingMessages() {
        val pending = localDataSource.getPendingMessages()
        pending.forEach { entity ->
            val sent = remoteDataSource.sendMessage(entity)
            if (sent) {
                localDataSource.updateMessageStatus(entity.id, MessageStatus.SENT.name)
            }
        }
    }

    override fun observeNetworkAndSync(): Flow<Boolean> {
        return remoteDataSource.observeConnectionState()
    }
}
        """.trimIndent(),

        "ChatViewModel.kt" to """
package com.example.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.model.Message
import com.example.domain.model.MessageStatus
import com.example.domain.usecase.SendMessageUseCase
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * 3. VIEWMODEL (Presentation Layer)
 * 
 * Convertit les évènements d'UI (intentions utilisateurs) en actions métier
 * et modélise un State exclusif, réactif et immuable (StateFlow).
 */
class ChatViewModel(
    private val sendMessageUseCase: SendMessageUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    fun sendMessage(content: String, targetUserId: String) {
        viewModelScope.launch {
            sendMessageUseCase("current_user_id", targetUserId, content)
                .collect { status ->
                    // Met à jour l'UI asynchroniquement selon l'état actuel du flux
                    _uiState.update { current ->
                        current.copy(
                            lastSentMessageStatus = status
                        )
                    }
                }
        }
    }
}
        """.trimIndent()
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "3. Codes Sources & Architecture Projet",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TechGreen
        )
        Text(
            text = "Accède directement au code de structure complet rédigé en Kotlin pour le Use Case d'envoi de message instantané.",
            style = MaterialTheme.typography.bodySmall,
            color = Color.LightGray,
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
        )

        // Select file row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            codeFiles.keys.forEach { fileName ->
                val isSelected = selectedFile == fileName
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedFile = fileName },
                    label = { Text(fileName, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = TechGreen,
                        selectedLabelColor = Color.White,
                        containerColor = SurfaceCard,
                        labelColor = Color.LightGray
                    ),
                    modifier = Modifier.testTag("boilerplate_tab_$fileName")
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Code display area
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            colors = CardDefaults.cardColors(containerColor = CodeBg),
            border = BorderStroke(1.dp, BorderSlate)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                val codeText = codeFiles[selectedFile] ?: ""
                
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .horizontalScroll(rememberScrollState())
                        .padding(12.dp)
                ) {
                    Text(
                        text = codeText,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        color = Color(0xFFAED8F2), // Elegant retro terminal color
                        lineHeight = 16.sp
                    )
                }

                // Smooth float action copy button
                ExtendedFloatingActionButton(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(codeText))
                        Toast.makeText(context, "$selectedFile copié avec succès !", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                        .testTag("copy_boilerplate_btn"),
                    containerColor = TechGreen,
                    contentColor = Color.White
                ) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = "Copy", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Copier", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// -------------------------------------------------------------
// TAB 4: END-TO-END ENCRYPTION (E2EE) CRYPTO SANDBOX
// -------------------------------------------------------------
@Composable
fun E2EECryptoSandboxTab() {
    var rawMessageText by remember { mutableStateOf("Voici un message secret crypté de bout en bout !") }
    var encryptedMessageBase64 by remember { mutableStateOf("U09NRS1FTkNSWVBURUQtQ0lQSEVSLVRFWFQtSEVSRQ==") }
    var ivBytes by remember { mutableStateOf("A8F3D1C2BB99645F") }
    var symmetricAesKey by remember { mutableStateOf("7F93EAA4C8900139DF4BB61AA45D3B9C") }
    var ratchetCount by remember { mutableIntStateOf(1) }
    var isDecryptedState by remember { mutableStateOf(false) }

    fun advanceDoubleRatchet() {
        // Simulate real KDF (Key Derivation Function) step
        ratchetCount++
        ivBytes = UUID.randomUUID().toString().replace("-", "").take(16).uppercase()
        val randomHex = "0123456789ABCDEF"
        symmetricAesKey = (1..32).map { randomHex.random() }.joinToString("")
        // Refresh base64 encoding simulation
        val bytes = rawMessageText.toByteArray()
        encryptedMessageBase64 = android.util.Base64.encodeToString(bytes, android.util.Base64.DEFAULT)
            .replace("\n", "").take(32) + "..."
        isDecryptedState = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "3. Sécurité : Chiffrement de Bout en Bout",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TechGreen
        )
        Text(
            text = "Simulations sur l'algorithme de chiffrement Double Ratchet utilisé par WhatsApp. Chaque message possède un jeton de clé éphémère unique jetable.",
            style = MaterialTheme.typography.bodySmall,
            color = Color.LightGray,
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
        )

        // Configuration Inputs
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = BorderStroke(1.dp, BorderSlate)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Message en clair (Brut) :",
                    style = MaterialTheme.typography.labelSmall,
                    color = TechGreen
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = rawMessageText,
                    onValueChange = {
                        rawMessageText = it
                        isDecryptedState = false
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("crypto_plain_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = TechGreen,
                        unfocusedBorderColor = BorderSlate,
                        focusedContainerColor = SlatedDarkBg,
                        unfocusedContainerColor = SlatedDarkBg
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { advanceDoubleRatchet() },
                        colors = ButtonDefaults.buttonColors(containerColor = TechGreen),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("double_ratchet_pulse_btn")
                    ) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Ratchet KDF Key", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
                    }

                    Button(
                        onClick = { isDecryptedState = true },
                        colors = ButtonDefaults.buttonColors(containerColor = LightTealAccent),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("crypto_decrypt_btn")
                    ) {
                        Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Déchiffrer Payload", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Cryptographic state diagram visualization
        Text(
            text = "Détails Techniques Double Ratchet (Élément Actuel)",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(10.dp))

        // Key/IV/Ratchet State Panel
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CodeBg),
            border = BorderStroke(1.dp, BorderSlate)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("ID Étape Ratchet :", color = Color.Gray, fontSize = 12.sp)
                    Text("#$ratchetCount Iteration", color = TechGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Symmetric AES-256 Key :", color = Color.Gray, fontSize = 12.sp)
                    Text(symmetricAesKey.take(16) + "...", color = Color.White, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Vector d'Init (IV AES) :", color = Color.Gray, fontSize = 12.sp)
                    Text(ivBytes, color = Color.White, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                }
                HorizontalDivider(color = BorderSlate, thickness = 1.dp)
                
                // Show Encrypted Payload (Ciphertext)
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Payload Chiffré Transmis (Ciphertext) :", color = Color.Gray, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SlatedDarkBg, RoundedCornerShape(4.dp))
                            .border(BorderStroke(1.dp, BorderSlate))
                            .padding(8.dp)
                    ) {
                        Text(
                            text = if (isDecryptedState) "[Payload Décrypté] -> $rawMessageText" else encryptedMessageBase64,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            color = if (isDecryptedState) TechGreen else Color.White
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Explanations of Forward Secrecy
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Pourquoi cette architecture est inviolable ?",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "A chaque nouveau message envoyé, le système calcule une clé symétrique dérivée différente via une chaîne KDF (KDF Chain). Si une clé de message venait à être compromise par un hacker sur le réseau distribué, l'intrus ne pourrait déchiffrer ni les messages passés (Perfect Forward Secrecy) ni les messages futurs (Post-Compromise Security).",
                    fontSize = 12.sp,
                    color = Color.LightGray
                )
            }
        }
    }
}

// -------------------------------------------------------------
// TAB 5: OFFLINE SYNC QUEUE & LOCAL SQLite DB CACHE
// -------------------------------------------------------------
@Composable
fun OfflineQueueSyncTab(
    viewModel: ChatViewModel,
    mockRemote: MockMessageRemoteDataSource,
    mockLocal: MockMessageLocalDataSource
) {
    val uiState by viewModel.uiState.collectAsState()
    val scope = rememberCoroutineScope()
    var inputOnDraft by remember { mutableStateOf("") }
    
    // Read from state or simulated local cache direct
    val messagesList = uiState.messages

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "3. Cache local & Synchronisation Hors-ligne",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TechGreen
        )
        Text(
            text = "Active le Mode Avion pour tester la file d'attente locale (Outbox Queue SQLite / Room) puis repasse en mode en ligne pour forcer la synchronisation instantanée du cache.",
            style = MaterialTheme.typography.bodySmall,
            color = Color.LightGray,
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
        )

        // Connectivity controls
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = BorderStroke(1.dp, BorderSlate)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Réseau Temps Réel", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                        Text(
                            text = if (uiState.connectionActive) "ONLINE & connecté au WebSocket" else "OFFLINE (Simulateur Mode Avion)",
                            fontSize = 12.sp,
                            color = if (uiState.connectionActive) TechGreen else Color.Red
                        )
                    }
                    Switch(
                        checked = uiState.connectionActive,
                        onCheckedChange = { active ->
                            mockRemote.setConnected(active)
                            viewModel.toggleNetwork(active)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = TechGreen,
                            uncheckedThumbColor = Color.LightGray,
                            uncheckedTrackColor = Color.DarkGray
                        ),
                        modifier = Modifier.testTag("network_toggle_switch")
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Simulated composition outbox draft inserter
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputOnDraft,
                onValueChange = { inputOnDraft = it },
                placeholder = { Text("Écrire pour la file d'attente...", color = Color.Gray, fontSize = 12.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = TechGreen,
                    unfocusedBorderColor = BorderSlate,
                    focusedContainerColor = SurfaceCard,
                    unfocusedContainerColor = SurfaceCard
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("offline_draft_input")
            )

            Button(
                onClick = {
                    if (inputOnDraft.isNotBlank()) {
                        scope.launch {
                            val msg = Message(
                                senderId = "bob_sender_id",
                                receiverId = "alice_recipient_id",
                                content = inputOnDraft,
                                status = if (uiState.connectionActive) MessageStatus.SENT else MessageStatus.ENQUEUED,
                                isEncrypted = true
                            )
                            // Direct insertion simulation
                            mockLocal.saveMessage(MessageEntity.fromDomain(msg))
                            if (uiState.connectionActive) {
                                mockRemote.sendMessage(MessageEntity.fromDomain(msg))
                            } else {
                                viewModel.logArchitecture("SQLite-Queue: Message [${msg.id.take(4)}] mis en file d'attente locale (Status: ENQUEUED).")
                            }
                            inputOnDraft = ""
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = TechGreen),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("add_to_queue_btn")
            ) {
                Text("Poster", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Message Outbox Sync Status Monitor
        Text(
            text = "Statut des Messages en Base SQLite",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = BorderStroke(1.dp, BorderSlate)
        ) {
            if (messagesList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("La base locale est vide. Commencer à envoyer des messages !", color = Color.Gray, fontSize = 12.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    state = rememberLazyListState()
                ) {
                    items(messagesList) { msg ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp, horizontal = 8.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(SlatedDarkBg)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = msg.content,
                                    fontSize = 13.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = "UUID: ${msg.id.take(12)}... • " + SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(msg.timestamp)),
                                    fontSize = 10.sp,
                                    color = Color.Gray
                                )
                            }
                            
                            // Status indicator custom icon
                            Row(
                                modifier = Modifier.padding(start = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                when (msg.status) {
                                    MessageStatus.ENQUEUED -> {
                                        Icon(imageVector = Icons.Default.Info, contentDescription = "En attente", tint = Color.LightGray, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("SQLCache", color = Color.LightGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                    MessageStatus.SENT -> {
                                        Icon(imageVector = Icons.Default.Check, contentDescription = "Envoyé", tint = Color.LightGray, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Sent", color = Color.LightGray, fontSize = 11.sp)
                                    }
                                    MessageStatus.DELIVERED -> {
                                        Row {
                                            Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(12.dp))
                                            Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(12.dp))
                                        }
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Delivered", color = Color.LightGray, fontSize = 11.sp)
                                    }
                                    MessageStatus.READ -> {
                                        Row {
                                            Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = TechGreen, modifier = Modifier.size(12.dp))
                                            Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = TechGreen, modifier = Modifier.size(12.dp))
                                        }
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Read", color = TechGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                    else -> {}
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// GLOBAL ARCHITECT TERMINAL LOG PANEL
// -------------------------------------------------------------
@Composable
fun TerminalSpecConsole(logs: List<String>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .padding(top = 4.dp),
        colors = CardDefaults.cardColors(containerColor = CodeBg),
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(TechGreen)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "CONSOLE ARCHITECTE LOGS (Clean Architecture Execution)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Text(
                    text = "TEMPS RÉEL",
                    fontSize = 10.sp,
                    color = TechGreen,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))

            val scrollState = rememberScrollState()
            // Keep console scrolled to newest logs automatically
            LaunchedEffect(logs.size) {
                scrollState.animateScrollTo(scrollState.maxValue)
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
            ) {
                if (logs.isEmpty()) {
                    Text(
                        text = "> En attente d'interaction. Cliquez sur 'Lancer le Flux d'Envoi' ou passez offline...",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                } else {
                    logs.forEach { log ->
                        Text(
                            text = "> $log",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = if (log.contains("---")) TechGreen else Color.LightGray,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }
    }
}
