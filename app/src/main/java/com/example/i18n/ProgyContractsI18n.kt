package com.example.i18n

data class LocalizedContract(
  val language: AppLanguage,
  val title: String,
  val clauses: List<String>,
  val agreementCheckbox: String,
  val signatureLabel: String,
  val readInLanguageLabel: String,
  val penaltyBadge: String,
)

data class LocalizedHandlingCheckpoints(
  val title: String,
  val checkpoints: List<String>,
)

object ProgyContractsI18n {

  fun kitchenContract(lang: AppLanguage): LocalizedContract = when (lang) {
    AppLanguage.EN -> LocalizedContract(
      language = lang,
      title = "Progy Cloud Kitchen B2B Liability & FSSAI Agreement",
      clauses = listOf(
        "Clause 1 (Mandatory FSSAI Compliance): A valid FSSAI license ID and certificate photo must be uploaded and remain open to Owner audit.",
        "Clause 2 (Automated 50% Refund Penalty): Orders flagged with photo proof for verified failures (spoilage, spills, missing items, poor preparation, or excessive oiliness) incur an automated 50% penalty deducted from the merchant settlement ledger.",
        "Clause 3 (Dual-Mode Heat Guarantee): Scheduled Daily Lunches use thermal-retention bags; On-Demand single orders must be wrapped in food-grade foil for tight ≤ 3.5 km delivery zones.",
        "Clause 4 (Tamper-Evident Sealing): Every bag must carry a unique Progy seal code before rider handover.",
      ),
      agreementCheckbox = "I accept the automated 50% refund penalty on orders flagged for verified quality failures (spoilage, spills, missing items, poor prep, excessive oiliness).",
      signatureLabel = "Digital Signature (Type Full Name)",
      readInLanguageLabel = "Read contract in your language",
      penaltyBadge = "50% Liability Rule",
    )

    AppLanguage.OR -> LocalizedContract(
      language = lang,
      title = "ପ୍ରୋଗି କ୍ଲାଉଡ୍ କିଚେନ୍ B2B ଦାୟିତ୍ୱ ଏବଂ FSSAI ଚୁକ୍ତି",
      clauses = listOf(
        "ଧାରା ୧ (ବାଧ୍ୟତାମୂଳକ FSSAI ନିୟମ): ଏକ ବୈଧ FSSAI ଲାଇସେନ୍ସ ନମ୍ବର ଏବଂ ପ୍ରମାଣପତ୍ର ଫଟୋ ଅପଲୋଡ୍ କରିବା ବାଧ୍ୟତାମୂଳକ ଏବଂ ମାଲିକଙ୍କ ଯାଞ୍ଚ ପାଇଁ ଖୋଲା ରହିବ।",
        "ଧାରା ୨ (ସ୍ୱୟଂଚାଳିତ ୫୦% ଜରିମାନା): ଫଟୋ ପ୍ରମାଣ ସହିତ ପ୍ରମାଣିତ ତ୍ରୁଟି (ନଷ୍ଟ ଖାଦ୍ୟ, ପଡ଼ିଯିବା, କମ୍ ଆଇଟମ୍, ଖରାପ ପ୍ରସ୍ତୁତି କିମ୍ବା ଅଧିକ ତେଲ) ହେଲେ କିଚେନ୍ ସେଟଲମେଣ୍ଟ ଲେଜର୍‌ରୁ ସ୍ୱୟଂଚାଳିତ ୫୦% କ୍ୟାଶବ୍ୟାକ୍ କଟାଯିବ।",
        "ଧାରା ୩ (ଉତ୍ତାପ ଗ୍ୟାରେଣ୍ଟି): ନିର୍ଦ୍ଧାରିତ ଦୈନିକ ମଧ୍ୟାହ୍ନ ଭୋଜନ ପାଇଁ ଥର୍ମାଲ୍ ବ୍ୟାଗ୍ ଏବଂ ଅନ୍-ଡିମାଣ୍ଡ ସିଙ୍ଗଲ୍ ଅର୍ଡର ପାଇଁ ଫୁଡ୍-ଗ୍ରେଡ୍ ଫଏଲ୍ ରାପ୍ (≤ ୩.୫ କିମି ଜୋନ୍) ବାଧ୍ୟତାମୂଳକ।",
        "ଧାରା ୪ (ଟ୍ୟାମ୍ପର-ସିଲ୍ ସୁରକ୍ଷା): ଡେଲିଭରି ପାର୍ଟନରଙ୍କୁ ଦେବା ପୂର୍ବରୁ ପ୍ରତ୍ୟେକ ବ୍ୟାଗ୍‌ରେ ଅନନ୍ୟ ପ୍ରୋଗି ସିଲ୍ କୋଡ୍ ଲଗାଇବା ଆବଶ୍ୟକ।",
      ),
      agreementCheckbox = "ପ୍ରମାଣିତ ଗୁଣବତ୍ତା ତ୍ରୁଟି (ନଷ୍ଟ, ପଡ଼ିଯିବା, କମ୍ ଆଇଟମ୍, ଖରାପ ପ୍ରସ୍ତୁତି, ଅଧିକ ତେଲ) ହେଲେ ସ୍ୱୟଂଚାଳିତ ୫୦% ଜରିମାନା ମୁଁ ଗ୍ରହଣ କରୁଛି।",
      signatureLabel = "ଡିଜିଟାଲ୍ ଦସ୍ତଖତ (ପୂର୍ଣ୍ଣ ନାମ ଲେଖନ୍ତୁ)",
      readInLanguageLabel = "ଆପଣଙ୍କ ଭାଷାରେ ଚୁକ୍ତି ପଢ଼ନ୍ତୁ",
      penaltyBadge = "୫୦% ଜରିମାନା ନିୟମ",
    )

    AppLanguage.HI -> LocalizedContract(
      language = lang,
      title = "प्रोगी क्लाउड किचन B2B दायित्व और FSSAI समझौता",
      clauses = listOf(
        "धारा 1 (अनिवार्य FSSAI अनुपालन): वैध FSSAI लाइसेंस नंबर और प्रमाणपत्र फोटो अपलोड करना अनिवार्य है और यह मालिक के ऑडिट के लिए खुला रहेगा।",
        "धारा 2 (स्वचालित 50% रिफंड जुर्माना): फोटो प्रमाण के साथ सत्यापित त्रुटियों (खराब भोजन, गिरना/छलकना, कम आइटम, खराब तैयारी या अत्यधिक तेल) पर मर्चेंट सेटलमेंट लेजर से 50% जुर्माना स्वतः काटा जाएगा।",
        "धारा 3 (दोहरा हीट गारंटी मोड): निर्धारित दैनिक लंच के लिए थर्मल-रिटेंशन बैग अनिवार्य है; ऑन-डिमांड सिंगल ऑर्डर (≤ 3.5 किमी ज़ोन) को फूड-ग्रेड फॉयल में लपेटा जाना चाहिए।",
        "धारा 4 (टैम्पर-एविडेंट सीलिंग): राइडर को सौंपने से पहले हर बैग पर एक अनूठा प्रोगी सील कोड लगाना अनिवार्य है।",
      ),
      agreementCheckbox = "मैं सत्यापित गुणवत्ता त्रुटियों (खराब भोजन, छलकना, कम आइटम, खराब तैयारी, अधिक तेल) पर स्वचालित 50% रिफंड जुर्माने को स्वीकार करता/करती हूँ।",
      signatureLabel = "डिजिटल हस्ताक्षर (पूरा नाम लिखें)",
      readInLanguageLabel = "अपनी भाषा में अनुबंध पढ़ें",
      penaltyBadge = "50% जुर्माना नियम",
    )

    AppLanguage.TE -> LocalizedContract(
      language = lang,
      title = "ప్రోగీ క్లౌడ్ కిచెన్ B2B బాధ్యత మరియు FSSAI ఒప్పందం",
      clauses = listOf(
        "నిబంధన 1 (తప్పనిసరి FSSAI నియమం): చెల్లుబాటు అయ్యే FSSAI లైసెన్స్ నంబర్ మరియు సర్టిఫికెట్ ఫోటో అప్‌లోడ్ చేయడం తప్పనిసరి మరియు యజమాని తనిఖీకి అందుబాటులో ఉండాలి.",
        "నిబంధన 2 (ఆటోమేటిక్ 50% రిఫండ్ జరిమానా): ఫోటో ఆధారంతో నిర్ధారించబడిన లోపాలకు (చెడిపోయిన ఆహారం, ఒలికిపోవడం, తక్కువ వస్తువులు, సరిగా వండకపోవడం లేదా అధిక నూనె) కిచెన్ సెటిల్‌మెంట్ లెడ్జర్ నుండి 50% జరిమానా ఆటోమేటిక్‌గా కట్ చేయబడుతుంది.",
        "నిబంధన 3 (డ్యూయల్-మోడ్ హీట్ గ్యారెంటీ): షెడ్యూల్డ్ డైలీ లంచ్‌లకు థర్మల్ బ్యాగ్ తప్పనిసరి; ఆన్-డిమాండ్ సింగిల్ ఆర్డర్‌లకు (≤ 3.5 కి.మీ జోన్) ఫుడ్-గ్రేడ్ ఫాయిల్ ర్యాప్ ఉపయోగించాలి.",
        "నిబంధన 4 (ట్యాంపర్-సీల్ భద్రత): రైడర్‌కు ఇచ్చే ముందు ప్రతి బ్యాగ్‌కు ప్రత్యేకమైన ప్రోగీ సీల్ కోడ్ వేయాలి.",
      ),
      agreementCheckbox = "నిర్ధారించబడిన నాణ్యత లోపాలకు (చెడిపోవడం, ఒలికిపోవడం, తక్కువ వస్తువులు, అధిక నూనె) ఆటోమేటిక్ 50% రిఫండ్ జరిమానాకు నేను అంగీకరిస్తున్నాను.",
      signatureLabel = "డిజిటల్ సంతకం (పూర్తి పేరు టైప్ చేయండి)",
      readInLanguageLabel = "మీ భాషలో ఒప్పందాన్ని చదవండి",
      penaltyBadge = "50% జరిమానా నియమం",
    )

    AppLanguage.BN -> LocalizedContract(
      language = lang,
      title = "প্রোগি ক্লাউড কিচেন B2B দায়বদ্ধতা ও FSSAI চুক্তি",
      clauses = listOf(
        "ধারা ১ (বাধ্যতামূলক FSSAI নিয়ম): বৈধ FSSAI লাইসেন্স নম্বর এবং শংসাপত্রের ছবি আপলোড করা বাধ্যতামূলক এবং মালিকের অডিটের জন্য উন্মুক্ত থাকবে।",
        "ধারা ২ (স্বয়ংক্রিয় ৫০% রিফান্ড জরিমানা): ছবির প্রমাণসহ নিশ্চিত ত্রুটির ক্ষেত্রে (নষ্ট খাবার, পড়ে যাওয়া, কম আইটেম, খারাপ রান্না বা অতিরিক্ত তেল) মার্চেন্ট সেটেলমেন্ট লেজার থেকে স্বয়ংক্রিয়ভাবে ৫০% জরিমানা কাটা হবে।",
        "ধারা ৩ (তাপ গ্যারান্টি নিয়ম): নির্ধারিত দৈনিক লাঞ্চের জন্য থার্মাল ব্যাগ ব্যবহার করতে হবে; অন-ডিমান্ড সিঙ্গেল অর্ডার (≤ ৩.৫ কিমি জোন) ফুড-গ্রেড ফয়েলে মোড়াতে হবে।",
        "ধারা ৪ (ট্যাম্পার-এভিডেন্ট সিল): রাইডারের হাতে দেওয়ার আগে প্রতিটি ব্যাগে একটি ইউনিক প্রোগি সিল কোড লাগাতে হবে।",
      ),
      agreementCheckbox = "প্রমাণিত মানের ত্রুটির (নষ্ট খাবার, পড়ে যাওয়া, কম আইটেম, অতিরিক্ত তেল) জন্য স্বয়ংক্রিয় ৫০% জরিমানা আমি মেনে নিচ্ছি।",
      signatureLabel = "ডিজিটাল স্বাক্ষর (পূর্ণ নাম লিখুন)",
      readInLanguageLabel = "আপনার ভাষায় চুক্তিটি পড়ুন",
      penaltyBadge = "৫০% জরিমানা নিয়ম",
    )

    AppLanguage.SBP -> LocalizedContract(
      language = lang,
      title = "ପ୍ରୋଗି କ୍ଲାଉଡ୍ କିଚେନ୍ B2B ଦାୟିତ୍ୱ ଆରୁ FSSAI ଚୁକ୍ତି (ସମ୍ବଲପୁରୀ)",
      clauses = listOf(
        "ଧାରା ୧ (ଜରୁରୀ FSSAI ନିୟମ୍): ଠିକ୍ FSSAI ଲାଇସେନ୍ସ ନମ୍ବର୍ ଆରୁ ସାର୍ଟିଫିକେଟ୍ ଫଟୋ ଅପଲୋଡ୍ କର୍‌ବାର୍‌ଟା ଜରୁରୀ ଆଏ, ଆରୁ ମାଲିକ୍ ଯେତେବେଲେ ଚାହେଁ ଦେଖି ପାର୍‌ବେ।",
        "ଧାରା ୨ (ଆପେ ଆପେ ୫୦% ଜରିମାନା): ଫଟୋ ପ୍ରମାଣ ସାଙ୍ଗେ ଯଦି ଖାନା ଖରାପ୍, ପଡ଼ିଯିବା, କମ୍ ଆଇଟମ୍ କିମ୍ବା ବେଶୀ ତେଲ୍ ଥିବାର୍ ଧରାପଡ଼୍‌ଲା, ତେବେ କିଚେନ୍ ହିସାବ୍‌ନୁ ୫୦% ଟଁକା ଆପେ ଆପେ କଟ୍‌ବା।",
        "ଧାରା ୩ (ଗରମ୍ ରଖବାର୍ ନିୟମ୍): ଟାଇମ୍ ବାଲା ଡେଲି ଲଞ୍ଚ୍ ଲାଗି ଥର୍ମାଲ୍ ବ୍ୟାଗ୍ ଜରୁରୀ, ଆରୁ ଅନ୍-ଡିମାଣ୍ଡ ଅର୍ଡର୍ (≤ ୩.୫ କିମି) ଲାଗି ଫୁଡ୍-ଗ୍ରେଡ୍ ଫଏଲ୍ ରାପ୍ କର୍‌ବାର୍‌ଟା ପଡ଼୍‌ବା।",
        "ଧାରା ୪ (ଟ୍ୟାମ୍ପର-ସିଲ୍ ସୁରକ୍ଷା): ଡେଲିଭରି ପିଲାକେ ଦେବାର୍ ଆଗ୍‌ରୁ ସବୁ ବ୍ୟାଗ୍‌ନେ ପ୍ରୋଗି ସିଲ୍ କୋଡ୍ ଲଗାବାର୍ ଜରୁରୀ।",
      ),
      agreementCheckbox = "ଖାନା ଖରାପ୍, ପଡ଼ିଯିବା, କମ୍ ଆଇଟମ୍ କିମ୍ବା ବେଶୀ ତେଲ୍ ପ୍ରମାଣିତ ହେଲେ ଆପେ ଆପେ ୫୦% ଜରିମାନା ମୁଇଁ ମାନୁଛେଁ।",
      signatureLabel = "ଡିଜିଟାଲ୍ ଦସ୍ତଖତ (ପୁରା ନାଁ ଲେଖୁନ୍)",
      readInLanguageLabel = "ଆପ୍‌ନାର୍ ଭାଷାନେ ଚୁକ୍ତି ପଢ଼ୁନ୍",
      penaltyBadge = "୫୦% ଜରିମାନା ନିୟମ୍",
    )

    AppLanguage.UR -> LocalizedContract(
      language = lang,
      title = "پروگی کلاؤڈ کچن B2B ذمہ داری اور FSSAI معاہدہ",
      clauses = listOf(
        "شق 1 (لازمی FSSAI تعمیل): درست FSSAI لائسنس نمبر اور سرٹیفکیٹ کی تصویر اپلوڈ کرنا لازمی ہے اور مالک کی جانچ کے لیے دستیاب رہے گی۔",
        "شق 2 (خودکار 50% ریفنڈ جرمانہ): تصویری ثبوت کے ساتھ ثابت شدہ نقائص (خراب کھانا، گرنا، کم اشیاء، ناقص تیاری یا زیادہ تیل) پر کچن کے سیٹلمنٹ لیجر سے خودکار 50% جرمانہ کٹے گا۔",
        "شق 3 (حرارت کی ضمانت): مقررہ روزانہ لنچ کے لیے تھرمل بیگ ضروری ہے؛ آن ڈیمانڈ سنگل آرڈرز (≤ 3.5 کلومیٹر زون) کو فوڈ گریڈ فوائل میں لپیٹنا لازم ہے۔",
        "شق 4 (ٹیمپر ایویڈنٹ سیل): رائیڈر کے حوالے کرنے سے پہلے ہر بیگ پر منفرد پروگی سیل کوڈ لگانا ضروری ہے۔",
      ),
      agreementCheckbox = "میں ثابت شدہ معیار کی غلطیوں (خراب کھانا، گرنا، کم اشیاء، زیادہ تیل) پر خودکار 50% جرمانہ قبول کرتا/کرتی ہوں۔",
      signatureLabel = "ڈیجیٹل دستخط (پورا نام لکھیں)",
      readInLanguageLabel = "اپنی زبان میں معاہدہ پڑھیں",
      penaltyBadge = "50% جرمانہ اصول",
    )

    AppLanguage.SAT -> LocalizedContract(
      language = lang,
      title = "Progy Cloud Kitchen B2B Dayitwa ar FSSAI Chuki (Santali)",
      clauses = listOf(
        "Dhara 1 (Jaruri FSSAI Niyom): Thik FSSAI license ID ar certificate photo upload do jaruri ge, ar Malik audit lagit khula tahena.",
        "Dhara 2 (Apne-apne 50% Juryamana): Photo proman te joma barti kharap, chhiriyau, kom item, bay boge teyar, ba barti sunum leka bhul panja lenkhan, kitchen ledger khon 50% taka katok'a.",
        "Dhara 3 (Lolorok' Guarantee): Time wala Daily Lunch lagit thermal bag jaruri ge; On-Demand single order (≤ 3.5 km zone) do food-grade foil re potop jaruri ge.",
        "Dhara 4 (Tamper-Seal Rakhya): Rider thec em lahare joto bag re Progy seal code lagao jaruri ge.",
      ),
      agreementCheckbox = "Proman akan bhul (kharap joma, chhiriyau, kom item, barti sunum) lagit 50% refund juryamana in manao-eta.",
      signatureLabel = "Digital Dastakhat (Pura Nutum Ol Me)",
      readInLanguageLabel = "Aam Parsi Te Chuki Parhao Me",
      penaltyBadge = "50% Juryamana Niyom",
    )
  }

  fun deliveryContract(lang: AppLanguage): LocalizedContract = when (lang) {
    AppLanguage.EN -> LocalizedContract(
      language = lang,
      title = "Progy Delivery Partner Physical Handling Protocol",
      clauses = listOf(
        "Checkpoint 1 (Upright Transit): Keep containers level inside the carrier; never tilt or stack liquid curries.",
        "Checkpoint 2 (Liquid & Seal Inspection): Check that tamper-evident seals and liquid lids are intact before departure.",
        "Checkpoint 3 (Heat Mode Verification): Confirm food-grade foil wrapping on On-Demand (≤ 3.5 km) orders or thermal retention bag on Scheduled Daily Lunches.",
        "Checkpoint 4 (Safe Braking): Reduce speed smoothly at bumps and turns to prevent spills during transit.",
      ),
      agreementCheckbox = "I confirm I will follow all spill-prevention, upright transit, foil-wrap, and thermal-bag checkpoints.",
      signatureLabel = "Digital Signature (Type Full Name)",
      readInLanguageLabel = "Read protocol in your language",
      penaltyBadge = "Integrity Protocol",
    )

    AppLanguage.OR -> LocalizedContract(
      language = lang,
      title = "ପ୍ରୋଗି ଡେଲିଭରି ପାର୍ଟନର ଖାଦ୍ୟ ସୁରକ୍ଷା ଏବଂ ହ୍ୟାଣ୍ଡଲିଂ ପ୍ରୋଟୋକଲ୍",
      clauses = listOf(
        "ଚେକପଏଣ୍ଟ ୧ (ସିଧା ପରିବହନ): ବ୍ୟାଗ୍ ଭିତରେ ଡବାଗୁଡ଼ିକୁ ସିଧା ରଖନ୍ତୁ; ତରଳ ତରକାରୀକୁ କଦାପି ଢାଳନ୍ତୁ ନାହିଁ।",
        "ଚେକପଏଣ୍ଟ ୨ (ତରଳ ଢାଙ୍କୁଣି ଓ ସିଲ୍ ଯାଞ୍ଚ): ବାହାରିବା ପୂର୍ବରୁ ଟ୍ୟାମ୍ପର-ସିଲ୍ ଏବଂ ଢାଙ୍କୁଣି ଠିକ୍ ଅଛି କି ନାହିଁ ଯାଞ୍ଚ କରନ୍ତୁ।",
        "ଚେକପଏଣ୍ଟ ୩ (ଉତ୍ତାପ ମୋଡ୍ ଯାଞ୍ଚ): ଅନ୍-ଡିମାଣ୍ଡ (≤ ୩.୫ କିମି) ଅର୍ଡରରେ ଫୁଡ୍-ଗ୍ରେଡ୍ ଫଏଲ୍ ରାପ୍ ଏବଂ ନିର୍ଦ୍ଧାରିତ ମଧ୍ୟାହ୍ନ ଭୋଜନରେ ଥର୍ମାଲ୍ ବ୍ୟାଗ୍ ନିଶ୍ଚିତ କରନ୍ତୁ।",
        "ଚେକପଏଣ୍ଟ ୪ (ସୁରକ୍ଷିତ ବ୍ରେକିଂ): ଖାଦ୍ୟ ନ ପଡ଼ିବା ପାଇଁ ହମ୍ପ୍ ଏବଂ ମୋଡ଼ରେ ଧୀରେ ବ୍ରେକ୍ ଲଗାନ୍ତୁ।",
      ),
      agreementCheckbox = "ମୁଁ ଖାଦ୍ୟ ନ ପଡ଼ିବା, ସିଧା ରଖିବା, ଫଏଲ୍ ରାପ୍ ଏବଂ ଥର୍ମାଲ୍ ବ୍ୟାଗ୍ ନିୟମ ମାନିବି ବୋଲି ନିଶ୍ଚିତ କରୁଛି।",
      signatureLabel = "ଡିଜିଟାଲ୍ ଦସ୍ତଖତ (ପୂର୍ଣ୍ଣ ନାମ ଲେଖନ୍ତୁ)",
      readInLanguageLabel = "ଆପଣଙ୍କ ଭାଷାରେ ନିୟମ ପଢ଼ନ୍ତୁ",
      penaltyBadge = "ସୁରକ୍ଷା ପ୍ରୋଟୋକଲ୍",
    )

    AppLanguage.HI -> LocalizedContract(
      language = lang,
      title = "प्रोगी डिलीवरी पार्टनर भौतिक हैंडलिंग प्रोटोकॉल",
      clauses = listOf(
        "चेकपॉइंट 1 (सीधा परिवहन): कंटेनरों को बैग के अंदर सीधा और समतल रखें; तरल करी को कभी झुकाएं या एक-दूसरे पर न रखें।",
        "चेकपॉइंट 2 (तरल और सील जांच): निकलने से पहले जांच लें कि टैम्पर-एविडेंट सील और ढक्कन पूरी तरह सुरक्षित हैं।",
        "चेकपॉइंट 3 (हीट मोड सत्यापन): ऑन-डिमांड (≤ 3.5 किमी) ऑर्डर पर फूड-ग्रेड फॉयल रैप और निर्धारित लंच पर थर्मल बैग की पुष्टि करें।",
        "चेकपॉइंट 4 (सुरक्षित ब्रेकिंग): स्पीड ब्रेकर और मोड़ पर धीरे-धीरे गति कम करें ताकि खाना न छलके।",
      ),
      agreementCheckbox = "मैं पुष्टि करता/करती हूँ कि मैं खाना न छलकने, सीधा रखने, फॉयल रैप और थर्मल बैग के सभी नियमों का पालन करूँगा/करूँगी।",
      signatureLabel = "डिजिटल हस्ताक्षर (पूरा नाम लिखें)",
      readInLanguageLabel = "अपनी भाषा में नियम पढ़ें",
      penaltyBadge = "सुरक्षा प्रोटोकॉल",
    )

    AppLanguage.TE -> LocalizedContract(
      language = lang,
      title = "ప్రోగీ డెలివరీ పార్ట్‌నర్ ఫిజికల్ హ్యాండ్లింగ్ ప్రోటోకాల్",
      clauses = listOf(
        "చెక్‌పాయింట్ 1 (నిలువు రవాణా): కంటైనర్లను బ్యాగ్ లోపల సమాంతరంగా మరియు నిటారుగా ఉంచండి; లిక్విడ్ కూరలను ఎప్పుడూ వంచవద్దు.",
        "చెక్‌పాయింట్ 2 (మూత & సీల్ తనిఖీ): బయలుదేరే ముందు ట్యాంపర్ సీల్ మరియు లిక్విడ్ మూతలు సురక్షితంగా ఉన్నాయని నిర్ధారించండి.",
        "చెక్‌పాయింట్ 3 (హీట్ మోడ్ తనిఖీ): ఆన్-డిమాండ్ (≤ 3.5 కి.మీ) ఆర్డర్లకు ఫాయిల్ ర్యాప్, డైలీ లంచ్‌లకు థర్మల్ బ్యాగ్ తప్పనిసరిగా తనిఖీ చేయండి.",
        "చెక్‌పాయింట్ 4 (సురక్షిత బ్రేకింగ్): స్పీడ్ బ్రేకర్లు మరియు మలుపుల వద్ద నెమ్మదిగా బ్రేక్ వేసి ఆహారం ఒలికిపోకుండా కాపాడండి.",
      ),
      agreementCheckbox = "ఆహారం ఒలికిపోకుండా నివారించడం, నిలువు రవాణా, ఫాయిల్ ర్యాప్ మరియు థర్మల్ బ్యాగ్ నియమాలన్నీ పాటిస్తానని నేను నిర్ధారిస్తున్నాను.",
      signatureLabel = "డిజిటల్ సంతకం (పూర్తి పేరు టైప్ చేయండి)",
      readInLanguageLabel = "మీ భాషలో నియమాలు చదవండి",
      penaltyBadge = "భద్రతా ప్రోటోకాల్",
    )

    AppLanguage.BN -> LocalizedContract(
      language = lang,
      title = "প্রোগি ডেলিভারি পার্টনার ফিজিক্যাল হ্যান্ডলিং প্রোটোকল",
      clauses = listOf(
        "চেকপয়েন্ট ১ (সোজা পরিবহন): ব্যাগের ভেতরে পাত্রগুলো সমান ও সোজা রাখুন; তরল তরকারি কখনোই কাত করবেন না।",
        "চেকপয়েন্ট ২ (ঢাকনা ও সিল পরীক্ষা): রওনা হওয়ার আগে ট্যাম্পার সিল ও তরল ঢাকনা অক্ষত আছে কিনা দেখে নিন।",
        "চেকপয়েন্ট ৩ (তাপ মোড যাচাই): অন-ডিমান্ড (≤ ৩.৫ কিমি) অর্ডারে ফয়েল র‍্যাপ এবং নির্ধারিত লাঞ্চে থার্মাল ব্যাগ নিশ্চিত করুন।",
        "চেকপয়েন্ট ৪ (নিরাপদ ব্রেকিং): বাম্প ও বাঁকে ধীরে ব্রেক করুন যাতে খাবার পড়ে না যায়।",
      ),
      agreementCheckbox = "আমি খাবার পড়া রোধ, সোজা পরিবহন, ফয়েল র‍্যাপ ও থার্মাল ব্যাগের সব নিয়ম মেনে চলব বলে নিশ্চিত করছি।",
      signatureLabel = "ডিজিটাল স্বাক্ষর (পূর্ণ নাম লিখুন)",
      readInLanguageLabel = "আপনার ভাষায় নিয়ম পড়ুন",
      penaltyBadge = "নিরাপত্তা প্রোটোকল",
    )

    AppLanguage.SBP -> LocalizedContract(
      language = lang,
      title = "ପ୍ରୋଗି ଡେଲିଭରି ପାର୍ଟନର ଖାନା ସୁରକ୍ଷା ଆରୁ ହ୍ୟାଣ୍ଡଲିଂ ନିୟମ୍ (ସମ୍ବଲପୁରୀ)",
      clauses = listOf(
        "ଚେକପଏଣ୍ଟ ୧ (ସିଧା ନେବା): ବ୍ୟାଗ୍ ଭିତ୍‌ରେ ଡବାକେ ସିଧା ରଖୁନ୍; ଝୋଲ୍ ତୁନ୍‌କେ କେଭେ ତେର୍‌ଛା ନାଇ କର୍‌ବେ।",
        "ଚେକପଏଣ୍ଟ ୨ (ଢାଙ୍କୁଣି ଆରୁ ସିଲ୍ ଦେଖବା): ବାହାର୍‌ବାର୍ ଆଗ୍‌ରୁ ଟ୍ୟାମ୍ପର-ସିଲ୍ ଆରୁ ଢାଙ୍କୁଣି ଠିକ୍ ଅଛେ କି ନାଇ ଯାଞ୍ଚ୍ କରୁନ୍।",
        "ଚେକପଏଣ୍ଟ ୩ (ଗରମ୍ ମୋଡ୍ ଦେଖବା): ଅନ୍-ଡିମାଣ୍ଡ (≤ ୩.୫ କିମି) ଅର୍ଡର୍‌ନେ ଫଏଲ୍ ରାପ୍ ଆରୁ ଡେଲି ଲଞ୍ଚ୍‌ନେ ଥର୍ମାଲ୍ ବ୍ୟାଗ୍ ଠିକ୍ ଅଛେ କି ନାଇ ଦେଖୁନ୍।",
        "ଚେକପଏଣ୍ଟ ୪ (ଠିକ୍ ବ୍ରେକ୍ ମାର୍‌ବା): ହମ୍ପ୍ ଆରୁ ବୁଲାଣିନେ ଧୀରେ ବ୍ରେକ୍ ମାରୁନ୍ ଯେନ୍ତା ଖାନା ନାଇ ଛିଟ୍‌କୁ।",
      ),
      agreementCheckbox = "ମୁଇଁ ଖାନା ନାଇ ପଡ଼୍‌ବାର୍, ସିଧା ରଖବାର୍, ଫଏଲ୍ ରାପ୍ ଆରୁ ଥର୍ମାଲ୍ ବ୍ୟାଗ୍ ସବୁ ନିୟମ୍ ମାନ୍‌ମି ବୋଲି ପକ୍କା କରୁଛେଁ।",
      signatureLabel = "ଡିଜିଟାଲ୍ ଦସ୍ତଖତ (ପୁରା ନାଁ ଲେଖୁନ୍)",
      readInLanguageLabel = "ଆପ୍‌ନାର୍ ଭାଷାନେ ନିୟମ୍ ପଢ଼ୁନ୍",
      penaltyBadge = "ସୁରକ୍ଷା ନିୟମ୍",
    )

    AppLanguage.UR -> LocalizedContract(
      language = lang,
      title = "پروگی ڈیلیوری پارٹنر فزیکل ہینڈلنگ پروٹوکول",
      clauses = listOf(
        "چیک پوائنٹ 1 (سیدھا نقل و حمل): ڈبوں کو بیگ کے اندر سیدھا اور ہموار رکھیں؛ مائع سالن کو کبھی نہ جھکائیں۔",
        "چیک پوائنٹ 2 (ڈھکن اور سیل کی جانچ): روانہ ہونے سے پہلے تصدیق کریں کہ ٹیمپر سیل اور ڈھکن محفوظ ہیں۔",
        "چیک پوائنٹ 3 (ہیٹ موڈ کی تصدیق): آن ڈیمانڈ (≤ 3.5 کلومیٹر) آرڈرز پر فوائل ریپ اور روزانہ لنچ پر تھرمل بیگ چیک کریں۔",
        "چیک پوائنٹ 4 (محفوظ بریکنگ): اسپیڈ بریکر اور موڑ پر آہستہ بریک لگائیں تاکہ کھانا نہ گرے۔",
      ),
      agreementCheckbox = "میں تصدیق کرتا/کرتی ہوں کہ میں کھانا نہ گرنے، سیدھا رکھنے، فوائل ریپ اور تھرمل بیگ کے تمام اصولوں پر عمل کروں گا/گی۔",
      signatureLabel = "ڈیجیٹل دستخط (پورا نام لکھیں)",
      readInLanguageLabel = "اپنی زبان میں اصول پڑھیں",
      penaltyBadge = "حفاظتی پروٹوکول",
    )

    AppLanguage.SAT -> LocalizedContract(
      language = lang,
      title = "Progy Delivery Partner Physical Handling Protocol (Santali)",
      clauses = listOf(
        "Checkpoint 1 (Sojhe Idi): Container ko bag bhitar sojhe doho me; ras/jhol utu do alo bankao me.",
        "Checkpoint 2 (Tamper Seal ar Dhakna Nel): Chakhao lahare tamper seal ar dhakna thik mena'a se ban, nel thik me.",
        "Checkpoint 3 (Heat Mode Nel): On-Demand (≤ 3.5 km) order re foil wrap ar Daily Lunch re thermal bag mena'a se ban nel me.",
        "Checkpoint 4 (Safe Braking): Bump ar ghurao thec bai-bai te brake lagao me jemon joma alok'a chhiriyau.",
      ),
      agreementCheckbox = "In sure-eta je in chhiriyau ban hoi, sojhe idi, foil wrap ar thermal bag joto checkpoint in manao-eta.",
      signatureLabel = "Digital Dastakhat (Pura Nutum Ol Me)",
      readInLanguageLabel = "Aam Parsi Te Niyom Parhao Me",
      penaltyBadge = "Rakhya Protocol",
    )
  }

  fun handlingCheckpoints(lang: AppLanguage): LocalizedHandlingCheckpoints = when (lang) {
    AppLanguage.EN -> LocalizedHandlingCheckpoints(
      "Mandatory Physical Handling Checkpoints",
      listOf(
        "Keep containers flat & upright throughout transit",
        "Verify liquid lids & tamper-evident seal before pickup",
        "Check foil wrap (On-Demand) or thermal bag (Scheduled Lunch)",
        "Practice smooth braking over bumps to prevent spills",
      ),
    )
    AppLanguage.OR -> LocalizedHandlingCheckpoints(
      "ବାଧ୍ୟତାମୂଳକ ଖାଦ୍ୟ ସୁରକ୍ଷା ଚେକପଏଣ୍ଟ",
      listOf(
        "ସମ୍ପୂର୍ଣ୍ଣ ଯାତ୍ରା ସମୟରେ ଡବାଗୁଡ଼ିକୁ ସିଧା ରଖନ୍ତୁ",
        "ପିକଅପ୍ ପୂର୍ବରୁ ଢାଙ୍କୁଣି ଏବଂ ଟ୍ୟାମ୍ପର-ସିଲ୍ ଯାଞ୍ଚ କରନ୍ତୁ",
        "ଫଏଲ୍ ରାପ୍ (ଅନ୍-ଡିମାଣ୍ଡ) କିମ୍ବା ଥର୍ମାଲ୍ ବ୍ୟାଗ୍ (ମଧ୍ୟାହ୍ନ ଭୋଜନ) ଯାଞ୍ଚ କରନ୍ତୁ",
        "ଖାଦ୍ୟ ନ ପଡ଼ିବା ପାଇଁ ହମ୍ପ୍‌ରେ ଧୀରେ ବ୍ରେକ୍ ଲଗାନ୍ତୁ",
      ),
    )
    AppLanguage.HI -> LocalizedHandlingCheckpoints(
      "अनिवार्य भौतिक हैंडलिंग चेकपॉइंट",
      listOf(
        "पूरी यात्रा के दौरान डिब्बों को सीधा और समतल रखें",
        "पिकअप से पहले ढक्कन और टैम्पर-सील की जांच करें",
        "फॉयल रैप (ऑन-डिमांड) या थर्मल बैग (शेड्यूल्ड लंच) की पुष्टि करें",
        "छलकने से रोकने के लिए ब्रेकर पर धीरे ब्रेक लगाएं",
      ),
    )
    AppLanguage.TE -> LocalizedHandlingCheckpoints(
      "తప్పనిసరి ఫిజికల్ హ్యాండ్లింగ్ చెక్‌పాయింట్లు",
      listOf(
        "ప్రయాణం అంతటా కంటైనర్లను నిటారుగా మరియు సమాంతరంగా ఉంచండి",
        "పికప్‌కు ముందు మూతలు మరియు ట్యాంపర్ సీల్‌ను తనిఖీ చేయండి",
        "ఫాయిల్ ర్యాప్ (ఆన్-డిమాండ్) లేదా థర్మల్ బ్యాగ్ (డైలీ లంచ్) నిర్ధారించండి",
        "ఆహారం ఒలికిపోకుండా బ్రేకర్ల వద్ద నెమ్మదిగా బ్రేక్ వేయండి",
      ),
    )
    AppLanguage.BN -> LocalizedHandlingCheckpoints(
      "বাধ্যতামূলক হ্যান্ডলিং চেকপয়েন্ট",
      listOf(
        "পুরো যাত্রায় পাত্রগুলো সোজা ও সমান রাখুন",
        "পিকআপের আগে ঢাকনা ও ট্যাম্পার-সিল পরীক্ষা করুন",
        "ফয়েল র‍্যাপ (অন-ডিমান্ড) বা থার্মাল ব্যাগ (লাঞ্চ) যাচাই করুন",
        "খাবার পড়া ঠেকাতে বাম্পে ধীরে ব্রেক করুন",
      ),
    )
    AppLanguage.SBP -> LocalizedHandlingCheckpoints(
      "ଜରୁରୀ ଖାନା ସୁରକ୍ଷା ଚେକପଏଣ୍ଟ",
      listOf(
        "ପୁରା ବାଟ୍‌ନେ ଡବାକେ ସିଧା ରଖୁନ୍",
        "ଉଠାବାର୍ ଆଗ୍‌ରୁ ଢାଙ୍କୁଣି ଆରୁ ଟ୍ୟାମ୍ପର-ସିଲ୍ ଦେଖୁନ୍",
        "ଫଏଲ୍ ରାପ୍ (ଅନ୍-ଡିମାଣ୍ଡ) କିମ୍ବା ଥର୍ମାଲ୍ ବ୍ୟାଗ୍ (ଡେଲି ଲଞ୍ଚ୍) ଯାଞ୍ଚ୍ କରୁନ୍",
        "ଖାନା ନାଇ ପଡ଼୍‌ବା ଲାଗି ହମ୍ପ୍‌ନେ ଧୀରେ ବ୍ରେକ୍ ମାରୁନ୍",
      ),
    )
    AppLanguage.UR -> LocalizedHandlingCheckpoints(
      "لازمی ہینڈلنگ چیک پوائنٹس",
      listOf(
        "پورے سفر میں ڈبوں کو سیدھا اور ہموار رکھیں",
        "پک اپ سے پہلے ڈھکن اور ٹیمپر سیل چیک کریں",
        "فوائل ریپ (آن ڈیمانڈ) یا تھرمل بیگ (لنچ) کی تصدیق کریں",
        "کھانا گرنے سے بچانے کے لیے بریکر پر آہستہ بریک لگائیں",
      ),
    )
    AppLanguage.SAT -> LocalizedHandlingCheckpoints(
      "Jaruri Physical Handling Checkpoint ko",
      listOf(
        "Joto rahai re container ko sojhe doho me",
        "Pickup lahare dhakna ar tamper-seal nel thik me",
        "Foil wrap (On-Demand) ba thermal bag (Scheduled Lunch) check me",
        "Chhiriyau rokao lagit bump re bai-bai te brake me",
      ),
    )
  }

  fun refundSummary(lang: AppLanguage): String = when (lang) {
    AppLanguage.EN -> "50% cashback on photo-verified spills, missing items, spoilage, poor prep, or excessive oiliness."
    AppLanguage.OR -> "ଫଟୋ ପ୍ରମାଣିତ ପଡ଼ିଯିବା, କମ୍ ଖାଦ୍ୟ, ନଷ୍ଟ, ଖରାପ ପ୍ରସ୍ତୁତି ବା ଅଧିକ ତେଲ ପାଇଁ ୫୦% କ୍ୟାଶବ୍ୟାକ୍।"
    AppLanguage.HI -> "फोटो-सत्यापित छलकने, कम आइटम, खराब भोजन, खराब तैयारी या अधिक तेल पर 50% कैशबैक।"
    AppLanguage.TE -> "ఫోటోతో నిర్ధారించబడిన ఒలికిపోవడం, తక్కువ వస్తువులు, చెడిపోవడం లేదా అధిక నూనెకు 50% క్యాష్‌బ్యాక్."
    AppLanguage.BN -> "ছবিসহ প্রমাণিত পড়ে যাওয়া, কম খাবার, নষ্ট বা অতিরিক্ত তেলের জন্য ৫০% ক্যাশব্যাক।"
    AppLanguage.SBP -> "ଫଟୋ ପ୍ରମାଣ ଥିବାର୍ ଖାନା ପଡ଼ିଯିବା, କମ୍ ଆଇଟମ୍, ଖରାପ୍ ବା ବେଶୀ ତେଲ୍ ଲାଗି ୫୦% କ୍ୟାଶବ୍ୟାକ୍।"
    AppLanguage.UR -> "تصویر سے ثابت شدہ گرنے، کم اشیاء، خراب کھانے یا زیادہ تیل پر 50% کیش بیک۔"
    AppLanguage.SAT -> "Photo proman akan chhiriyau, kom item, kharap ba barti sunum lagit 50% cashback."
  }
}
