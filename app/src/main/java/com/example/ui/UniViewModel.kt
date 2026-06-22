package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface SyncState {
    object Idle : SyncState
    object Syncing : SyncState
    data class Completed(val logs: List<String>) : SyncState
}

data class UrgentAnnouncement(
    val title: String,
    val sender: String,
    val time: String,
    val urgent: Boolean = true
)

data class WeeklyReportLog(
    val weekRange: String,
    val sentTo: String,
    val status: String, // "Sent", "Pending Approval"
    val timestamp: String
)

class UniViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = UniRepository(db.uniDao())

    // Live flows from database
    val studentProfile: StateFlow<StudentProfile?> = repository.studentProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val assignments: StateFlow<List<Assignment>> = repository.allAssignments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val messages: StateFlow<List<SecureMessage>> = repository.allMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val feeTransactions: StateFlow<List<FeeTransaction>> = repository.allFeeTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val documents: StateFlow<List<SecureDocument>> = repository.allDocuments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val designProjects: StateFlow<List<DesignProject>> = repository.allDesignProjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI Interactive States
    private val _syncState = MutableStateFlow<SyncState>(SyncState.Idle)
    val syncState: StateFlow<SyncState> = _syncState.asStateFlow()

    private val _isE2EActivated = MutableStateFlow(true)
    val isE2EActivated: StateFlow<Boolean> = _isE2EActivated.asStateFlow()

    // Simulated alerts / Push notifications
    private val _notifications = MutableStateFlow<List<String>>(emptyList())
    val notifications: StateFlow<List<String>> = _notifications.asStateFlow()

    private val _announcements = MutableStateFlow<List<UrgentAnnouncement>>(emptyList())
    val announcements: StateFlow<List<UrgentAnnouncement>> = _announcements.asStateFlow()

    private val _weeklyReportHistory = MutableStateFlow<List<WeeklyReportLog>>(emptyList())
    val weeklyReportHistory: StateFlow<List<WeeklyReportLog>> = _weeklyReportHistory.asStateFlow()

    // Receipt details for automatic receipt viewer dialog
    private val _generatedReceipt = MutableStateFlow<FeeTransaction?>(null)
    val generatedReceipt: StateFlow<FeeTransaction?> = _generatedReceipt.asStateFlow()

    init {
        // Prepopulate database with default items if empty
        viewModelScope.launch {
            repository.studentProfile.first().let { current ->
                if (current == null) {
                    repository.prepopulateIfEmpty(countAssignments = 5, countProjects = 3)
                }
            }
            
            // Seed default simulated notifications & urgent campus announcements
            _notifications.value = listOf(
                "Missing Assignment Alert: 'SQL Sharding Implementation' is 2 days overdue!",
                "Upcoming Deadline Alert: 'React & Compose State Analysis' due in 24h!"
            )
            
            _announcements.value = listOf(
                UrgentAnnouncement(
                    title = "Database Security Lecture shifted to CS-102 due to lab testing.",
                    sender = "Prof. Marcus Thorne",
                    time = "10 mins ago"
                ),
                UrgentAnnouncement(
                    title = "Tuition Fee receipts are now required for Summer Sem exam clearance.",
                    sender = "Bursar Office",
                    time = "1 hour ago",
                    urgent = false
                )
            )

            _weeklyReportHistory.value = listOf(
                WeeklyReportLog("Week 15 Oct (June 8 - June 14)", "eleanor.vance@parent.com & prof.thorne@state.edu", "Sent", "June 14, 2026"),
                WeeklyReportLog("Week 16 Oct (June 15 - June 21)", "eleanor.vance@parent.com & prof.thorne@state.edu", "Sent", "June 21, 2026")
            )
        }
    }

    // Toggle E2E Visualizer: when off, messages display standard AES cipher strings.
    // When on, messages are decrypted client-side for readability.
    fun toggleE2E() {
        _isE2EActivated.value = !_isE2EActivated.value
    }

    fun dismissNotification(alert: String) {
        _notifications.value = _notifications.value.filter { it != alert }
    }

    fun dismissAnnouncement(announcement: UrgentAnnouncement) {
        _announcements.value = _announcements.value.filter { it != announcement }
    }

    // Direct Syncing integration with state
    fun syncAcademicDatabase() {
        viewModelScope.launch {
            _syncState.value = SyncState.Syncing
            val synclog = repository.performSchoolDatabaseSync()
            _syncState.value = SyncState.Completed(synclog)
            
            // Clear simulated outstanding assignment notification since it got completed in sync!
            _notifications.value = _notifications.value.filterNot { it.contains("React & Compose") }
        }
    }

    fun resetSyncState() {
        _syncState.value = SyncState.Idle
    }

    // Send chat E2E encrypted message
    fun sendChatMessage(text: String, recipient: String, role: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.sendSecureMessage(
                sender = "Alex Vance (Student)",
                recipient = recipient,
                role = role,
                rawContent = text
            )
        }
    }

    // Pay invoice, trigger automated receipts
    fun payInvoice(id: Int, amount: Double) {
        viewModelScope.launch {
            repository.payFeeInvoice(id, amount)
            // Trigger receipt view dialog immediately
            val updatedList = repository.allFeeTransactions.first()
            val clickedInvoice = updatedList.find { it.id == id }
            _generatedReceipt.value = clickedInvoice
        }
    }

    fun payAllInvoices() {
        viewModelScope.launch {
            repository.payAllFeeInvoices()
            // Wait shortly to let DB catch up, then fetch updated
            kotlinx.coroutines.delay(100)
            val updatedList = repository.allFeeTransactions.first()
            val dummyReceipt = FeeTransaction(
                id = 9999,
                title = "Outstanding Balances Cleared",
                totalAmount = updatedList.sumOf { it.totalAmount },
                amountPaid = updatedList.sumOf { it.amountPaid },
                dueDate = "N/A",
                status = "PAID",
                paidDate = "June 22, 2026",
                receiptNumber = "REC-GLOBAL-${(1000..9999).random()}"
            )
            _generatedReceipt.value = dummyReceipt
        }
    }

    fun clearReceiptDialog() {
        _generatedReceipt.value = null
    }

    fun addAssignment(assignment: Assignment) {
        viewModelScope.launch {
            repository.addAssignment(assignment)
        }
    }

    // Secure Document Sharing
    fun shareDocument(title: String, category: String, content: String) {
        if (title.isBlank() || content.isBlank()) return
        viewModelScope.launch {
            repository.uploadSecureDocument(
                title = "$title.pdf",
                category = category,
                uploader = "Alex Vance (Student)",
                payload = content,
                size = "${(content.length / 10) + 1} KB"
            )
        }
    }

    // Designer Instagram+Behance integrations
    fun toggleProjectLike(project: DesignProject) {
        viewModelScope.launch {
            repository.toggleProjectLike(project)
        }
    }

    fun toggleProjectSave(project: DesignProject) {
        viewModelScope.launch {
            repository.toggleProjectSave(project)
        }
    }

    fun addNewProject(title: String, description: String, tags: String, imageUrl: String) {
        if (title.isBlank() || description.isBlank()) return
        viewModelScope.launch {
            val proj = DesignProject(
                studentName = "Alex Vance",
                studentAvatarUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150",
                title = title,
                description = description,
                imageUrl = if (imageUrl.isBlank()) "https://images.unsplash.com/photo-1541701494587-cb58502866ab?w=600" else imageUrl,
                likesCount = 1,
                viewsCount = 3,
                tags = tags.ifBlank { "Interaction,Figma" },
                timestamp = "Just now"
            )
            repository.insertNewProject(proj)
        }
    }

    // Send progress report manually (Visual trigger)
    fun triggerProgressReportDispatch() {
        viewModelScope.launch {
            val prof = studentProfile.value
            val gradeSnapshot = assignments.value.joinToString { "${it.title}: ${if (it.status == "COMPLETED") "${it.score}/${it.maxScore}" else it.status}" }
            
            val newReport = WeeklyReportLog(
                weekRange = "Week 17 - Current Progress",
                sentTo = "eleanor.vance@parent.com & faculty_board@state.edu",
                status = "Sent & Signed",
                timestamp = "June 22, 2026"
            )
            _weeklyReportHistory.value = listOf(newReport) + _weeklyReportHistory.value
            
            _notifications.value = _notifications.value + "Weekly academic summary safely compiled, E2E encrypted & dispatched to parents & advisers!"
        }
    }

    // Helpers to decrypt loaded text for UI when E2E is activated
    fun decryptText(encrypted: String): String {
        return repository.decrypt(encrypted)
    }

    // Helper to encrypt
    fun encryptText(plain: String): String {
        return repository.encrypt(plain)
    }
}
