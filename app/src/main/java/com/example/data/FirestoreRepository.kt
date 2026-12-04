package com.example.data

import android.content.Context
import com.example.R
import com.example.model.BusinessProduct
import com.example.model.BusinessProfile
import com.example.model.ReplyGeneration
import com.example.model.SavedReply
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class FirestoreRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    suspend fun ensureUserProfile(
        displayName: String?,
        email: String?
    ): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val safeName = displayName?.trim()?.take(100).takeIf { !it.isNullOrBlank() } ?: "Alap-Sathi User"
                val payload = buildMap<String, Any> {
                    put("userId", uid)
                    put("displayName", safeName)
                    if (!email.isNullOrBlank()) {
                        put("email", email.trim().take(150))
                    }
                    put("uiLanguage", "bn")
                    put("themeMode", "system")
                    put("styleTwinEnabled", false)
                    put("styleSampleMessages", emptyList<String>())
                    put("totalRepliesGenerated", 0L)
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank." }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun updatePreferences(
        uiLanguage: String? = null,
        themeMode: String? = null,
        styleTwinEnabled: Boolean? = null,
        styleSampleMessages: List<String>? = null,
        stylePersonaSummary: String? = null
    ): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val updates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (uiLanguage != null && uiLanguage in listOf("bn", "en")) {
                updates["uiLanguage"] = uiLanguage
            }
            if (themeMode != null && themeMode in listOf("system", "light", "dark")) {
                updates["themeMode"] = themeMode
            }
            if (styleTwinEnabled != null) {
                updates["styleTwinEnabled"] = styleTwinEnabled
            }
            if (styleSampleMessages != null) {
                updates["styleSampleMessages"] = styleSampleMessages
                    .map { it.trim().take(300) }
                    .filter { it.isNotBlank() }
                    .take(10)
            }
            if (stylePersonaSummary != null) {
                updates["stylePersonaSummary"] = stylePersonaSummary.trim().take(1000)
            }
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeGenerations(userId: String): Flow<List<ReplyGeneration>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank." }
        val path = "users/$userId/generations"
        emitAll(
            db.collection("users").document(userId).collection("generations")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ReplyGeneration::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveGeneration(generation: ReplyGeneration): Result<Unit> {
        var docPath = "users/unknown/generations"
        return try {
            val uid = requireUserId()
            val genRef = db.collection("users").document(uid).collection("generations").document()
            docPath = genRef.path
            val repliesPayload = generation.replies.take(6).map { reply ->
                mapOf(
                    "category" to reply.category.take(50),
                    "label" to reply.label.take(100),
                    "text" to reply.text.take(2000)
                )
            }
            if (repliesPayload.isEmpty()) {
                return Result.failure(IllegalArgumentException("Cannot save empty replies"))
            }
            val payload = buildMap<String, Any> {
                put("userId", uid)
                put("inputType", generation.inputType.take(20))
                put("toolUsed", generation.toolUsed.take(30))
                put("relationship", generation.relationship.take(30))
                put("outputLanguage", generation.outputLanguage.take(20))
                put("inputPreview", generation.inputPreview.trim().take(500))
                put("emotion", generation.emotion.trim().take(120))
                put("subtext", generation.subtext.trim().take(600))
                put("strategyTip", generation.strategyTip.trim().take(600))
                put("nextStepPrediction", generation.nextStepPrediction.trim().take(600))
                generation.riskScore?.let { score ->
                    put("riskScore", score.coerceIn(0L, 100L))
                }
                put("replies", repliesPayload)
                put("createdAt", FieldValue.serverTimestamp())
            }
            genRef.set(payload).await()

            // Increment user counter atomically in best-effort update
            db.collection("users").document(uid).update(
                mapOf(
                    "totalRepliesGenerated" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteGeneration(genId: String): Result<Unit> {
        var docPath = "users/unknown/generations/$genId"
        return try {
            val uid = requireUserId()
            require(genId.isNotBlank()) { "Generation ID must not be blank." }
            val docRef = db.collection("users").document(uid).collection("generations").document(genId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeSavedReplies(userId: String): Flow<List<SavedReply>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank." }
        val path = "users/$userId/savedReplies"
        emitAll(
            db.collection("users").document(userId).collection("savedReplies")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SavedReply::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addSavedReply(category: String, tag: String, text: String): Result<Unit> {
        var docPath = "users/unknown/savedReplies"
        return try {
            val uid = requireUserId()
            val cleanText = text.trim().take(2000)
            require(cleanText.isNotEmpty()) { "Reply text cannot be empty." }
            val docRef = db.collection("users").document(uid).collection("savedReplies").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "category" to category.trim().ifBlank { "Custom" }.take(50),
                "tag" to tag.trim().ifBlank { "General" }.take(40),
                "text" to cleanText,
                "usageCount" to 1L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun incrementSavedReplyUsage(replyId: String): Result<Unit> {
        var docPath = "users/unknown/savedReplies/$replyId"
        return try {
            val uid = requireUserId()
            require(replyId.isNotBlank())
            val docRef = db.collection("users").document(uid).collection("savedReplies").document(replyId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "usageCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteSavedReply(replyId: String): Result<Unit> {
        var docPath = "users/unknown/savedReplies/$replyId"
        return try {
            val uid = requireUserId()
            require(replyId.isNotBlank())
            val docRef = db.collection("users").document(uid).collection("savedReplies").document(replyId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeBusinessProfile(userId: String): Flow<BusinessProfile?> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank." }
        val path = "businessProfiles/$userId"
        emitAll(
            db.collection("businessProfiles").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            BusinessProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveBusinessProfile(
        shopName: String,
        insideDhaka: Long,
        outsideDhaka: Long,
        paymentMethods: List<String>,
        returnPolicy: String,
        autoReplyGreeting: String,
        products: List<BusinessProduct>
    ): Result<Unit> {
        var docPath = "businessProfiles/unknown"
        return try {
            val uid = requireUserId()
            val cleanShop = shopName.trim().take(100)
            require(cleanShop.isNotEmpty()) { "Shop name cannot be empty." }
            val docRef = db.collection("businessProfiles").document(uid)
            docPath = docRef.path
            val existing = docRef.get().await()
            val productMaps = products.take(50).map { product ->
                mapOf(
                    "name" to product.name.trim().take(100),
                    "price" to product.price.coerceAtLeast(0L),
                    "stockStatus" to product.stockStatus.take(30),
                    "details" to product.details.trim().take(200)
                )
            }
            val cleanMethods = paymentMethods.map { it.trim().take(30) }.filter { it.isNotBlank() }.take(10)

            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "shopName" to cleanShop,
                        "deliveryInsideDhaka" to insideDhaka.coerceIn(0L, 5000L),
                        "deliveryOutsideDhaka" to outsideDhaka.coerceIn(0L, 5000L),
                        "paymentMethods" to cleanMethods,
                        "returnPolicy" to returnPolicy.trim().take(500),
                        "autoReplyGreeting" to autoReplyGreeting.trim().take(500),
                        "products" to productMaps,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "shopName" to cleanShop,
                        "deliveryInsideDhaka" to insideDhaka.coerceIn(0L, 5000L),
                        "deliveryOutsideDhaka" to outsideDhaka.coerceIn(0L, 5000L),
                        "paymentMethods" to cleanMethods,
                        "returnPolicy" to returnPolicy.trim().take(500),
                        "autoReplyGreeting" to autoReplyGreeting.trim().take(500),
                        "products" to productMaps,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAllUserData(): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            withContext(NonCancellable) {
                val gens = db.collection("users").document(uid).collection("generations").get().await()
                for (doc in gens.documents) {
                    doc.reference.delete().await()
                }
                val saved = db.collection("users").document(uid).collection("savedReplies").get().await()
                for (doc in saved.documents) {
                    doc.reference.delete().await()
                }
                val biz = db.collection("businessProfiles").document(uid).get().await()
                if (biz.exists()) {
                    biz.reference.delete().await()
                }
                db.collection("users").document(uid).delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
