package com.northfield.depositlens.data.sync

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.northfield.depositlens.BuildConfig
import com.northfield.depositlens.data.local.PreferencesStore
import com.northfield.depositlens.domain.RoomComparison
import com.northfield.depositlens.domain.TurnoverUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.time.Instant

data class SyncAccountState(
    val isFirebaseConfigured: Boolean = false,
    val signedInEmail: String? = null,
    val signedInUid: String? = null,
    val isSyncing: Boolean = false,
    val lastSyncStatus: String? = null,
)

class CloudSyncRepository(
    private val context: Context,
    private val preferencesStore: PreferencesStore,
) {
    private val accountState = MutableStateFlow(
        SyncAccountState(isFirebaseConfigured = hasFirebaseApp()),
    )
    val state: StateFlow<SyncAccountState> = accountState.asStateFlow()

    init {
        refreshAuthState()
    }

    fun refreshAuthState() {
        val configured = hasFirebaseApp()
        if (!configured) {
            accountState.value = SyncAccountState(isFirebaseConfigured = false)
            return
        }
        val auth = getTenantAuth()
        val user = auth?.currentUser
        accountState.value = accountState.value.copy(
            isFirebaseConfigured = true,
            signedInEmail = user?.email,
            signedInUid = user?.uid,
        )
    }

    suspend fun signInWithGoogle(activityContext: Context): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val auth = getTenantAuth() ?: error("Firebase is not configured in this build")
            val webClientId = resolveDefaultWebClientId()
                ?: error("OAuth Web Client ID is not configured yet")

            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val credentialManager = CredentialManager.create(activityContext)
            val result = credentialManager.getCredential(activityContext, request)
            val tokenCredential = GoogleIdTokenCredential.createFrom(result.credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(tokenCredential.idToken, null)
            val authResult = auth.signInWithCredential(firebaseCred).await()
            val email = authResult.user?.email ?: "Signed-in Landlord"
            accountState.value = accountState.value.copy(
                isFirebaseConfigured = true,
                signedInEmail = email,
                signedInUid = authResult.user?.uid,
            )
            email
        }
    }

    fun signOut() {
        getTenantAuth()?.signOut()
        accountState.value = accountState.value.copy(
            signedInEmail = null,
            signedInUid = null,
            lastSyncStatus = null,
        )
    }

    suspend fun syncUnitAndRooms(
        unit: TurnoverUnit,
        rooms: List<RoomComparison>,
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val auth = getTenantAuth() ?: error("Firebase unavailable")
            val uid = auth.currentUser?.uid ?: error("Sign in required for cloud sync")
            val db = getNamedFirestore() ?: error("Firestore unavailable")

            accountState.value = accountState.value.copy(isSyncing = true)
            val userRoot = db.collection("users").document(uid)

            val unitPayload = mapOf(
                "id" to unit.id,
                "unitName" to unit.unitName,
                "address" to unit.address,
                "tenantName" to unit.tenantName,
                "depositHeldCents" to unit.depositHeldCents,
                "moveInDate" to unit.moveInDate,
                "moveOutDate" to unit.moveOutDate,
                "updatedAtEpochMs" to unit.updatedAtEpochMs,
                "isArchived" to unit.isArchived,
            )
            userRoot.collection("records")
                .document("properties")
                .collection("items")
                .document(unit.id)
                .set(unitPayload)
                .await()

            rooms.forEach { room ->
                val roomPayload = mapOf(
                    "id" to room.id,
                    "unitId" to room.unitId,
                    "roomName" to room.roomName,
                    "itemTitle" to room.itemTitle,
                    "condition" to room.condition.name,
                    "assetCategory" to room.assetCategory.name,
                    "assetAgeMonths" to room.assetAgeMonths,
                    "repairCostCents" to room.repairCostCents,
                    "moveInPhotoHash" to (room.moveInPhotoHash ?: ""),
                    "moveOutPhotoHash" to (room.moveOutPhotoHash ?: ""),
                    "notes" to room.notes,
                    "aiDraftSummary" to (room.aiDraftSummary ?: ""),
                    "updatedAtEpochMs" to room.updatedAtEpochMs,
                )
                userRoot.collection("records")
                    .document("room_comparisons")
                    .collection("items")
                    .document(room.id)
                    .set(roomPayload)
                    .await()
            }

            val prefs = preferencesStore.getSnapshot()
            userRoot.collection("preferences")
                .document("app")
                .set(
                    mapOf(
                        "dynamicColorEnabled" to prefs.dynamicColorEnabled,
                        "lastSyncedAt" to Instant.now().toString(),
                    ),
                )
                .await()

            val syncedAt = Instant.now().toString()
            preferencesStore.setLastSyncedIso(syncedAt)
            accountState.value = accountState.value.copy(
                isSyncing = false,
                lastSyncStatus = syncedAt,
            )
            syncedAt
        }.onFailure {
            accountState.value = accountState.value.copy(
                isSyncing = false,
                lastSyncStatus = it.message,
            )
        }
    }

    private fun hasFirebaseApp(): Boolean = runCatching {
        FirebaseApp.getApps(context).isNotEmpty()
    }.getOrDefault(false)

    private fun getTenantAuth(): FirebaseAuth? = runCatching {
        if (!hasFirebaseApp()) return null
        FirebaseAuth.getInstance().apply {
            setTenantId(BuildConfig.FIREBASE_TENANT_ID)
        }
    }.getOrNull()

    private fun getNamedFirestore(): FirebaseFirestore? = runCatching {
        if (!hasFirebaseApp()) return null
        FirebaseFirestore.getInstance(
            FirebaseApp.getInstance(),
            BuildConfig.FIRESTORE_DATABASE_ID,
        )
    }.getOrNull()

    private fun resolveDefaultWebClientId(): String? {
        val resId = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName,
        )
        if (resId == 0) return null
        return runCatching { context.getString(resId) }.getOrNull()?.takeIf { it.isNotBlank() }
    }
}
