package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToLong

class ProgyRepository(context: Context) {
  private val db: FirebaseFirestore = FirebaseFirestore.getInstance(
    context.getString(R.string.firestore_database_id)
  )

  private val est = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE

  private fun requireUserId(): String =
    Firebase.auth.currentUser?.uid ?: throw IllegalStateException("Please sign in first.")

  private fun requireEmail(): String =
    Firebase.auth.currentUser?.email?.trim()?.lowercase(Locale.ROOT)
      ?: throw IllegalStateException("Verified email required.")

  fun todayDateLabel(): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

  // ---- Real-Time Observation Flows ----

  fun observeUserProfile(uid: String): Flow<UserProfile?> =
    db.collection("users").document(uid).snapshots()
      .map { snap ->
        if (snap.exists()) snap.toObject(UserProfile::class.java, est) else null
      }

  fun observeMyStaffOffer(email: String): Flow<StaffMemberDoc?> {
    val cleanEmail = email.trim().lowercase(Locale.ROOT)
    if (cleanEmail.isBlank()) return flowOf(null)
    return db.collection("staff").document(cleanEmail).snapshots()
      .map { snap ->
        if (snap.exists()) snap.toObject(StaffMemberDoc::class.java, est) else null
      }
      .catch { emit(null) }
  }

  fun observeAllStaff(): Flow<List<StaffMemberDoc>> =
    db.collection("staff").snapshots()
      .map { qs -> qs.documents.mapNotNull { it.toObject(StaffMemberDoc::class.java, est) }.sortedBy { it.fullName.lowercase() } }

  fun observeAllUsers(): Flow<List<UserProfile>> =
    db.collection("users").snapshots()
      .map { qs -> qs.documents.mapNotNull { it.toObject(UserProfile::class.java, est) }.sortedBy { it.displayName.lowercase() } }

  fun observeAddresses(uid: String): Flow<List<AddressDoc>> =
    db.collection("users").document(uid).collection("addresses").snapshots()
      .map { qs -> qs.documents.mapNotNull { it.toObject(AddressDoc::class.java, est) } }

  fun observeKitchens(): Flow<List<KitchenDoc>> =
    db.collection("kitchens").snapshots()
      .map { qs -> qs.documents.mapNotNull { it.toObject(KitchenDoc::class.java, est) }.sortedBy { it.name.lowercase() } }

  fun observeMenuItems(kitchenId: String): Flow<List<MenuItemDoc>> =
    db.collection("kitchens").document(kitchenId).collection("menuItems").snapshots()
      .map { qs ->
        qs.documents.mapNotNull { it.toObject(MenuItemDoc::class.java, est) }
          .sortedWith(compareByDescending<MenuItemDoc> { it.dailySpecial }.thenByDescending { it.available }.thenBy { it.name.lowercase() })
      }

  fun observeDeliveryPartner(uid: String): Flow<DeliveryPartnerDoc?> =
    db.collection("deliveryPartners").document(uid).snapshots()
      .map { snap -> if (snap.exists()) snap.toObject(DeliveryPartnerDoc::class.java, est) else null }

  fun observeAllDeliveryPartners(): Flow<List<DeliveryPartnerDoc>> =
    db.collection("deliveryPartners").snapshots()
      .map { qs -> qs.documents.mapNotNull { it.toObject(DeliveryPartnerDoc::class.java, est) } }

  fun observeCustomerOrders(uid: String): Flow<List<OrderDoc>> =
    db.collection("orders").whereEqualTo("customerUid", uid).snapshots()
      .map { qs -> qs.documents.mapNotNull { it.toObject(OrderDoc::class.java, est) }.sortedByDescending { it.createdAt?.seconds ?: 0L } }

  fun observeKitchenOrders(kitchenOwnerUid: String): Flow<List<OrderDoc>> =
    db.collection("orders").whereEqualTo("kitchenOwnerUid", kitchenOwnerUid).snapshots()
      .map { qs -> qs.documents.mapNotNull { it.toObject(OrderDoc::class.java, est) }.sortedByDescending { it.createdAt?.seconds ?: 0L } }

  fun observeAllOrders(): Flow<List<OrderDoc>> =
    db.collection("orders").snapshots()
      .map { qs -> qs.documents.mapNotNull { it.toObject(OrderDoc::class.java, est) }.sortedByDescending { it.createdAt?.seconds ?: 0L } }

  fun observeAvailablePickups(): Flow<List<OrderDoc>> =
    db.collection("orders").whereEqualTo("status", "READY_FOR_PICKUP").snapshots()
      .map { qs ->
        qs.documents.mapNotNull { it.toObject(OrderDoc::class.java, est) }
          .filter { it.deliveryPartnerUid.isNullOrBlank() }
          .sortedByDescending { it.createdAt?.seconds ?: 0L }
      }

  fun observeDeliveryPartnerOrders(uid: String): Flow<List<OrderDoc>> =
    db.collection("orders").whereEqualTo("deliveryPartnerUid", uid).snapshots()
      .map { qs -> qs.documents.mapNotNull { it.toObject(OrderDoc::class.java, est) }.sortedByDescending { it.createdAt?.seconds ?: 0L } }

  fun observeCustomerDisputes(uid: String): Flow<List<DisputeDoc>> =
    db.collection("disputes").whereEqualTo("customerUid", uid).snapshots()
      .map { qs -> qs.documents.mapNotNull { it.toObject(DisputeDoc::class.java, est) }.sortedByDescending { it.createdAt?.seconds ?: 0L } }

  fun observeKitchenDisputes(kitchenOwnerUid: String): Flow<List<DisputeDoc>> =
    db.collection("disputes").whereEqualTo("kitchenOwnerUid", kitchenOwnerUid).snapshots()
      .map { qs -> qs.documents.mapNotNull { it.toObject(DisputeDoc::class.java, est) }.sortedByDescending { it.createdAt?.seconds ?: 0L } }

  fun observePendingDisputes(): Flow<List<DisputeDoc>> =
    db.collection("disputes").whereEqualTo("status", "PENDING").snapshots()
      .map { qs -> qs.documents.mapNotNull { it.toObject(DisputeDoc::class.java, est) }.sortedByDescending { it.createdAt?.seconds ?: 0L } }

  fun observeAllDisputes(): Flow<List<DisputeDoc>> =
    db.collection("disputes").snapshots()
      .map { qs -> qs.documents.mapNotNull { it.toObject(DisputeDoc::class.java, est) }.sortedByDescending { it.createdAt?.seconds ?: 0L } }

  fun observeCustomerSubscriptions(uid: String): Flow<List<SubscriptionDoc>> =
    db.collection("subscriptions").whereEqualTo("customerUid", uid).snapshots()
      .map { qs -> qs.documents.mapNotNull { it.toObject(SubscriptionDoc::class.java, est) }.sortedByDescending { it.createdAt?.seconds ?: 0L } }

  fun observeKitchenSubscriptions(kitchenOwnerUid: String): Flow<List<SubscriptionDoc>> =
    db.collection("subscriptions").whereEqualTo("kitchenOwnerUid", kitchenOwnerUid).snapshots()
      .map { qs -> qs.documents.mapNotNull { it.toObject(SubscriptionDoc::class.java, est) }.sortedByDescending { it.createdAt?.seconds ?: 0L } }

  fun observeAllSubscriptions(): Flow<List<SubscriptionDoc>> =
    db.collection("subscriptions").snapshots()
      .map { qs -> qs.documents.mapNotNull { it.toObject(SubscriptionDoc::class.java, est) }.sortedByDescending { it.createdAt?.seconds ?: 0L } }

  fun observeBranches(): Flow<List<BranchDoc>> =
    db.collection("branches").snapshots()
      .map { qs -> qs.documents.mapNotNull { it.toObject(BranchDoc::class.java, est) }.sortedBy { it.name.lowercase() } }
      .catch { emit(emptyList()) }

  fun observeAppConfig(): Flow<AppConfigDoc> =
    db.collection("appConfig").document("global").snapshots()
      .map { snap ->
        if (snap.exists()) snap.toObject(AppConfigDoc::class.java, est) ?: AppConfigDoc() else AppConfigDoc()
      }
      .catch { emit(AppConfigDoc()) }

  // ---- Write Operations ----

  suspend fun createUserProfile(
    displayName: String,
    phone: String,
    role: UserRole,
    rank: String? = null,
    kitchenId: String? = null,
  ): Result<Unit> {
    val path = "users"
    return try {
      val uid = requireUserId()
      val email = requireEmail()
      val safeRole = if (email == OWNER_EMAIL) UserRole.OWNER else if (role == UserRole.OWNER) UserRole.CUSTOMER else role
      val safeName = displayName.trim().take(80)
      val safePhone = phone.trim().take(24)
      require(safeName.isNotEmpty()) { "Enter your full name." }
      require(safePhone.length >= 6) { "Enter a valid phone number (min 6 digits)." }

      val data = hashMapOf<String, Any?>(
        "userId" to uid,
        "email" to email,
        "displayName" to safeName,
        "phone" to safePhone,
        "role" to safeRole.name,
        "rank" to (rank?.trim()?.take(60)?.ifBlank { null } ?: if (safeRole == UserRole.OWNER) "Founder & Owner" else null),
        "kitchenId" to kitchenId?.trim()?.ifBlank { null },
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      ).filterValues { it != null }

      db.collection("users").document(uid).set(data).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.CREATE, path))
    }
  }

  suspend fun updateUserRoleAndRank(
    targetUserId: String,
    displayName: String,
    phone: String,
    role: UserRole,
    rank: String,
    kitchenId: String?,
  ): Result<Unit> {
    val path = "users/$targetUserId"
    return try {
      require(requireEmail() == OWNER_EMAIL) { "Only the company owner can assign roles and ranks." }
      val updates = hashMapOf<String, Any?>(
        "displayName" to displayName.trim().take(80),
        "phone" to phone.trim().take(24),
        "role" to role.name,
        "rank" to rank.trim().take(60),
        "kitchenId" to kitchenId?.trim()?.ifBlank { null },
        "updatedAt" to FieldValue.serverTimestamp(),
      ).filterValues { it != null }
      db.collection("users").document(targetUserId).update(updates).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.UPDATE, path))
    }
  }

  suspend fun updateBudgetAndDiet(budget: Int?, dietaryPref: String?): Result<Unit> {
    return try {
      val uid = requireUserId()
      val updates = hashMapOf<String, Any?>(
        "updatedAt" to FieldValue.serverTimestamp(),
      )
      if (budget != null) updates["preferredBudget"] = budget.coerceIn(50, 50000).toLong()
      if (!dietaryPref.isNullOrBlank()) updates["dietaryPref"] = dietaryPref.take(40)
      db.collection("users").document(uid).update(updates.filterValues { it != null }).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.UPDATE, "users/preferences"))
    }
  }

  suspend fun updateSelectedLanguage(langCode: String): Result<Unit> {
    return try {
      val uid = Firebase.auth.currentUser?.uid ?: return Result.success(Unit)
      val safeCode = com.example.i18n.AppLanguage.fromCode(langCode).code
      db.collection("users").document(uid).update(
        mapOf("selectedLanguage" to safeCode, "updatedAt" to FieldValue.serverTimestamp())
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.UPDATE, "users/language"))
    }
  }

  suspend fun updateAccountSettings(
    displayName: String,
    phone: String,
    contactEmail: String,
    brandName: String,
    selectedLanguage: String,
    progyNetworkOptIn: Boolean,
  ): Result<Unit> {
    return try {
      val uid = requireUserId()
      val safeName = displayName.trim().take(80)
      val safePhone = phone.trim().take(24)
      val safeEmail = contactEmail.trim().lowercase().take(160)
      val safeBrand = brandName.trim().take(80)
      val safeLang = com.example.i18n.AppLanguage.fromCode(selectedLanguage).code
      require(safeName.length >= 2) { "Enter a valid name (min 2 characters)." }
      require(safePhone.length >= 6) { "Enter a valid phone number (min 6 digits)." }
      if (safeEmail.isNotEmpty()) {
        require(safeEmail.contains("@") && safeEmail.contains(".")) { "Enter a valid email address." }
      }
      val updates = hashMapOf<String, Any>(
        "displayName" to safeName,
        "phone" to safePhone,
        "contactEmail" to safeEmail,
        "brandName" to safeBrand,
        "selectedLanguage" to safeLang,
        "progyNetworkOptIn" to progyNetworkOptIn,
        "updatedAt" to FieldValue.serverTimestamp(),
      )
      db.collection("users").document(uid).update(updates).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.UPDATE, "users/settings"))
    }
  }

  suspend fun updateNetworkOptIn(optedIn: Boolean): Result<Unit> {
    return try {
      val uid = requireUserId()
      db.collection("users").document(uid).update(
        mapOf("progyNetworkOptIn" to optedIn, "updatedAt" to FieldValue.serverTimestamp())
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.UPDATE, "users/networkOptIn"))
    }
  }

  suspend fun updateUserBranchSettings(multiBranchEnabled: Boolean? = null, activeBranchId: String? = null): Result<Unit> {
    return try {
      val uid = requireUserId()
      val updates = hashMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
      if (multiBranchEnabled != null) updates["multiBranchEnabled"] = multiBranchEnabled
      if (activeBranchId != null) updates["activeBranchId"] = activeBranchId.take(128)
      db.collection("users").document(uid).update(updates).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.UPDATE, "users/branchSettings"))
    }
  }

  // ---- Multi-Branch Management & Global Editable App Config (Owner Only) ----

  suspend fun saveBranch(
    existingBranchId: String?,
    name: String,
    code: String,
    area: String,
    city: String,
    pinCode: String,
    address: String,
    phone: String,
    managerName: String,
    managerEmail: String,
    openHours: String,
    latitude: Double,
    longitude: Double,
    active: Boolean,
  ): Result<String> {
    return try {
      require(requireEmail() == OWNER_EMAIL) { "Only the owner can add or edit branches." }
      require(name.trim().length >= 2) { "Enter branch name." }
      require(code.trim().length >= 2) { "Enter short branch code (e.g. BBSR-1)." }
      require(area.trim().length >= 2) { "Enter branch area." }
      require(city.trim().length >= 2) { "Enter city." }
      require(pinCode.trim().length >= 4) { "Enter valid PIN code." }

      val col = db.collection("branches")
      if (existingBranchId.isNullOrBlank()) {
        val ref = col.document()
        val data = hashMapOf<String, Any>(
          "name" to name.trim().take(100),
          "code" to code.trim().uppercase(Locale.ROOT).take(24),
          "area" to area.trim().take(100),
          "city" to city.trim().take(80),
          "pinCode" to pinCode.trim().take(12),
          "address" to address.trim().take(240),
          "phone" to phone.trim().take(24),
          "managerName" to managerName.trim().take(80),
          "managerEmail" to managerEmail.trim().lowercase(Locale.ROOT).take(160),
          "openHours" to openHours.trim().take(80).ifBlank { "7:00 AM - 10:30 PM" },
          "latitude" to latitude.coerceIn(-90.0, 90.0),
          "longitude" to longitude.coerceIn(-180.0, 180.0),
          "active" to active,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
        ref.set(data).await()
        Result.success(ref.id)
      } else {
        val updates = hashMapOf<String, Any>(
          "name" to name.trim().take(100),
          "code" to code.trim().uppercase(Locale.ROOT).take(24),
          "area" to area.trim().take(100),
          "city" to city.trim().take(80),
          "pinCode" to pinCode.trim().take(12),
          "address" to address.trim().take(240),
          "phone" to phone.trim().take(24),
          "managerName" to managerName.trim().take(80),
          "managerEmail" to managerEmail.trim().lowercase(Locale.ROOT).take(160),
          "openHours" to openHours.trim().take(80).ifBlank { "7:00 AM - 10:30 PM" },
          "latitude" to latitude.coerceIn(-90.0, 90.0),
          "longitude" to longitude.coerceIn(-180.0, 180.0),
          "active" to active,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
        col.document(existingBranchId).update(updates).await()
        Result.success(existingBranchId)
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.WRITE, "branches"))
    }
  }

  suspend fun toggleBranchActive(branchId: String, active: Boolean): Result<Unit> {
    return try {
      require(requireEmail() == OWNER_EMAIL) { "Owner access required." }
      db.collection("branches").document(branchId).update(
        mapOf("active" to active, "updatedAt" to FieldValue.serverTimestamp())
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.UPDATE, "branches/$branchId"))
    }
  }

  suspend fun deleteBranch(branchId: String): Result<Unit> {
    return try {
      require(requireEmail() == OWNER_EMAIL) { "Owner access required." }
      db.collection("branches").document(branchId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.DELETE, "branches/$branchId"))
    }
  }

  suspend fun saveAppConfig(config: AppConfigDoc): Result<Unit> {
    return try {
      require(requireEmail() == OWNER_EMAIL) { "Only the owner can edit global app settings." }
      require(config.appBrandName.trim().isNotEmpty()) { "Brand name cannot be empty." }
      val data = hashMapOf<String, Any>(
        "appBrandName" to config.appBrandName.trim().take(60),
        "announcementBanner" to config.announcementBanner.trim().take(240),
        "multiBranchEnabled" to config.multiBranchEnabled,
        "defaultDeliveryFee" to config.defaultDeliveryFee.coerceIn(0L, 2000L),
        "freeDeliveryThreshold" to config.freeDeliveryThreshold.coerceIn(0L, 50000L),
        "gstPercent" to config.gstPercent.coerceIn(0L, 40L),
        "onDemandMaxKm" to config.onDemandMaxKm.coerceIn(0.5, 100.0),
        "supportEmail" to config.supportEmail.trim().take(160),
        "supportPhone" to config.supportPhone.trim().take(24),
        "refundPolicyText" to config.refundPolicyText.trim().take(500),
        "latestApkVersionCode" to config.latestApkVersionCode.coerceIn(1L, 100000L),
        "latestApkVersionName" to config.latestApkVersionName.trim().ifBlank { "1.0" }.take(32),
        "apkDownloadUrl" to config.apkDownloadUrl.trim().let {
          if (it.startsWith("https://", ignoreCase = true)) it.take(300) else DEFAULT_APK_DOWNLOAD_URL
        },
        "updateNotes" to config.updateNotes.trim().take(400),
        "forceUpdate" to config.forceUpdate,
        "appLogoUrl" to config.appLogoUrl.trim().let {
          if (it.isEmpty() || it.startsWith("https://", ignoreCase = true)) it.take(300) else ""
        },
        "appLogoBase64" to config.appLogoBase64.take(160000),
        "merchantUpiId" to config.merchantUpiId.trim().let {
          if (it.isEmpty() || Regex("^[a-zA-Z0-9._-]+@[a-zA-Z0-9._-]+$").matches(it)) it.take(100)
          else throw IllegalArgumentException("Enter a valid UPI ID (e.g., business@okaxis) or leave blank.")
        },
        "merchantPayeeName" to config.merchantPayeeName.trim().take(80),
        "upiEnabled" to config.upiEnabled,
        "cardEnabled" to config.cardEnabled,
        "codEnabled" to config.codEnabled,
        "paymentGatewayNote" to config.paymentGatewayNote.trim().take(200),
        "updatedAt" to FieldValue.serverTimestamp(),
      )
      db.collection("appConfig").document("global").set(data).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.WRITE, "appConfig/global"))
    }
  }

  // ---- Owner Hiring & Staff Rank Roster ----

  suspend fun hireOrUpdateStaff(
    email: String,
    fullName: String,
    phone: String,
    role: UserRole,
    rank: String,
    kitchenId: String?,
    notes: String?,
    active: Boolean,
    isExisting: Boolean,
  ): Result<Unit> {
    val cleanEmail = email.trim().lowercase(Locale.ROOT)
    val path = "staff/$cleanEmail"
    return try {
      val ownerEmail = requireEmail()
      require(ownerEmail == OWNER_EMAIL) { "Only the company owner can hire or update staff." }
      require(cleanEmail.contains("@") && cleanEmail.length >= 5) { "Enter a valid Google email address." }
      require(fullName.trim().length >= 2) { "Enter staff member's full name." }
      require(phone.trim().length >= 6) { "Enter a valid phone number." }
      require(rank.trim().length >= 2) { "Assign a company rank." }
      val safeRole = if (role == UserRole.OWNER) UserRole.KITCHEN else role

      if (isExisting) {
        val updates = hashMapOf<String, Any?>(
          "fullName" to fullName.trim().take(80),
          "phone" to phone.trim().take(24),
          "role" to safeRole.name,
          "rank" to rank.trim().take(60),
          "kitchenId" to kitchenId?.trim()?.ifBlank { null },
          "notes" to notes?.trim()?.take(240)?.ifBlank { null },
          "active" to active,
          "updatedAt" to FieldValue.serverTimestamp(),
        ).filterValues { it != null }
        db.collection("staff").document(cleanEmail).update(updates).await()
      } else {
        val data = hashMapOf<String, Any?>(
          "email" to cleanEmail,
          "fullName" to fullName.trim().take(80),
          "phone" to phone.trim().take(24),
          "role" to safeRole.name,
          "rank" to rank.trim().take(60),
          "kitchenId" to kitchenId?.trim()?.ifBlank { null },
          "notes" to notes?.trim()?.take(240)?.ifBlank { null },
          "active" to active,
          "hiredBy" to ownerEmail,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        ).filterValues { it != null }
        db.collection("staff").document(cleanEmail).set(data).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.WRITE, path))
    }
  }

  suspend fun removeStaffMember(email: String): Result<Unit> {
    val cleanEmail = email.trim().lowercase(Locale.ROOT)
    val path = "staff/$cleanEmail"
    return try {
      require(requireEmail() == OWNER_EMAIL) { "Owner access required." }
      db.collection("staff").document(cleanEmail).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.DELETE, path))
    }
  }

  // ---- Addresses ----

  suspend fun saveAddress(
    label: String,
    street: String,
    landmark: String,
    area: String,
    pinCode: String,
    latitude: Double,
    longitude: Double,
  ): Result<String> {
    return try {
      val uid = requireUserId()
      require(label.trim().isNotEmpty()) { "Label required (e.g. Home, Office)." }
      require(street.trim().length >= 2) { "Street address is required." }
      require(area.trim().length >= 2) { "Area / locality is required." }
      require(pinCode.trim().length >= 4) { "Valid pin code is required." }

      val ref = db.collection("users").document(uid).collection("addresses").document()
      val data = hashMapOf<String, Any?>(
        "userId" to uid,
        "label" to label.trim().take(40),
        "street" to street.trim().take(200),
        "landmark" to landmark.trim().take(120).ifBlank { null },
        "area" to area.trim().take(100),
        "pinCode" to pinCode.trim().take(12),
        "latitude" to latitude.coerceIn(-90.0, 90.0),
        "longitude" to longitude.coerceIn(-180.0, 180.0),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      ).filterValues { it != null }

      ref.set(data).await()
      Result.success(ref.id)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.CREATE, "addresses"))
    }
  }

  suspend fun deleteAddress(addressId: String): Result<Unit> {
    return try {
      val uid = requireUserId()
      db.collection("users").document(uid).collection("addresses").document(addressId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.DELETE, "addresses/$addressId"))
    }
  }

  // ---- Kitchen Registration & Menu Management ----

  suspend fun saveKitchen(
    existingKitchenId: String?,
    ownerUid: String,
    name: String,
    ownerName: String,
    phone: String,
    hygieneId: String,
    pickupAddress: String,
    area: String,
    pinCode: String,
    latitude: Double,
    longitude: Double,
    specialty: String,
    signature: String,
    etaMinutes: Int,
    active: Boolean,
    fssaiCertBase64: String? = null,
    branchId: String? = null,
  ): Result<String> {
    return try {
      val currentUid = requireUserId()
      require(name.trim().length >= 2) { "Enter kitchen name." }
      require(ownerName.trim().length >= 2) { "Enter owner/head chef name." }
      require(phone.trim().length >= 6) { "Enter valid contact phone." }
      require(hygieneId.trim().length >= 3) { "Enter FSSAI / Hygiene license ID." }
      require(pickupAddress.trim().length >= 4) { "Enter pickup address." }
      require(area.trim().length >= 2) { "Enter area / locality." }
      require(pinCode.trim().length >= 4) { "Enter valid pin code." }
      require(specialty.trim().length >= 2) { "Enter cuisine specialty." }
      require(signature.trim().length >= 2) { "Sign the Progy quality contract." }
      if (!fssaiCertBase64.isNullOrBlank()) {
        require(fssaiCertBase64.length <= 350000) { "FSSAI certificate image is too large." }
      }

      val col = db.collection("kitchens")
      if (existingKitchenId.isNullOrBlank()) {
        val ref = col.document()
        val data = hashMapOf<String, Any?>(
          "ownerUid" to ownerUid.ifBlank { currentUid },
          "name" to name.trim().take(100),
          "ownerName" to ownerName.trim().take(80),
          "phone" to phone.trim().take(24),
          "hygieneId" to hygieneId.trim().take(60),
          "pickupAddress" to pickupAddress.trim().take(240),
          "area" to area.trim().take(100),
          "pinCode" to pinCode.trim().take(12),
          "latitude" to latitude.coerceIn(-90.0, 90.0),
          "longitude" to longitude.coerceIn(-180.0, 180.0),
          "specialty" to specialty.trim().take(120),
          "contractSigned" to true,
          "signature" to signature.trim().take(80),
          "rating" to 4.5,
          "ratingCount" to 0L,
          "etaMinutes" to etaMinutes.coerceIn(5, 180).toLong(),
          "active" to active,
          "fssaiCertBase64" to fssaiCertBase64?.ifBlank { null },
          "fssaiVerifiedStatus" to "PENDING",
          "branchId" to branchId?.trim()?.ifBlank { null },
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        ).filterValues { it != null }
        ref.set(data).await()
        // Link kitchenId onto the owner user profile if they created their own kitchen
        if (currentUid == ownerUid) {
          runCatching {
            db.collection("users").document(currentUid)
              .update(mapOf("kitchenId" to ref.id, "updatedAt" to FieldValue.serverTimestamp()))
              .await()
          }
        }
        Result.success(ref.id)
      } else {
        val updates = hashMapOf<String, Any?>(
          "name" to name.trim().take(100),
          "ownerName" to ownerName.trim().take(80),
          "phone" to phone.trim().take(24),
          "hygieneId" to hygieneId.trim().take(60),
          "pickupAddress" to pickupAddress.trim().take(240),
          "area" to area.trim().take(100),
          "pinCode" to pinCode.trim().take(12),
          "latitude" to latitude.coerceIn(-90.0, 90.0),
          "longitude" to longitude.coerceIn(-180.0, 180.0),
          "specialty" to specialty.trim().take(120),
          "contractSigned" to true,
          "signature" to signature.trim().take(80),
          "etaMinutes" to etaMinutes.coerceIn(5, 180).toLong(),
          "active" to active,
          "fssaiCertBase64" to fssaiCertBase64?.ifBlank { null },
          "branchId" to branchId?.trim()?.ifBlank { null },
          "updatedAt" to FieldValue.serverTimestamp(),
        ).filterValues { it != null }
        col.document(existingKitchenId).update(updates).await()
        Result.success(existingKitchenId)
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.WRITE, "kitchens"))
    }
  }

  suspend fun updateKitchenFssaiStatus(kitchenId: String, status: String): Result<Unit> {
    return try {
      require(requireEmail() == OWNER_EMAIL) { "Owner audit access required." }
      require(status in listOf("PENDING", "VERIFIED", "FLAGGED")) { "Invalid audit status." }
      db.collection("kitchens").document(kitchenId).update(
        mapOf("fssaiVerifiedStatus" to status, "updatedAt" to FieldValue.serverTimestamp())
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.UPDATE, "kitchens/$kitchenId"))
    }
  }

  suspend fun toggleKitchenActive(kitchenId: String, active: Boolean): Result<Unit> {
    return try {
      db.collection("kitchens").document(kitchenId).update(
        mapOf("active" to active, "updatedAt" to FieldValue.serverTimestamp())
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.UPDATE, "kitchens/$kitchenId"))
    }
  }

  suspend fun deleteKitchen(kitchenId: String): Result<Unit> {
    return try {
      require(requireEmail() == OWNER_EMAIL) { "Owner access required." }
      db.collection("kitchens").document(kitchenId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.DELETE, "kitchens/$kitchenId"))
    }
  }

  suspend fun saveMenuItem(
    kitchenId: String,
    ownerUid: String,
    existingItemId: String?,
    name: String,
    description: String,
    price: Long,
    veg: Boolean,
    category: String,
    prepTimeMinutes: Long,
    sourcedFrom: String,
    chefName: String,
    fssaiBatchId: String,
    available: Boolean,
    dailySpecial: Boolean,
    availableDate: String,
    stockCount: Long,
    branchId: String? = null,
  ): Result<String> {
    val path = "kitchens/$kitchenId/menuItems"
    return try {
      requireUserId()
      require(name.trim().length >= 2) { "Enter dish name." }
      require(price in 1L..50000L) { "Price must be between ₹1 and ₹50,000." }
      require(prepTimeMinutes in 1L..240L) { "Prep time must be 1–240 minutes." }
      require(sourcedFrom.trim().length >= 2) { "Enter ingredient source." }
      require(chefName.trim().length >= 2) { "Enter chef name." }
      require(fssaiBatchId.trim().length >= 2) { "Enter FSSAI/Batch ID." }

      val col = db.collection("kitchens").document(kitchenId).collection("menuItems")
      val payload = hashMapOf<String, Any>(
        "name" to name.trim().take(100),
        "description" to description.trim().take(320),
        "price" to price,
        "veg" to veg,
        "category" to category.trim().take(60),
        "prepTimeMinutes" to prepTimeMinutes,
        "sourcedFrom" to sourcedFrom.trim().take(180),
        "chefName" to chefName.trim().take(80),
        "fssaiBatchId" to fssaiBatchId.trim().take(60),
        "available" to available,
        "dailySpecial" to dailySpecial,
        "availableDate" to availableDate.trim().take(30).ifBlank { todayDateLabel() },
        "stockCount" to stockCount.coerceIn(0L, 10000L),
        "updatedAt" to FieldValue.serverTimestamp(),
      )
      if (!branchId.isNullOrBlank()) payload["branchId"] = branchId.trim().take(128)
      if (existingItemId.isNullOrBlank()) {
        val ref = col.document()
        payload["kitchenId"] = kitchenId
        payload["ownerUid"] = ownerUid
        payload["createdAt"] = FieldValue.serverTimestamp()
        ref.set(payload).await()
        Result.success(ref.id)
      } else {
        col.document(existingItemId).update(payload).await()
        Result.success(existingItemId)
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.WRITE, path))
    }
  }

  suspend fun toggleMenuItemAvailable(kitchenId: String, itemId: String, available: Boolean): Result<Unit> {
    return try {
      db.collection("kitchens").document(kitchenId).collection("menuItems").document(itemId)
        .update(mapOf("available" to available, "updatedAt" to FieldValue.serverTimestamp()))
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.UPDATE, "kitchens/$kitchenId/menuItems/$itemId"))
    }
  }

  suspend fun toggleMenuItemSpecial(kitchenId: String, itemId: String, dailySpecial: Boolean): Result<Unit> {
    return try {
      db.collection("kitchens").document(kitchenId).collection("menuItems").document(itemId)
        .update(mapOf("dailySpecial" to dailySpecial, "updatedAt" to FieldValue.serverTimestamp()))
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.UPDATE, "kitchens/$kitchenId/menuItems/$itemId"))
    }
  }

  suspend fun refreshMenuItemForToday(kitchenId: String, itemId: String): Result<Unit> {
    return try {
      db.collection("kitchens").document(kitchenId).collection("menuItems").document(itemId)
        .update(
          mapOf(
            "availableDate" to todayDateLabel(),
            "available" to true,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.UPDATE, "kitchens/$kitchenId/menuItems/$itemId"))
    }
  }

  suspend fun deleteMenuItem(kitchenId: String, itemId: String): Result<Unit> {
    return try {
      db.collection("kitchens").document(kitchenId).collection("menuItems").document(itemId)
        .delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.DELETE, "kitchens/$kitchenId/menuItems/$itemId"))
    }
  }

  // ---- Delivery Partner Registration ----

  suspend fun saveDeliveryPartner(
    existing: DeliveryPartnerDoc?,
    fullName: String,
    phone: String,
    vehicleType: String,
    licenseId: String,
    serviceArea: String,
    pinCode: String,
    signature: String,
    active: Boolean,
    handlingProtocolAccepted: Boolean = true,
  ): Result<Unit> {
    val uid = Firebase.auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
    val path = "deliveryPartners/$uid"
    return try {
      require(fullName.trim().length >= 2) { "Enter full name." }
      require(phone.trim().length >= 6) { "Enter valid phone number." }
      require(vehicleType in ProgyContracts.vehicleTypes) { "Select a valid vehicle type." }
      require(licenseId.trim().length >= 3) { "Enter Driving License / ID." }
      require(serviceArea.trim().length >= 2) { "Enter service area." }
      require(pinCode.trim().length >= 4) { "Enter pin code." }
      require(signature.trim().length >= 2) { "Sign the delivery handling contract." }
      require(handlingProtocolAccepted) { "Confirm all physical handling checkpoints." }

      if (existing == null) {
        val data = hashMapOf<String, Any>(
          "userId" to uid,
          "fullName" to fullName.trim().take(80),
          "phone" to phone.trim().take(24),
          "vehicleType" to vehicleType,
          "licenseId" to licenseId.trim().take(60),
          "serviceArea" to serviceArea.trim().take(120),
          "pinCode" to pinCode.trim().take(12),
          "contractSigned" to true,
          "signature" to signature.trim().take(80),
          "completedDeliveries" to 0L,
          "earnings" to 0L,
          "onTimeStreak" to 0L,
          "active" to active,
          "handlingProtocolAccepted" to true,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
        db.collection("deliveryPartners").document(uid).set(data).await()
      } else {
        val updates = hashMapOf<String, Any>(
          "fullName" to fullName.trim().take(80),
          "phone" to phone.trim().take(24),
          "vehicleType" to vehicleType,
          "licenseId" to licenseId.trim().take(60),
          "serviceArea" to serviceArea.trim().take(120),
          "pinCode" to pinCode.trim().take(12),
          "contractSigned" to true,
          "signature" to signature.trim().take(80),
          "active" to active,
          "handlingProtocolAccepted" to true,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
        db.collection("deliveryPartners").document(uid).update(updates).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.WRITE, path))
    }
  }

  // ---- Orders (Nearest-Kitchen Auto Routing!) ----

  suspend fun placeOrder(
    customerProfile: UserProfile,
    kitchen: KitchenDoc,
    distanceKm: Double,
    cartEntries: List<CartEntry>,
    customerPhone: String,
    paymentMethod: String,
    address: AddressDoc,
    dispatchMode: String = "ON_DEMAND",
    scheduledSlot: String? = null,
    branchId: String? = null,
    defaultDeliveryFee: Long = 29L,
    freeDeliveryThreshold: Long = 499L,
    gstPercent: Long = 5L,
  ): Result<String> {
    return try {
      val uid = requireUserId()
      require(cartEntries.isNotEmpty()) { "Cart is empty." }
      val safeMode = if (dispatchMode == "SCHEDULED_LUNCH") "SCHEDULED_LUNCH" else "ON_DEMAND"
      val thermalProtocol = if (safeMode == "SCHEDULED_LUNCH") "THERMAL_BAG_PRIORITY" else "FOIL_WRAP_TIGHT_ZONE"
      val normalizedPayment = when {
        paymentMethod.contains("UPI", ignoreCase = true) -> "UPI"
        paymentMethod.contains("Card", ignoreCase = true) -> "Card"
        else -> "Cash on Delivery"
      }
      require(customerPhone.trim().length >= 6) { "Enter a valid phone number." }

      val subtotal = cartEntries.sumOf { it.item.price * it.quantity }
      val deliveryFee = if (subtotal >= freeDeliveryThreshold) 0L else defaultDeliveryFee.coerceAtLeast(0L)
      val gst = (subtotal * (gstPercent.coerceIn(0L, 40L) / 100.0)).roundToLong()
      val total = subtotal + deliveryFee + gst
      val itemNames = cartEntries.map { "${it.item.name} x${it.quantity}".take(100) }.take(30)
      val itemsCount = cartEntries.sumOf { it.quantity.toLong() }
      val firstBatch = cartEntries.first().item.fssaiBatchId.ifBlank { "PRG-BATCH" }

      val ref = db.collection("orders").document()
      val data = hashMapOf<String, Any?>(
        "customerUid" to uid,
        "customerName" to customerProfile.displayName.take(80),
        "customerPhone" to customerPhone.trim().take(24),
        "kitchenId" to kitchen.id,
        "kitchenName" to kitchen.name.take(100),
        "kitchenOwnerUid" to kitchen.ownerUid,
        "itemNames" to itemNames,
        "itemsCount" to itemsCount,
        "subtotal" to subtotal,
        "deliveryFee" to deliveryFee,
        "gst" to gst,
        "total" to total,
        "paymentMethod" to normalizedPayment,
        "pickupAddress" to kitchen.pickupAddress.take(240),
        "dropOffAddress" to address.fullFormatted.take(260),
        "dropOffPinCode" to address.pinCode.take(12),
        "dropOffLat" to address.latitude,
        "dropOffLng" to address.longitude,
        "distanceKm" to distanceKm.coerceIn(0.0, 20000.0),
        "status" to OrderStatus.PLACED.name,
        "tamperSealCode" to "PENDING",
        "sealVerified" to false,
        "batchId" to firstBatch.take(60),
        "tempCheck" to "Awaiting kitchen check",
        "dispatchMode" to safeMode,
        "thermalProtocol" to thermalProtocol,
        "foilWrapVerified" to false,
        "scheduledSlot" to if (safeMode == "SCHEDULED_LUNCH") scheduledSlot?.trim()?.take(60) else null,
        "branchId" to (branchId ?: kitchen.branchId)?.trim()?.ifBlank { null },
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      ).filterValues { it != null }
      ref.set(data).await()
      Result.success(ref.id)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.CREATE, "orders"))
    }
  }

  suspend fun advanceKitchenOrder(
    orderId: String,
    newStatus: OrderStatus,
    batchId: String,
    tempCheck: String,
    tamperSealCode: String,
    foilWrapVerified: Boolean = false,
  ): Result<Unit> {
    return try {
      db.collection("orders").document(orderId).update(
        mapOf(
          "status" to newStatus.name,
          "batchId" to batchId.trim().take(60).ifBlank { "PRG-BATCH" },
          "tempCheck" to tempCheck.trim().take(100).ifBlank { "Checked OK" },
          "tamperSealCode" to tamperSealCode.trim().take(30).ifBlank { "PRG-SEAL" },
          "foilWrapVerified" to foilWrapVerified,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.UPDATE, "orders/$orderId"))
    }
  }

  suspend fun ownerUpdateOrderStatus(orderId: String, newStatus: OrderStatus): Result<Unit> {
    return try {
      require(requireEmail() == OWNER_EMAIL) { "Owner access required." }
      db.collection("orders").document(orderId).update(
        mapOf(
          "status" to newStatus.name,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.UPDATE, "orders/$orderId"))
    }
  }

  suspend fun acceptPickup(orderId: String, partnerName: String): Result<Unit> {
    return try {
      val uid = requireUserId()
      db.collection("orders").document(orderId).update(
        mapOf(
          "deliveryPartnerUid" to uid,
          "deliveryPartnerName" to partnerName.trim().take(80),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.UPDATE, "orders/$orderId"))
    }
  }

  suspend fun confirmSealAndPickUp(orderId: String): Result<Unit> {
    return try {
      db.collection("orders").document(orderId).update(
        mapOf(
          "status" to OrderStatus.PICKED_UP.name,
          "sealVerified" to true,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.UPDATE, "orders/$orderId"))
    }
  }

  suspend fun markOrderDelivered(orderId: String, currentPartner: DeliveryPartnerDoc?): Result<Unit> {
    return try {
      val uid = requireUserId()
      db.collection("orders").document(orderId).update(
        mapOf(
          "status" to OrderStatus.DELIVERED.name,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      if (currentPartner != null) {
        db.collection("deliveryPartners").document(uid).update(
          mapOf(
            "completedDeliveries" to (currentPartner.completedDeliveries + 1L),
            "earnings" to (currentPartner.earnings + 45L),
            "onTimeStreak" to (currentPartner.onTimeStreak + 1L),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.UPDATE, "orders/$orderId"))
    }
  }

  suspend fun submitOrderRating(
    order: OrderDoc,
    kitchen: KitchenDoc?,
    foodRating: Int,
    sealRating: Int,
    speedRating: Int,
    comment: String,
  ): Result<Unit> {
    return try {
      db.collection("orders").document(order.id).update(
        hashMapOf<String, Any?>(
          "foodRating" to foodRating.coerceIn(1, 5).toLong(),
          "sealRating" to sealRating.coerceIn(1, 5).toLong(),
          "speedRating" to speedRating.coerceIn(1, 5).toLong(),
          "ratingComment" to comment.trim().take(240).ifBlank { null },
          "updatedAt" to FieldValue.serverTimestamp(),
        ).filterValues { it != null }
      ).await()
      if (kitchen != null) {
        val avgNew = (foodRating + sealRating + speedRating) / 3.0
        val newCount = kitchen.ratingCount + 1L
        val updatedAvg = (((kitchen.rating * kitchen.ratingCount) + avgNew) / newCount).coerceIn(0.0, 5.0)
        val rounded = (updatedAvg * 10.0).roundToLong() / 10.0
        runCatching {
          db.collection("kitchens").document(kitchen.id).update(
            mapOf(
              "rating" to rounded,
              "ratingCount" to newCount,
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          ).await()
        }
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.UPDATE, "orders/${order.id}"))
    }
  }

  // ---- Strict Photo-Proof Refund Claims (Owner Manual Approval Only) ----

  suspend fun fileDispute(
    order: OrderDoc,
    reason: String,
    details: String,
    proofImageBase64: String,
  ): Result<String> {
    return try {
      val uid = requireUserId()
      require(reason in ProgyContracts.strictRefundReasons) {
        "Select a valid verifiable quality failure (Spills, Missing Items, Damaged Packaging, Spoilage/Poor Prep, or Excessive Oiliness)."
      }
      require(proofImageBase64.length >= 16) { "Mandatory photo proof is required." }
      require(proofImageBase64.length <= 350000) { "Photo proof is too large; please choose a smaller image." }
      val suggestedPartial = (order.total / 2L).coerceAtLeast(1L)
      val ref = db.collection("disputes").document()
      val data = hashMapOf<String, Any?>(
        "orderId" to order.id,
        "customerUid" to uid,
        "kitchenId" to order.kitchenId,
        "kitchenOwnerUid" to order.kitchenOwnerUid,
        "deliveryPartnerUid" to order.deliveryPartnerUid?.ifBlank { null },
        "reason" to reason,
        "details" to details.trim().take(240).ifBlank { null },
        "proofImageBase64" to proofImageBase64,
        "unconsumedConfirmed" to true,
        "status" to "PENDING",
        "penaltyAmount" to suggestedPartial,
        "resolutionNote" to "Awaiting manual admin photo-proof review",
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      ).filterValues { it != null }
      ref.set(data).await()
      Result.success(ref.id)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.CREATE, "disputes"))
    }
  }

  suspend fun resolveDispute(
    disputeId: String,
    verifiedBreach: Boolean,
    partialRefundAmount: Long,
    note: String,
  ): Result<Unit> {
    return try {
      val uid = requireUserId()
      require(requireEmail() == OWNER_EMAIL) { "Manual admin approval required." }
      db.collection("disputes").document(disputeId).update(
        mapOf(
          "status" to if (verifiedBreach) "VERIFIED_BREACH" else "REJECTED",
          "deliveryPartnerUid" to uid,
          "penaltyAmount" to if (verifiedBreach) partialRefundAmount.coerceIn(0L, 300000L) else 0L,
          "resolutionNote" to note.trim().take(260).ifBlank {
            if (verifiedBreach) "Admin approved partial refund of ₹$partialRefundAmount after photo verification"
            else "Rejected — proof did not qualify under refund policy"
          },
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.UPDATE, "disputes/$disputeId"))
    }
  }

  // ---- Daily Meal Subscriptions ----

  suspend fun createSubscription(
    kitchen: KitchenDoc,
    planName: String,
    pricePerMeal: Long,
    mealType: String,
    durationLabel: String,
    timeSlot: String,
    deliveryAddress: String,
  ): Result<String> {
    return try {
      val uid = requireUserId()
      val ref = db.collection("subscriptions").document()
      val data = hashMapOf<String, Any>(
        "customerUid" to uid,
        "kitchenId" to kitchen.id,
        "kitchenName" to kitchen.name.take(100),
        "kitchenOwnerUid" to kitchen.ownerUid,
        "planName" to planName.trim().take(100),
        "pricePerMeal" to pricePerMeal.coerceIn(1L, 10000L),
        "mealType" to mealType,
        "durationLabel" to durationLabel,
        "timeSlot" to timeSlot.take(60),
        "deliveryAddress" to deliveryAddress.take(260),
        "status" to "ACTIVE",
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      )
      ref.set(data).await()
      Result.success(ref.id)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.CREATE, "subscriptions"))
    }
  }

  suspend fun toggleSubscriptionStatus(subId: String, currentStatus: String): Result<Unit> {
    return try {
      val next = if (currentStatus == "ACTIVE") "PAUSED" else "ACTIVE"
      db.collection("subscriptions").document(subId).update(
        mapOf("status" to next, "updatedAt" to FieldValue.serverTimestamp())
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.UPDATE, "subscriptions/$subId"))
    }
  }

  // ---- Kitchen Community Hub: Festive Schemes, Ideas & Banners (Kitchen/Admin/Owner ONLY) ----

  fun observeKitchenPosts(): Flow<List<KitchenPostDoc>> =
    db.collection("kitchenPosts").snapshots()
      .map { qs ->
        qs.documents
          .mapNotNull { it.toObject(KitchenPostDoc::class.java, est)?.copy(id = it.id) }
          .sortedByDescending { it.createdAt?.seconds ?: 0L }
      }
      .catch { emit(emptyList()) }

  suspend fun createKitchenPost(
    author: UserProfile,
    kitchen: KitchenDoc?,
    title: String,
    body: String,
    category: String,
    bannerBase64: String?,
  ): Result<String> {
    return try {
      val uid = requireUserId()
      val cleanTitle = title.trim().take(120)
      val cleanBody = body.trim().take(1200)
      require(cleanTitle.length >= 2) { "Enter a post title." }
      require(cleanBody.length >= 2) { "Enter details for your festive scheme or idea." }
      val safeCat = if (category in setOf("FESTIVE_SCHEME", "IDEA", "OFFER", "UPDATE")) category else "FESTIVE_SCHEME"
      val safeBanner = bannerBase64?.takeIf { it.isNotBlank() && it.length <= 350_000 }
      val ref = db.collection("kitchenPosts").document()
      val data = hashMapOf<String, Any?>(
        "authorUid" to uid,
        "authorName" to author.displayName.ifBlank { "Kitchen Member" }.take(80),
        "authorRank" to (author.rank ?: if (author.isPermanentOwner) "Permanent Owner" else author.adminLevel).take(60),
        "kitchenId" to kitchen?.id,
        "kitchenName" to kitchen?.name?.take(100),
        "branchId" to (kitchen?.branchId ?: author.activeBranchId),
        "title" to cleanTitle,
        "body" to cleanBody,
        "category" to safeCat,
        "bannerBase64" to safeBanner,
        "status" to if (author.isAdminOrOwner) "PUBLISHED" else "PUBLISHED",
        "likesCount" to 0L,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      ).filterValues { it != null }
      ref.set(data).await()
      Result.success(ref.id)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.CREATE, "kitchenPosts"))
    }
  }

  suspend fun updateKitchenPostStatus(postId: String, status: String): Result<Unit> {
    return try {
      val safeStatus = if (status in setOf("PUBLISHED", "FEATURED", "PENDING_REVIEW", "HIDDEN")) status else "PUBLISHED"
      db.collection("kitchenPosts").document(postId).update(
        mapOf("status" to safeStatus, "updatedAt" to FieldValue.serverTimestamp())
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.UPDATE, "kitchenPosts/$postId"))
    }
  }

  suspend fun likeKitchenPost(postId: String, currentLikes: Long): Result<Unit> {
    return try {
      db.collection("kitchenPosts").document(postId).update(
        mapOf("likesCount" to (currentLikes + 1L), "updatedAt" to FieldValue.serverTimestamp())
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.UPDATE, "kitchenPosts/$postId"))
    }
  }

  suspend fun deleteKitchenPost(postId: String): Result<Unit> {
    return try {
      db.collection("kitchenPosts").document(postId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.DELETE, "kitchenPosts/$postId"))
    }
  }

  suspend fun updateKitchenMemberGovernance(
    targetUser: UserProfile,
    actor: UserProfile,
    newRank: String,
    newAdminLevel: String,
    newRankScore: Long,
    kicked: Boolean,
    kitchenId: String? = targetUser.kitchenId,
  ): Result<Unit> {
    return try {
      require(!targetUser.isPermanentOwner) { "The permanent owner cannot be demoted or removed." }
      val safeLevel = newAdminLevel.uppercase(Locale.ROOT).takeIf { it in setOf("ADMIN", "MANAGER", "WORKER", "NONE") } ?: "WORKER"
      if (safeLevel == "ADMIN" && !actor.isPermanentOwner) {
        error("Only the permanent owner can promote someone to Admin.")
      }
      val updates = hashMapOf<String, Any?>(
        "rank" to newRank.trim().take(60).ifBlank { "Kitchen Worker" },
        "adminLevel" to safeLevel,
        "rankScore" to newRankScore.coerceIn(1L, 5L),
        "kicked" to kicked,
        "kitchenId" to kitchenId?.trim()?.ifBlank { null },
        "updatedAt" to FieldValue.serverTimestamp(),
      ).filterValues { it != null }
      db.collection("users").document(targetUser.userId).update(updates).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.UPDATE, "users/${targetUser.userId}"))
    }
  }

  // ---- Job Applications (FSSAI + Contract Paper + Formatted Phone + 50% Cashback Consent; Admins/Owner ONLY) ----

  fun observeJobApplications(): Flow<List<JobApplicationDoc>> =
    db.collection("jobApplications").snapshots()
      .map { qs ->
        qs.documents
          .mapNotNull { it.toObject(JobApplicationDoc::class.java, est)?.copy(id = it.id) }
          .sortedWith(
            compareBy<JobApplicationDoc> { if (it.status == "PENDING") 0 else 1 }
              .thenByDescending { it.createdAt?.seconds ?: 0L }
          )
      }
      .catch { emit(emptyList()) }

  suspend fun submitJobApplication(
    applicant: UserProfile,
    applicantName: String,
    phoneRaw: String,
    applyingRole: String,
    fssaiCode: String,
    fssaiPhotoBase64: String,
    contractPhotoBase64: String,
    agreed50PercentCashback: Boolean,
    notes: String,
  ): Result<String> {
    return try {
      val uid = requireUserId()
      val cleanName = applicantName.trim().take(80)
      require(cleanName.length >= 2) { "Please enter your full name." }
      require(PhoneFormatUtil.isValidPhone(phoneRaw)) { "Enter a valid 10-digit Indian phone number (e.g. +91 98765 43210)." }
      require(fssaiPhotoBase64.length >= 10 && fssaiPhotoBase64.length <= 350_000) { "Upload a clear photo of your FSSAI code/certificate." }
      require(contractPhotoBase64.length >= 10 && contractPhotoBase64.length <= 350_000) { "Upload a clear photo of the signed contract paper." }
      require(agreed50PercentCashback) { "You must agree to the 50% cashback & quality breach penalty clause." }
      val safeRole = if (applyingRole.equals("DELIVERY", ignoreCase = true)) "DELIVERY" else "KITCHEN"
      val formattedPhone = PhoneFormatUtil.formatIndianPhone(phoneRaw)
      val ref = db.collection("jobApplications").document()
      val payload = hashMapOf<String, Any?>(
        "applicantUid" to uid,
        "applicantEmail" to applicant.email.trim().lowercase(Locale.ROOT).take(160),
        "applicantName" to cleanName,
        "phone" to formattedPhone,
        "applyingRole" to safeRole,
        "fssaiCode" to fssaiCode.trim().take(40).ifBlank { null },
        "fssaiPhotoBase64" to fssaiPhotoBase64,
        "contractPhotoBase64" to contractPhotoBase64,
        "agreed50PercentCashback" to true,
        "notes" to notes.trim().take(400).ifBlank { null },
        "status" to "PENDING",
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      ).filterValues { it != null }
      ref.set(payload).await()
      Result.success(ref.id)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.CREATE, "jobApplications"))
    }
  }

  suspend fun reviewJobApplication(
    appId: String,
    status: String,
    reviewNote: String,
    reviewerName: String,
  ): Result<Unit> {
    return try {
      val safeStatus = when (status.uppercase(Locale.ROOT)) {
        "APPROVED" -> "APPROVED"
        "REJECTED" -> "REJECTED"
        else -> "PENDING"
      }
      val updates = hashMapOf<String, Any>(
        "status" to safeStatus,
        "reviewNote" to reviewNote.trim().take(300),
        "reviewedByName" to reviewerName.trim().take(80).ifBlank { "Admin" },
        "updatedAt" to FieldValue.serverTimestamp(),
      )
      db.collection("jobApplications").document(appId).update(updates).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.UPDATE, "jobApplications/$appId"))
    }
  }

  suspend fun deleteJobApplication(appId: String): Result<Unit> {
    return try {
      db.collection("jobApplications").document(appId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(handleFirestoreError(e, OperationType.DELETE, "jobApplications/$appId"))
    }
  }
}
