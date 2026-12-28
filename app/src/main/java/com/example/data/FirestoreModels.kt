package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

const val OWNER_EMAIL = "ddeditsanime67@gmail.com"

enum class UserRole(val label: String) {
  OWNER("Company Owner"),
  CUSTOMER("Customer"),
  KITCHEN("Cloud Kitchen"),
  DELIVERY("Delivery Partner");

  companion object {
    fun fromRaw(raw: String): UserRole =
      entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: CUSTOMER
  }
}

enum class OrderStatus(val label: String, val stepIndex: Int) {
  PLACED("Order Placed", 0),
  ACCEPTED("Kitchen Accepted", 1),
  PREPARING("Preparing Fresh", 2),
  QUALITY_CHECKED("Quality & Temp Checked", 3),
  READY_FOR_PICKUP("Sealed & Ready", 4),
  PICKED_UP("Out for Delivery", 5),
  DELIVERED("Delivered", 6);

  companion object {
    fun fromRaw(raw: String): OrderStatus =
      entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PLACED
  }
}

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>
  data class Success<T>(val data: T) : UiState<T>
  data class Error(val message: String, val retryable: Boolean = true) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
  @DocumentId val id: String = "",
  val userId: String = "",
  val email: String = "",
  val displayName: String = "",
  val phone: String = "",
  val role: String = UserRole.CUSTOMER.name,
  val rank: String? = null,
  val adminLevel: String = "NONE",
  val rankScore: Long = 3L,
  val kicked: Boolean = false,
  val kitchenId: String? = null,
  val preferredBudget: Long? = null,
  val dietaryPref: String? = null,
  val selectedLanguage: String? = null,
  val progyNetworkOptIn: Boolean = false,
  val contactEmail: String? = null,
  val brandName: String? = null,
  val multiBranchEnabled: Boolean? = null,
  val activeBranchId: String? = null,
  val createdAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
) {
  val parsedRole: UserRole get() = UserRole.fromRaw(role)
  val isPermanentOwner: Boolean get() = email.trim().equals(OWNER_EMAIL, ignoreCase = true)
  val isPromotedAdmin: Boolean get() = !kicked && adminLevel.equals("ADMIN", ignoreCase = true) && (parsedRole == UserRole.KITCHEN || parsedRole == UserRole.OWNER)
  val isAdminOrOwner: Boolean get() = isPermanentOwner || isPromotedAdmin
}

@Keep
@IgnoreExtraProperties
data class BranchDoc(
  @DocumentId val id: String = "",
  val name: String = "",
  val code: String = "",
  val area: String = "",
  val city: String = "Bhubaneswar",
  val pinCode: String = "",
  val address: String = "",
  val phone: String = "",
  val managerName: String = "",
  val managerEmail: String = "",
  val openHours: String = "7:00 AM - 10:30 PM",
  val latitude: Double = 20.2961,
  val longitude: Double = 85.8245,
  val active: Boolean = true,
  val createdAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AppConfigDoc(
  @DocumentId val id: String = "global",
  val appBrandName: String = "Progy",
  val announcementBanner: String = "",
  val multiBranchEnabled: Boolean = true,
  val defaultDeliveryFee: Long = 29L,
  val freeDeliveryThreshold: Long = 499L,
  val gstPercent: Long = 5L,
  val onDemandMaxKm: Double = 3.5,
  val supportEmail: String = "support@progy.in",
  val supportPhone: String = "",
  val refundPolicyText: String = "Strict proof-based refunds only: spilled food, missing items, damaged packaging, spoilage, or excessive oiliness require photo proof and manual owner approval.",
  val latestApkVersionCode: Long = 1L,
  val latestApkVersionName: String = "1.0",
  val apkDownloadUrl: String = "https://progy-pwa-web-pwa.vercel.app/progy-android.apk",
  val updateNotes: String = "",
  val forceUpdate: Boolean = false,
  val appLogoUrl: String = "",
  val appLogoBase64: String = "",
  val merchantUpiId: String = "",
  val merchantPayeeName: String = "",
  val upiEnabled: Boolean = true,
  val cardEnabled: Boolean = true,
  val codEnabled: Boolean = true,
  val paymentGatewayNote: String = "",
  val updatedAt: Timestamp? = null,
) {
  val enabledPaymentMethods: List<String>
    get() = buildList {
      if (upiEnabled) add("UPI")
      if (cardEnabled) add("Card")
      if (codEnabled) add("Cash on Delivery")
    }.ifEmpty { listOf("Cash on Delivery") }

  fun upiDeepLink(amountRupees: Long): String? {
    val pa = merchantUpiId.trim()
    if (pa.isEmpty() || !pa.contains("@")) return null
    val pn = java.net.URLEncoder.encode(merchantPayeeName.ifBlank { appBrandName }.trim(), "UTF-8")
    val safePa = java.net.URLEncoder.encode(pa, "UTF-8")
    return "upi://pay?pa=$safePa&pn=$pn&am=$amountRupees&cu=INR"
  }
}

@Keep
@IgnoreExtraProperties
data class StaffMemberDoc(
  @DocumentId val id: String = "",
  val email: String = "",
  val fullName: String = "",
  val phone: String = "",
  val role: String = UserRole.KITCHEN.name,
  val rank: String = "Kitchen Staff",
  val adminLevel: String = "WORKER",
  val rankScore: Long = 3L,
  val kitchenId: String? = null,
  val notes: String? = null,
  val active: Boolean = true,
  val hiredBy: String = OWNER_EMAIL,
  val createdAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
) {
  val parsedRole: UserRole get() = UserRole.fromRaw(role)
}

@Keep
@IgnoreExtraProperties
data class KitchenPostDoc(
  @DocumentId val id: String = "",
  val authorUid: String = "",
  val authorName: String = "",
  val authorRank: String = "",
  val kitchenId: String? = null,
  val kitchenName: String? = null,
  val branchId: String? = null,
  val title: String = "",
  val body: String = "",
  val category: String = "FESTIVE_SCHEME",
  val bannerBase64: String? = null,
  val status: String = "PUBLISHED",
  val likesCount: Long = 0L,
  val createdAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class JobApplicationDoc(
  @DocumentId val id: String = "",
  val applicantUid: String = "",
  val applicantEmail: String = "",
  val applicantName: String = "",
  val phone: String = "",
  val applyingRole: String = UserRole.KITCHEN.name,
  val fssaiCode: String = "",
  val fssaiPhotoBase64: String = "",
  val contractPhotoBase64: String = "",
  val agreed50PercentCashback: Boolean = false,
  val notes: String = "",
  val status: String = "PENDING",
  val reviewNote: String = "",
  val reviewedByName: String = "",
  val createdAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
)

object PhoneFormatUtil {
  fun digitsOnly(raw: String): String = raw.filter { it.isDigit() }

  fun formatIndianPhone(raw: String): String {
    val d = digitsOnly(raw).let {
      if (it.length == 12 && it.startsWith("91")) it.substring(2) else it.takeLast(10)
    }
    return when {
      d.isEmpty() -> ""
      d.length <= 5 -> "+91 $d"
      else -> "+91 ${d.substring(0, 5)} ${d.substring(5, minOf(10, d.length))}"
    }
  }

  fun isValidPhone(raw: String): Boolean {
    val d = digitsOnly(raw)
    return (d.length == 10 && d[0] in '6'..'9') || (d.length == 12 && d.startsWith("91") && d[2] in '6'..'9')
  }

  fun dialUri(raw: String): String {
    val d = digitsOnly(raw)
    return if (d.length == 10) "tel:+91$d" else "tel:+$d"
  }
}

@Keep
@IgnoreExtraProperties
data class AddressDoc(
  @DocumentId val id: String = "",
  val userId: String = "",
  val label: String = "Home",
  val street: String = "",
  val landmark: String? = null,
  val area: String = "",
  val pinCode: String = "",
  val latitude: Double = 12.9716,
  val longitude: Double = 77.5946,
  val createdAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
) {
  val fullFormatted: String
    get() = buildString {
      append(street)
      if (!landmark.isNullOrBlank()) append(", near $landmark")
      append(", $area - $pinCode")
    }
}

@Keep
@IgnoreExtraProperties
data class KitchenDoc(
  @DocumentId val id: String = "",
  val ownerUid: String = "",
  val name: String = "",
  val ownerName: String = "",
  val phone: String = "",
  val hygieneId: String = "",
  val pickupAddress: String = "",
  val area: String = "",
  val pinCode: String = "",
  val latitude: Double = 12.9716,
  val longitude: Double = 77.5946,
  val specialty: String = "",
  val contractSigned: Boolean = false,
  val signature: String = "",
  val rating: Double = 4.5,
  val ratingCount: Long = 0L,
  val etaMinutes: Long = 25L,
  val active: Boolean = true,
  val fssaiCertBase64: String? = null,
  val fssaiVerifiedStatus: String = "PENDING",
  val branchId: String? = null,
  val createdAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class MenuItemDoc(
  @DocumentId val id: String = "",
  val kitchenId: String = "",
  val ownerUid: String = "",
  val name: String = "",
  val description: String = "",
  val price: Long = 0L,
  val veg: Boolean = true,
  val category: String = "Main Course",
  val prepTimeMinutes: Long = 20L,
  val sourcedFrom: String = "",
  val chefName: String = "",
  val fssaiBatchId: String = "",
  val available: Boolean = true,
  val dailySpecial: Boolean = false,
  val availableDate: String = "Daily",
  val stockCount: Long = 20L,
  val branchId: String? = null,
  val createdAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class DeliveryPartnerDoc(
  @DocumentId val id: String = "",
  val userId: String = "",
  val fullName: String = "",
  val phone: String = "",
  val vehicleType: String = "Scooter",
  val licenseId: String = "",
  val serviceArea: String = "",
  val pinCode: String = "",
  val contractSigned: Boolean = false,
  val signature: String = "",
  val completedDeliveries: Long = 0L,
  val earnings: Long = 0L,
  val onTimeStreak: Long = 0L,
  val active: Boolean = true,
  val handlingProtocolAccepted: Boolean = false,
  val createdAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class OrderDoc(
  @DocumentId val id: String = "",
  val customerUid: String = "",
  val customerName: String = "",
  val customerPhone: String = "",
  val kitchenId: String = "",
  val kitchenName: String = "",
  val kitchenOwnerUid: String = "",
  val deliveryPartnerUid: String? = null,
  val deliveryPartnerName: String? = null,
  val itemNames: List<String> = emptyList(),
  val itemsCount: Long = 0L,
  val subtotal: Long = 0L,
  val deliveryFee: Long = 0L,
  val gst: Long = 0L,
  val total: Long = 0L,
  val paymentMethod: String = "UPI",
  val pickupAddress: String = "",
  val dropOffAddress: String = "",
  val dropOffPinCode: String = "",
  val dropOffLat: Double = 0.0,
  val dropOffLng: Double = 0.0,
  val distanceKm: Double = 0.0,
  val status: String = OrderStatus.PLACED.name,
  val tamperSealCode: String = "SEAL-0000",
  val sealVerified: Boolean = false,
  val batchId: String = "",
  val tempCheck: String = "Pending check",
  val foodRating: Long? = null,
  val sealRating: Long? = null,
  val speedRating: Long? = null,
  val ratingComment: String? = null,
  val dispatchMode: String = "ON_DEMAND",
  val thermalProtocol: String = "FOIL_WRAP_TIGHT_ZONE",
  val foilWrapVerified: Boolean = false,
  val scheduledSlot: String? = null,
  val branchId: String? = null,
  val createdAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
) {
  val parsedStatus: OrderStatus get() = OrderStatus.fromRaw(status)
  val isRated: Boolean get() = foodRating != null && sealRating != null && speedRating != null
  val isScheduledLunch: Boolean get() = dispatchMode == "SCHEDULED_LUNCH"
}

@Keep
@IgnoreExtraProperties
data class DisputeDoc(
  @DocumentId val id: String = "",
  val orderId: String = "",
  val customerUid: String = "",
  val kitchenId: String = "",
  val kitchenOwnerUid: String = "",
  val deliveryPartnerUid: String? = null,
  val reason: String = "Damaged Packaging",
  val details: String? = null,
  val proofImageBase64: String? = null,
  val unconsumedConfirmed: Boolean = true,
  val status: String = "PENDING",
  val penaltyAmount: Long = 0L,
  val resolutionNote: String = "",
  val createdAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SubscriptionDoc(
  @DocumentId val id: String = "",
  val customerUid: String = "",
  val kitchenId: String = "",
  val kitchenName: String = "",
  val kitchenOwnerUid: String = "",
  val planName: String = "",
  val pricePerMeal: Long = 0L,
  val mealType: String = "Lunch",
  val durationLabel: String = "5-day",
  val timeSlot: String = "12:30 PM - 1:15 PM",
  val deliveryAddress: String = "",
  val status: String = "ACTIVE",
  val createdAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
)

data class CartEntry(
  val item: MenuItemDoc,
  val kitchen: KitchenDoc,
  val quantity: Int,
)

data class NearestKitchenResult(
  val kitchen: KitchenDoc,
  val distanceKm: Double,
)

object GeoRouting {
  const val ON_DEMAND_MAX_KM = 3.5

  data class AreaPreset(val area: String, val pinCode: String, val lat: Double, val lng: Double)

  val areaPresets = listOf(
    AreaPreset("Indiranagar, Bengaluru", "560038", 12.9716, 77.6412),
    AreaPreset("Koramangala, Bengaluru", "560034", 12.9352, 77.6245),
    AreaPreset("HSR Layout, Bengaluru", "560102", 12.9121, 77.6446),
    AreaPreset("Whitefield, Bengaluru", "560066", 12.9698, 77.7500),
    AreaPreset("Bhubaneswar Jaydev Vihar", "751013", 20.2961, 85.8245),
    AreaPreset("Bhubaneswar Patia", "751024", 20.3533, 85.8266),
    AreaPreset("Cuttack Badambadi", "753012", 20.4625, 85.8830),
    AreaPreset("Connaught Place, Delhi", "110001", 28.6315, 77.2167),
    AreaPreset("Bandra West, Mumbai", "400050", 19.0596, 72.8295),
    AreaPreset("Hitec City, Hyderabad", "500081", 17.4435, 78.3772),
  )

  fun distanceKm(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
    val earthRadiusKm = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLng = Math.toRadians(lng2 - lng1)
    val a = sin(dLat / 2).pow(2) +
      cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLng / 2).pow(2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return ((earthRadiusKm * c) * 10.0).toInt() / 10.0
  }

  fun findNearestKitchen(
    kitchens: List<KitchenDoc>,
    lat: Double,
    lng: Double,
  ): NearestKitchenResult? {
    return kitchens
      .filter { it.active && it.contractSigned }
      .map { NearestKitchenResult(it, distanceKm(lat, lng, it.latitude, it.longitude)) }
      .minByOrNull { it.distanceKm }
  }

  fun coordsForPinOrArea(pinCode: String, area: String): Pair<Double, Double> {
    val preset = areaPresets.firstOrNull {
      it.pinCode == pinCode.trim() || it.area.contains(area.trim(), ignoreCase = true)
    }
    if (preset != null) return preset.lat to preset.lng
    // Deterministic fallback inside Bengaluru-Odisha service corridor if custom pin code entered
    val hash = (pinCode.trim() + area.trim().lowercase()).hashCode()
    val latOffset = ((hash and 0xFF) / 255.0 - 0.5) * 0.06
    val lngOffset = (((hash shr 8) and 0xFF) / 255.0 - 0.5) * 0.06
    return (20.2961 + latOffset) to (85.8245 + lngOffset)
  }
}

object ProgyContracts {
  val paymentMethods = listOf("UPI", "Card", "Cash on Delivery")
  val upiApps = listOf("PhonePe", "Google Pay", "Paytm")
  val quickRatingTags = listOf("Great Taste", "Hot & Fresh", "Intact Packaging", "Fast Speed", "Generous Portion")
  val strictRefundReasons = listOf(
    "Spilled Food",
    "Missing Items",
    "Damaged Packaging",
    "Spoilage / Poor Preparation",
    "Excessive Oiliness",
  )
  val scheduledLunchSlots = listOf(
    "12:00 PM - 12:45 PM",
    "12:45 PM - 1:30 PM",
    "1:30 PM - 2:15 PM",
  )
  val vehicleTypes = listOf("Scooter", "Bike", "EV Cycle")
  val menuCategories = listOf("Daily Special", "Biryani", "Tiffin", "Curry & Bread", "South Indian", "Snacks", "Desserts", "Beverages")
  val staffRanksByRole = mapOf(
    UserRole.KITCHEN to listOf("Head Chef", "Kitchen Manager", "Sous Chef", "Line Cook", "Hygiene Supervisor", "Kitchen Staff"),
    UserRole.DELIVERY to listOf("Zone Lead", "Senior Rider", "Verified Rider", "Express Rider", "Trainee Rider"),
    UserRole.CUSTOMER to listOf("Quality Auditor", "Support Member", "Verified Customer"),
  )

  const val KITCHEN_CONTRACT_TITLE = "Progy Cloud Kitchen B2B Liability & FSSAI Agreement"
  val KITCHEN_CONTRACT_CLAUSES = listOf(
    "Clause 1 (Mandatory FSSAI Compliance): A valid FSSAI license ID and certificate photo must be uploaded and remain open to Owner audit.",
    "Clause 2 (Automated 50% Refund Penalty): Orders flagged with photo proof for verified failures (spoilage, spills, missing items, poor preparation, or excessive oiliness) incur an automated 50% penalty deducted from the merchant settlement ledger.",
    "Clause 3 (Dual-Mode Heat Guarantee): Scheduled Daily Lunches use thermal-retention bags; On-Demand single orders must be wrapped in food-grade foil for tight ≤ 3.5 km delivery zones.",
    "Clause 4 (Tamper-Evident Sealing): Every bag must carry a unique Progy seal code before rider handover.",
  )

  const val DELIVERY_CONTRACT_TITLE = "Progy Delivery Partner Physical Handling Protocol"
  val DELIVERY_CONTRACT_CLAUSES = listOf(
    "Checkpoint 1 (Upright Transit): Keep containers level inside the carrier; never tilt or stack liquid curries.",
    "Checkpoint 2 (Liquid & Seal Inspection): Check that tamper-evident seals and liquid lids are intact before departure.",
    "Checkpoint 3 (Heat Mode Verification): Confirm food-grade foil wrapping on On-Demand (≤ 3.5 km) orders or thermal retention bag on Scheduled Daily Lunches.",
    "Checkpoint 4 (Safe Braking): Reduce speed smoothly at bumps and turns to prevent spills during transit.",
  )
  val DELIVERY_HANDLING_CHECKPOINTS = listOf(
    "Keep containers flat & upright throughout transit",
    "Verify liquid lids & tamper-evident seal before pickup",
    "Check foil wrap (On-Demand) or thermal bag (Scheduled Lunch)",
    "Practice smooth braking over bumps to prevent spills",
  )

  val phase2Vegetables = listOf(
    Triple("Farm Tomatoes", "₹42 / kg", "Local Hydroponic Farms"),
    Triple("Organic Spinach Bundle", "₹28 / bunch", "Green Valley Co-op"),
    Triple("Baby Potatoes", "₹36 / kg", "Cold-Chain Certified"),
    Triple("Crisp Bell Peppers", "₹65 / 500g", "Morning Harvest Drop"),
  )

  val kitchenPostCategories = listOf(
    "FESTIVE_SCHEME" to "Festive Scheme",
    "IDEA" to "New Idea",
    "OFFER" to "Promo / Banner",
    "UPDATE" to "Kitchen Update",
  )
}
