package com.example.data

import android.content.Context
import com.example.R
import com.example.model.*
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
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

class SlovakiaFirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun sanitizeDocId(raw: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        return cleaned.ifBlank { "item_${System.currentTimeMillis()}" }
    }

    // --- REALTIME SNAPSHOT OBSERVERS ---

    fun observeFavorites(userId: String): Flow<List<FavoriteDoc>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/favorites"
        emitAll(
            db.collection("users").document(userId).collection("favorites")
                .snapshots()
                .map { snap ->
                    snap.toObjects(FavoriteDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeTripStops(userId: String): Flow<List<TripStopDoc>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/tripStops"
        emitAll(
            db.collection("users").document(userId).collection("tripStops")
                .snapshots()
                .map { snap ->
                    snap.toObjects(TripStopDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy<TripStopDoc> { it.dayIndex }.thenBy { it.orderIndex })
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeCustomPlaces(userId: String): Flow<List<CustomPlaceDoc>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/customPlaces"
        emitAll(
            db.collection("users").document(userId).collection("customPlaces")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CustomPlaceDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeCuratedPlaces(userId: String): Flow<List<CuratedPlaceDoc>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "curatedPlaces"
        // Matches firestore.rules allow list: resource.data.published == true
        emitAll(
            db.collection("curatedPlaces")
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CuratedPlaceDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeAnalytics(userId: String): Flow<List<PlaceAnalyticsDoc>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/placeAnalytics"
        emitAll(
            db.collection("users").document(userId).collection("placeAnalytics")
                .snapshots()
                .map { snap ->
                    snap.toObjects(PlaceAnalyticsDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    private fun logStreamError(error: Throwable, op: OperationType, path: String, expectedUid: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }

    // --- CRASH-SAFE MUTATIONS (Returning Result<Unit>) ---

    suspend fun toggleFavorite(placeId: String, category: PlaceCategory, currentlyFavorite: Boolean): Result<Unit> {
        val safeId = sanitizeDocId(placeId)
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/favorites/$safeId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("favorites").document(safeId)
            docPath = ref.path
            if (currentlyFavorite) {
                ref.delete().await()
            } else {
                val payload = mapOf(
                    "placeId" to safeId,
                    "category" to category.name,
                    "createdAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (currentlyFavorite) OperationType.DELETE else OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addTripStop(
        placeId: String,
        dayIndex: Int,
        orderIndex: Int,
        estimatedCostEur: Double,
        note: String? = null
    ): Result<Unit> {
        val safeStopId = sanitizeDocId("stop_$placeId")
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/tripStops/$safeStopId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("tripStops").document(safeStopId)
            docPath = ref.path
            val payload = mapOf(
                "placeId" to sanitizeDocId(placeId),
                "dayIndex" to dayIndex.coerceIn(1, 30),
                "orderIndex" to orderIndex.coerceIn(0, 200),
                "estimatedCostEur" to estimatedCostEur.coerceIn(0.0, 10000.0),
                "note" to note?.take(300)?.takeIf { it.isNotBlank() },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateTripStop(
        stopId: String,
        dayIndex: Int,
        orderIndex: Int,
        estimatedCostEur: Double? = null,
        note: String? = null
    ): Result<Unit> {
        val safeId = sanitizeDocId(stopId)
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/tripStops/$safeId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("tripStops").document(safeId)
            docPath = ref.path
            val updates = mutableMapOf<String, Any>(
                "dayIndex" to dayIndex.coerceIn(1, 30),
                "orderIndex" to orderIndex.coerceIn(0, 200),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (estimatedCostEur != null) {
                updates["estimatedCostEur"] = estimatedCostEur.coerceIn(0.0, 10000.0)
            }
            if (note != null) {
                updates["note"] = note.take(300)
            }
            ref.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun removeTripStop(stopId: String): Result<Unit> {
        val safeId = sanitizeDocId(stopId)
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/tripStops/$safeId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("tripStops").document(safeId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveCustomPlace(
        existingId: String?,
        nameRu: String,
        nameEn: String,
        nameSk: String,
        category: PlaceCategory,
        lat: Double,
        lng: Double,
        region: String?,
        descriptionRu: String?,
        descriptionEn: String?,
        descriptionSk: String?,
        adultPriceEur: Double?,
        freeEntry: Boolean,
        priceUpdatedDate: String?,
        photoUrl: String?,
        website: String?,
        phone: String?,
        publishGloballyAsAdmin: Boolean = false
    ): Result<Unit> {
        val safeId = existingId?.takeIf { it.isNotBlank() }?.let { sanitizeDocId(it) }
            ?: sanitizeDocId("custom_${System.currentTimeMillis()}")
        var docPath = ""
        return try {
            val uid = requireUserId()
            val safeLat = lat.coerceIn(47.0, 50.5)
            val safeLng = lng.coerceIn(16.0, 23.0)
            val cleanRu = nameRu.trim().ifBlank { nameEn.trim().ifBlank { "Точка в Словакии" } }.take(140)
            val cleanEn = nameEn.trim().ifBlank { cleanRu }.take(140)
            val cleanSk = nameSk.trim().ifBlank { cleanEn }.take(140)

            val baseFields = mutableMapOf<String, Any?>(
                "nameRu" to cleanRu,
                "nameEn" to cleanEn,
                "nameSk" to cleanSk,
                "category" to category.name,
                "lat" to safeLat,
                "lng" to safeLng,
                "region" to region?.trim()?.take(80)?.takeIf { it.isNotBlank() },
                "descriptionRu" to descriptionRu?.trim()?.take(1200)?.takeIf { it.isNotBlank() },
                "descriptionEn" to descriptionEn?.trim()?.take(1200)?.takeIf { it.isNotBlank() },
                "descriptionSk" to descriptionSk?.trim()?.take(1200)?.takeIf { it.isNotBlank() },
                "adultPriceEur" to adultPriceEur?.coerceIn(0.0, 2000.0),
                "freeEntry" to freeEntry,
                "priceUpdatedDate" to priceUpdatedDate?.trim()?.take(32)?.takeIf { it.isNotBlank() },
                "photoUrl" to photoUrl?.trim()?.take(600)?.takeIf { it.isNotBlank() },
                "website" to website?.trim()?.take(300)?.takeIf { it.isNotBlank() },
                "phone" to phone?.trim()?.take(40)?.takeIf { it.isNotBlank() },
                "updatedAt" to FieldValue.serverTimestamp()
            )

            val ref = if (publishGloballyAsAdmin) {
                baseFields["published"] = true
                db.collection("curatedPlaces").document(safeId)
            } else {
                db.collection("users").document(uid).collection("customPlaces").document(safeId)
            }
            docPath = ref.path

            val exists = ref.get().await().exists()
            if (exists) {
                val updates = baseFields.filterValues { it != null }.mapValues { it.value as Any }
                ref.update(updates).await()
            } else {
                baseFields["createdAt"] = FieldValue.serverTimestamp()
                if (publishGloballyAsAdmin) {
                    baseFields["createdBy"] = uid
                }
                val createMap = baseFields.filterValues { it != null }.mapValues { it.value as Any }
                ref.set(createMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCustomPlace(placeId: String, isGlobalCurated: Boolean = false): Result<Unit> {
        val safeId = sanitizeDocId(placeId)
        var docPath = ""
        return try {
            val uid = requireUserId()
            val ref = if (isGlobalCurated) {
                db.collection("curatedPlaces").document(safeId)
            } else {
                db.collection("users").document(uid).collection("customPlaces").document(safeId)
            }
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordPlaceOpen(placeId: String, category: PlaceCategory): Result<Unit> {
        val safeId = sanitizeDocId(placeId)
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/placeAnalytics/$safeId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("placeAnalytics").document(safeId)
            docPath = ref.path
            val snap = ref.get().await()
            if (snap.exists()) {
                ref.update(
                    mapOf(
                        "category" to category.name,
                        "openCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "placeId" to safeId,
                        "category" to category.name,
                        "openCount" to 1,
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
}
