package com.example.data

import android.content.Context
import com.example.R
import com.example.util.OperationType
import com.example.util.PinCrypto
import com.example.util.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class AcademyRepository(
    private val db: FirebaseFirestore?,
    val auth: FirebaseAuth? = if (db != null) Firebase.auth else null,
) {
    constructor(context: Context) : this(
        if (com.google.firebase.FirebaseApp.getApps(context.applicationContext).isNotEmpty() ||
            com.google.firebase.FirebaseApp.initializeApp(context.applicationContext) != null
        ) {
            FirebaseFirestore.getInstance(
                context.applicationContext.getString(R.string.firestore_database_id)
            )
        } else {
            null
        }
    )

    private fun requireDb(): FirebaseFirestore {
        return db ?: throw IllegalStateException("Firebase কনফিগারেশন পাওয়া যায়নি।")
    }

    private fun requireAdminUid(): String {
        val uid = auth?.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("অ্যাডমিন লগইন ছাড়া এই কাজটি করা যাবে না।")
        }
        return uid
    }

    private fun isPrimaryAdminUser(user: FirebaseUser?): Boolean {
        return user != null &&
            user.isEmailVerified &&
            user.email.equals(PRIMARY_ADMIN_EMAIL, ignoreCase = false)
    }

    suspend fun checkIsAdmin(user: FirebaseUser?): Boolean {
        if (user == null) return false
        val firestore = db ?: return false
        if (isPrimaryAdminUser(user)) return true
        val path = "admins/${user.uid}"
        return try {
            firestore.collection("admins").document(user.uid).get().await().exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            false
        }
    }

    // ==================== PUBLIC STUDENT STREAMS (NO LOGIN NEEDED) ====================

    fun observeAppSettings(): Flow<AppSettings> {
        val firestore = db ?: return flow { emit(AppSettings()) }
        return firestore.collection("app_settings").document("public")
            .snapshots()
            .map { snapshot ->
                snapshot.toObject(AppSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: AppSettings()
            }
            .catch { error ->
                logError(error, OperationType.GET, "app_settings/public")
                throw error
            }
    }

    fun observePublishedSuggestions(): Flow<List<Suggestion>> {
        val firestore = db ?: return flow { emit(emptyList()) }
        return firestore.collection("suggestions")
            .whereEqualTo("published", true)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(Suggestion::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                logError(error, OperationType.LIST, "suggestions")
                throw error
            }
    }

    /**
     * Records a validated bKash payment receipt with status "auto_approved" so the admin
     * can audit TrxIDs later while the student gets immediate access on-device.
     */
    suspend fun submitAutoApprovedPayment(
        suggestion: Suggestion,
        studentName: String,
        senderPhone: String,
        trxId: String,
    ): Result<Unit> {
        var path = "payments"
        return try {
            val cleanName = studentName.trim().take(100)
            val cleanPhone = senderPhone.trim().take(20)
            val cleanTrx = trxId.trim().uppercase().take(40)
            require(suggestion.id.isNotBlank()) { "সাজেশন নির্বাচন করা হয়নি।" }
            require(suggestion.price >= 1L) { "ফ্রি সাজেশনের জন্য পেমেন্ট প্রয়োজন নেই।" }
            require(cleanName.length >= 2) { "অনুগ্রহ করে আপনার পূর্ণ নাম লিখুন।" }
            require(cleanPhone.length in 10..20) { "সঠিক বিকাশ নাম্বার দিন (কমপক্ষে ১০ সংখ্যা)।" }
            require(cleanTrx.length >= 4) { "সঠিক Transaction ID (TrxID) লিখুন।" }

            val docRef = requireDb().collection("payments").document()
            path = docRef.path
            val payload = mapOf(
                "suggestionId" to suggestion.id,
                "itemTitle" to suggestion.title.take(200),
                "itemClassName" to suggestion.className,
                "itemType" to suggestion.type,
                "amount" to suggestion.price,
                "studentName" to cleanName,
                "senderPhone" to cleanPhone,
                "trxId" to cleanTrx,
                "status" to "auto_approved",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // ==================== ADMIN-ONLY OPERATIONS ====================

    fun observeAllSuggestions(): Flow<List<Suggestion>> = flow {
        val uid = requireAdminUid()
        emitAll(
            requireDb().collection("suggestions")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(Suggestion::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logErrorIfSignedIn(error, uid, OperationType.LIST, "suggestions")
                    throw error
                }
        )
    }

    fun observeAllPayments(): Flow<List<PaymentRequest>> = flow {
        val uid = requireAdminUid()
        emitAll(
            requireDb().collection("payments")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(PaymentRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logErrorIfSignedIn(error, uid, OperationType.LIST, "payments")
                    throw error
                }
        )
    }

    fun observeAdminPinConfig(): Flow<AdminPinConfig?> = flow {
        val uid = requireAdminUid()
        emitAll(
            requireDb().collection("admin_secrets").document("pin_config")
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(AdminPinConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    logErrorIfSignedIn(error, uid, OperationType.GET, "admin_secrets/pin_config")
                    throw error
                }
        )
    }

    suspend fun saveCustomAdminPin(newPin: String): Result<Unit> {
        val path = "admin_secrets/pin_config"
        return try {
            val uid = requireAdminUid()
            require(PinCrypto.isValidPinFormat(newPin)) { "পিন অবশ্যই ৪ থেকে ৮ সংখ্যার হতে হবে।" }
            val salt = PinCrypto.generateSaltHex(16)
            val hash = PinCrypto.hashPin(newPin, salt)
            requireDb().collection("admin_secrets").document("pin_config")
                .set(
                    mapOf(
                        "pinHash" to hash,
                        "pinSalt" to salt,
                        "updatedBy" to uid,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateAppSettings(
        bkashNumber: String,
        logoBase64: String,
        logoZoom: Long,
        logoFit: String,
    ): Result<Unit> {
        val path = "app_settings/public"
        return try {
            requireAdminUid()
            val cleanNumber = bkashNumber.trim()
            require(cleanNumber.length in 10..20) { "সঠিক বিকাশ নাম্বার দিন (১০–২০ অক্ষর)।" }
            val clampedZoom = logoZoom.coerceIn(100L, 200L)
            val safeFit = if (logoFit == "contain") "contain" else "cover"
            val docRef = requireDb().collection("app_settings").document("public")
            val exists = docRef.get().await().exists()
            val payload = mapOf(
                "bkashNumber" to cleanNumber,
                "logoBase64" to logoBase64.take(150_000),
                "logoZoom" to clampedZoom,
                "logoFit" to safeFit,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (exists) docRef.update(payload).await() else docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun addSuggestion(
        title: String,
        className: String,
        type: String,
        price: Long,
        fileUrl: String,
        description: String,
    ): Result<Unit> {
        var path = "suggestions"
        return try {
            val uid = requireAdminUid()
            val cleanTitle = title.trim().take(200)
            require(cleanTitle.length >= 2) { "সাজেশনের শিরোনাম কমপক্ষে ২ অক্ষরের হতে হবে।" }
            require(className in EDITABLE_CLASSES) { "সঠিক শ্রেণি নির্বাচন করুন।" }
            require(type in DOC_TYPES) { "সঠিক ফরম্যাট (PDF/DOC) নির্বাচন করুন।" }
            require(price in 0L..100_000L) { "মূল্য ০ থেকে ১০০,০০০ টাকার মধ্যে হতে হবে।" }

            val docRef = requireDb().collection("suggestions").document()
            path = docRef.path
            val payload = mutableMapOf<String, Any>(
                "title" to cleanTitle,
                "className" to className,
                "type" to type,
                "price" to price,
                "published" to true,
                "createdBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            fileUrl.trim().take(500).takeIf { it.isNotBlank() }?.let { payload["fileUrl"] = it }
            description.trim().take(2000).takeIf { it.isNotBlank() }?.let { payload["description"] = it }

            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleSuggestionPublished(suggestionId: String, published: Boolean): Result<Unit> {
        val path = "suggestions/$suggestionId"
        return try {
            requireAdminUid()
            requireDb().collection("suggestions").document(suggestionId)
                .update(mapOf("published" to published, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteSuggestion(suggestionId: String): Result<Unit> {
        val path = "suggestions/$suggestionId"
        return try {
            requireAdminUid()
            requireDb().collection("suggestions").document(suggestionId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun seedSampleSuggestions(): Result<Unit> {
        val path = "suggestions"
        return try {
            val uid = requireAdminUid()
            val firestore = requireDb()
            val batch = firestore.batch()
            DEFAULT_SAMPLE_SUGGESTIONS.forEach { seed ->
                val ref = firestore.collection("suggestions").document(seed.docId)
                batch.set(
                    ref,
                    mapOf(
                        "title" to seed.title,
                        "className" to seed.className,
                        "type" to seed.type,
                        "price" to seed.price,
                        "description" to seed.description,
                        "published" to true,
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
            val settingsRef = firestore.collection("app_settings").document("public")
            if (!settingsRef.get().await().exists()) {
                batch.set(
                    settingsRef,
                    mapOf(
                        "bkashNumber" to DEFAULT_BKASH_NUMBER,
                        "logoBase64" to "",
                        "logoZoom" to 100L,
                        "logoFit" to "cover",
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePaymentAuditStatus(payment: PaymentRequest, verified: Boolean): Result<Unit> {
        val path = "payments/${payment.id}"
        return try {
            requireAdminUid()
            val newStatus = if (verified) "verified" else "rejected"
            requireDb().collection("payments").document(payment.id)
                .update(mapOf("status" to newStatus, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private fun logError(error: Throwable, operationType: OperationType, path: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val toLog = firestoreError ?: (error as? Exception) ?: return
        handleFirestoreError(toLog, operationType, path)
    }

    private fun logErrorIfSignedIn(
        error: Throwable,
        expectedUid: String,
        operationType: OperationType,
        path: String,
    ) {
        if (auth?.currentUser?.uid == expectedUid) {
            logError(error, operationType, path)
        }
    }
}
