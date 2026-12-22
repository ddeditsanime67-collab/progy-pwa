package com.example.i18n

import android.content.Context
import androidx.compose.runtime.staticCompositionLocalOf

enum class AppLanguage(val code: String, val englishName: String, val nativeLabel: String) {
  EN("en", "English", "English"),
  OR("or", "Odia", "ଓଡ଼ିଆ");

  companion object {
    fun fromCode(raw: String?): AppLanguage =
      if (raw.equals("or", ignoreCase = true) || raw.equals("odia", ignoreCase = true)) OR else EN
  }
}

object LanguagePrefs {
  private const val PREF_NAME = "progy_prefs"
  private const val KEY_LANG = "selected_language"
  private const val KEY_CHOSEN = "language_chosen"

  fun hasChosenLanguage(context: Context): Boolean =
    context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).getBoolean(KEY_CHOSEN, false)

  fun getLanguage(context: Context): AppLanguage {
    val code = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).getString(KEY_LANG, "en")
    return AppLanguage.fromCode(code)
  }

  fun setLanguage(context: Context, lang: AppLanguage) {
    context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
      .edit()
      .putString(KEY_LANG, lang.code)
      .putBoolean(KEY_CHOSEN, true)
      .apply()
  }
}

class ProgyStrings(val lang: AppLanguage) {
  private fun t(en: String, or: String): String = if (lang == AppLanguage.OR) or else en

  // Splash & Language
  val appName: String get() = "Progy"
  val splashTagline: String
    get() = t(
      "Verified Kitchens • Thermal Guarantee • Fair Accountability",
      "ପ୍ରମାଣିତ ରୋଷେଇ ଘର • ଉତ୍ତାପ ଗ୍ୟାରେଣ୍ଟି • ନ୍ୟାୟପୂର୍ଣ୍ଣ ଦାୟିତ୍ୱ",
    )
  val splashSubtitle: String
    get() = t(
      "Choose your preferred language to continue. All menus, forms, and updates will adapt immediately.",
      "ଆଗକୁ ବଢ଼ିବାକୁ ଆପଣଙ୍କ ଭାଷା ବାଛନ୍ତୁ। ସମସ୍ତ ମେନୁ, ଫର୍ମ ଏବଂ ଅପଡେଟ୍ ତୁରନ୍ତ ଓଡ଼ିଆରେ ଦେଖାଯିବ।",
    )
  val continueEnglish: String get() = "Continue in English"
  val continueOdia: String get() = "ଓଡ଼ିଆରେ ଆଗକୁ ବଢନ୍ତୁ (Continue in Odia)"
  val switchLangShort: String get() = if (lang == AppLanguage.OR) "EN" else "ଓଡ଼ିଆ"

  // Auth & Role Onboarding
  val signInTitle: String get() = t("Sign in to Progy", "ପ୍ରୋଗିରେ ସାଇନ୍ ଇନ୍ କରନ୍ତୁ")
  val signInDesc: String
    get() = t(
      "Your Google account permanently maps to your assigned section — Customer, Cloud Kitchen, Delivery Partner, or Company Owner.",
      "ଆପଣଙ୍କ ଗୁଗୁଲ୍ ଆକାଉଣ୍ଟ ସ୍ଥାୟୀ ଭାବେ ଗ୍ରାହକ, କ୍ଲାଉଡ୍ କିଚେନ୍, ଡେଲିଭରି ପାର୍ଟନର କିମ୍ବା କମ୍ପାନୀ ମାଲିକ ବିଭାଗ ସହିତ ଯୋଡ଼ାଯାଏ।",
    )
  val whyProgy: String get() = t("Why Progy?", "କାହିଁକି ପ୍ରୋଗି?")
  val completeAccount: String get() = t("Complete Your Account", "ଆପଣଙ୍କ ଆକାଉଣ୍ଟ ସମ୍ପୂର୍ଣ୍ଣ କରନ୍ତୁ")
  val accountDetails: String get() = t("Account Details", "ଆକାଉଣ୍ଟ ବିବରଣୀ")
  val fullName: String get() = t("Full Name", "ପୂର୍ଣ୍ଣ ନାମ")
  val mobileNumber: String get() = t("Mobile Number", "ମୋବାଇଲ୍ ନମ୍ବର")
  val signOut: String get() = t("Sign out", "ସାଇନ୍ ଆଉଟ୍")
  val chooseSection: String get() = t("Choose Your Section (Permanent)", "ଆପଣଙ୍କ ବିଭାଗ ବାଛନ୍ତୁ (ସ୍ଥାୟୀ)")
  val roleCustomer: String get() = t("Customer", "ଗ୍ରାହକ")
  val roleKitchen: String get() = t("Cloud Kitchen Partner", "କ୍ଲାଉଡ୍ କିଚେନ୍ ପାର୍ଟନର")
  val roleDelivery: String get() = t("Delivery Partner", "ଡେଲିଭରି ପାର୍ଟନର")
  val roleOwner: String get() = t("Company Owner", "କମ୍ପାନୀ ମାଲିକ")
  val startOrdering: String get() = t("Start Ordering on Progy", "ପ୍ରୋଗିରେ ଅର୍ଡର ଆରମ୍ଭ କରନ୍ତୁ")
  val registerKitchen: String get() = t("Register as Cloud Kitchen", "କ୍ଲାଉଡ୍ କିଚେନ୍ ପଞ୍ଜୀକରଣ")
  val registerDelivery: String get() = t("Register as Delivery Partner", "ଡେଲିଭରି ପାର୍ଟନର ପଞ୍ଜୀକରଣ")
  val enterOwner: String get() = t("Enter Owner Console", "ମାଲିକ କନସୋଲ ଖୋଲନ୍ତୁ")

  // Customer Tabs & Menu
  val tabFood: String get() = t("Food", "ଖାଦ୍ୟ")
  val tabMeals: String get() = t("Meals", "ଟିଫିନ୍")
  val tabTrack: String get() = t("Track", "ଟ୍ରାକ୍")
  val tabAccount: String get() = t("Account", "ଆକାଉଣ୍ଟ")
  val autoNearestBadge: String get() = t("AUTO NEAREST KITCHEN", "ନିକଟତମ ରୋଷେଇ ଘର")
  val askConciergeTitle: String get() = t("Ask Progy AI Concierge (Gemini)", "ପ୍ରୋଗି AI କନସିୟର୍ଜ (ଜେମିନି)")
  val askConciergeHint: String
    get() = t(
      "Personalized picks by time, budget & taste — isolated from orders.",
      "ସମୟ, ବଜେଟ୍ ଓ ସ୍ୱାଦ ଅନୁସାରେ ଖାଦ୍ୟ ପରାମର୍ଶ — ଅର୍ଡର ଠାରୁ ଅଲଗା।",
    )
  val searchPlaceholder: String get() = t("Search biryani, tiffin, curry…", "ବିରିୟାନୀ, ଟିଫିନ୍, ତରକାରୀ ଖୋଜନ୍ତୁ…")
  val filterAll: String get() = t("All", "ସବୁ")
  val filterVeg: String get() = t("Pure Veg", "ଶୁଦ୍ଧ ଶାକାହାରୀ")
  val filterNonVeg: String get() = t("Non-Veg", "ଆମିଷ")
  val filterSpecials: String get() = t("Today's Specials", "ଆଜିର ସ୍ପେଶାଲ୍")
  val todaysMenuTitle: String get() = t("Today's Fresh Menu", "ଆଜିର ତାଜା ମେନୁ")

  // Logistics & Heat Guarantee Toggle
  val dispatchModeTitle: String get() = t("Logistics & Heat Guarantee Mode", "ଡେଲିଭରି ଏବଂ ଉତ୍ତାପ ଗ୍ୟାରେଣ୍ଟି ମୋଡ୍")
  val modeOnDemand: String get() = t("On-Demand (Foil Wrap)", "ଅନ୍-ଡିମାଣ୍ଡ (ଫଏଲ୍ ରାପ୍)")
  val modeOnDemandSub: String
    get() = t(
      "No thermal bag needed • Food-grade foil wrap • Tight ≤ 3.5 km zone",
      "ଥର୍ମାଲ୍ ବ୍ୟାଗ୍ ଆବଶ୍ୟକ ନାହିଁ • ଫୁଡ୍-ଗ୍ରେଡ୍ ଫଏଲ୍ ରାପ୍ • ≤ ୩.୫ କିମି ଜୋନ୍",
    )
  val modeScheduled: String get() = t("Scheduled Daily Lunch", "ନିର୍ଦ୍ଧାରିତ ଦୈନିକ ମଧ୍ୟାହ୍ନ ଭୋଜନ")
  val modeScheduledSub: String
    get() = t(
      "Priority batch dispatch • Thermal-retention bag guarantee",
      "ପ୍ରାଥମିକ ବ୍ୟାଚ୍ ଡେଲିଭରି • ଥର୍ମାଲ୍ ବ୍ୟାଗ୍ ଉତ୍ତାପ ଗ୍ୟାରେଣ୍ଟି",
    )
  val zoneWarning: String
    get() = t(
      "Kitchen is > 3.5 km away. Switch to Scheduled Daily Lunch (thermal bag) or choose a closer address for On-Demand foil-wrap guarantee.",
      "ରୋଷେଇ ଘର ୩.୫ କିମିରୁ ଅଧିକ ଦୂର। ଥର୍ମାଲ୍ ଗ୍ୟାରେଣ୍ଟି ପାଇଁ ନିର୍ଦ୍ଧାରିତ ମଧ୍ୟାହ୍ନ ଭୋଜନ ବାଛନ୍ତୁ।",
    )
  val networkOptInTitle: String get() = t("Progy Network Protection", "ପ୍ରୋଗି ନେଟୱାର୍କ ସୁରକ୍ଷା")
  val networkOptInDesc: String
    get() = t(
      "Opt in for tamper-seal traceability, thermal heat guarantees, and direct 50% cashback dispute protection.",
      "ଟ୍ୟାମ୍ପର-ସିଲ୍ ଟ୍ରାକିଂ, ଉତ୍ତାପ ଗ୍ୟାରେଣ୍ଟି ଏବଂ ୫୦% କ୍ୟାଶବ୍ୟାକ୍ ସୁରକ୍ଷା ପାଇଁ ଯୋଗ ଦିଅନ୍ତୁ।",
    )

  // Checkout & Disputes
  val checkoutTitle: String get() = t("Checkout — Auto Nearest Routing", "ଚେକ୍ଆଉଟ୍ — ନିକଟତମ କିଚେନ୍")
  val feeTransparencyTitle: String
    get() = t("100% Fee Transparency • No Hidden Charges", "୧୦୦% ସ୍ୱଚ୍ଛ ଫି • କୌଣସି ଗୁପ୍ତ ଚାର୍ଜ ନାହିଁ")
  val reportIssue: String get() = t("Report Issue (50% Cashback)", "ଅଭିଯୋଗ (୫୦% କ୍ୟାଶବ୍ୟାକ୍)")
  val disputeTitle: String get() = t("Quality Issue & 50% Cashback Claim", "ଗୁଣବତ୍ତା ଅଭିଯୋଗ ଓ ୫୦% କ୍ୟାଶବ୍ୟାକ୍")
  val disputePolicy: String
    get() = t(
      "Reporting a verifiable failure (spills, missing items, spoilage, poor prep, excessive oiliness, or damaged packaging) with photo proof triggers the 50% cashback workflow against the kitchen's settlement ledger (subject to Owner audit).",
      "ଫଟୋ ପ୍ରମାଣ ସହିତ ଅଭିଯୋଗ କଲେ (ପଡ଼ିଯିବା, କମ୍ ଖାଦ୍ୟ, ନଷ୍ଟ ଖାଦ୍ୟ, ଅଧିକ ତେଲ, କିମ୍ବା ଖରାପ ପ୍ୟାକେଜିଂ) କିଚେନ୍ ଲେଜର୍‌ରୁ ୫୦% କ୍ୟାଶବ୍ୟାକ୍ ପ୍ରକ୍ରିୟା ଆରମ୍ଭ ହେବ।",
    )
  val attachPhotoProof: String get() = t("Attach Mandatory Photo Proof", "ଫଟୋ ପ୍ରମାଣ ଯୋଡ଼ନ୍ତୁ (ବାଧ୍ୟତାମୂଳକ)")
  val submitClaim: String get() = t("Trigger 50% Cashback Claim", "୫୦% କ୍ୟାଶବ୍ୟାକ୍ ଅଭିଯୋଗ ପଠାନ୍ତୁ")

  // Kitchen Onboarding
  val kTabMenu: String get() = t("Menu", "ମେନୁ")
  val kTabOrders: String get() = t("Orders", "ଅର୍ଡର")
  val kTabLedger: String get() = t("Ledger", "ଲେଜର୍")
  val kTabKitchen: String get() = t("Kitchen", "କିଚେନ୍")
  val addDailyFood: String get() = t("Add Daily Food", "ଦୈନିକ ଖାଦ୍ୟ ଯୋଡ଼ନ୍ତୁ")
  val registerKitchenTitle: String get() = t("Register Your Cloud Kitchen", "କ୍ଲାଉଡ୍ କିଚେନ୍ ପଞ୍ଜୀକରଣ")
  val fssaiUploadLabel: String get() = t("Upload FSSAI Certificate Photo (Required)", "FSSAI ପ୍ରମାଣପତ୍ର ଫଟୋ ଅପଲୋଡ୍ (ବାଧ୍ୟତାମୂଳକ)")
  val fssaiAttachedLabel: String get() = t("FSSAI Certificate Attached ✓ (Tap to replace)", "FSSAI ପ୍ରମାଣପତ୍ର ସଂଲଗ୍ନ ✓ (ବଦଳାନ୍ତୁ)")
  val kitchenAgreementCheck: String
    get() = t(
      "I accept the automated 50% refund penalty on orders flagged for verified quality failures (spoilage, spills, missing items, poor prep).",
      "ପ୍ରମାଣିତ ଗୁଣବତ୍ତା ତ୍ରୁଟି (ନଷ୍ଟ, ପଡ଼ିଯିବା, କମ୍ ଆଇଟମ୍, ଖରାପ ପ୍ରସ୍ତୁତି) ହେଲେ ସ୍ୱୟଂଚାଳିତ ୫୦% ଜରିମାନା ମୁଁ ଗ୍ରହଣ କରୁଛି।",
    )

  // Delivery Onboarding
  val dTabPickups: String get() = t("Pickups", "ପିକଅପ୍")
  val dTabActive: String get() = t("Active", "ଚାଲୁ")
  val dTabEarnings: String get() = t("Earnings", "ଆୟ")
  val dTabProfile: String get() = t("Profile", "ପ୍ରୋଫାଇଲ୍")
  val deliveryProtocolTitle: String
    get() = t("Physical Handling & Integrity Protocol", "ଖାଦ୍ୟ ସୁରକ୍ଷା ଏବଂ ହ୍ୟାଣ୍ଡଲିଂ ପ୍ରୋଟୋକଲ୍")
  val deliveryAgreementCheck: String
    get() = t(
      "I confirm I will follow all spill-prevention, upright transit, foil-wrap, and thermal-bag checkpoints.",
      "ମୁଁ ଖାଦ୍ୟ ନ ପଡ଼ିବା, ସିଧା ରଖିବା, ଫଏଲ୍ ରାପ୍ ଏବଂ ଥର୍ମାଲ୍ ବ୍ୟାଗ୍ ନିୟମ ମାନିବି ବୋଲି ନିଶ୍ଚିତ କରୁଛି।",
    )

  // Owner Admin Operations
  val oTabOverview: String get() = t("Overview", "ସାରାଂଶ")
  val oTabStaff: String get() = t("Hire & Ranks", "ନିଯୁକ୍ତି ଓ ପଦବୀ")
  val oTabKitchens: String get() = t("Kitchens", "କିଚେନ୍")
  val oTabOps: String get() = t("Audit & Pay", "ଅଡିଟ୍ ଓ ଲେଜର୍")
  val ownerDisputesTab: String get() = t("Disputes", "ଅଭିଯୋଗ")
  val ownerFssaiTab: String get() = t("FSSAI Audit", "FSSAI ଯାଞ୍ଚ")
  val ownerSettlementsTab: String get() = t("Settlements", "ସେଟଲମେଣ୍ଟ")

  val cancel: String get() = t("Cancel", "ବାତିଲ୍")
  val save: String get() = t("Save", "ସେଭ୍")
}

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.EN }
val LocalProgyStrings = staticCompositionLocalOf { ProgyStrings(AppLanguage.EN) }
