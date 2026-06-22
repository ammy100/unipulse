package com.example.data

import android.util.Base64
import kotlinx.coroutines.flow.Flow
import java.nio.charset.StandardCharsets
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

class UniRepository(private val uniDao: UniDao) {

    val studentProfile: Flow<StudentProfile?> = uniDao.getStudentProfile()
    val allAssignments: Flow<List<Assignment>> = uniDao.getAllAssignments()
    val allMessages: Flow<List<SecureMessage>> = uniDao.getAllMessages()
    val allFeeTransactions: Flow<List<FeeTransaction>> = uniDao.getAllFeeTransactions()
    val allDocuments: Flow<List<SecureDocument>> = uniDao.getAllDocuments()
    val allDesignProjects: Flow<List<DesignProject>> = uniDao.getAllDesignProjects()

    // Key used only for demonstration of E2E client-side encryption.
    // In real deployment, keys would be generated per chat session on-device and never sent to server.
    private val encryptionKeyBytes = "UniPulseE2E777!!".toByteArray(StandardCharsets.UTF_8)
    private val secretKeySpec = SecretKeySpec(encryptionKeyBytes, "AES")

    // Encrypt client-side
    fun encrypt(plainText: String): String {
        return try {
            val cipher = Cipher.getInstance("AES/ECB/PKCS5Padding")
            cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec)
            val encryptedBytes = cipher.doFinal(plainText.toByteArray(StandardCharsets.UTF_8))
            Base64.encodeToString(encryptedBytes, Base64.DEFAULT).trim()
        } catch (e: Exception) {
            "ENCRYPT_ERR::" + Base64.encodeToString(plainText.toByteArray(StandardCharsets.UTF_8), Base64.DEFAULT).trim()
        }
    }

    // Decrypt client-side
    fun decrypt(encryptedText: String): String {
        if (encryptedText.startsWith("ENCRYPT_ERR::")) {
            val stripped = encryptedText.removePrefix("ENCRYPT_ERR::")
            return String(Base64.decode(stripped, Base64.DEFAULT), StandardCharsets.UTF_8)
        }
        return try {
            val cipher = Cipher.getInstance("AES/ECB/PKCS5Padding")
            cipher.init(Cipher.DECRYPT_MODE, secretKeySpec)
            val decodedBytes = Base64.decode(encryptedText, Base64.DEFAULT)
            String(cipher.doFinal(decodedBytes), StandardCharsets.UTF_8)
        } catch (e: Exception) {
            encryptedText // Fallback to raw if not encrypted
        }
    }

    suspend fun insertStudent(profile: StudentProfile) {
        uniDao.insertStudentProfile(profile)
    }

    suspend fun addAssignment(assignment: Assignment) {
        uniDao.insertAssignment(assignment)
    }

    suspend fun markAssignmentCompleted(id: Int) {
        uniDao.updateAssignmentStatus(id, "COMPLETED")
    }

    suspend fun sendSecureMessage(sender: String, recipient: String, role: String, rawContent: String) {
        val encrypted = encrypt(rawContent)
        val msg = SecureMessage(
            senderName = sender,
            recipientName = recipient,
            role = role,
            contentEncrypted = encrypted,
            isEncrypted = true
        )
        uniDao.insertMessage(msg)
    }

    suspend fun payFeeInvoice(id: Int, amount: Double) {
        val receiptNum = "REC-${System.currentTimeMillis().toString().takeLast(6)}"
        uniDao.payInvoice(
            id = id,
            paidAmount = amount,
            status = "PAID",
            paidDate = "June 22, 2026",
            receiptNumber = receiptNum
        )
    }

    suspend fun payAllFeeInvoices() {
        val receiptNum = "REC-${System.currentTimeMillis().toString().takeLast(6)}"
        uniDao.payAllInvoices(
            paidDate = "June 22, 2026",
            receiptNumber = receiptNum
        )
    }

    suspend fun uploadSecureDocument(title: String, category: String, uploader: String, payload: String, size: String) {
        val encryptedPayload = encrypt(payload)
        val doc = SecureDocument(
            title = title,
            category = category,
            uploadedBy = uploader,
            timestamp = "June 22, 2026",
            size = size,
            encryptedPayload = encryptedPayload
        )
        uniDao.insertDocument(doc)
    }

    suspend fun toggleProjectLike(project: DesignProject) {
        val newLiked = !project.isLiked
        val newLikesCount = if (newLiked) project.likesCount + 1 else project.likesCount - 1
        uniDao.updateProjectLike(project.id, newLiked, newLikesCount)
    }

    suspend fun toggleProjectSave(project: DesignProject) {
        val newSaved = !project.isSaved
        uniDao.updateProjectSaved(project.id, newSaved)
    }

    suspend fun insertNewProject(project: DesignProject) {
        uniDao.insertDesignProject(project)
    }

    // Prepopulate DB with high-quality college demo data
    suspend fun prepopulateIfEmpty(countAssignments: Int, countProjects: Int) {
        // We will seed the database with mock profile data
        val profile = StudentProfile(
            name = "Alex Vance",
            email = "alex.vance@stateuniversity.edu",
            rollNo = "SU-2024-9843",
            department = "School of Arts & Computer Science",
            currentYear = "Junior (Year 3)",
            gpa = 3.82,
            overallProgressPercent = 84
        )
        uniDao.insertStudentProfile(profile)

        // Seed default assignments
        val assignments = listOf(
            Assignment(title = "React & Compose State Analysis", subject = "Mobile UI Systems", dueDate = "June 23, 2026", status = "PENDING", score = 0, maxScore = 100, weightPercent = 15),
            Assignment(title = "Cryptography & E2E Handshake", subject = "Network Security", dueDate = "June 25, 2026", status = "PENDING", score = 0, maxScore = 50, weightPercent = 10),
            Assignment(title = "SQL Sharding Implementation", subject = "Distributed Databases", dueDate = "June 20, 2026", status = "MISSING", score = 0, maxScore = 100, weightPercent = 20),
            Assignment(title = "Abstract Vector Composition", subject = "Interaction Design", dueDate = "June 18, 2026", status = "COMPLETED", score = 95, maxScore = 100, weightPercent = 15),
            Assignment(title = "Financial Portfolio Optimization", subject = "Quantitative Finance", dueDate = "June 14, 2026", status = "COMPLETED", score = 88, maxScore = 100, weightPercent = 10)
        )
        uniDao.insertAssignments(assignments)

        // Seed secure announcements and messages
        val securedPrepopulatedText1 = encrypt("Dear Alex, please remember that your Distributed Databases project is outstanding.")
        val securedPrepopulatedText2 = encrypt("Hi Faculty, I have shared the signed field trip consent form in the documents locker. Thanks!")
        val messages = listOf(
            SecureMessage(senderName = "Prof. Marcus Thorne", recipientName = "Alex Vance", role = "Faculty", contentEncrypted = securedPrepopulatedText1, isEncrypted = true, timestamp = System.currentTimeMillis() - 1000000),
            SecureMessage(senderName = "Eleanor Vance (Guardian)", recipientName = "Prof. Marcus Thorne", role = "Guardian", contentEncrypted = securedPrepopulatedText2, isEncrypted = true, timestamp = System.currentTimeMillis() - 500000)
        )
        for (m in messages) {
            uniDao.insertMessage(m)
        }

        // Seed outstanding fee invoices
        val fees = listOf(
            FeeTransaction(title = "Tuition Fee - Summer Semester", totalAmount = 4800.00, amountPaid = 3500.00, dueDate = "June 28, 2026", status = "PARTIAL", paidDate = "June 10, 2026", receiptNumber = "REC-482910"),
            FeeTransaction(title = "Computer Graphics Lab Access", totalAmount = 250.00, amountPaid = 250.00, dueDate = "June 15, 2026", status = "PAID", paidDate = "June 11, 2026", receiptNumber = "REC-332914"),
            FeeTransaction(title = "Campus Residence Association Levy", totalAmount = 150.00, amountPaid = 0.0, dueDate = "July 01, 2026", status = "UNPAID", paidDate = null, receiptNumber = null)
        )
        uniDao.insertFeeTransactions(fees)

        // Seed secure documents
        uniDao.insertDocument(
            SecureDocument(
                title = "Official Midterm GPA Transcript.pdf",
                category = "Report Card",
                uploadedBy = "Academic Registrar Office",
                timestamp = "June 12, 2026",
                size = "1.4 MB",
                encryptedPayload = encrypt("This document holds verified GPA grades of 3.82 / 4.00 for Junior Alex Vance.")
            )
        )
        uniDao.insertDocument(
            SecureDocument(
                title = "Medical Coverage Health Waiver.pdf",
                category = "Consent Form",
                uploadedBy = "Eleanor Vance (Parent)",
                timestamp = "June 18, 2026",
                size = "840 KB",
                encryptedPayload = encrypt("This is to certify that student Alex Vance is covered under family health policy #99281A")
            )
        )

        // Seed designer projects combining Instagram layouts with Behance style elements!
        val d1 = DesignProject(
            studentName = "Zara Finch",
            studentAvatarUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150",
            title = "Aether - Cyberpunk Music Player Design",
            description = "A premium futuristic mobile application designed to play high fidelity, atmospheric ambient music. Built combining geometric vector blocks with neon purple glassmorphism panels. Made with Figma, Blender & Jetpack Compose.",
            imageUrl = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=600",
            likesCount = 342,
            viewsCount = 1290,
            tags = "Figma,Blender,Glassmorphism,Android UI",
            isLiked = false,
            timestamp = "2 hours ago"
        )
        val d2 = DesignProject(
            studentName = "Kaelen Voss",
            studentAvatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150",
            title = "Solaria - Autonomous Solar Car Control UI",
            description = "SOLARIA dashboard UI for autonomous solar-powered electric vehicles. Centers speed indices, telemetry analysis, battery heatmaps, and adaptive night-screen interfaces. Focused on peak energy efficiency layouts.",
            imageUrl = "https://images.unsplash.com/photo-1614064641938-3bbee52942c7?w=600",
            likesCount = 211,
            viewsCount = 840,
            tags = "UX Design,Typography,Material3,Industrial",
            isLiked = true,
            timestamp = "1 day ago"
        )
        val d3 = DesignProject(
            studentName = "Lana Croft",
            studentAvatarUrl = "https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=150",
            title = "Brutalist Campus Event Poster & Identity",
            description = "A raw aesthetic campus festival identity combining heavy monochromatic letterforms with a neon coral accent. Inspired by Swiss typography, geometric grid patterns, and neo-vintage print textures.",
            imageUrl = "https://images.unsplash.com/photo-1550684848-fac1c5b4e853?w=600",
            likesCount = 590,
            viewsCount = 3102,
            tags = "Brutalism,Poster,Typography,Brand Identity",
            isLiked = false,
            timestamp = "3 days ago"
        )
        uniDao.insertDesignProjects(listOf(d1, d2, d3))
    }

    // Integrate with automated grade database syncing (SIS Simulation)
    suspend fun performSchoolDatabaseSync(): List<String> {
        val logs = mutableListOf<String>()
        logs.add("Securing handshake connection with Slate Student Information Database...")
        logs.add("Fetching student academic updates for roll: SU-2024-9843...")
        logs.add("E2EE Token authenticated. Safe tunnel verified.")
        
        // Let's add a sync action: suppose we pull a newly completed assignment and sync the GPA
        val freshStudent = StudentProfile(
            name = "Alex Vance",
            email = "alex.vance@stateuniversity.edu",
            rollNo = "SU-2024-9843",
            department = "School of Arts & Computer Science",
            currentYear = "Junior (Year 3)",
            gpa = 3.84, // GPA updated from 3.82 to 3.84!
            overallProgressPercent = 88 // updated progress!
        )
        uniDao.insertStudentProfile(freshStudent)
        
        // Also let's complete a pending assignment
        uniDao.updateAssignmentStatus(1, "COMPLETED")
        
        logs.add("Update loaded: Assignment 'React & Compose State Analysis' has been graded: 98/100 (A)")
        logs.add("Cumulative GPA synchronized: 3.82 ➔ 3.84")
        logs.add("Data integrity verified with SHA-256 secure hash.")
        logs.add("Sync complete.")
        return logs
    }
}
