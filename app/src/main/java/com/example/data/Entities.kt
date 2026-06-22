package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "student_profile")
data class StudentProfile(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val email: String,
    val rollNo: String,
    val department: String,
    val currentYear: String,
    val gpa: Double,
    val overallProgressPercent: Int
)

@Entity(tableName = "assignments")
data class Assignment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val subject: String,
    val dueDate: String,
    val status: String, // "COMPLETED", "MISSING", "PENDING"
    val score: Int,
    val maxScore: Int,
    val weightPercent: Int
)

@Entity(tableName = "secure_messages")
data class SecureMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val senderName: String,
    val recipientName: String,
    val role: String, // "Faculty" or "Guardian" or "Teacher"
    val contentEncrypted: String,
    val isEncrypted: Boolean = true,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "fee_transactions")
data class FeeTransaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val totalAmount: Double,
    val amountPaid: Double,
    val dueDate: String,
    val status: String, // "PAID", "PARTIAL", "UNPAID"
    val paidDate: String? = null,
    val receiptNumber: String? = null
)

@Entity(tableName = "secure_documents")
data class SecureDocument(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val category: String, // "Report Card", "Consent Form", "Syllabus"
    val uploadedBy: String,
    val timestamp: String,
    val size: String,
    val encryptedPayload: String
)

@Entity(tableName = "design_projects")
data class DesignProject(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentName: String,
    val studentAvatarUrl: String,
    val title: String,
    val description: String,
    val imageUrl: String,
    val likesCount: Int,
    val viewsCount: Int,
    val tags: String, // comma-separated strings
    val isLiked: Boolean = false,
    val isSaved: Boolean = false,
    val timestamp: String
)
