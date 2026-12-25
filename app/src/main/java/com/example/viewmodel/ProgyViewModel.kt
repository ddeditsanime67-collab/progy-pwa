package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ProgyViewModel(
  private val uid: String,
  private val email: String,
  private val repo: ProgyRepository,
) : ViewModel() {

  private fun <T> Flow<T>.asUiState(): StateFlow<UiState<T>> =
    map<T, UiState<T>> { UiState.Success(it) }
      .catch { error ->
        if (error is CancellationException) throw error
        val fsErr = generateSequence(error) { it.cause }
          .filterIsInstance<FirebaseFirestoreException>()
          .firstOrNull()
        emit(UiState.Error(fsErr?.localizedMessage ?: error.localizedMessage ?: "Something went wrong"))
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

  val userProfile: StateFlow<UiState<UserProfile?>> = repo.observeUserProfile(uid).asUiState()
  val myStaffOffer: StateFlow<StaffMemberDoc?> = repo.observeMyStaffOffer(email)
    .catch { emit(null) }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

  val kitchens: StateFlow<UiState<List<KitchenDoc>>> = repo.observeKitchens().asUiState()
  val branches: StateFlow<List<BranchDoc>> = repo.observeBranches()
    .catch { emit(emptyList()) }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
  val appConfig: StateFlow<AppConfigDoc> = repo.observeAppConfig()
    .catch { emit(AppConfigDoc()) }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppConfigDoc())
  val addresses: StateFlow<List<AddressDoc>> = repo.observeAddresses(uid)
    .catch { emit(emptyList()) }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  private val _activeBranchId = MutableStateFlow<String?>(null)
  val activeBranchId: StateFlow<String?> = _activeBranchId.asStateFlow()

  private val _localMultiBranchOverride = MutableStateFlow<Boolean?>(null)
  val localMultiBranchOverride: StateFlow<Boolean?> = _localMultiBranchOverride.asStateFlow()

  private val _selectedKitchenId = MutableStateFlow<String?>(null)
  val selectedKitchenId: StateFlow<String?> = _selectedKitchenId.asStateFlow()

  val selectedKitchenMenu: StateFlow<UiState<List<MenuItemDoc>>> =
    _selectedKitchenId
      .flatMapLatest { kId ->
        if (kId.isNullOrBlank()) flowOf(emptyList()) else repo.observeMenuItems(kId)
      }
      .asUiState()

  // Customer flows (started lazily when active role == CUSTOMER)
  private val roleFlow: Flow<UserRole?> = userProfile.map { (it as? UiState.Success)?.data?.parsedRole }

  val customerOrders: StateFlow<List<OrderDoc>> =
    roleFlow.flatMapLatest { role ->
      if (role == UserRole.CUSTOMER) repo.observeCustomerOrders(uid) else flowOf(emptyList())
    }.catch { emit(emptyList()) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val customerDisputes: StateFlow<List<DisputeDoc>> =
    roleFlow.flatMapLatest { role ->
      if (role == UserRole.CUSTOMER) repo.observeCustomerDisputes(uid) else flowOf(emptyList())
    }.catch { emit(emptyList()) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val customerSubscriptions: StateFlow<List<SubscriptionDoc>> =
    roleFlow.flatMapLatest { role ->
      if (role == UserRole.CUSTOMER) repo.observeCustomerSubscriptions(uid) else flowOf(emptyList())
    }.catch { emit(emptyList()) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  // Kitchen flows
  val kitchenOrders: StateFlow<List<OrderDoc>> =
    roleFlow.flatMapLatest { role ->
      if (role == UserRole.KITCHEN) repo.observeKitchenOrders(uid) else flowOf(emptyList())
    }.catch { emit(emptyList()) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val kitchenDisputes: StateFlow<List<DisputeDoc>> =
    roleFlow.flatMapLatest { role ->
      if (role == UserRole.KITCHEN) repo.observeKitchenDisputes(uid) else flowOf(emptyList())
    }.catch { emit(emptyList()) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val kitchenSubscriptions: StateFlow<List<SubscriptionDoc>> =
    roleFlow.flatMapLatest { role ->
      if (role == UserRole.KITCHEN) repo.observeKitchenSubscriptions(uid) else flowOf(emptyList())
    }.catch { emit(emptyList()) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  // Delivery Partner flows
  val deliveryPartner: StateFlow<DeliveryPartnerDoc?> =
    roleFlow.flatMapLatest { role ->
      if (role == UserRole.DELIVERY) repo.observeDeliveryPartner(uid) else flowOf(null)
    }.catch { emit(null) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

  val availablePickups: StateFlow<List<OrderDoc>> =
    roleFlow.flatMapLatest { role ->
      if (role == UserRole.DELIVERY) repo.observeAvailablePickups() else flowOf(emptyList())
    }.catch { emit(emptyList()) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val myDeliveries: StateFlow<List<OrderDoc>> =
    roleFlow.flatMapLatest { role ->
      if (role == UserRole.DELIVERY) repo.observeDeliveryPartnerOrders(uid) else flowOf(emptyList())
    }.catch { emit(emptyList()) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val pendingDisputes: StateFlow<List<DisputeDoc>> =
    roleFlow.flatMapLatest { role ->
      if (role == UserRole.DELIVERY || role == UserRole.OWNER) {
        if (role == UserRole.OWNER) repo.observeAllDisputes() else repo.observePendingDisputes()
      } else flowOf(emptyList())
    }.catch { emit(emptyList()) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  // Owner-only management flows
  val isOwnerEmail: Boolean = email.trim().lowercase() == OWNER_EMAIL

  val allStaff: StateFlow<List<StaffMemberDoc>> =
    flowOf(isOwnerEmail).flatMapLatest { owner ->
      if (owner) repo.observeAllStaff() else flowOf(emptyList())
    }.catch { emit(emptyList()) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val allUsers: StateFlow<List<UserProfile>> =
    userProfile.flatMapLatest { state ->
      val p = (state as? UiState.Success)?.data
      val allowed = isOwnerEmail || (p != null && !p.kicked && (p.parsedRole == UserRole.KITCHEN || p.isAdminOrOwner))
      if (allowed) repo.observeAllUsers() else flowOf(emptyList())
    }.catch { emit(emptyList()) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val kitchenPosts: StateFlow<List<KitchenPostDoc>> =
    userProfile.flatMapLatest { state ->
      val p = (state as? UiState.Success)?.data
      val allowed = isOwnerEmail || (p != null && !p.kicked && (p.parsedRole == UserRole.KITCHEN || p.isAdminOrOwner))
      if (allowed) repo.observeKitchenPosts() else flowOf(emptyList())
    }.catch { emit(emptyList()) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val jobApplications: StateFlow<List<JobApplicationDoc>> =
    userProfile.flatMapLatest { state ->
      val p = (state as? UiState.Success)?.data
      val allowed = isOwnerEmail || (p != null && p.isAdminOrOwner)
      if (allowed) repo.observeJobApplications() else flowOf(emptyList())
    }.catch { emit(emptyList()) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val allOrdersOwner: StateFlow<List<OrderDoc>> =
    flowOf(isOwnerEmail).flatMapLatest { owner ->
      if (owner) repo.observeAllOrders() else flowOf(emptyList())
    }.catch { emit(emptyList()) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val allDeliveryPartnersOwner: StateFlow<List<DeliveryPartnerDoc>> =
    flowOf(isOwnerEmail).flatMapLatest { owner ->
      if (owner) repo.observeAllDeliveryPartners() else flowOf(emptyList())
    }.catch { emit(emptyList()) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  // Local Cart & UI feedback
  private val _cart = MutableStateFlow<List<CartEntry>>(emptyList())
  val cart: StateFlow<List<CartEntry>> = _cart.asStateFlow()

  private val _selectedAddressId = MutableStateFlow<String?>(null)
  val selectedAddressId: StateFlow<String?> = _selectedAddressId.asStateFlow()

  private val _message = MutableSharedFlow<String>(extraBufferCapacity = 8)
  val message: SharedFlow<String> = _message.asSharedFlow()

  private val _busy = MutableStateFlow(false)
  val busy: StateFlow<Boolean> = _busy.asStateFlow()

  fun updateBudgetAndDiet(budget: Int?, diet: String?) = runAction("Preferences saved!") {
    repo.updateBudgetAndDiet(budget, diet)
  }

  fun updateSelectedLanguage(langCode: String) {
    viewModelScope.launch {
      repo.updateSelectedLanguage(langCode)
    }
  }

  fun updateAccountSettings(
    displayName: String,
    phone: String,
    contactEmail: String,
    brandName: String,
    selectedLanguage: String,
    progyNetworkOptIn: Boolean,
    onDone: () -> Unit = {},
  ) = runAction("Settings saved!", onDone) {
    repo.updateAccountSettings(displayName, phone, contactEmail, brandName, selectedLanguage, progyNetworkOptIn)
  }

  fun updateNetworkOptIn(optedIn: Boolean) = runAction(
    if (optedIn) "Joined Progy Network Protection!" else "Progy Network opt-in updated"
  ) {
    repo.updateNetworkOptIn(optedIn)
  }

  fun setMultiBranchEnabled(enabled: Boolean) {
    _localMultiBranchOverride.value = enabled
    viewModelScope.launch {
      repo.updateUserBranchSettings(multiBranchEnabled = enabled)
      if (isOwnerEmail) {
        repo.saveAppConfig(appConfig.value.copy(multiBranchEnabled = enabled))
      }
      toast(if (enabled) "Multi-Branch System turned ON" else "Multi-Branch System turned OFF")
    }
  }

  fun selectBranch(branchId: String?) {
    _activeBranchId.value = branchId
    viewModelScope.launch {
      repo.updateUserBranchSettings(activeBranchId = branchId.orEmpty())
    }
  }

  fun saveBranch(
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
    onDone: () -> Unit = {},
  ) = runAction(if (existingBranchId == null) "Branch created!" else "Branch updated!", onDone) {
    repo.saveBranch(
      existingBranchId, name, code, area, city, pinCode, address,
      phone, managerName, managerEmail, openHours, latitude, longitude, active,
    )
  }

  fun toggleBranchActive(branchId: String, active: Boolean) =
    runAction(if (active) "Branch activated" else "Branch paused") {
      repo.toggleBranchActive(branchId, active)
    }

  fun deleteBranch(branchId: String) = runAction("Branch deleted") {
    if (_activeBranchId.value == branchId) _activeBranchId.value = null
    repo.deleteBranch(branchId)
  }

  fun saveAppConfig(config: AppConfigDoc, onDone: () -> Unit = {}) =
    runAction("Global app settings updated!", onDone) {
      _localMultiBranchOverride.value = config.multiBranchEnabled
      repo.saveAppConfig(config)
    }

  fun todayLabel(): String = repo.todayDateLabel()

  fun selectKitchen(kitchenId: String?) {
    _selectedKitchenId.value = kitchenId
  }

  fun selectAddress(addressId: String) {
    _selectedAddressId.value = addressId
  }

  fun toast(text: String) {
    _message.tryEmit(text)
  }

  fun addToCart(item: MenuItemDoc, kitchen: KitchenDoc) {
    val current = _cart.value
    if (current.isNotEmpty() && current.first().kitchen.id != kitchen.id) {
      // Automatically switch to the new kitchen cleanly with user notice
      _cart.value = listOf(CartEntry(item, kitchen, 1))
      toast("Cart updated to ${kitchen.name}")
      return
    }
    val existing = current.indexOfFirst { it.item.id == item.id }
    _cart.value = if (existing >= 0) {
      current.toMutableList().also {
        it[existing] = it[existing].copy(quantity = it[existing].quantity + 1)
      }
    } else {
      current + CartEntry(item, kitchen, 1)
    }
    toast("Added ${item.name}")
  }

  fun updateCartQty(itemId: String, delta: Int) {
    _cart.value = _cart.value.mapNotNull { entry ->
      if (entry.item.id == itemId) {
        val next = entry.quantity + delta
        if (next <= 0) null else entry.copy(quantity = next)
      } else entry
    }
  }

  fun clearCart() {
    _cart.value = emptyList()
  }

  private fun runAction(onSuccessMsg: String? = null, onDone: (() -> Unit)? = null, block: suspend () -> Result<*>) {
    viewModelScope.launch {
      _busy.value = true
      val res = block()
      _busy.value = false
      res.onSuccess {
        if (onSuccessMsg != null) toast(onSuccessMsg)
        onDone?.invoke()
      }.onFailure { err ->
        toast(err.localizedMessage ?: "Action failed. Please try again.")
      }
    }
  }

  fun registerProfile(
    displayName: String,
    phone: String,
    role: UserRole,
    rank: String? = null,
    kitchenId: String? = null,
  ) = runAction("Account registered!") {
    repo.createUserProfile(displayName, phone, role, rank, kitchenId)
  }

  fun updateUserRoleAndRank(
    targetUserId: String,
    displayName: String,
    phone: String,
    role: UserRole,
    rank: String,
    kitchenId: String?,
    onDone: () -> Unit = {},
  ) = runAction("Role & rank updated!", onDone) {
    repo.updateUserRoleAndRank(targetUserId, displayName, phone, role, rank, kitchenId)
  }

  fun hireOrUpdateStaff(
    email: String,
    fullName: String,
    phone: String,
    role: UserRole,
    rank: String,
    kitchenId: String?,
    notes: String?,
    active: Boolean,
    isExisting: Boolean,
    onDone: () -> Unit = {},
  ) = runAction(if (isExisting) "Staff record updated" else "Staff hired & ranked!", onDone) {
    repo.hireOrUpdateStaff(email, fullName, phone, role, rank, kitchenId, notes, active, isExisting)
  }

  fun removeStaff(email: String) = runAction("Removed from roster") {
    repo.removeStaffMember(email)
  }

  fun saveAddress(
    label: String,
    street: String,
    landmark: String,
    area: String,
    pinCode: String,
    lat: Double,
    lng: Double,
    onDone: () -> Unit = {},
  ) = runAction("Address saved", onDone) {
    repo.saveAddress(label, street, landmark, area, pinCode, lat, lng).onSuccess {
      _selectedAddressId.value = it
    }
  }

  fun deleteAddress(addressId: String) = runAction("Address deleted") {
    repo.deleteAddress(addressId)
  }

  fun saveKitchen(
    existingKitchenId: String?,
    ownerUid: String,
    name: String,
    ownerName: String,
    phone: String,
    hygieneId: String,
    pickupAddress: String,
    area: String,
    pinCode: String,
    lat: Double,
    lng: Double,
    specialty: String,
    signature: String,
    etaMinutes: Int,
    active: Boolean,
    fssaiCertBase64: String? = null,
    branchId: String? = null,
    onDone: () -> Unit = {},
  ) = runAction("Kitchen saved, FSSAI logged & 50% contract signed!", onDone) {
    repo.saveKitchen(
      existingKitchenId, ownerUid, name, ownerName, phone, hygieneId,
      pickupAddress, area, pinCode, lat, lng, specialty, signature, etaMinutes, active, fssaiCertBase64, branchId,
    )
  }

  fun updateKitchenFssaiStatus(kitchenId: String, status: String) =
    runAction("FSSAI status updated: $status") {
      repo.updateKitchenFssaiStatus(kitchenId, status)
    }

  fun toggleKitchenActive(kitchenId: String, active: Boolean) =
    runAction(if (active) "Kitchen is now OPEN" else "Kitchen paused") {
      repo.toggleKitchenActive(kitchenId, active)
    }

  fun deleteKitchen(kitchenId: String) = runAction("Kitchen removed") {
    repo.deleteKitchen(kitchenId)
  }

  fun saveMenuItem(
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
    onDone: () -> Unit = {},
  ) = runAction(if (existingItemId == null) "Dish added to menu!" else "Menu item updated!", onDone) {
    repo.saveMenuItem(
      kitchenId, ownerUid, existingItemId, name, description, price, veg, category,
      prepTimeMinutes, sourcedFrom, chefName, fssaiBatchId, available, dailySpecial, availableDate, stockCount, branchId,
    )
  }

  fun toggleMenuItemAvailable(kitchenId: String, itemId: String, available: Boolean) =
    runAction(if (available) "Marked In Stock" else "Marked Sold Out") {
      repo.toggleMenuItemAvailable(kitchenId, itemId, available)
    }

  fun toggleMenuItemSpecial(kitchenId: String, itemId: String, special: Boolean) =
    runAction(if (special) "Marked Today's Special!" else "Removed from specials") {
      repo.toggleMenuItemSpecial(kitchenId, itemId, special)
    }

  fun refreshMenuItemForToday(kitchenId: String, itemId: String) =
    runAction("Updated for today's menu!") {
      repo.refreshMenuItemForToday(kitchenId, itemId)
    }

  fun deleteMenuItem(kitchenId: String, itemId: String) = runAction("Dish deleted") {
    repo.deleteMenuItem(kitchenId, itemId)
  }

  fun saveDeliveryPartner(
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
    onDone: () -> Unit = {},
  ) = runAction("Partner profile & handling protocol saved!", onDone) {
    repo.saveDeliveryPartner(existing, fullName, phone, vehicleType, licenseId, serviceArea, pinCode, signature, active, handlingProtocolAccepted)
  }

  fun placeOrder(
    customerProfile: UserProfile,
    routedKitchen: KitchenDoc,
    distanceKm: Double,
    customerPhone: String,
    paymentMethod: String,
    address: AddressDoc,
    dispatchMode: String = "ON_DEMAND",
    scheduledSlot: String? = null,
    onSuccess: (String) -> Unit,
  ) {
    val entries = _cart.value
    val cfg = appConfig.value
    viewModelScope.launch {
      _busy.value = true
      val res = repo.placeOrder(
        customerProfile = customerProfile,
        kitchen = routedKitchen,
        distanceKm = distanceKm,
        cartEntries = entries,
        customerPhone = customerPhone,
        paymentMethod = paymentMethod,
        address = address,
        dispatchMode = dispatchMode,
        scheduledSlot = scheduledSlot,
        branchId = _activeBranchId.value ?: routedKitchen.branchId,
        defaultDeliveryFee = cfg.defaultDeliveryFee,
        freeDeliveryThreshold = cfg.freeDeliveryThreshold,
        gstPercent = cfg.gstPercent,
      )
      _busy.value = false
      res.onSuccess { orderId ->
        _cart.value = emptyList()
        val modeNote = if (dispatchMode == "SCHEDULED_LUNCH") "Scheduled Lunch (Thermal Priority)" else "On-Demand (Foil Wrap)"
        toast("Order routed: ${routedKitchen.name} • $modeNote")
        onSuccess(orderId)
      }.onFailure { err ->
        toast(err.localizedMessage ?: "Failed to place order")
      }
    }
  }

  fun advanceKitchenOrder(
    orderId: String,
    newStatus: OrderStatus,
    batchId: String,
    tempCheck: String,
    sealCode: String,
    foilWrapVerified: Boolean = false,
    onDone: () -> Unit = {},
  ) = runAction("Order updated: ${newStatus.label}", onDone) {
    repo.advanceKitchenOrder(orderId, newStatus, batchId, tempCheck, sealCode, foilWrapVerified)
  }

  fun ownerUpdateOrderStatus(orderId: String, newStatus: OrderStatus) =
    runAction("Order status updated: ${newStatus.label}") {
      repo.ownerUpdateOrderStatus(orderId, newStatus)
    }

  fun acceptPickup(orderId: String, partnerName: String) = runAction("Pickup accepted!") {
    repo.acceptPickup(orderId, partnerName)
  }

  fun confirmSealAndPickUp(orderId: String) = runAction("Tamper seal verified & picked up") {
    repo.confirmSealAndPickUp(orderId)
  }

  fun markDelivered(orderId: String, partner: DeliveryPartnerDoc?) = runAction("Delivered! +₹45 credited") {
    repo.markOrderDelivered(orderId, partner)
  }

  fun submitRating(
    order: OrderDoc,
    kitchen: KitchenDoc?,
    food: Int,
    seal: Int,
    speed: Int,
    comment: String,
    onDone: () -> Unit = {},
  ) = runAction("Thanks for rating! Trust badge updated.", onDone) {
    repo.submitOrderRating(order, kitchen, food, seal, speed, comment)
  }

  fun fileDispute(
    order: OrderDoc,
    reason: String,
    details: String,
    proofImageBase64: String,
    onDone: () -> Unit = {},
  ) = runAction("Photo-proof refund claim submitted for admin review", onDone) {
    repo.fileDispute(order, reason, details, proofImageBase64)
  }

  fun resolveDispute(
    disputeId: String,
    breach: Boolean,
    partialRefundAmount: Long,
    note: String,
    onDone: () -> Unit = {},
  ) = runAction(
    if (breach) "Partial refund approved (₹$partialRefundAmount)" else "Refund claim rejected",
    onDone,
  ) {
    repo.resolveDispute(disputeId, breach, partialRefundAmount, note)
  }

  fun subscribeDailyMeal(
    kitchen: KitchenDoc,
    planName: String,
    pricePerMeal: Long,
    mealType: String,
    durationLabel: String,
    timeSlot: String,
    address: String,
  ) = runAction("Daily meal subscription started!") {
    repo.createSubscription(kitchen, planName, pricePerMeal, mealType, durationLabel, timeSlot, address)
  }

  fun toggleSubscription(subId: String, status: String) = runAction("Subscription updated") {
    repo.toggleSubscriptionStatus(subId, status)
  }

  fun createKitchenPost(
    author: UserProfile,
    kitchen: KitchenDoc?,
    title: String,
    body: String,
    category: String,
    bannerBase64: String?,
    onDone: () -> Unit = {},
  ) = runAction("Post published to Kitchen Hub!", onDone) {
    repo.createKitchenPost(author, kitchen, title, body, category, bannerBase64)
  }

  fun updateKitchenPostStatus(postId: String, status: String) = runAction("Post status updated") {
    repo.updateKitchenPostStatus(postId, status)
  }

  fun likeKitchenPost(postId: String, currentLikes: Long) = runAction("Endorsed!") {
    repo.likeKitchenPost(postId, currentLikes)
  }

  fun deleteKitchenPost(postId: String) = runAction("Post deleted") {
    repo.deleteKitchenPost(postId)
  }

  fun updateKitchenMemberGovernance(
    targetUser: UserProfile,
    actor: UserProfile,
    newRank: String,
    newAdminLevel: String,
    newRankScore: Long,
    kicked: Boolean,
    kitchenId: String? = targetUser.kitchenId,
  ) = runAction(if (kicked) "${targetUser.displayName} removed from team" else "Updated ${targetUser.displayName} (${newAdminLevel.lowercase()})") {
    repo.updateKitchenMemberGovernance(targetUser, actor, newRank, newAdminLevel, newRankScore, kicked, kitchenId)
  }

  fun submitJobApplication(
    applicant: UserProfile,
    applicantName: String,
    phoneRaw: String,
    applyingRole: String,
    fssaiCode: String,
    fssaiPhotoBase64: String,
    contractPhotoBase64: String,
    agreed50PercentCashback: Boolean,
    notes: String,
    onDone: () -> Unit = {},
  ) = runAction("Job application submitted for Admin review! If approved, we will call you.", onDone) {
    repo.submitJobApplication(
      applicant, applicantName, phoneRaw, applyingRole, fssaiCode,
      fssaiPhotoBase64, contractPhotoBase64, agreed50PercentCashback, notes,
    )
  }

  fun reviewJobApplication(
    appId: String,
    status: String,
    reviewNote: String,
    reviewerName: String,
  ) = runAction("Application marked ${status.lowercase()}!") {
    repo.reviewJobApplication(appId, status, reviewNote, reviewerName)
  }

  fun deleteJobApplication(appId: String) = runAction("Application deleted") {
    repo.deleteJobApplication(appId)
  }
}
