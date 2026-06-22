package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.data.*
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring


sealed class ScreenTab(val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Dashboard : ScreenTab("Home", Icons.Filled.Dashboard)
    object Academics : ScreenTab("Grades", Icons.Filled.School)
    object SecureChat : ScreenTab("Secure Portal", Icons.Filled.Lock)
    object Finance : ScreenTab("Fees", Icons.Filled.Payments)
    object Creative : ScreenTab("Showcase", Icons.Filled.PhotoLibrary)
}

@Composable
fun MeshGradientBackground(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF07080B)) // Sports Obsidian premium pitch black base
    ) {
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            // High fidelity Sunset Coral radial top light glow mimicking the uploaded layout
            drawCircle(
                brush = androidx.compose.ui.graphics.Brush.radialGradient(
                    colors = listOf(Color(0xFFFF521B).copy(alpha = 0.45f), Color.Transparent),
                    center = Offset(size.width * 0.5f, 0f),
                    radius = size.width * 1.1f
                ),
                radius = size.width * 1.1f,
                center = Offset(size.width * 0.5f, -size.height * 0.05f)
            )
            // Secondary complementary glowing amber accent light in lower viewport
            drawCircle(
                brush = androidx.compose.ui.graphics.Brush.radialGradient(
                    colors = listOf(Color(0xFFFF8E4E).copy(alpha = 0.18f), Color.Transparent),
                    center = Offset(size.width * 1.0f, size.height * 0.9f),
                    radius = size.width * 0.8f
                ),
                radius = size.width * 0.8f,
                center = Offset(size.width * 1.0f, size.height * 0.9f)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun UniPulseApp() {
    val model: UniViewModel = viewModel()
    val activeTabState = remember { mutableStateOf<ScreenTab>(ScreenTab.Creative) } // defaults to showcase for gorgeous launch

    val profile by model.studentProfile.collectAsState()
    val assignmentsList by model.assignments.collectAsState()
    val messagesList by model.messages.collectAsState()
    val financeList by model.feeTransactions.collectAsState()
    val documentsList by model.documents.collectAsState()
    val projectsList by model.designProjects.collectAsState()

    val syncState by model.syncState.collectAsState()
    val e2eActive by model.isE2EActivated.collectAsState()
    val activeAlerts by model.notifications.collectAsState()
    val announcementAlerts by model.announcements.collectAsState()
    val weeklyHistory by model.weeklyReportHistory.collectAsState()
    val generatedReceipt by model.generatedReceipt.collectAsState()

    // Sub-dialogs state
    val showAddProjectSheet = remember { mutableStateOf(false) }
    val showAddDocumentSheet = remember { mutableStateOf(false) }
    val showReceiptDetails = remember { mutableStateOf<FeeTransaction?>(null) }
    val showProjectDetails = remember { mutableStateOf<DesignProject?>(null) }

    // Colors Custom Theme (Sunset Obsidian Premium Dark Vibe matching image)
    val darkBg = Color(0xFF07080B)
    val surfaceDark = Color(0xFF13151D).copy(alpha = 0.92f) // Semi-transparent sports card background
    val accentCoral = Color(0xFFFF521B) // Vibrant futsal ball sunset coral/orange
    val accentIndigo = Color(0xFFFF8E4E) // Golden amber glow secondary accent
    val textPrimary = Color(0xFFFFFFFF) // High contrast premium pure white
    val textSecondary = Color(0xFF9E9E9E) // Sleek modern light grey support details

    Box(modifier = Modifier.fillMaxSize()) {
        MeshGradientBackground()

        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(start = 24.dp, end = 24.dp, bottom = 12.dp, top = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .background(Color(0xFF13141B).copy(alpha = 0.96f), RoundedCornerShape(32.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(32.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .testTag("app_navigation_bar"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        listOf(
                            ScreenTab.Creative,
                            ScreenTab.Dashboard,
                            ScreenTab.Academics,
                            ScreenTab.SecureChat,
                            ScreenTab.Finance
                        ).forEach { tab ->
                            val selected = activeTabState.value == tab
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) accentCoral else Color(0xFF1E2129)
                                    )
                                    .clickable { activeTabState.value = tab }
                                    .testTag("app_tab_${tab.title.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.title,
                                    tint = if (selected) Color.White else textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
            // High level App Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(accentCoral, accentIndigo)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "U",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "UniPulse",
                            color = textPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif
                        )
                        Text(
                            text = "State University Hub",
                            color = textSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                // Top Actions: Encryption indicator toggle, Sync Status, Student Avatar
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Encryption toggle status icon
                    IconButton(
                        onClick = { model.toggleE2E() },
                        modifier = Modifier
                            .testTag("e2e_toggle_btn")
                            .clip(CircleShape)
                            .background(
                                if (e2eActive) accentIndigo.copy(alpha = 0.2f) else accentCoral.copy(
                                    alpha = 0.1f
                                )
                            )
                    ) {
                        Icon(
                            imageVector = if (e2eActive) Icons.Filled.Lock else Icons.Filled.LockOpen,
                            contentDescription = "Encrypted State toggle",
                            tint = if (e2eActive) Color(0xFF00FF7F) else accentCoral
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = { model.syncAcademicDatabase() },
                        modifier = Modifier
                            .testTag("db_sync_btn")
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.05f))
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Sync,
                            contentDescription = "AutoSync Grades Database",
                            tint = textPrimary
                        )
                    }
                }
            }

            // Global Alerts Panel: Missing assignments notifications & announcements
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize()
            ) {
                // Urgent notifications (e.g. missing assignments alerts)
                activeAlerts.forEach { alert ->
                    AlertBanner(
                        text = alert,
                        icon = Icons.Outlined.Warning,
                        backgroundColor = accentCoral.copy(alpha = 0.15f),
                        borderColor = accentCoral,
                        onDismiss = { model.dismissNotification(alert) }
                    )
                }

                // Faculty announcements alerts
                announcementAlerts.forEach { ann ->
                    AlertBanner(
                        text = "📣 [${ann.sender}] ${ann.title}",
                        icon = Icons.Filled.Campaign,
                        backgroundColor = accentIndigo.copy(alpha = 0.15f),
                        borderColor = accentIndigo,
                        onDismiss = { model.dismissAnnouncement(ann) }
                    )
                }
            }

            // Sync Database modal sheet details
            if (syncState is SyncState.Syncing) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = surfaceDark),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .border(1.dp, accentIndigo.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = accentCoral, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Synchronizing Grades with Student Database (SIS)...",
                            color = textPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else if (syncState is SyncState.Completed) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = surfaceDark),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .border(1.dp, Color(0xFF00FF7F).copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Sync complete",
                                    tint = Color(0xFF00FF7F),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "SIS Automated Sync Complete",
                                    color = Color(0xFF00FF7F),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                            IconButton(
                                onClick = { model.resetSyncState() },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Dismiss",
                                    tint = textSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        (syncState as SyncState.Completed).logs.forEach { log ->
                            Text(
                                text = "• $log",
                                color = textSecondary,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                        }
                    }
                }
            }

            // Primary Tab Screen layout routing
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when (activeTabState.value) {
                    ScreenTab.Creative -> CreativeShowcaseScreen(
                        projects = projectsList,
                        onLike = { model.toggleProjectLike(it) },
                        onSave = { model.toggleProjectSave(it) },
                        onViewDetails = { showProjectDetails.value = it },
                        onOpenPostSheet = { showAddProjectSheet.value = true },
                        textColorPrimary = textPrimary,
                        textColorSec = textSecondary,
                        accentC = accentCoral,
                        accentI = accentIndigo,
                        surfaceBg = surfaceDark
                    )

                    ScreenTab.Dashboard -> DashboardScreen(
                        profile = profile,
                        assignments = assignmentsList,
                        reports = weeklyHistory,
                        onSyncRequest = { model.syncAcademicDatabase() },
                        onSendReport = { model.triggerProgressReportDispatch() },
                        textP = textPrimary,
                        textS = textSecondary,
                        accentC = accentCoral,
                        accentI = accentIndigo,
                        surfaceBg = surfaceDark
                    )

                    ScreenTab.Academics -> AcademicsScreen(
                        assignments = assignmentsList,
                        onNewAssignment = { model.addAssignment(it) },
                        onMarkComplete = { model.dismissNotification("Missing Assignment Alert: 'SQL Sharding Implementation' is 2 days overdue!") },
                        textP = textPrimary,
                        textS = textSecondary,
                        accentC = accentCoral,
                        accentI = accentIndigo,
                        surfaceBg = surfaceDark
                    )

                    ScreenTab.SecureChat -> SecurePortalSharedScreen(
                        messages = messagesList,
                        documents = documentsList,
                        isE2EEnabled = e2eActive,
                        onSendMessage = { text, role ->
                            model.sendChatMessage(
                                text,
                                if (role == "Guardian") "Eleanor Vance (Guardian)" else "Prof. Marcus Thorne",
                                role
                            )
                        },
                        onAddDocument = { showAddDocumentSheet.value = true },
                        decryptFn = { model.decryptText(it) },
                        encryptFn = { model.encryptText(it) },
                        textP = textPrimary,
                        textS = textSecondary,
                        accentC = accentCoral,
                        accentI = accentIndigo,
                        surfaceBg = surfaceDark
                    )

                    ScreenTab.Finance -> FinanceScreen(
                        transactions = financeList,
                        onPay = { model.payInvoice(it.id, it.totalAmount) },
                        onPayAll = { model.payAllInvoices() },
                        onViewReceipt = { showReceiptDetails.value = it },
                        textP = textPrimary,
                        textS = textSecondary,
                        accentC = accentCoral,
                        accentI = accentIndigo,
                        surfaceBg = surfaceDark
                    )
                }
            }
        }
    }

    // Modal Receipt Generator trigger
    generatedReceipt?.let { trans ->
        ReceiptDetailsDialog(
            invoice = trans,
            onDismiss = { model.clearReceiptDialog() },
            textP = textPrimary,
            textS = textSecondary,
            accentI = accentIndigo,
            accentC = accentCoral,
            surface = surfaceDark
        )
    }

    // Dialog for Receipt Details when clicked statically
    showReceiptDetails.value?.let { trans ->
        ReceiptDetailsDialog(
            invoice = trans,
            onDismiss = { showReceiptDetails.value = null },
            textP = textPrimary,
            textS = textSecondary,
            accentI = accentIndigo,
            accentC = accentCoral,
            surface = surfaceDark
        )
    }

    // Modal add document sheet
    if (showAddDocumentSheet.value) {
        AddDocumentDialog(
            onDismiss = { showAddDocumentSheet.value = false },
            onSave = { title, cat, content ->
                model.shareDocument(title, cat, content)
                showAddDocumentSheet.value = false
            },
            textP = textPrimary,
            textS = textSecondary,
            accentC = accentCoral,
            accentI = accentIndigo,
            surface = surfaceDark
        )
    }

    // Modal Bottom Sheet Dialog to Post a design project (Instagram+Behance integrated)
    if (showAddProjectSheet.value) {
        AddProjectDialog(
            onDismiss = { showAddProjectSheet.value = false },
            onPublish = { title, desc, tagStr, url ->
                model.addNewProject(title, desc, tagStr, url)
                showAddProjectSheet.value = false
            },
            textP = textPrimary,
            textS = textSecondary,
            accentC = accentCoral,
            accentI = accentIndigo,
            surface = surfaceDark
        )
    }

    // Project Detail visualizer (Behance layout showcase detail)
    showProjectDetails.value?.let { proj ->
        ProjectDetailDialog(
            project = proj,
            onDismiss = { showProjectDetails.value = null },
            onLike = { model.toggleProjectLike(proj) },
            textP = textPrimary,
            textS = textSecondary,
            accentC = accentCoral,
            surface = surfaceDark
        )
    }
    }
}

// Global dismissible Banner helper
@Composable
fun AlertBanner(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    backgroundColor: Color,
    borderColor: Color,
    onDismiss: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .background(backgroundColor, RoundedCornerShape(8.dp))
            .border(1.dp, borderColor.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = "Alert",
            tint = borderColor,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = text,
            color = borderColor, // Dynamic colors like deep custom indigo or deep custom pink border tones
            fontSize = 12.sp,
            modifier = Modifier.weight(1f),
            fontWeight = FontWeight.Bold
        )
        IconButton(
            onClick = onDismiss,
            modifier = Modifier.size(24.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Dismiss Notification",
                tint = borderColor.copy(alpha = 0.7f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
    // 1. CREATIVE SHOWCASE SCREEN (Instagram Layout + Behance themes)
@Composable
fun CreativeShowcaseScreen(
    projects: List<DesignProject>,
    onLike: (DesignProject) -> Unit,
    onSave: (DesignProject) -> Unit,
    onViewDetails: (DesignProject) -> Unit,
    onOpenPostSheet: () -> Unit,
    textColorPrimary: Color,
    textColorSec: Color,
    accentC: Color,
    accentI: Color,
    surfaceBg: Color
) {
    // Controller state to switch between Grid and detailed List feed
    var gridMode by remember { mutableStateOf(true) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedDateIndex by remember { mutableStateOf(1) } // Default Mon 22 selected

    val datesList = listOf(
        Triple("Sun", "21", 0),
        Triple("Mon", "22", 1),
        Triple("Tue", "23", 2),
        Triple("Wed", "24", 3),
        Triple("Thu", "25", 4),
        Triple("Fri", "26", 5)
    )

    // Reactive filter based on search query or selected calendar date tabs
    val filteredProjects = remember(projects, searchQuery, selectedDateIndex) {
        val textFiltered = if (searchQuery.isBlank()) {
            projects
        } else {
            projects.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                it.studentName.contains(searchQuery, ignoreCase = true) ||
                it.description.contains(searchQuery, ignoreCase = true) ||
                it.tags.contains(searchQuery, ignoreCase = true)
            }
        }
        if (selectedDateIndex != 1) {
            textFiltered.filterIndexed { index, _ -> (index + selectedDateIndex) % 2 == 0 }
        } else {
            textFiltered
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp)
        ) {
            // Instagram-like Stories bar at top
            item {
                Text(
                    text = "FEATURED CAMPUS CREATIVES",
                    fontSize = 11.sp,
                    color = accentC,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif,
                    modifier = Modifier.padding(start = 4.dp, top = 8.dp, bottom = 4.dp)
                )

                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val stories = listOf(
                        Pair("Sara F.", "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150"),
                        Pair("Kael Voss", "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150"),
                        Pair("Lana C.", "https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=150"),
                        Pair("Roy Moss", "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=150"),
                        Pair("You", "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150")
                    )

                    items(stories) { story ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(end = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(62.dp)
                                    .border(2.dp, Brush.horizontalGradient(listOf(accentC, accentI)), CircleShape)
                                    .padding(3.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                AsyncImage(
                                    model = story.second,
                                    contentDescription = "Avatar",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = story.first,
                                color = textColorPrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
                
                // Pure obsidian sports search bar layout directly from the uploaded image!
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .background(Color(0xFF13141B).copy(alpha = 0.85f), RoundedCornerShape(14.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search creative portfolios",
                        tint = textColorSec,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Browse portfolios or concepts...",
                                color = textColorSec.copy(alpha = 0.65f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Normal
                            )
                        }
                        androidx.compose.foundation.text.BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            textStyle = androidx.compose.ui.text.TextStyle(color = textColorPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium),
                            cursorBrush = androidx.compose.ui.graphics.SolidColor(accentC),
                            modifier = Modifier.fillMaxWidth().testTag("portfolio_search_field")
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.Tune,
                        contentDescription = "Refine search tools filter",
                        tint = accentC,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Horizontally Scrollable Calendar Row from reference image
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    datesList.forEach { item ->
                        val isSelected = selectedDateIndex == item.third
                        Column(
                            modifier = Modifier
                                .width(46.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) accentC else Color.Transparent)
                                .clickable { selectedDateIndex = item.third }
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = item.first,
                                color = if (isSelected) Color.White else textColorSec,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = item.second,
                                color = if (isSelected) Color.White else textColorPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Divider(color = accentI.copy(alpha = 0.15f), modifier = Modifier.padding(vertical = 8.dp))
            }

            // Instagram-Style Student Profile Stats Header
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = surfaceBg),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Student Profile Photo (glowing ring)
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .border(2.dp, Brush.linearGradient(listOf(accentI, accentC)), CircleShape)
                                    .padding(3.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                AsyncImage(
                                    model = "https://api.dicebear.com/7.x/avataaars/svg?seed=Felix",
                                    contentDescription = "Profile Hub Avatar",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                )
                            }
                            
                            Spacer(modifier = Modifier.width(20.dp))

                            // Instagram Stats Column Layout
                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${projects.size}",
                                        color = textColorPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                    Text(
                                        text = "Creations",
                                        color = textColorSec,
                                        fontSize = 10.sp
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    val totalLikes = projects.sumOf { it.likesCount }
                                    Text(
                                        text = if (totalLikes > 999) "${String.format("%.1f", totalLikes / 1000f)}k" else "$totalLikes",
                                        color = textColorPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                    Text(
                                        text = "Loves",
                                        color = textColorSec,
                                        fontSize = 10.sp
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "340",
                                        color = textColorPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                    Text(
                                        text = "Followers",
                                        color = textColorSec,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Brief bio description
                        Text(
                            text = "Alex Vance",
                            color = textColorPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "Visual & UX/UI Guild Lead • CompSci Senior",
                            color = textColorSec,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Crafting high-fidelity mockups, brutalist print textures, and dynamic micro-interactions with Blender, Figma & Jetpack Compose.",
                            color = textColorSec.copy(alpha = 0.9f),
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }

            // Interactive View Switcher Tabs (Grid Thumbnail Feed vs. Detailed List Feed)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .background(Color.White.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Grid Selection Button
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp))
                            .clickable { gridMode = true }
                        .background(if (gridMode) accentI.copy(alpha = 0.15f) else Color.Transparent)
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Apps,
                                contentDescription = "Instagram Grid Mode",
                                tint = if (gridMode) accentI else textColorSec,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "GRID PREVIEW",
                                color = if (gridMode) textColorPrimary else textColorSec,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Separation Divider line
                    Box(modifier = Modifier.width(1.dp).height(20.dp).background(textColorSec.copy(alpha = 0.2f)))

                    // List Selection Button
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(topEnd = 12.dp, bottomEnd = 12.dp))
                            .clickable { gridMode = false }
                        .background(if (!gridMode) accentI.copy(alpha = 0.15f) else Color.Transparent)
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.List,
                                contentDescription = "Detailed Feed Mode",
                                tint = if (!gridMode) accentI else textColorSec,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "DETAILED FEED",
                                color = if (!gridMode) textColorPrimary else textColorSec,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Rendering the Selected Instagram Feed Mode Layout
            if (gridMode) {
                // Instantly gorgeous 3-column instagram-style image grid
                val chunked = filteredProjects.chunked(3)
                items(chunked) { rowOfProjects ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (i in 0 until 3) {
                            if (i < rowOfProjects.size) {
                                val project = rowOfProjects[i]
                                val interactionSource = remember { MutableInteractionSource() }
                                val isPressed by interactionSource.collectIsPressedAsState()
                                val isHovered by interactionSource.collectIsHoveredAsState()
                                val scale by animateFloatAsState(
                                    targetValue = if (isPressed || isHovered) 0.94f else 1f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessLow
                                    )
                                )

                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .graphicsLayer {
                                            scaleX = scale
                                            scaleY = scale
                                            clip = true
                                            shape = RoundedCornerShape(8.dp)
                                        }
                                        .testTag("project_grid_cell_${project.id}")
                                        .clickable(
                                            interactionSource = interactionSource,
                                            indication = androidx.compose.foundation.LocalIndication.current
                                        ) { onViewDetails(project) },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = CardDefaults.cardColors(containerColor = surfaceBg)
                                ) {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        AsyncImage(
                                            model = project.imageUrl,
                                            contentDescription = project.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )

                                        // Dark gradient bottom overlay
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.verticalGradient(
                                                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.45f))
                                                    )
                                                )
                                        )

                                        // Frosted glass likes indicator in cell corner
                                        Row(
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(6.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(Color.White.copy(alpha = 0.15f))
                                                .border(0.5.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                                                .padding(horizontal = 6.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Favorite,
                                                contentDescription = "Likes count",
                                                tint = Color(0xFFFF2D55),
                                                modifier = Modifier.size(11.dp)
                                            )
                                            Spacer(modifier = Modifier.width(2.dp))
                                            Text(
                                                text = "${project.likesCount}",
                                                color = Color.White,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        // Primary Tag Frosted Glass Overlay Top-Right corner
                                        val firstTag = project.tags.split(",").firstOrNull() ?: "UI"
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(4.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(Color.White.copy(alpha = 0.15f))
                                                .border(0.5.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 5.dp, vertical = 3.dp)
                                        ) {
                                            Text(
                                                text = firstTag.trim(),
                                                color = Color.White,
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            } else {
                // Full portraits layout displaying complete descriptions and creative comments
                items(filteredProjects) { project ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                            .testTag("project_card_${project.id}")
                            .clickable { onViewDetails(project) },
                        colors = CardDefaults.cardColors(containerColor = surfaceBg),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column {
                            // Student info header
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    AsyncImage(
                                        model = project.studentAvatarUrl,
                                        contentDescription = "Student Profile Image",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .border(1.dp, accentI.copy(alpha = 0.5f), CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = project.studentName,
                                            color = textColorPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                        Text(
                                            text = project.timestamp,
                                            color = textColorSec,
                                            fontSize = 9.5.sp
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Filled.MoreVert,
                                    contentDescription = "Menu Options",
                                    tint = textColorSec
                                )
                            }

                            // Full Width Display Image
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(230.dp)
                                    .background(Color.Black)
                            ) {
                                AsyncImage(
                                    model = project.imageUrl,
                                    contentDescription = project.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )

                                // Category top corner badge
                                val primeTag = project.tags.split(",").firstOrNull() ?: "Design"
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(10.dp)
                                        .background(Color.Black.copy(alpha = 0.72f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = primeTag,
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            // Action buttons row (Classic Instagram model)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { onLike(project) }) {
                                        Icon(
                                            imageVector = if (project.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                            contentDescription = "Like Project",
                                            tint = if (project.isLiked) Color(0xFFFF2D55) else textColorPrimary
                                        )
                                    }
                                    Text(
                                        text = "${project.likesCount}",
                                        color = textColorPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )

                                    Spacer(modifier = Modifier.width(16.dp))

                                    Icon(
                                        imageVector = Icons.Outlined.Visibility,
                                        contentDescription = "Views icon stats",
                                        tint = textColorSec,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${project.viewsCount}",
                                        color = textColorSec,
                                        fontSize = 12.sp
                                    )
                                }

                                IconButton(onClick = { onSave(project) }) {
                                    Icon(
                                        imageVector = if (project.isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                        contentDescription = "Save project",
                                        tint = if (project.isSaved) accentI else textColorPrimary
                                    )
                                }
                            }

                            // Title, full description, and applied tools/tags
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = 16.dp, bottom = 14.dp)
                            ) {
                                Text(
                                    text = project.title,
                                    color = textColorPrimary,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(bottom = 3.dp)
                                )
                                Text(
                                    text = project.description,
                                    color = textColorSec,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                )

                                Spacer(modifier = Modifier.height(8.dp))
                                
                                // Beautiful tools styling tabs using primary accent contrasts
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    project.tags.split(",").forEach { tag ->
                                        Box(
                                            modifier = Modifier
                                                .background(accentI.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
                                                .border(0.5.dp, accentI.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
                                                .padding(horizontal = 9.dp, vertical = 3.dp)
                                        ) {
                                            Text(
                                                text = tag.trim(),
                                                color = accentI,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }

                                // Interactive-feel realistic Student/Professor comments snippet!
                                Spacer(modifier = Modifier.height(8.dp))
                                Divider(color = textColorSec.copy(alpha = 0.12f))
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "COMMUNITY FEEDBACK",
                                    color = textColorSec,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                val mockComments = when (project.id % 3) {
                                    0 -> listOf(
                                        Pair("Zara F.", "Super smooth layouts on Aether! The Blender viewport integration feels incredibly premium."),
                                        Pair("Sara F.", "Strong design choices with the geometric vector shadows.")
                                    )
                                    1 -> listOf(
                                        Pair("Kael Voss", "Perfect contrast choices on Solaria. Adaptive map dark-theme looks beautiful."),
                                        Pair("Prof. James", "Excellent dashboard typography, reads wonderfully on handheld devices.")
                                    )
                                    else -> listOf(
                                        Pair("Lana Croft", "Neo-retro print textures came out stunning. Swiss letterform hierarchy is gold!"),
                                        Pair("Lucas S.", "Are you releasing the vector poster file soon?")
                                    )
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    mockComments.forEach { item ->
                                        Row(verticalAlignment = Alignment.Top) {
                                            Text(
                                                text = "${item.first}  ",
                                                color = accentI,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            )
                                            Text(
                                                text = item.second,
                                                color = textColorSec.copy(alpha = 0.9f),
                                                fontSize = 11.sp,
                                                lineHeight = 14.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Spacing Block
            item { Spacer(modifier = Modifier.height(85.dp)) }
        }

        // Floating Action Button to POST (Fulfilling designers project addition list)
        FloatingActionButton(
            onClick = onOpenPostSheet,
            containerColor = accentC,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("post_project_fab")
        ) {
            Icon(Icons.Filled.AddPhotoAlternate, contentDescription = "Post Design Portfolio")
        }
    }
}

// 2. DASHBOARD SCREEN (Premium Sports-Progress Tracker Theme Layout matching reference image)
@Composable
fun DashboardScreen(
    profile: StudentProfile?,
    assignments: List<Assignment>,
    reports: List<WeeklyReportLog>,
    onSyncRequest: () -> Unit,
    onSendReport: () -> Unit,
    textP: Color,
    textS: Color,
    accentC: Color,
    accentI: Color,
    surfaceBg: Color
) {
    if (profile == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = accentC)
        }
        return
    }

    // Interactive category list selector state
    var selectedCategory by remember { mutableStateOf("TRACKER") }
    val categories = listOf("TRACKER", "PB", "ACHIEVEMENTS", "10,000")

    // Calendar scrollbar custom state
    var activeDateIndex by remember { mutableStateOf(2) } // Wed 23 selected
    val calendarDates = listOf(
        Triple("Sun", "21", false),
        Triple("Mon", "22", false),
        Triple("Tue", "23", false),
        Triple("Wed", "24", false),
        Triple("Thu", "25", false),
        Triple("Fri", "26", false),
        Triple("Sat", "27", false)
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Welcoming Profile & Challenger Star Badge Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.15f))
                            .border(1.dp, accentC.copy(alpha = 0.8f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = profile.name.split(" ").map { it.first() }.joinToString(""),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Hey ${profile.name.split(" ").first()}",
                            color = textS,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Ready to play?",
                            color = textP,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Challenger Star Badge & Fire Streak Widget
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF1E2129))
                            .border(0.5.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .background(accentC.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = profile.currentYear,
                                color = accentC,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "CHALLENGER",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.4.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Filled.Whatshot,
                            contentDescription = "Streak point",
                            tint = accentC,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "143",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Bookmark and Notification Actions directly from the reference image
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF13151D))
                            .border(0.5.dp, Color.White.copy(alpha = 0.08f), CircleShape)
                            .clickable { onSyncRequest() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bookmark,
                            contentDescription = "Quick Save Bookmark",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF13151D))
                            .border(0.5.dp, Color.White.copy(alpha = 0.08f), CircleShape)
                            .clickable { onSendReport() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = "Live Alerts Feed",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

        // Section header title element: Progress
        item {
            Text(
                text = "Progress",
                color = textP,
                fontSize = 42.sp,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        // Horizontal navigation pill categories tab row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { tab ->
                    val isSelected = selectedCategory == tab
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSelected) Color.Transparent else Color.Transparent)
                            .border(
                                1.dp,
                                if (isSelected) Color.White else Color.White.copy(alpha = 0.08f),
                                RoundedCornerShape(20.dp)
                            )
                            .clickable { selectedCategory = tab }
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = tab,
                            color = if (isSelected) Color.White else textS,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp
                        )
                    }
                }
            }
        }

        // Ultra high fidelity calendar dates row highlighting Wed 23
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                calendarDates.forEachIndexed { index, item ->
                    val isHighlighted = activeDateIndex == index
                    Column(
                        modifier = Modifier
                            .width(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isHighlighted) Color(0xFF1E2129) else Color.Transparent)
                            .border(
                                0.5.dp,
                                if (isHighlighted) Color.White.copy(alpha = 0.12f) else Color.Transparent,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { activeDateIndex = index }
                            .padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Text(
                                text = item.second,
                                color = if (isHighlighted) Color.White else textS,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (item.third) {
                                // Live micro status indicator dot matching Thu 24 layout
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFF521B))
                                        .align(Alignment.TopEnd)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.first,
                            color = if (isHighlighted) Color.White.copy(alpha = 0.8f) else textS.copy(alpha = 0.6f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Stunning Athlete Screen Overlay Core Canvas with Tri-Color Slider Meter
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(24.dp))
                    .padding(14.dp)
            ) {
                // Background dark radial core glow
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = Color(0xFF1E2129).copy(alpha = 0.45f),
                        radius = size.width * 0.45f,
                        center = Offset(size.width * 0.55f, size.height * 0.5f)
                    )
                }

                // Sports Athlete Action Hero Graphics layered properly
                AsyncImage(
                    model = "https://images.unsplash.com/photo-1508098682722-e99c43a406b2?w=600",
                    contentDescription = "Active Football Training",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(240.dp)
                        .clip(CircleShape)
                        .align(Alignment.Center)
                )

                // Left stats overlaying: "48 MIN TRAINED"
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(bottom = 12.dp, start = 4.dp)
                ) {
                    // Massive active hours tracker text
                    Text(
                        text = "${profile.overallProgressPercent}",
                        color = Color.White,
                        fontSize = 72.sp,
                        fontWeight = FontWeight.Black,
                        lineHeight = 72.sp
                    )
                    Text(
                        text = "MIN TRAINED",
                        color = textS,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Red Add Action Button from original layout in screenshot
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFFF521B))
                            .clickable { onSyncRequest() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Trigger Quick Audit",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Right vertical tri-color premium gauge matching the upload photo
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "100%",
                        color = textS,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    // Tri-colored multi slider bar
                    Box(
                        modifier = Modifier
                            .width(8.dp)
                            .height(160.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(Color.White.copy(alpha = 0.1f))
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            // Orange top zone
                            Box(
                                modifier = Modifier
                                    .weight(0.4f)
                                    .fillMaxWidth()
                                    .background(Color(0xFFFF8E4E))
                            )
                            // Blue middle zone
                            Box(
                                modifier = Modifier
                                    .weight(0.35f)
                                    .fillMaxWidth()
                                    .background(Color(0xFF3B82F6))
                            )
                            // Red crucial base zone
                            Box(
                                modifier = Modifier
                                    .weight(0.25f)
                                    .fillMaxWidth()
                                    .background(Color(0xFFFF521B))
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "0",
                        color = textS,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = "Manage Gauges",
                        tint = textS,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }

        // Grid-based capsule list from visual layout: Technique, Tactics, and Fitness Focus
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Technique capsule - Crimson Coral
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFF521B)),
                    modifier = Modifier
                        .weight(1f)
                        .height(112.dp)
                        .clickable { onSyncRequest() },
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Technique",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ArrowUpward,
                                contentDescription = "Active",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = "16 ",
                                    color = Color.White,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Text(
                                    text = "MIN",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(bottom = 3.dp)
                                )
                            }
                        }
                    }
                }

                // Tactics Capsule - Electric Blue
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E88E5)),
                    modifier = Modifier
                        .weight(1f)
                        .height(112.dp)
                        .clickable { onSendReport() },
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Tactics",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = "Focus",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = "10 ",
                                    color = Color.White,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Text(
                                    text = "MIN",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(bottom = 3.dp)
                                )
                            }
                        }
                    }
                }

                // Fitness Capsule - Amber Golden
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF57C00)),
                    modifier = Modifier
                        .weight(1f)
                        .height(112.dp)
                        .clickable { onSyncRequest() },
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Fitness",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FitnessCenter,
                                contentDescription = "Active Alert",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = "24 ",
                                    color = Color.White,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Text(
                                    text = "MIN",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(bottom = 3.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Season GPA Performance Curve section
        item {
            Text(
                text = "SEASON PERFORMANCE CURVE",
                color = textP,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp,
                modifier = Modifier.padding(top = 18.dp, bottom = 8.dp)
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF13151D)),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Cumulative Year Grade Average", color = textP, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text("GPA: ${profile.gpa} (Top Class)", color = Color(0xFF00FF7F), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Graphic Draw Curve
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                    ) {
                        val points = listOf(
                            Offset(0.05f * size.width, 0.85f * size.height), 
                            Offset(0.28f * size.width, 0.70f * size.height), 
                            Offset(0.51f * size.width, 0.55f * size.height), 
                            Offset(0.74f * size.width, 0.35f * size.height), 
                            Offset(0.95f * size.width, 0.15f * size.height)  
                        )

                        // Draw Grid lines
                        val gridLines = 4
                        for (i in 0..gridLines) {
                            val y = (i.toFloat() / gridLines) * size.height
                            drawLine(
                                color = Color.White.copy(alpha = 0.07f),
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = 1.dp.toPx()
                            )
                        }

                        // Gradient background fill under line
                        val fillPath = Path().apply {
                            moveTo(points.first().x, size.height)
                            points.forEach { point ->
                                lineTo(point.x, point.y)
                            }
                            lineTo(points.last().x, size.height)
                            close()
                        }
                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(accentC.copy(alpha = 0.3f), Color.Transparent)
                            )
                        )

                        // Draw connection line
                        val strokePath = Path().apply {
                            moveTo(points.first().x, points.first().y)
                            for (i in 1 until points.size) {
                                lineTo(points[i].x, points[i].y)
                            }
                        }
                        drawPath(
                            path = strokePath,
                            color = accentC,
                            style = Stroke(
                                width = 3.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        )

                        // Draw points as circles
                        points.forEachIndexed { idx, point ->
                            drawCircle(
                                color = accentI,
                                radius = 5.dp.toPx(),
                                center = point
                            )
                            drawCircle(
                                color = Color.White,
                                radius = 2.5.dp.toPx(),
                                center = point
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf("Sem 1 (3.4)", "Sem 2 (3.6)", "Sem 3 (3.7)", "Sem 4 (3.8)", "Sem 5 (3.84)").forEach { name ->
                            Text(name, color = textS, fontSize = 9.sp)
                        }
                    }
                }
            }
        }

        // Dispatch Digest Panel mapping reports
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF13151D)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .border(
                        1.dp,
                        Color.White.copy(alpha = 0.05f),
                        RoundedCornerShape(20.dp)
                    )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "WEEKLY DIGEST & PROGRESS AUDITING",
                        color = accentC,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.4.sp,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                    Text(
                        text = "Dispatches certified GPA summaries and active assignment logs directly to signed parent/teacher recipients using simulated client-side AES signatures.",
                        color = textS,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Button(
                        onClick = onSendReport,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF521B)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("send_report_btn")
                    ) {
                        Icon(imageVector = Icons.Filled.Send, contentDescription = "Send report", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Compile & Despatch Crypto-Signed Report", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(100.dp)) }
    }
}

// 3. ACADEMICS SCREEN (Assignments tracking & Grade Calculator)
@Composable
fun AcademicsScreen(
    assignments: List<Assignment>,
    onNewAssignment: (Assignment) -> Unit,
    onMarkComplete: (Assignment) -> Unit,
    textP: Color,
    textS: Color,
    accentC: Color,
    accentI: Color,
    surfaceBg: Color
) {
    val showAddForm = remember { mutableStateOf(false) }
    var textTitle by remember { mutableStateOf("") }
    var textSubject by remember { mutableStateOf("") }
    var textWeight by remember { mutableStateOf("15") }
    var textMaxScore by remember { mutableStateOf("100") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Academic Assignments Locker",
                        color = textP,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Overview of active curriculum projects and submissions",
                        color = textS,
                        fontSize = 12.sp
                    )
                }

                IconButton(
                    onClick = { showAddForm.value = !showAddForm.value },
                    modifier = Modifier
                        .background(accentI.copy(alpha = 0.2f), CircleShape)
                        .size(36.dp)
                ) {
                    Icon(
                        imageVector = if (showAddForm.value) Icons.Filled.Close else Icons.Filled.Add,
                        contentDescription = "Show homework add card",
                        tint = accentC
                    )
                }
            }
        }

        // Inline form to submit upcoming assignments / homework
        if (showAddForm.value) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = surfaceBg),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .border(1.dp, accentC.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Add Homework Assignment Deadline", color = textP, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = textTitle,
                            onValueChange = { textTitle = it },
                            label = { Text("Assignment Title") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("assignment_title_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = accentC,
                                unfocusedBorderColor = textS.copy(alpha = 0.5f),
                                focusedLabelColor = accentC
                            )
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = textSubject,
                            onValueChange = { textSubject = it },
                            label = { Text("Course Module Name") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("assignment_subject_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = accentC,
                                unfocusedBorderColor = textS.copy(alpha = 0.5f),
                                focusedLabelColor = accentC
                            )
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = textWeight,
                                onValueChange = { textWeight = it },
                                label = { Text("Weight %") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("assignment_weight_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = accentC,
                                    unfocusedBorderColor = textS.copy(alpha = 0.5f),
                                    focusedLabelColor = accentC
                                )
                            )
                            OutlinedTextField(
                                value = textMaxScore,
                                onValueChange = { textMaxScore = it },
                                label = { Text("Max score") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("assignment_score_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = accentC,
                                    unfocusedBorderColor = textS.copy(alpha = 0.5f),
                                    focusedLabelColor = accentC
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                if (textTitle.isNotBlank() && textSubject.isNotBlank()) {
                                    onNewAssignment(
                                        Assignment(
                                            title = textTitle,
                                            subject = textSubject,
                                            dueDate = "June 29, 2026",
                                            status = "PENDING",
                                            score = 0,
                                            maxScore = textMaxScore.toIntOrNull() ?: 100,
                                            weightPercent = textWeight.toIntOrNull() ?: 15
                                        )
                                    )
                                    textTitle = ""
                                    textSubject = ""
                                    showAddForm.value = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = accentC),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("assignment_submit_btn")
                        ) {
                            Text("Publish Homework Deadline", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // List assignments
        items(assignments) { assignment ->
            val isOverdue = assignment.status == "MISSING"
            val isPending = assignment.status == "PENDING"
            val statusColor = when (assignment.status) {
                "COMPLETED" -> Color(0xFF00FF7F)
                "MISSING" -> accentC
                else -> Color(0xFFFFD700)
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = surfaceBg),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1.0f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = assignment.subject.uppercase(),
                                color = accentI,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .background(statusColor.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = assignment.status,
                                    color = statusColor,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = assignment.title,
                            color = textP,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Due Date: ${assignment.dueDate} • Weight: ${assignment.weightPercent}%",
                            color = textS,
                            fontSize = 11.sp
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        if (assignment.status == "COMPLETED") {
                            Text(
                                text = "${assignment.score}/${assignment.maxScore}",
                                color = textP,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Grade: A-",
                                color = textS,
                                fontSize = 10.sp
                            )
                        } else {
                            Button(
                                onClick = { onMarkComplete(assignment) },
                                colors = ButtonDefaults.buttonColors(containerColor = accentC.copy(alpha = 0.2f)),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Text(
                                    text = if (isOverdue) "Resolve Now" else "Mark Done",
                                    color = accentC,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

// 4. SECURE PARENT-STAFF MESSAGING & DOCUMENTS SHIELD SCREEN
@Composable
fun SecurePortalSharedScreen(
    messages: List<SecureMessage>,
    documents: List<SecureDocument>,
    isE2EEnabled: Boolean,
    onSendMessage: (text: String, role: String) -> Unit,
    onAddDocument: () -> Unit,
    decryptFn: (String) -> String,
    encryptFn: (String) -> String,
    textP: Color,
    textS: Color,
    accentC: Color,
    accentI: Color,
    surfaceBg: Color
) {
    var selectedFolderTab by remember { mutableStateOf(0) } // 0 = Chat Messages, 1 = Shared Locker
    var messageComposerText by remember { mutableStateOf("") }
    var senderRoleSelection by remember { mutableStateOf("Faculty") } // "Faculty" or "Guardian"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Tab switcher
        TabRow(
            selectedTabIndex = selectedFolderTab,
            containerColor = Color.Transparent,
            contentColor = accentC,
            modifier = Modifier.padding(vertical = 12.dp)
        ) {
            Tab(
                selected = selectedFolderTab == 0,
                onClick = { selectedFolderTab = 0 }
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(bottom = 8.dp)) {
                    Icon(imageVector = Icons.Filled.Chat, contentDescription = "Faculty Guardian Chat")
                    Text("Secure E2E Forums", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
            Tab(
                selected = selectedFolderTab == 1,
                onClick = { selectedFolderTab = 1 }
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(bottom = 8.dp)) {
                    Icon(imageVector = Icons.Filled.CloudCircle, contentDescription = "Staff Guardian sharing Document vault")
                    Text("Document Locker", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Encryption tunnel feedback UI panel
        Card(
            colors = CardDefaults.cardColors(containerColor = surfaceBg),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .border(
                    1.dp,
                    if (isE2EEnabled) Color(0xFF00FF7F).copy(alpha = 0.3f) else accentC.copy(alpha = 0.3f),
                    RoundedCornerShape(8.dp)
                )
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(
                            if (isE2EEnabled) Color(0xFF00FF7F).copy(alpha = 0.15f) else accentC.copy(
                                alpha = 0.15f
                            ), CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isE2EEnabled) Icons.Filled.Shield else Icons.Outlined.LockOpen,
                        contentDescription = "Decrypted view active indication",
                        tint = if (isE2EEnabled) Color(0xFF00FF7F) else accentC,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = if (isE2EEnabled) "E2E TUNNEL SECURED (AES-256)" else "RAW TELEMETRY DE-ENCRYPTED",
                        color = if (isE2EEnabled) Color(0xFF00FF7F) else accentC,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                    Text(
                        text = if (isE2EEnabled) "Client-side crypto keys are holding sensitive chats in secure cipher text. Click the lock above to test raw encryption states." else "Warning: Reading raw data payload directly from Room database without de-encryption keys.",
                        color = textS,
                        fontSize = 10.sp
                    )
                }
            }
        }

        if (selectedFolderTab == 0) {
            // Secure Messenger
            Box(modifier = Modifier
                .weight(1.0f)
                .fillMaxWidth()) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 70.dp),
                    reverseLayout = false
                ) {
                    items(messages) { message ->
                        val isUploader = message.senderName.contains("Student") || message.senderName.contains("Guardian")
                        val displayContent = if (isE2EEnabled) {
                            decryptFn(message.contentEncrypted)
                        } else {
                            message.contentEncrypted
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = if (isUploader) Arrangement.End else Arrangement.Start
                        ) {
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isUploader) accentI.copy(alpha = 0.45f) else surfaceBg
                                ),
                                modifier = Modifier
                                    .fillMaxWidth(0.82f)
                                    .border(
                                        0.5.dp,
                                        if (isUploader) accentI else textS.copy(alpha = 0.15f),
                                        RoundedCornerShape(12.dp)
                                    )
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = message.senderName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = accentC
                                        )
                                        Text(
                                            text = message.role,
                                            fontSize = 9.sp,
                                            color = textS,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = displayContent,
                                        color = textP,
                                        fontSize = 13.sp,
                                        fontFamily = if (isE2EEnabled) FontFamily.Default else FontFamily.Monospace,
                                        letterSpacing = if (isE2EEnabled) 0.sp else 0.5.sp
                                    )
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(24.dp)) }
                }

                // Interactive message input bar
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Color.Transparent)
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            senderRoleSelection = if (senderRoleSelection == "Faculty") "Guardian" else "Faculty"
                        },
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.05f), CircleShape)
                            .size(32.dp)
                    ) {
                        Icon(
                            imageVector = if (senderRoleSelection == "Faculty") Icons.Filled.Face else Icons.Filled.SupervisorAccount,
                            contentDescription = "Sender role toggler",
                            tint = accentC,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    OutlinedTextField(
                        value = messageComposerText,
                        onValueChange = { messageComposerText = it },
                        placeholder = { Text("Compile secure E2E message as ${senderRoleSelection}...", fontSize = 11.sp, color = textS.copy(alpha = 0.6f)) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_input_composer"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accentI,
                            unfocusedBorderColor = textS.copy(alpha = 0.5f),
                            focusedLabelColor = accentI,
                            focusedTextColor = textP,
                            unfocusedTextColor = textP
                        )
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    IconButton(
                        onClick = {
                            if (messageComposerText.isNotBlank()) {
                                onSendMessage(messageComposerText, senderRoleSelection)
                                messageComposerText = ""
                            }
                        },
                        modifier = Modifier
                            .testTag("send_secure_btn")
                            .background(accentC, CircleShape)
                            .size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Transmit Message",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        } else {
            // Documents partage portal locker listing
            Box(modifier = Modifier.weight(1f)) {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    item {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "STAFF-PARENT DOCUMENT VAULT",
                                fontSize = 11.sp,
                                color = accentC,
                                fontWeight = FontWeight.Bold
                            )
                            Button(
                                onClick = onAddDocument,
                                colors = ButtonDefaults.buttonColors(containerColor = accentI),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Filled.CloudUpload, contentDescription = "Add Document Securely", modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Post crypt-File", fontSize = 10.sp)
                            }
                        }
                    }

                    items(documents) { doc ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = surfaceBg),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.PictureAsPdf,
                                        contentDescription = "Pdf Document icon",
                                        tint = accentC,
                                        modifier = Modifier.size(34.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            doc.title,
                                            color = textP,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                        Text(
                                            "Shared by ${doc.uploadedBy} • ${doc.size}",
                                            color = textS,
                                            fontSize = 11.sp
                                        )
                                        Box(
                                            modifier = Modifier
                                                .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                "Category: ${doc.category}",
                                                color = textS,
                                                fontSize = 9.sp
                                            )
                                        }
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { /* simulated E2E payload reading indicator */ }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.VerifiedUser,
                                            contentDescription = "Secure payload hash verified",
                                            tint = Color(0xFF00FF7F)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }
    }
}

// 5. FINANCE & TUITION LEVEL FEES TRACKER SCREEN
@Composable
fun FinanceScreen(
    transactions: List<FeeTransaction>,
    onPay: (FeeTransaction) -> Unit,
    onPayAll: () -> Unit,
    onViewReceipt: (FeeTransaction) -> Unit,
    textP: Color,
    textS: Color,
    accentC: Color,
    accentI: Color,
    surfaceBg: Color
) {
    val totalInvoiced = transactions.sumOf { it.totalAmount }
    val totalSettled = transactions.sumOf { it.amountPaid }
    val balanceDue = totalInvoiced - totalSettled

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))

            // Premium Page Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Tuition & Fees",
                        color = textP,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "Secure portal for semester billing",
                        color = textS,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .background(accentI.copy(alpha = 0.15f), CircleShape)
                        .padding(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AccountBalance,
                        contentDescription = "Billing",
                        tint = accentI,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Hero Billing Summary Card with sleek glass-like depth and gradient feel
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF13151D))
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
            ) {
                // Subtle glowing background element inside the card
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawCircle(
                        color = accentC.copy(alpha = 0.05f),
                        radius = size.width * 0.6f,
                        center = Offset(size.width, 0f)
                    )
                }

                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        "CURRENT OUTSTANDING BALANCE",
                        color = textS,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "$",
                                color = if (balanceDue > 0) accentC else Color(0xFF00CF6B),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                            Text(
                                text = String.format("%.2f", balanceDue),
                                color = textP,
                                fontSize = 42.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = (-1).sp
                            )
                        }

                        if (balanceDue > 0) {
                            Button(
                                onClick = onPayAll,
                                colors = ButtonDefaults.buttonColors(containerColor = accentC),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                modifier = Modifier.padding(bottom = 6.dp)
                            ) {
                                Icon(Icons.Filled.Payment, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Pay All", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Sub-stats Row (Total Invoiced vs Paid)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.03f))
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(textS))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Total Assessed", color = textS, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("$${String.format("%.2f", totalInvoiced)}", color = textP, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }

                        Divider(
                            color = Color.White.copy(alpha = 0.1f),
                            modifier = Modifier.height(30.dp).width(1.dp)
                        )

                        Column(horizontalAlignment = Alignment.End) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(accentI))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Total Settled", color = textS, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("$${String.format("%.2f", totalSettled)}", color = accentI, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Section Header
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Invoice History",
                    color = textP,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Reg ID: 9943B",
                    color = textS,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        items(transactions) { invoice ->
            val isPaid = invoice.status == "PAID"
            val isPartial = invoice.status == "PARTIAL"

            val statusBg = when {
                isPaid -> Color(0xFF00FF7F).copy(alpha = 0.12f)
                isPartial -> Color(0xFFFFD700).copy(alpha = 0.12f)
                else -> accentC.copy(alpha = 0.12f)
            }
            val statusColor = when {
                isPaid -> Color(0xFF00FF7F)
                isPartial -> Color(0xFFFFD700)
                else -> accentC
            }

            // Elegant Frosted Glass Invoice Item
            Card(
                colors = CardDefaults.cardColors(containerColor = surfaceBg.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .border(1.dp, Color.White.copy(alpha = 0.04f), RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Top Row: Title & Status Badge
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(if(isPaid) Color(0xFF00FF7F).copy(alpha = 0.1f) else Color.White.copy(alpha = 0.05f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if(isPaid) Icons.Filled.CheckCircle else Icons.Filled.Description,
                                    contentDescription = "Invoice Icon",
                                    tint = if(isPaid) Color(0xFF00FF7F) else textS,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    invoice.title,
                                    color = textP,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    "INV-${invoice.id + 10243} • Due: ${invoice.dueDate}",
                                    color = textS,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        // Status Badge
                        Box(
                            modifier = Modifier
                                .background(statusBg, RoundedCornerShape(8.dp))
                                .border(0.5.dp, statusColor.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                invoice.status,
                                color = statusColor,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Progress / Amounts Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Assessed: $${invoice.totalAmount}", color = textP, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("Received: $${invoice.amountPaid}", color = textS, fontSize = 11.sp)
                        }

                        // Actions Row
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (invoice.receiptNumber != null) {
                                OutlinedButton(
                                    onClick = { onViewReceipt(invoice) },
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                                    colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.Transparent),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.height(34.dp).testTag("receipt_btn_${invoice.id}")
                                ) {
                                    Icon(Icons.Filled.ReceiptLong, contentDescription = "Receipt", tint = textP, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Receipt", fontSize = 12.sp, color = textP, fontWeight = FontWeight.Medium)
                                }
                            }

                            if (!isPaid) {
                                Button(
                                    onClick = { onPay(invoice) },
                                    colors = ButtonDefaults.buttonColors(containerColor = accentC),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.height(34.dp).testTag("pay_btn_${invoice.id}")
                                ) {
                                    Text("Pay Balance", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(100.dp)) }
    }
}

// 6. DIALOG FOR AUTOMATED RECEIPTS
@Composable
fun ReceiptDetailsDialog(
    invoice: FeeTransaction,
    onDismiss: () -> Unit,
    textP: Color,
    textS: Color,
    accentI: Color,
    accentC: Color,
    surface: Color
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF13151D)),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
                .border(1.dp, Color(0xFF00FF7F).copy(alpha = 0.3f), RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Receipt Success Header
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF00FF7F).copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Verified Payment",
                        tint = Color(0xFF00FF7F),
                        modifier = Modifier.size(36.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "PAYMENT RECEIPT",
                    color = textP,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    letterSpacing = 1.sp
                )

                Text(
                    text = "State University Automated Dispatch",
                    color = textS,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Dashed Line Divider
                Canvas(modifier = Modifier.fillMaxWidth().height(1.dp)) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.15f),
                        start = Offset(0f, 0f),
                        end = Offset(size.width, 0f),
                        pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Detail values layout
                ReceiptRow(label = "Reference No:", value = invoice.receiptNumber ?: "REC-AUTO942", colorValue = textP)
                ReceiptRow(label = "Status:", value = invoice.status, colorValue = Color(0xFF00FF7F))
                ReceiptRow(label = "Billed For:", value = invoice.title, colorValue = textP)
                ReceiptRow(label = "Initial Invoice:", value = "$${invoice.totalAmount}", colorValue = textP)
                ReceiptRow(label = "Amount Settled:", value = "$${invoice.amountPaid}", colorValue = Color(0xFF00CF6B), highlight = true)
                ReceiptRow(label = "Due Date:", value = invoice.dueDate, colorValue = textS)
                ReceiptRow(label = "Processed On:", value = invoice.paidDate ?: "June 22, 2026", colorValue = textS)

                Spacer(modifier = Modifier.height(24.dp))

                // Dashed Line Divider
                Canvas(modifier = Modifier.fillMaxWidth().height(1.dp)) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.15f),
                        start = Offset(0f, 0f),
                        end = Offset(size.width, 0f),
                        pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF00FF7F).copy(alpha = 0.05f))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Secure",
                        tint = Color(0xFF00FF7F).copy(alpha = 0.7f),
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "SECURED VIA SHA-256 ENCRYPTION",
                        color = Color(0xFF00FF7F).copy(alpha = 0.7f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00FF7F)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Close Receipt", color = Color(0xFF0A0A0A), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
fun ReceiptRow(label: String, value: String, colorValue: Color, highlight: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp)
        if (highlight) {
            Text(
                text = value,
                color = colorValue,
                fontWeight = FontWeight.Black,
                fontSize = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        } else {
            Text(
                text = value,
                color = colorValue,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// 7. DIALOG FOR BEHANCE PORTFOLIO DETAIL VIEW (combines Behance project screen with Instagram liking interaction)
@Composable
fun ProjectDetailDialog(
    project: DesignProject,
    onDismiss: () -> Unit,
    onLike: () -> Unit,
    textP: Color,
    textS: Color,
    accentC: Color,
    surface: Color
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = surface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                ) {
                    AsyncImage(
                        model = project.imageUrl,
                        contentDescription = "Project Cover illustration",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Close Button over image overlay
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Close Project View", tint = Color.White)
                    }
                }

                Column(modifier = Modifier.padding(16.dp)) {
                    // Title & Owner
                    Text(
                        project.title,
                        color = textP,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = project.studentAvatarUrl,
                            contentDescription = "Creator image",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "Designed by ${project.studentName} with Behance Style",
                            color = textS,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.RemoveRedEye, "views counts", tint = textS, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("${project.viewsCount} Views", color = textS, fontSize = 11.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Favorite, "likes counts", tint = accentC, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("${project.likesCount} Loves", color = textS, fontSize = 11.sp)
                        }
                    }

                    Divider(color = Color.White.copy(alpha = 0.1f), modifier = Modifier.padding(vertical = 12.dp))

                    Text(
                        "PROJECT DESCRIPTION",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        project.description,
                        color = textP,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        "TOOLS & SKILLS APPLIED",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        project.tags.split(",").forEach { tag ->
                            Box(
                                modifier = Modifier
                                    .background(Color.White.copy(alpha = 0.08f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(tag.trim(), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = accentC),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Approve and Return to Gallery", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// 8. DIALOG FOR ADDING PORTFOLIO PROJECTS
@Composable
fun AddProjectDialog(
    onDismiss: () -> Unit,
    onPublish: (title: String, desc: String, tags: String, url: String) -> Unit,
    textP: Color,
    textS: Color,
    accentC: Color,
    accentI: Color,
    surface: Color
) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var tags by remember { mutableStateOf("UX/UI, 3D Render, Fig") }
    var coverUrl by remember { mutableStateOf("https://images.unsplash.com/photo-1579783902614-a3fb3927b6a5?w=600") }

    // High fidelity simulated upload progress states
    var isUploading by remember { mutableStateOf(false) }
    var uploadProgress by remember { mutableStateOf(1f) }
    var uploadStatusMessage by remember { mutableStateOf("Ready to publish (2.1 MB)") }

    val imagePresets = listOf(
        Triple("Neo Waves", "https://images.unsplash.com/photo-1579783902614-a3fb3927b6a5?w=600", "Neon painted wave textures"),
        Triple("Cyber Grid", "https://images.unsplash.com/photo-1541701494587-cb58502866ab?w=600", "Obsidian brutalist digital grid"),
        Triple("Cosmic Dust", "https://images.unsplash.com/photo-1506318137071-a8e063b4bec0?w=600", "Ethereal dark space matter"),
        Triple("Acid Flow", "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=600", "High contrast holographic gradient")
    )

    // Seamless automatic upload simulator that reacts whenever the image reference changes
    LaunchedEffect(coverUrl) {
        if (coverUrl.isNotBlank()) {
            isUploading = true
            uploadProgress = 0f
            uploadStatusMessage = "Analyzing resolution..."
            kotlinx.coroutines.delay(180)
            uploadProgress = 0.35f
            uploadStatusMessage = "Compacting file sizes on asset engine..."
            kotlinx.coroutines.delay(220)
            uploadProgress = 0.75f
            uploadStatusMessage = "Anchoring metadata to AWS portfolio bucket..."
            kotlinx.coroutines.delay(200)
            uploadProgress = 1.0f
            isUploading = false
            uploadStatusMessage = "Ready to publish (3.4 MB)"
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = surface),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                // Header section
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(accentC.copy(alpha = 0.15f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddPhotoAlternate,
                            contentDescription = "Post",
                            tint = accentC,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "PUBLISH NEW PROJECT",
                            color = textP,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = "Instantly showcase inside the active student feed",
                            color = textS,
                            fontSize = 11.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Section title: PRESET BUILD SELECTION
                Text(
                    text = "STEP 1: SELECT COVER MOCKUP OR TAP TO UPLOAD",
                    color = textS,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.5.sp,
                    letterSpacing = 0.5.sp,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                // Grid/Row of simulated image uploads
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    imagePresets.forEach { item ->
                        val isSelected = coverUrl == item.second
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .border(
                                    2.dp,
                                    if (isSelected) accentC else Color.White.copy(alpha = 0.08f),
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    coverUrl = item.second
                                    if (title.isBlank()) title = "Project: " + item.first
                                    if (desc.isBlank()) desc = "High fidelity exploration of " + item.third
                                }
                        ) {
                            AsyncImage(
                                model = item.second,
                                contentDescription = item.first,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        if (isSelected) Color.Black.copy(alpha = 0.3f)
                                        else Color.Black.copy(alpha = 0.6f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = item.first.split(" ").last(),
                                    color = Color.White,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Custom Unsplash string input field
                OutlinedTextField(
                    value = coverUrl,
                    onValueChange = { coverUrl = it },
                    label = { Text("Or Paste Custom Image Link URL") },
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 11.sp, color = textP),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("post_image_url_input"),
                    shape = RoundedCornerShape(12.dp),
                    leadingIcon = {
                        Icon(Icons.Filled.Link, contentDescription = "Image link key", tint = textS, modifier = Modifier.size(16.dp))
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accentC,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.12f),
                        unfocusedContainerColor = Color(0xFF13141B).copy(alpha = 0.5f),
                        focusedContainerColor = Color(0xFF13141B)
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                // High-End Simulated Upload Status Dashboard Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF13141B).copy(alpha = 0.8f), RoundedCornerShape(12.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                        .padding(10.dp)
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (isUploading) Icons.Filled.CloudUpload else Icons.Filled.CheckCircle,
                                    contentDescription = "Status",
                                    tint = if (isUploading) accentI else Color(0xFF00FF7F),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = uploadStatusMessage,
                                    color = textP,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Text(
                                text = "${(uploadProgress * 100).toInt()}%",
                                color = if (isUploading) textS else Color(0xFF00FF7F),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { uploadProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = if (uploadProgress < 1f) accentC else Color(0xFF00FF7F),
                            trackColor = Color.White.copy(alpha = 0.08f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Section title: METADATA DETAILS
                Text(
                    text = "STEP 2: DESCRIBE CREATIVE ATTRIBUTES",
                    color = textS,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.5.sp,
                    letterSpacing = 0.5.sp,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                // Project Title Field
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Display Title") },
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp, color = textP),
                    leadingIcon = {
                        Icon(Icons.Filled.Edit, contentDescription = "Title input", tint = textS, modifier = Modifier.size(16.dp))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("post_title_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accentC,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.12f),
                        unfocusedContainerColor = Color(0xFF13141B).copy(alpha = 0.5f),
                        focusedContainerColor = Color(0xFF13141B)
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Project Description Field
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Project Portfolio Description") },
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp, color = textP),
                    leadingIcon = {
                        Icon(Icons.Filled.Description, contentDescription = "Desc input", tint = textS, modifier = Modifier.size(16.dp))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(86.dp)
                        .testTag("post_desc_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accentC,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.12f),
                        unfocusedContainerColor = Color(0xFF13141B).copy(alpha = 0.5f),
                        focusedContainerColor = Color(0xFF13141B)
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Project Skills Tags
                OutlinedTextField(
                    value = tags,
                    onValueChange = { tags = it },
                    label = { Text("Skills Guild (Comma Separated tags)") },
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp, color = textP),
                    leadingIcon = {
                        Icon(Icons.Filled.Label, contentDescription = "Tags key", tint = textS, modifier = Modifier.size(16.dp))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("post_tags_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accentC,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.12f),
                        unfocusedContainerColor = Color(0xFF13141B).copy(alpha = 0.5f),
                        focusedContainerColor = Color(0xFF13141B)
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Interactive Action Buttons Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Discard", color = textP, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            if (title.isNotBlank() && !isUploading) {
                                onPublish(title, desc, tags, coverUrl)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accentC,
                            disabledContainerColor = accentC.copy(alpha = 0.4f)
                        ),
                        enabled = title.isNotBlank() && !isUploading,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("submit_project_btn")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Send, contentDescription = "Publish", tint = Color.White, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Post to Grid", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

// 9. DIALOG FOR SHARING SECURE DOCUMENTS
@Composable
fun AddDocumentDialog(
    onDismiss: () -> Unit,
    onSave: (title: String, category: String, content: String) -> Unit,
    textP: Color,
    textS: Color,
    accentC: Color,
    accentI: Color,
    surface: Color
) {
    var title by remember { mutableStateOf("") }
    var categorySelection by remember { mutableStateOf("Report Card") }
    val categoryList = listOf("Report Card", "Consent Form", "Syllabus Project", "Other")
    var content by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = surface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Post Crypt-Document Locker",
                    color = textP,
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp
                )
                Text(
                    text = "Secure Document vaults verified client-side using digital SHA hash keys before transmitting.",
                    color = textS,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Document Filename (No extension)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("doc_name_input"),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = accentI)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text("Document Category", color = textP, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categoryList.forEach { cat ->
                        val selected = categorySelection == cat
                        Box(
                            modifier = Modifier
                                .background(
                                    if (selected) accentI else Color.White.copy(alpha = 0.05f),
                                    RoundedCornerShape(20.dp)
                                )
                                .border(
                                    0.5.dp,
                                    if (selected) accentI else textS.copy(alpha = 0.2f),
                                    RoundedCornerShape(20.dp)
                                )
                                .clickable { categorySelection = cat }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(cat, color = Color.White, fontSize = 10.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Plaintext content to encrypt client-side") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .testTag("doc_content_input"),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = accentI)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel", color = textP)
                    }

                    Button(
                        onClick = {
                            if (title.isNotBlank() && content.isNotBlank()) {
                                onSave(title, categorySelection, content)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = accentI),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("submit_doc_btn")
                    ) {
                        Text("Encrypt & Share", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
