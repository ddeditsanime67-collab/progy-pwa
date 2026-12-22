package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.random.Random

data class NavaratnaUiState(
  val data: NavaratnaState,
  val activeRole: AppRole = AppRole.CUSTOMER,
  val customerTab: CustomerTab = CustomerTab.BROWSE,
  val kitchenTab: KitchenTab = KitchenTab.ACTIVE_ORDERS,
  val deliveryTab: DeliveryTab = DeliveryTab.PICKUPS,
  val selectedAddressId: String = data.addresses.firstOrNull()?.id ?: "",
  val selectedFilter: String = "All",
  val searchQuery: String = "",
  val cart: List<CartItem> = emptyList(),
  val trackedOrderId: String? = data.orders.firstOrNull { it.status != OrderStatus.DELIVERED }?.id
    ?: data.orders.firstOrNull()?.id,
  val showLoginSheet: Boolean = false,
  val showCartSheet: Boolean = false,
  val showNotificationsSheet: Boolean = false,
  val showAddressDialog: Boolean = false,
  val showInstallGuide: Boolean = false,
  val openKitchenMenuId: String? = null,
  val ratingOrderId: String? = null,
  val disputeOrderId: String? = null,
  val sealDialogOrderId: String? = null,
  val toastMessage: String? = null,
) {
  val activeKitchen: Kitchen
    get() = data.kitchens.find { it.id == data.activeKitchenId } ?: data.kitchens.first()

  val activePartner: DeliveryPartner
    get() = data.deliveryPartners.find { it.id == data.activePartnerId }
      ?: data.deliveryPartners.first()

  val selectedAddress: Address?
    get() = data.addresses.find { it.id == selectedAddressId } ?: data.addresses.firstOrNull()

  val cartCount: Int
    get() = cart.sumOf { it.quantity }

  val cartSubtotal: Int
    get() = cart.sumOf { it.menuItem.price * it.quantity }

  val cartGst: Int
    get() = (cartSubtotal * NavaratnaContracts.GST_RATE).roundToInt()

  val cartTotal: Int
    get() = if (cart.isEmpty()) 0 else cartSubtotal + NavaratnaContracts.DELIVERY_FEE + cartGst

  val unreadNotificationsCount: Int
    get() = data.notifications.count { n ->
      !n.read && (n.roleTarget == NotificationTarget.ALL || n.roleTarget.name == activeRole.name)
    }

  val trackedOrder: Order?
    get() = data.orders.find { it.id == trackedOrderId }
      ?: data.orders.firstOrNull { it.status != OrderStatus.DELIVERED }
      ?: data.orders.firstOrNull()
}

class NavaratnaViewModel(application: Application) : AndroidViewModel(application) {
  private val store = StateStore(application.applicationContext)

  private val _uiState = MutableStateFlow(
    NavaratnaUiState(data = store.loadState()).let { initial ->
      initial.copy(
        kitchenTab = if (initial.activeKitchen.contractSigned) KitchenTab.ACTIVE_ORDERS else KitchenTab.CONTRACT,
        deliveryTab = if (initial.activePartner.contractSigned) DeliveryTab.PICKUPS else DeliveryTab.CONTRACT,
      )
    },
  )
  val uiState: StateFlow<NavaratnaUiState> = _uiState.asStateFlow()

  private fun nowLabel(): String =
    SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())

  private fun shortTime(): String =
    SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())

  private fun newSealCode(): String = "NV-${Random.nextInt(1000, 9999)}"

  private fun newOrderId(): String = "ORD-${Random.nextInt(8500, 9999)}"

  private fun notify(
    state: NavaratnaState,
    target: NotificationTarget,
    title: String,
    message: String,
    type: NotificationType,
  ): NavaratnaState {
    val notification = AppNotification(
      id = "n_${System.currentTimeMillis()}_${Random.nextInt(10, 99)}",
      roleTarget = target,
      title = title,
      message = message,
      timestamp = "Just now • ${shortTime()}",
      read = false,
      type = type,
    )
    return state.copy(notifications = listOf(notification) + state.notifications)
  }

  private fun mutateData(
    toast: String? = null,
    transform: (NavaratnaState) -> NavaratnaState,
  ) {
    _uiState.update { current ->
      val updated = transform(current.data)
      store.saveState(updated)
      current.copy(
        data = updated,
        toastMessage = toast ?: current.toastMessage,
      )
    }
  }

  fun dismissToast() = _uiState.update { it.copy(toastMessage = null) }

  fun showToast(msg: String) = _uiState.update { it.copy(toastMessage = msg) }

  fun switchRole(role: AppRole) {
    _uiState.update { s ->
      s.copy(
        activeRole = role,
        kitchenTab = if (role == AppRole.KITCHEN && !s.activeKitchen.contractSigned) KitchenTab.CONTRACT else s.kitchenTab,
        deliveryTab = if (role == AppRole.DELIVERY && !s.activePartner.contractSigned) DeliveryTab.CONTRACT else s.deliveryTab,
      )
    }
  }

  fun setCustomerTab(tab: CustomerTab) = _uiState.update { it.copy(customerTab = tab) }
  fun setKitchenTab(tab: KitchenTab) = _uiState.update { it.copy(kitchenTab = tab) }
  fun setDeliveryTab(tab: DeliveryTab) = _uiState.update { it.copy(deliveryTab = tab) }

  fun setSearchQuery(q: String) = _uiState.update { it.copy(searchQuery = q) }
  fun setFilter(filter: String) = _uiState.update { it.copy(selectedFilter = filter) }

  fun setLoginSheetVisible(show: Boolean) = _uiState.update { it.copy(showLoginSheet = show) }
  fun setCartSheetVisible(show: Boolean) = _uiState.update { it.copy(showCartSheet = show) }
  fun setNotificationsSheetVisible(show: Boolean) = _uiState.update { it.copy(showNotificationsSheet = show) }
  fun setAddressDialogVisible(show: Boolean) = _uiState.update { it.copy(showAddressDialog = show) }
  fun setInstallGuideVisible(show: Boolean) = _uiState.update { it.copy(showInstallGuide = show) }
  fun openKitchenMenu(kitchenId: String?) = _uiState.update { it.copy(openKitchenMenuId = kitchenId) }
  fun openRatingDialog(orderId: String?) = _uiState.update { it.copy(ratingOrderId = orderId) }
  fun openDisputeDialog(orderId: String?) = _uiState.update { it.copy(disputeOrderId = orderId) }
  fun openSealDialog(orderId: String?) = _uiState.update { it.copy(sealDialogOrderId = orderId) }
  fun trackOrder(orderId: String) = _uiState.update {
    it.copy(
      trackedOrderId = orderId,
      activeRole = AppRole.CUSTOMER,
      customerTab = CustomerTab.TRACK_TRACE,
    )
  }

  fun selectAddress(addressId: String) {
    _uiState.update { it.copy(selectedAddressId = addressId) }
  }

  fun addAddress(label: String, street: String, landmark: String, area: String, pinCode: String) {
    if (street.isBlank() || pinCode.isBlank()) {
      showToast("Please enter street address and pin code.")
      return
    }
    val addr = Address(
      id = "addr_${System.currentTimeMillis()}",
      label = label.ifBlank { "Saved Address" },
      street = street.trim(),
      landmark = landmark.trim(),
      area = area.trim(),
      pinCode = pinCode.trim(),
    )
    mutateData(toast = "Address '${addr.label}' saved") { st ->
      st.copy(addresses = st.addresses + addr)
    }
    _uiState.update { it.copy(selectedAddressId = addr.id, showAddressDialog = false) }
  }

  // ---- Auth / Accounts Hub ----
  fun continueAsGuest() {
    mutateData(toast = "Continuing as Guest (Customer Mode)") { st ->
      st.copy(customerProfile = CustomerProfile("Guest Diner", "90000-00000", isGuest = true))
    }
    _uiState.update { it.copy(activeRole = AppRole.CUSTOMER, customerTab = CustomerTab.BROWSE, showLoginSheet = false) }
  }

  fun saveCustomerProfile(name: String, phone: String) {
    val cleanName = name.trim().ifBlank { "Demo Customer" }
    val cleanPhone = phone.trim().ifBlank { "90000-12345" }
    mutateData(toast = "Signed in as $cleanName") { st ->
      st.copy(customerProfile = CustomerProfile(cleanName, cleanPhone, isGuest = false))
    }
    _uiState.update { it.copy(activeRole = AppRole.CUSTOMER, showLoginSheet = false) }
  }

  fun demoSignInCustomer() {
    saveCustomerProfile("Ananya Das (Demo)", "90000-12345")
  }

  fun demoSignInKitchen() {
    val verified = _uiState.value.data.kitchens.firstOrNull { it.contractSigned }
      ?: _uiState.value.data.kitchens.first()
    selectKitchenAccount(verified.id)
    _uiState.update { it.copy(activeRole = AppRole.KITCHEN, kitchenTab = KitchenTab.ACTIVE_ORDERS, showLoginSheet = false) }
    showToast("Signed in to ${verified.name} (Verified)")
  }

  fun demoSignInDelivery() {
    val verified = _uiState.value.data.deliveryPartners.firstOrNull { it.contractSigned }
      ?: _uiState.value.data.deliveryPartners.first()
    selectPartnerAccount(verified.id)
    _uiState.update { it.copy(activeRole = AppRole.DELIVERY, deliveryTab = DeliveryTab.PICKUPS, showLoginSheet = false) }
    showToast("Signed in as ${verified.fullName} (Verified)")
  }

  fun selectKitchenAccount(kitchenId: String) {
    mutateData { it.copy(activeKitchenId = kitchenId) }
    val signed = _uiState.value.data.kitchens.find { it.id == kitchenId }?.contractSigned == true
    _uiState.update {
      it.copy(
        activeRole = AppRole.KITCHEN,
        kitchenTab = if (signed) KitchenTab.ACTIVE_ORDERS else KitchenTab.CONTRACT,
        showLoginSheet = false,
      )
    }
  }

  fun selectPartnerAccount(partnerId: String) {
    mutateData { it.copy(activePartnerId = partnerId) }
    val signed = _uiState.value.data.deliveryPartners.find { it.id == partnerId }?.contractSigned == true
    _uiState.update {
      it.copy(
        activeRole = AppRole.DELIVERY,
        deliveryTab = if (signed) DeliveryTab.PICKUPS else DeliveryTab.CONTRACT,
        showLoginSheet = false,
      )
    }
  }

  // ---- Kitchen Onboarding & Contract ----
  fun signExistingKitchenContract(kitchenId: String, signature: String, hygieneId: String, pickupAddress: String) {
    if (signature.isBlank()) {
      showToast("Please enter a digital signature to execute the contract.")
      return
    }
    val signedAt = nowLabel()
    mutateData(toast = "Kitchen Contract Verified — 50% Penalty Pledge Active") { st ->
      val updatedKitchens = st.kitchens.map { k ->
        if (k.id == kitchenId) {
          k.copy(
            onboarded = true,
            contractSigned = true,
            signedAt = signedAt,
            signature = signature.trim(),
            hygieneId = hygieneId.trim().ifBlank { k.hygieneId },
            pickupAddress = pickupAddress.trim().ifBlank { k.pickupAddress },
          )
        } else k
      }
      val kitchenName = updatedKitchens.find { it.id == kitchenId }?.name ?: "Cloud Kitchen"
      notify(
        state = st.copy(kitchens = updatedKitchens, activeKitchenId = kitchenId),
        target = NotificationTarget.ALL,
        title = "$kitchenName is Contract Verified",
        message = "Signed by $signature. Now active with tamper-evident sealing & 50% quality breach protection.",
        type = NotificationType.CONTRACT,
      )
    }
    _uiState.update { it.copy(activeRole = AppRole.KITCHEN, kitchenTab = KitchenTab.ACTIVE_ORDERS, showLoginSheet = false) }
  }

  fun onboardNewKitchen(
    name: String,
    ownerName: String,
    phone: String,
    hygieneId: String,
    pickupAddress: String,
    specialty: String,
    signature: String,
  ) {
    if (name.isBlank() || ownerName.isBlank() || signature.isBlank()) {
      showToast("Kitchen name, owner name, and digital signature are required.")
      return
    }
    val id = "kit_${System.currentTimeMillis()}"
    val signedAt = nowLabel()
    val newKitchen = Kitchen(
      id = id,
      name = name.trim(),
      ownerName = ownerName.trim(),
      phoneOrId = phone.trim().ifBlank { "DEMO-PHONE" },
      hygieneId = hygieneId.trim().ifBlank { "FSSAI-OD-2026-${Random.nextInt(10000, 99999)}" },
      pickupAddress = pickupAddress.trim().ifBlank { "Sample Kitchen Hub, 751001" },
      specialty = specialty.trim().ifBlank { "North Indian • Daily Tiffin" },
      rating = 4.7,
      ratingCount = 1,
      etaMinutes = 26,
      onboarded = true,
      contractSigned = true,
      signedAt = signedAt,
      signature = signature.trim(),
      imageKey = "tiffin",
      tags = listOf("Daily Tiffin", "North Indian", "Pure Veg"),
      menuItems = listOf(
        MenuItem(
          id = "m_${id}_1",
          name = "${name.trim()} Signature Thali",
          description = "Freshly prepared homestyle chef special meal with batch-traced spices & sealed packing.",
          price = 160,
          isVeg = true,
          category = "Daily Tiffin",
          options = listOf("Standard Pack", "No Onion/Garlic", "With Sweet Curd"),
          imageKey = "tiffin",
          batchTrace = BatchTrace(
            kitchenPrepTime = "Today, ${shortTime()}",
            chefName = "Chef ${ownerName.trim()}",
            sourcedFrom = "Local Verified Mandi Lot #NV-21",
            tempCheck = "70°C (Onboarded check)",
            fssaiBatchId = "NV-${Random.nextInt(100, 999)}-NEW",
            sealLog = "Contract-verified NV tamper seal",
          ),
        ),
      ),
    )
    mutateData(toast = "Onboarded & Verified ${newKitchen.name}") { st ->
      notify(
        state = st.copy(kitchens = listOf(newKitchen) + st.kitchens, activeKitchenId = id),
        target = NotificationTarget.ALL,
        title = "New Verified Kitchen Joined",
        message = "${newKitchen.name} signed the Progy Quality Contract (50% breach penalty clause).",
        type = NotificationType.CONTRACT,
      )
    }
    _uiState.update { it.copy(activeRole = AppRole.KITCHEN, kitchenTab = KitchenTab.ACTIVE_ORDERS, showLoginSheet = false) }
  }

  // ---- Delivery Partner Onboarding & Contract ----
  fun onboardOrSignPartner(
    existingPartnerId: String?,
    fullName: String,
    phone: String,
    vehicleType: String,
    licenseOrId: String,
    serviceArea: String,
    signature: String,
  ) {
    if (fullName.isBlank() || signature.isBlank()) {
      showToast("Partner name and digital signature are required.")
      return
    }
    val signedAt = nowLabel()
    val partnerId = existingPartnerId ?: "dp_${System.currentTimeMillis()}"
    mutateData(toast = "Partner Contract Verified — Ready for Pickups") { st ->
      val exists = st.deliveryPartners.any { it.id == partnerId }
      val updatedPartners = if (exists) {
        st.deliveryPartners.map { p ->
          if (p.id == partnerId) {
            p.copy(
              fullName = fullName.trim(),
              phoneOrId = phone.trim().ifBlank { p.phoneOrId },
              vehicleType = vehicleType,
              licenseOrId = licenseOrId.trim().ifBlank { p.licenseOrId },
              serviceArea = serviceArea.trim().ifBlank { p.serviceArea },
              onboarded = true,
              contractSigned = true,
              signedAt = signedAt,
              signature = signature.trim(),
            )
          } else p
        }
      } else {
        listOf(
          DeliveryPartner(
            id = partnerId,
            fullName = fullName.trim(),
            phoneOrId = phone.trim().ifBlank { "DEMO-DP-NEW" },
            vehicleType = vehicleType,
            licenseOrId = licenseOrId.trim().ifBlank { "DL-DEMO-${Random.nextInt(1000, 9999)}" },
            serviceArea = serviceArea.trim().ifBlank { "Central City Zone" },
            onboarded = true,
            contractSigned = true,
            signedAt = signedAt,
            signature = signature.trim(),
            completedDeliveries = 0,
            earnings = 0,
            onTimeStreak = 0,
          ),
        ) + st.deliveryPartners
      }
      notify(
        state = st.copy(deliveryPartners = updatedPartners, activePartnerId = partnerId),
        target = NotificationTarget.DELIVERY,
        title = "Delivery Contract Executed",
        message = "$fullName ($vehicleType) signed the Tamper Seal & Careful Handling Contract.",
        type = NotificationType.CONTRACT,
      )
    }
    _uiState.update { it.copy(activeRole = AppRole.DELIVERY, deliveryTab = DeliveryTab.PICKUPS, showLoginSheet = false) }
  }

  // ---- Cart & Checkout ----
  fun addToCart(kitchen: Kitchen, item: MenuItem, option: String) {
    _uiState.update { state ->
      val currentCart = if (state.cart.isNotEmpty() && state.cart.first().kitchenId != kitchen.id) {
        listOf(CartItem(kitchen.id, kitchen.name, item, 1, option))
      } else {
        val idx = state.cart.indexOfFirst { it.menuItem.id == item.id && it.selectedOption == option }
        if (idx >= 0) {
          state.cart.toMutableList().apply {
            this[idx] = this[idx].copy(quantity = this[idx].quantity + 1)
          }
        } else {
          state.cart + CartItem(kitchen.id, kitchen.name, item, 1, option)
        }
      }
      val replaced = state.cart.isNotEmpty() && state.cart.first().kitchenId != kitchen.id
      state.copy(
        cart = currentCart,
        toastMessage = if (replaced) "Cart switched to ${kitchen.name} • Added ${item.name}" else "Added ${item.name} to cart",
      )
    }
  }

  fun updateCartQuantity(itemId: String, option: String, delta: Int) {
    _uiState.update { s ->
      val updated = s.cart.mapNotNull { c ->
        if (c.menuItem.id == itemId && c.selectedOption == option) {
          val next = c.quantity + delta
          if (next <= 0) null else c.copy(quantity = next)
        } else c
      }
      s.copy(cart = updated)
    }
  }

  fun clearCart() = _uiState.update { it.copy(cart = emptyList()) }

  fun placeOrder(phoneInput: String, paymentMethod: String, addressOverride: Address?) {
    val s = _uiState.value
    if (s.cart.isEmpty()) {
      showToast("Your cart is empty.")
      return
    }
    val address = addressOverride ?: s.selectedAddress
    if (address == null) {
      showToast("Please select or add a delivery address.")
      return
    }
    val kitchenId = s.cart.first().kitchenId
    val kitchen = s.data.kitchens.find { it.id == kitchenId } ?: return
    val firstTrace = s.cart.first().menuItem.batchTrace
    val seal = newSealCode()
    val orderId = newOrderId()
    val subtotal = s.cartSubtotal
    val gst = s.cartGst
    val total = s.cartTotal
    val cleanPhone = phoneInput.trim().ifBlank { s.data.customerProfile.phone.ifBlank { "90000-12345" } }
    val isDaily = s.cart.any { it.menuItem.category.contains("Tiffin", ignoreCase = true) }

    val order = Order(
      id = orderId,
      kitchenId = kitchen.id,
      kitchenName = kitchen.name,
      items = s.cart.map {
        OrderItem(
          menuItemId = it.menuItem.id,
          name = it.menuItem.name,
          quantity = it.quantity,
          price = it.menuItem.price,
          selectedOption = it.selectedOption,
          isVeg = it.menuItem.isVeg,
        )
      },
      subtotal = subtotal,
      deliveryFee = NavaratnaContracts.DELIVERY_FEE,
      gst = gst,
      total = total,
      orderType = if (isDaily) OrderType.DAILY_MEAL else OrderType.INSTANT,
      customerName = s.data.customerProfile.name,
      customerPhone = "$cleanPhone (Demo)",
      paymentMethod = paymentMethod,
      pickupAddress = kitchen.pickupAddress,
      dropOffAddress = address.formatted(),
      status = OrderStatus.PLACED,
      sealVerified = false,
      tamperSealCode = seal,
      deliveryPartnerId = null,
      deliveryPartnerName = null,
      etaMinutes = kitchen.etaMinutes,
      batchTrace = firstTrace.copy(
        kitchenPrepTime = "Queued • ${shortTime()}",
        sealLog = "Seal $seal reserved for checkout batch",
      ),
      createdAt = "Today, ${shortTime()}",
    )

    mutateData(toast = "Order $orderId placed via $paymentMethod!") { st ->
      val next = st.copy(orders = listOf(order) + st.orders)
      notify(
        state = notify(
          state = next,
          target = NotificationTarget.KITCHEN,
          title = "New Order $orderId (${order.paymentMethod})",
          message = "${order.items.sumOf { it.quantity }} item(s) • ₹${order.total} • Deliver to ${address.label} (${address.pinCode}).",
          type = NotificationType.ORDER,
        ),
        target = NotificationTarget.CUSTOMER,
        title = "Order $orderId Confirmed",
        message = "${kitchen.name} received your order. Reserved tamper seal $seal.",
        type = NotificationType.ORDER,
      )
    }
    _uiState.update {
      it.copy(
        cart = emptyList(),
        showCartSheet = false,
        trackedOrderId = orderId,
        customerTab = CustomerTab.TRACK_TRACE,
      )
    }
  }

  // ---- Daily Meal Subscriptions ----
  fun createSubscription(
    template: DailyMealPlanTemplate,
    mealType: String,
    durationLabel: String,
    timeSlot: String,
    address: Address,
  ) {
    val daysPerWeek = when (durationLabel) {
      "5-day" -> 5
      "14-day" -> 6
      else -> 7
    }
    val sub = MealSubscription(
      id = "sub_${System.currentTimeMillis()}",
      planName = template.title,
      pricePerMeal = template.pricePerMeal,
      mealType = mealType,
      daysPerWeek = daysPerWeek,
      durationLabel = durationLabel,
      timeSlot = timeSlot,
      kitchenId = template.kitchenId,
      kitchenName = template.kitchenName,
      deliveryAddress = address.formatted(),
      status = SubscriptionStatus.ACTIVE,
      upcomingDates = listOf("Wed, 23 Dec", "Thu, 24 Dec", "Fri, 25 Dec", "Sat, 26 Dec", "Mon, 28 Dec"),
    )
    mutateData(toast = "Subscribed to ${template.title} ($mealType)") { st ->
      notify(
        state = st.copy(subscriptions = listOf(sub) + st.subscriptions),
        target = NotificationTarget.ALL,
        title = "Daily Meal Subscribed",
        message = "${sub.planName} ($mealType • $durationLabel) scheduled with ${sub.kitchenName}.",
        type = NotificationType.ORDER,
      )
    }
  }

  fun toggleSubscriptionStatus(subId: String) {
    mutateData(toast = "Subscription schedule updated") { st ->
      val updated = st.subscriptions.map { s ->
        if (s.id == subId) {
          s.copy(status = if (s.status == SubscriptionStatus.ACTIVE) SubscriptionStatus.PAUSED else SubscriptionStatus.ACTIVE)
        } else s
      }
      val toggled = updated.find { it.id == subId }
      notify(
        state = st.copy(subscriptions = updated),
        target = NotificationTarget.KITCHEN,
        title = "Meal Plan ${toggled?.status?.label ?: "Updated"}",
        message = "${toggled?.planName} tomorrow dispatch is now ${toggled?.status?.label}.",
        type = NotificationType.ORDER,
      )
    }
  }

  fun batchMarkSubscriptionsReady(kitchenId: String) {
    val activeSubs = _uiState.value.data.subscriptions.filter {
      it.kitchenId == kitchenId && it.status == SubscriptionStatus.ACTIVE
    }
    if (activeSubs.isEmpty()) {
      showToast("No active daily meal subscriptions for this kitchen today.")
      return
    }
    mutateData(toast = "${activeSubs.size} daily meal tiffin(s) batch-sealed & ready!") { st ->
      notify(
        state = st,
        target = NotificationTarget.DELIVERY,
        title = "Daily Meal Batch Ready",
        message = "${activeSubs.size} sealed tiffin(s) queued for scheduled time-slot pickup.",
        type = NotificationType.DELIVERY,
      )
    }
  }

  // ---- Kitchen Order Progression ----
  fun advanceOrderByKitchen(orderId: String, nextStatus: OrderStatus) {
    mutateData(toast = "Order $orderId -> ${nextStatus.label}") { st ->
      val updatedOrders = st.orders.map { o ->
        if (o.id == orderId) {
          o.copy(
            status = nextStatus,
            etaMinutes = when (nextStatus) {
              OrderStatus.ACCEPTED -> (o.etaMinutes - 2).coerceAtLeast(18)
              OrderStatus.PREPARING -> (o.etaMinutes - 4).coerceAtLeast(14)
              else -> o.etaMinutes
            },
            batchTrace = if (nextStatus == OrderStatus.PREPARING) {
              o.batchTrace.copy(kitchenPrepTime = "Started ${shortTime()} Today")
            } else o.batchTrace,
          )
        } else o
      }
      notify(
        state = st.copy(orders = updatedOrders),
        target = NotificationTarget.CUSTOMER,
        title = "Order $orderId: ${nextStatus.label}",
        message = "Your kitchen updated order status to ${nextStatus.label}.",
        type = NotificationType.ORDER,
      )
    }
  }

  fun sealAndMarkReady(orderId: String, batchId: String, tempCheck: String, sealCode: String) {
    val cleanSeal = sealCode.trim().ifBlank { newSealCode() }
    val cleanTemp = tempCheck.trim().ifBlank { "72°C (Passed)" }
    val cleanBatch = batchId.trim().ifBlank { "NV-B-${Random.nextInt(1000, 9999)}" }
    mutateData(toast = "Sealed $orderId with $cleanSeal — Ready for Pickup!") { st ->
      val updatedOrders = st.orders.map { o ->
        if (o.id == orderId) {
          o.copy(
            status = OrderStatus.READY_FOR_PICKUP,
            tamperSealCode = cleanSeal,
            etaMinutes = 12,
            batchTrace = o.batchTrace.copy(
              fssaiBatchId = cleanBatch,
              tempCheck = cleanTemp,
              sealLog = "Kitchen sealed $cleanSeal at ${shortTime()} • Temp: $cleanTemp",
            ),
          )
        } else o
      }
      notify(
        state = st.copy(orders = updatedOrders),
        target = NotificationTarget.DELIVERY,
        title = "Pickup Ready: $orderId",
        message = "Tamper seal $cleanSeal locked & temp verified ($cleanTemp). Available in Pickups.",
        type = NotificationType.DELIVERY,
      )
    }
    _uiState.update { it.copy(sealDialogOrderId = null) }
  }

  // ---- Delivery Partner Actions ----
  fun acceptPickup(orderId: String) {
    val partner = _uiState.value.activePartner
    if (!partner.contractSigned) {
      showToast("Please sign the Delivery Partner Contract first.")
      return
    }
    mutateData(toast = "Accepted pickup for $orderId") { st ->
      val updatedOrders = st.orders.map { o ->
        if (o.id == orderId) {
          o.copy(
            deliveryPartnerId = partner.id,
            deliveryPartnerName = partner.fullName,
            etaMinutes = 11,
          )
        } else o
      }
      notify(
        state = st.copy(orders = updatedOrders),
        target = NotificationTarget.CUSTOMER,
        title = "${partner.fullName} Assigned",
        message = "Partner is heading to pickup order $orderId and verify tamper seal.",
        type = NotificationType.DELIVERY,
      )
    }
    _uiState.update { it.copy(deliveryTab = DeliveryTab.ACTIVE_DELIVERY) }
  }

  fun confirmSealAndPickup(orderId: String) {
    val partner = _uiState.value.activePartner
    mutateData(toast = "Tamper seal verified intact! Out for delivery.") { st ->
      val updatedOrders = st.orders.map { o ->
        if (o.id == orderId) {
          o.copy(
            status = OrderStatus.PICKED_UP,
            sealVerified = true,
            deliveryPartnerId = partner.id,
            deliveryPartnerName = partner.fullName,
            etaMinutes = 9,
            batchTrace = o.batchTrace.copy(
              sealLog = "Seal ${o.tamperSealCode} verified intact by ${partner.fullName} at ${shortTime()}",
            ),
          )
        } else o
      }
      notify(
        state = st.copy(orders = updatedOrders),
        target = NotificationTarget.CUSTOMER,
        title = "Seal Verified & Picked Up",
        message = "${partner.fullName} verified seal intact on $orderId and is on the way.",
        type = NotificationType.DELIVERY,
      )
    }
  }

  fun markDelivered(orderId: String) {
    val partner = _uiState.value.activePartner
    mutateData(toast = "Order $orderId delivered! +₹45 earned") { st ->
      val updatedOrders = st.orders.map { o ->
        if (o.id == orderId) {
          o.copy(
            status = OrderStatus.DELIVERED,
            sealVerified = true,
            etaMinutes = 0,
            batchTrace = o.batchTrace.copy(
              sealLog = "Delivered intact by ${partner.fullName} at ${shortTime()}",
            ),
          )
        } else o
      }
      val updatedPartners = st.deliveryPartners.map { p ->
        if (p.id == partner.id) {
          p.copy(
            completedDeliveries = p.completedDeliveries + 1,
            earnings = p.earnings + 45,
            onTimeStreak = p.onTimeStreak + 1,
          )
        } else p
      }
      notify(
        state = st.copy(orders = updatedOrders, deliveryPartners = updatedPartners),
        target = NotificationTarget.CUSTOMER,
        title = "Order $orderId Delivered",
        message = "Enjoy your traceable meal! Rate quality & seal integrity to unlock your Trust Badge.",
        type = NotificationType.DELIVERY,
      )
    }
  }

  // ---- Ratings & Trust Badge ----
  fun submitRating(orderId: String, foodQuality: Int, tamperSeal: Int, deliverySpeed: Int, comment: String) {
    mutateData(toast = "Thank you! Customer Trust Badge unlocked.") { st ->
      val targetOrder = st.orders.find { it.id == orderId } ?: return@mutateData st
      val avgNew = (foodQuality + tamperSeal + deliverySpeed) / 3.0
      val updatedOrders = st.orders.map { o ->
        if (o.id == orderId) {
          o.copy(
            rating = OrderRating(foodQuality, tamperSeal, deliverySpeed, comment.trim()),
            hasTrustBadge = true,
          )
        } else o
      }
      val updatedKitchens = st.kitchens.map { k ->
        if (k.id == targetOrder.kitchenId) {
          val totalScore = (k.rating * k.ratingCount) + avgNew
          val newCount = k.ratingCount + 1
          k.copy(
            rating = ((totalScore / newCount) * 10).roundToInt() / 10.0,
            ratingCount = newCount,
          )
        } else k
      }
      notify(
        state = st.copy(orders = updatedOrders, kitchens = updatedKitchens),
        target = NotificationTarget.KITCHEN,
        title = "New Rating on $orderId",
        message = "Food $foodQuality★ • Seal $tamperSeal★ • Delivery $deliverySpeed★. Trust Badge issued.",
        type = NotificationType.ORDER,
      )
    }
    _uiState.update { it.copy(ratingOrderId = null) }
  }

  // ---- Disputes & 50% Kitchen Penalty Ledger ----
  fun submitDispute(orderId: String, reason: String, photoUri: String?, unconsumedConfirmed: Boolean) {
    if (!unconsumedConfirmed) {
      showToast("You must confirm the meal has NOT been finished to file a claim.")
      return
    }
    val order = _uiState.value.data.orders.find { it.id == orderId } ?: return
    val penaltyAmount = (order.total * 0.5).roundToInt()
    val dispute = Dispute(
      id = "DSP-${Random.nextInt(100, 999)}",
      orderId = order.id,
      kitchenId = order.kitchenId,
      reason = reason,
      photoUri = photoUri,
      unconsumedConfirmed = true,
      status = DisputeStatus.PENDING,
      penaltyAmount = penaltyAmount,
      createdAt = "Today, ${shortTime()}",
    )
    mutateData(toast = "Return claim ${dispute.id} submitted for partner verification") { st ->
      notify(
        state = st.copy(disputes = listOf(dispute) + st.disputes),
        target = NotificationTarget.DELIVERY,
        title = "Return Check Needed: ${order.id}",
        message = "Reason: $reason. Verify unconsumed meal (potential ₹$penaltyAmount 50% kitchen penalty).",
        type = NotificationType.DISPUTE,
      )
    }
    _uiState.update { it.copy(disputeOrderId = null) }
  }

  fun resolveDispute(disputeId: String, approvePenalty: Boolean) {
    val dispute = _uiState.value.data.disputes.find { it.id == disputeId } ?: return
    val newStatus = if (approvePenalty) DisputeStatus.VERIFIED_BREACH else DisputeStatus.REJECTED
    val note = if (approvePenalty) {
      "Partner verified uneaten meal. 50% penalty (₹${dispute.penaltyAmount}) logged to kitchen ledger."
    } else {
      "Meal found finished/consumed. Fair Refund Rule applied — cashback rejected."
    }
    mutateData(
      toast = if (approvePenalty) "50% Kitchen Penalty Approved (₹${dispute.penaltyAmount})" else "Claim Rejected — Finished Meal Rule",
    ) { st ->
      val updated = st.disputes.map { d ->
        if (d.id == disputeId) d.copy(status = newStatus, resolutionNote = note) else d
      }
      notify(
        state = st.copy(disputes = updated),
        target = NotificationTarget.ALL,
        title = if (approvePenalty) "50% Penalty Logged (${dispute.orderId})" else "Cashback Rejected (${dispute.orderId})",
        message = note,
        type = if (approvePenalty) NotificationType.PENALTY else NotificationType.DISPUTE,
      )
    }
  }

  // ---- Notifications & Reset Demo ----
  fun markNotificationRead(id: String) {
    mutateData { st ->
      st.copy(notifications = st.notifications.map { if (it.id == id) it.copy(read = true) else it })
    }
  }

  fun markAllNotificationsRead() {
    mutateData(toast = "All notifications marked read") { st ->
      st.copy(notifications = st.notifications.map { it.copy(read = true) })
    }
  }

  fun resetDemo() {
    store.clear()
    val fresh = SampleData.createInitialState()
    store.saveState(fresh)
    _uiState.value = NavaratnaUiState(
      data = fresh,
      activeRole = AppRole.CUSTOMER,
      customerTab = CustomerTab.BROWSE,
      kitchenTab = KitchenTab.ACTIVE_ORDERS,
      deliveryTab = DeliveryTab.PICKUPS,
      toastMessage = "Demo reset with fresh verified kitchens & sample order",
    )
  }
}
