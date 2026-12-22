package com.example.data

enum class AppRole(val label: String) {
  CUSTOMER("Customer"),
  KITCHEN("Cloud Kitchen"),
  DELIVERY("Delivery Partner"),
}

enum class CustomerTab(val label: String) {
  BROWSE("Browse"),
  DAILY_MEALS("Daily Meals"),
  TRACK_TRACE("Track & Trace"),
  ORDERS("Orders"),
}

enum class KitchenTab(val label: String) {
  CONTRACT("Contract"),
  ACTIVE_ORDERS("Active Orders"),
  DAILY_MEALS("Daily Meals"),
  PAYOUT_LEDGER("Payout Ledger"),
}

enum class DeliveryTab(val label: String) {
  CONTRACT("Contract"),
  PICKUPS("Pickups"),
  ACTIVE_DELIVERY("Active Delivery"),
  RETURNS_EARNINGS("Returns & Pay"),
}

enum class NotificationTarget {
  ALL,
  CUSTOMER,
  KITCHEN,
  DELIVERY,
}

enum class NotificationType {
  ORDER,
  CONTRACT,
  PENALTY,
  DISPUTE,
  DELIVERY,
}

data class AppNotification(
  val id: String,
  val roleTarget: NotificationTarget,
  val title: String,
  val message: String,
  val timestamp: String,
  val read: Boolean,
  val type: NotificationType,
)

data class Address(
  val id: String,
  val label: String,
  val street: String,
  val landmark: String,
  val area: String,
  val pinCode: String,
) {
  fun formatted(): String =
    buildString {
      append(street)
      if (landmark.isNotBlank()) append(", ").append(landmark)
      if (area.isNotBlank()) append(", ").append(area)
      if (pinCode.isNotBlank()) append(" - ").append(pinCode)
    }
}

data class BatchTrace(
  val kitchenPrepTime: String,
  val chefName: String,
  val sourcedFrom: String,
  val tempCheck: String,
  val fssaiBatchId: String,
  val sealLog: String = "Pending kitchen seal",
)

data class MenuItem(
  val id: String,
  val name: String,
  val description: String,
  val price: Int,
  val isVeg: Boolean,
  val category: String,
  val options: List<String>,
  val batchTrace: BatchTrace,
  val imageKey: String,
)

data class Kitchen(
  val id: String,
  val name: String,
  val ownerName: String,
  val phoneOrId: String,
  val hygieneId: String,
  val pickupAddress: String,
  val specialty: String,
  val rating: Double,
  val ratingCount: Int,
  val etaMinutes: Int,
  val onboarded: Boolean,
  val contractSigned: Boolean,
  val signedAt: String?,
  val signature: String?,
  val menuItems: List<MenuItem>,
  val imageKey: String,
  val tags: List<String>,
)

data class DeliveryPartner(
  val id: String,
  val fullName: String,
  val phoneOrId: String,
  val vehicleType: String,
  val licenseOrId: String,
  val serviceArea: String,
  val onboarded: Boolean,
  val contractSigned: Boolean,
  val signedAt: String?,
  val signature: String?,
  val completedDeliveries: Int,
  val earnings: Int,
  val onTimeStreak: Int,
)

enum class SubscriptionStatus(val label: String) {
  ACTIVE("Active"),
  PAUSED("Paused"),
}

data class MealSubscription(
  val id: String,
  val planName: String,
  val pricePerMeal: Int,
  val mealType: String, // Lunch | Dinner | Both
  val daysPerWeek: Int,
  val durationLabel: String, // 5-day | 14-day | 30-day
  val timeSlot: String,
  val kitchenId: String,
  val kitchenName: String,
  val deliveryAddress: String,
  val status: SubscriptionStatus,
  val upcomingDates: List<String>,
)

enum class OrderStatus(val label: String, val stepIndex: Int) {
  PLACED("Order Placed", 0),
  ACCEPTED("Kitchen Accepted", 1),
  PREPARING("Preparing", 2),
  QUALITY_CHECKED("Quality & Seal Check", 3),
  READY_FOR_PICKUP("Ready for Pickup", 3),
  PICKED_UP("Picked Up", 4),
  DELIVERED("Delivered", 5),
}

enum class OrderType(val label: String) {
  INSTANT("Instant Order"),
  DAILY_MEAL("Daily Meal"),
}

data class OrderItem(
  val menuItemId: String,
  val name: String,
  val quantity: Int,
  val price: Int,
  val selectedOption: String,
  val isVeg: Boolean,
)

data class OrderRating(
  val foodQuality: Int,
  val tamperSeal: Int,
  val deliverySpeed: Int,
  val comment: String,
)

data class Order(
  val id: String,
  val kitchenId: String,
  val kitchenName: String,
  val items: List<OrderItem>,
  val subtotal: Int,
  val deliveryFee: Int,
  val gst: Int,
  val total: Int,
  val orderType: OrderType,
  val customerName: String,
  val customerPhone: String,
  val paymentMethod: String,
  val pickupAddress: String,
  val dropOffAddress: String,
  val status: OrderStatus,
  val sealVerified: Boolean,
  val tamperSealCode: String,
  val deliveryPartnerId: String?,
  val deliveryPartnerName: String?,
  val etaMinutes: Int,
  val batchTrace: BatchTrace,
  val createdAt: String,
  val rating: OrderRating? = null,
  val hasTrustBadge: Boolean = false,
)

enum class DisputeStatus(val label: String) {
  PENDING("Pending Review"),
  VERIFIED_BREACH("50% Breach Approved"),
  REJECTED("Cashback Rejected"),
}

data class Dispute(
  val id: String,
  val orderId: String,
  val kitchenId: String,
  val reason: String,
  val photoUri: String?,
  val unconsumedConfirmed: Boolean,
  val status: DisputeStatus,
  val penaltyAmount: Int,
  val createdAt: String,
  val resolutionNote: String = "",
)

data class CartItem(
  val kitchenId: String,
  val kitchenName: String,
  val menuItem: MenuItem,
  val quantity: Int,
  val selectedOption: String,
)

data class DailyMealPlanTemplate(
  val id: String,
  val title: String,
  val subtitle: String,
  val pricePerMeal: Int,
  val kitchenId: String,
  val kitchenName: String,
  val calories: String,
  val isVeg: Boolean,
  val highlights: List<String>,
)

data class ProduceBundle(
  val id: String,
  val name: String,
  val weight: String,
  val estimatePrice: Int,
  val farmSource: String,
  val harvestNote: String,
  val items: List<String>,
)

data class CustomerProfile(
  val name: String,
  val phone: String,
  val isGuest: Boolean,
)

data class NavaratnaState(
  val customerProfile: CustomerProfile,
  val activeKitchenId: String,
  val activePartnerId: String,
  val notifications: List<AppNotification>,
  val addresses: List<Address>,
  val kitchens: List<Kitchen>,
  val deliveryPartners: List<DeliveryPartner>,
  val subscriptions: List<MealSubscription>,
  val orders: List<Order>,
  val disputes: List<Dispute>,
)

object NavaratnaContracts {
  const val DELIVERY_FEE = 30
  const val GST_RATE = 0.05

  val paymentMethods = listOf(
    "UPI (Demo)",
    "Card (Demo)",
    "Cash on Delivery (Demo)",
  )

  val vehicleTypes = listOf("Bike", "Scooter", "EV Cycle")

  val disputeReasons = listOf(
    "Food spoiled or sour smell",
    "Undercooked or raw items",
    "Tamper seal broken before arrival",
    "Wrong or unsafe item delivered",
    "Foreign object / hygiene issue",
  )

  val kitchenClauses = listOf(
    "Clause 1 — Hygiene & Prep Standards" to
      "Fresh, safe preparation under clean kitchen conditions with accurate FSSAI batch IDs, prep timestamps, and verified holding temperature checks.",
    "Clause 2 — 50% Quality Breach Penalty" to
      "Confirmed food-quality breaches (spoiled, undercooked, contaminated, or wrong/unsafe food verified through dispute review) incur an automatic 50% payout penalty on the affected order.",
    "Clause 3 — Tamper-Evident Sealing" to
      "Every order or daily tiffin must carry a unique tamper-evident seal code (NV-XXXX) before pickup to establish clear responsibility between kitchen and delivery partner.",
  )

  val deliveryClauses = listOf(
    "Clause 1 — Tamper Seal Inspection" to
      "Inspect that the kitchen's tamper-evident seal is intact and matches the order code at pickup. Never open, unseal, or alter food packages in transit.",
    "Clause 2 — Careful Transit & Return Verification" to
      "Deliver within the estimated window using insulated bags and objectively verify unconsumed meals and seal condition during disputed returns.",
  )

  const val REFUND_RULE =
    "Finished meals are NOT eligible for cashback. Refunds and returns apply only to unconsumed or partially unconsumed meals with photo proof and delivery-partner verification."
}
