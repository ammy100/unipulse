package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UniDao {

    // Student Profile
    @Query("SELECT * FROM student_profile WHERE id = 1 LIMIT 1")
    fun getStudentProfile(): Flow<StudentProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudentProfile(profile: StudentProfile)

    // Assignments
    @Query("SELECT * FROM assignments ORDER BY dueDate ASC")
    fun getAllAssignments(): Flow<List<Assignment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssignment(assignment: Assignment)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssignments(assignments: List<Assignment>)

    @Query("UPDATE assignments SET status = :status WHERE id = :id")
    suspend fun updateAssignmentStatus(id: Int, status: String)

    // Secure Messages
    @Query("SELECT * FROM secure_messages ORDER BY timestamp ASC")
    fun getAllMessages(): Flow<List<SecureMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: SecureMessage)

    // Fee Transactions
    @Query("SELECT * FROM fee_transactions ORDER BY dueDate DESC")
    fun getAllFeeTransactions(): Flow<List<FeeTransaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeeTransaction(transaction: FeeTransaction)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeeTransactions(transactions: List<FeeTransaction>)

    @Query("UPDATE fee_transactions SET amountPaid = :paidAmount, status = :status, paidDate = :paidDate, receiptNumber = :receiptNumber WHERE id = :id")
    suspend fun payInvoice(id: Int, paidAmount: Double, status: String, paidDate: String, receiptNumber: String)

    @Query("UPDATE fee_transactions SET amountPaid = totalAmount, status = 'PAID', paidDate = :paidDate, receiptNumber = :receiptNumber WHERE status != 'PAID'")
    suspend fun payAllInvoices(paidDate: String, receiptNumber: String)

    // Secure Documents
    @Query("SELECT * FROM secure_documents ORDER BY id DESC")
    fun getAllDocuments(): Flow<List<SecureDocument>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(document: SecureDocument)

    // Design Projects
    @Query("SELECT * FROM design_projects ORDER BY id DESC")
    fun getAllDesignProjects(): Flow<List<DesignProject>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDesignProject(project: DesignProject)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDesignProjects(projects: List<DesignProject>)

    @Query("UPDATE design_projects SET isLiked = :isLiked, likesCount = :newLikes WHERE id = :id")
    suspend fun updateProjectLike(id: Int, isLiked: Boolean, newLikes: Int)

    @Query("UPDATE design_projects SET isSaved = :isSaved WHERE id = :id")
    suspend fun updateProjectSaved(id: Int, isSaved: Boolean)
}
