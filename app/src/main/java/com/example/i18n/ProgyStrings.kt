package com.example.i18n

import android.content.Context
import androidx.compose.runtime.staticCompositionLocalOf

enum class AppLanguage(
  val code: String,
  val englishName: String,
  val nativeLabel: String,
  val regionHint: String,
  val shortChip: String,
) {
  EN("en", "English", "English", "All India", "EN"),
  OR("or", "Odia", "ଓଡ଼ିଆ", "Odisha Official", "ଓଡ଼ିଆ"),
  HI("hi", "Hindi", "हिन्दी", "Pan Odisha", "हिन्दी"),
  TE("te", "Telugu", "తెలుగు", "South Odisha", "తెలుగు"),
  BN("bn", "Bengali", "বাংলা", "North Odisha", "বাংলা"),
  SBP("sbp", "Sambalpuri", "ସମ୍ବଲପୁରୀ", "West Odisha", "ସମ୍ବଲ."),
  UR("ur", "Urdu", "اردو", "Coastal Odisha", "اردو"),
  SAT("sat", "Santali", "Santali", "Mayurbhanj / Keonjhar", "Santali");

  companion object {
    val allOdishaLanguages: List<AppLanguage> = entries.toList()

    fun fromCode(raw: String?): AppLanguage {
      val normalized = raw?.trim()?.lowercase().orEmpty()
      return when (normalized) {
        "or", "odia", "oriya" -> OR
        "hi", "hindi" -> HI
        "te", "telugu" -> TE
        "bn", "bengali", "bangla" -> BN
        "sbp", "sambalpuri", "kosali" -> SBP
        "ur", "urdu" -> UR
        "sat", "santali", "santhali" -> SAT
        else -> EN
      }
    }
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
  private fun t(en: String, or: String): String =
    when (lang) {
      AppLanguage.OR, AppLanguage.SBP -> or
      else -> en
    }

  private fun m(
    en: String,
    or: String,
    hi: String = en,
    te: String = en,
    bn: String = en,
    sbp: String = or,
    ur: String = en,
    sat: String = en,
  ): String = when (lang) {
    AppLanguage.EN -> en
    AppLanguage.OR -> or
    AppLanguage.HI -> hi
    AppLanguage.TE -> te
    AppLanguage.BN -> bn
    AppLanguage.SBP -> sbp
    AppLanguage.UR -> ur
    AppLanguage.SAT -> sat
  }

  // Splash & Language
  val appName: String get() = "Progy"
  val splashTagline: String
    get() = m(
      en = "Verified Kitchens • Thermal Guarantee • Fair Accountability",
      or = "ପ୍ରମାଣିତ ରୋଷେଇ ଘର • ଉତ୍ତାପ ଗ୍ୟାରେଣ୍ଟି • ନ୍ୟାୟପୂର୍ଣ୍ଣ ଦାୟିତ୍ୱ",
      hi = "सत्यापित किचन • हीट गारंटी • निष्पक्ष जिम्मेदारी",
      te = "ధృవీకరించబడిన కిచెన్లు • హీట్ గ్యారెంటీ • న్యాయమైన జవాబుదారీతనం",
      bn = "যাচাইকৃত কিচেন • তাপ গ্যারান্টি • ন্যায্য জবাবদিহিতা",
      sbp = "ପକ୍କା କିଚେନ୍ • ଗରମ୍ ଗ୍ୟାରେଣ୍ଟି • ଠିକ୍ ହିସାବ୍",
      ur = "تصدیق شدہ کچن • حرارت کی ضمانت • منصفانہ ذمہ داری",
      sat = "Proman Akan Kitchen • Lolorok' Guarantee • Thik Dayitwa",
    )
  val splashSubtitle: String
    get() = m(
      en = "Choose your preferred language. All contracts, onboarding forms, and safety rules adapt immediately.",
      or = "ଆପଣଙ୍କ ଭାଷା ବାଛନ୍ତୁ। ସମସ୍ତ ଚୁକ୍ତି, ଫର୍ମ ଏବଂ ନିୟମ ତୁରନ୍ତ ବଦଳିଯିବ।",
      hi = "अपनी भाषा चुनें। सभी अनुबंध, फॉर्म और नियम तुरंत बदल जाएंगे।",
      te = "మీ భాషను ఎంచుకోండి. అన్ని ఒప్పందాలు, ఫారమ్‌లు మరియు నియమాలు వెంటనే మారుతాయి।",
      bn = "আপনার ভাষা বেছে নিন। সব চুক্তি, ফর্ম ও নিয়ম সাথে সাথে বদলে যাবে।",
      sbp = "ଆପ୍‌ନାର୍ ଭାଷା ବାଛୁନ୍। ସବୁ ଚୁକ୍ତି, ଫର୍ମ ଆରୁ ନିୟମ୍ ତୁର୍‌ତେ ବଦଲିଯିବା।",
      ur = "اپنی زبان منتخب کریں۔ تمام معاہدے اور فارم فوراً تبدیل ہو جائیں گے۔",
      sat = "Aam parsi bachhao me. Joto chuki, form ar niyom lagedok'a.",
    )
  val continueEnglish: String get() = "Continue in English"
  val continueOdia: String get() = "ଓଡ଼ିଆରେ ଆଗକୁ ବଢନ୍ତୁ (Continue in Odia)"
  val switchLangShort: String get() = lang.shortChip

  // Auth & Role Onboarding
  val signInTitle: String
    get() = m(
      en = "Sign in to Progy",
      or = "ପ୍ରୋଗିରେ ସାଇନ୍ ଇନ୍ କରନ୍ତୁ",
      hi = "प्रोगी में साइन इन करें",
      te = "ప్రోగీలో సైన్ ఇన్ చేయండి",
      bn = "প্রোগিতে সাইন ইন করুন",
      sbp = "ପ୍ରୋଗିନେ ସାଇନ୍ ଇନ୍ କରୁନ୍",
      ur = "پروگی میں سائن ان کریں",
      sat = "Progy re Sign In me",
    )
  val signInDesc: String
    get() = m(
      en = "Your Google account permanently maps to your assigned section — Customer, Cloud Kitchen, Delivery Partner, or Company Owner.",
      or = "ଆପଣଙ୍କ ଗୁଗୁଲ୍ ଆକାଉଣ୍ଟ ସ୍ଥାୟୀ ଭାବେ ଗ୍ରାହକ, କ୍ଲାଉଡ୍ କିଚେନ୍, ଡେଲିଭରି ପାର୍ଟନର କିମ୍ବା କମ୍ପାନୀ ମାଲିକ ବିଭାଗ ସହିତ ଯୋଡ଼ାଯାଏ।",
      hi = "आपका Google खाता स्थायी रूप से ग्राहक, क्लाउड किचन, डिलीवरी पार्टनर या कंपनी मालिक से जुड़ता है।",
      te = "మీ Google ఖాతా కస్టమర్, క్లౌడ్ కిచెన్, డెలివరీ పార్ట్‌నర్ లేదా యజమాని విభాగానికి శాశ్వతంగా కలుపుతుంది.",
      bn = "আপনার Google অ্যাকাউন্ট স্থায়ীভাবে গ্রাহক, ক্লাউড কিচেন, ডেলিভারি পার্টনার বা মালিক বিভাগে যুক্ত হয়।",
    )
  val whyProgy: String get() = m("Why Progy?", "କାହିଁକି ପ୍ରୋଗି?", "प्रोगी क्यों?", "ప్రోగీ ఎందుకు?", "কেন প্রোগি?")
  val completeAccount: String get() = t("Complete Your Account", "ଆପଣଙ୍କ ଆକାଉଣ୍ଟ ସମ୍ପୂର୍ଣ୍ଣ କରନ୍ତୁ")
  val accountDetails: String get() = t("Account Details", "ଆକାଉଣ୍ଟ ବିବରଣୀ")
  val fullName: String get() = m("Full Name", "ପୂର୍ଣ୍ଣ ନାମ", "पूरा नाम", "పూర్తి పేరు", "পূর্ণ নাম", "ପୁରା ନାଁ", "پورا نام", "Pura Nutum")
  val mobileNumber: String get() = m("Mobile Number", "ମୋବାଇଲ୍ ନମ୍ବର", "मोबाइल नंबर", "మొబైల్ నంబర్", "মোবাইল নম্বর", "ମୋବାଇଲ୍ ନମ୍ବର୍", "موبائل نمبر", "Mobile Number")
  val signOut: String get() = m("Sign out", "ସାଇନ୍ ଆଉଟ୍", "साइन आउट", "సైన్ అవుట్", "সাইন আউট", "ସାଇନ୍ ଆଉଟ୍", "سائن آؤٹ", "Sign out")
  val chooseSection: String get() = t("Choose Your Section (Permanent)", "ଆପଣଙ୍କ ବିଭାଗ ବାଛନ୍ତୁ (ସ୍ଥାୟୀ)")
  val roleCustomer: String get() = m("Customer", "ଗ୍ରାହକ", "ग्राहक", "కస్టమర్", "গ্রাহক")
  val roleKitchen: String get() = m("Cloud Kitchen Partner", "କ୍ଲାଉଡ୍ କିଚେନ୍ ପାର୍ଟନର", "क्लाउड किचन पार्टनर", "క్లౌడ్ కిచెన్ పార్ట్‌నర్", "ক্লাউড কিচেন পার্টনার")
  val roleDelivery: String get() = m("Delivery Partner", "ଡେଲିଭରି ପାର୍ଟନର", "डिलीवरी पार्टनर", "డెలివరీ పార్ట్‌నర్", "ডেলিভারি পার্টনার")
  val roleOwner: String get() = m("Company Owner", "କମ୍ପାନୀ ମାଲିକ", "कंपनी मालिक", "కంపెనీ యజమాని", "কোম্পানির মালিক")
  val startOrdering: String get() = t("Start Ordering on Progy", "ପ୍ରୋଗିରେ ଅର୍ଡର ଆରମ୍ଭ କରନ୍ତୁ")
  val registerKitchen: String get() = t("Register as Cloud Kitchen", "କ୍ଲାଉଡ୍ କିଚେନ୍ ପଞ୍ଜୀକରଣ")
  val registerDelivery: String get() = t("Register as Delivery Partner", "ଡେଲିଭରି ପାର୍ଟନର ପଞ୍ଜୀକରଣ")
  val enterOwner: String get() = t("Enter Owner Console", "ମାଲିକ କନସୋଲ ଖୋଲନ୍ତୁ")

  // Customer Tabs & Menu
  val tabFood: String get() = m("Food", "ଖାଦ୍ୟ", "खाना", "ఆహారం", "খাবার")
  val tabMeals: String get() = m("Meals", "ଟିଫିନ୍", "टिफिन", "టిఫిన్", "টিফিন")
  val tabTrack: String get() = m("Track", "ଟ୍ରାକ୍", "ट्रैक", "ట్రాక్", "ট্র্যাক")
  val tabAccount: String get() = m("Account", "ଆକାଉଣ୍ଟ", "खाता", "ఖాతా", "অ্যাকাউন্ট")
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
  val disputePolicy: String get() = ProgyContractsI18n.refundSummary(lang)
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
  val kitchenAgreementCheck: String get() = ProgyContractsI18n.kitchenContract(lang).agreementCheckbox

  // Delivery Onboarding
  val dTabPickups: String get() = t("Pickups", "ପିକଅପ୍")
  val dTabActive: String get() = t("Active", "ଚାଲୁ")
  val dTabEarnings: String get() = t("Earnings", "ଆୟ")
  val dTabProfile: String get() = t("Profile", "ପ୍ରୋଫାଇଲ୍")
  val deliveryProtocolTitle: String get() = ProgyContractsI18n.deliveryContract(lang).title
  val deliveryAgreementCheck: String get() = ProgyContractsI18n.deliveryContract(lang).agreementCheckbox

  // Owner Admin Operations
  val oTabOverview: String get() = t("Overview", "ସାରାଂଶ")
  val oTabStaff: String get() = t("Hire & Ranks", "ନିଯୁକ୍ତି ଓ ପଦବୀ")
  val oTabKitchens: String get() = t("Kitchens", "କିଚେନ୍")
  val oTabOps: String get() = t("Audit & Pay", "ଅଡିଟ୍ ଓ ଲେଜର୍")
  val ownerDisputesTab: String get() = t("Disputes", "ଅଭିଯୋଗ")
  val ownerFssaiTab: String get() = t("FSSAI Audit", "FSSAI ଯାଞ୍ଚ")
  val ownerSettlementsTab: String get() = t("Settlements", "ସେଟଲମେଣ୍ଟ")

  val cancel: String get() = m("Cancel", "ବାତିଲ୍", "रद्द करें", "రద్దు", "বাতিল", "ବାତିଲ୍", "منسوخ", "Bad me")
  val save: String get() = m("Save", "ସେଭ୍", "सहेजें", "సేవ్", "সংরক্ষণ", "ସେଭ୍", "محفوظ", "Save")
}

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.EN }
val LocalProgyStrings = staticCompositionLocalOf { ProgyStrings(AppLanguage.EN) }
val LocalLanguageSwitcher = staticCompositionLocalOf<(AppLanguage) -> Unit> { {} }
val LocalOpenSettings = staticCompositionLocalOf<() -> Unit> { {} }
val LocalOpenLanguageSplash = staticCompositionLocalOf<() -> Unit> { {} }
