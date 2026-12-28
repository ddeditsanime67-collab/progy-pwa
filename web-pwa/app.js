(() => {
  'use strict';

  const STORAGE_KEY = 'progy_pwa_state_v1';
  const AUTH_SESSION_KEY = 'progy_auth_session_v1';
  const ALLOWED_UPLOAD_TYPES = ['image/png', 'image/jpeg', 'image/webp', 'application/pdf'];
  const MAX_UPLOAD_BYTES = 5 * 1024 * 1024; // 5 MB
  const APP_WEB_VERSION = '2026.12.28-v10';
  const VERSION_MANIFEST_URL = './version.json';
  const APK_FILE = './progy-android.apk';
  const APK_FILENAME = 'Progy.apk';
  const APK_SIZE_LABEL = '40 MB';
  const APK_SHA256 = '424d608f1eac6067295a3c6c463ca11df7f36bda0e82fe77f2da51029740e09b';
  const DELIVERY_FEE = 29;
  const FREE_DELIVERY_THRESHOLD = 499;
  const GST_RATE = 0.05;
  const SUPPORT_EMAIL = 'support@progy.in';
  const REFUND_RULE =
    'Physical returns and taste complaints are disabled. Refunds apply strictly to verifiable errors (Spilled Food, Missing Items, or Damaged Packaging) with mandatory photo proof and manual admin approval for a partial refund.';

  const ODISHA_LANGS = [
    { code: 'en', label: 'English', short: 'English', region: 'All India', dir: 'ltr' },
    { code: 'or', label: 'ଓଡ଼ିଆ (Odia)', short: 'ଓଡ଼ିଆ', region: 'Odisha Official', dir: 'ltr' },
    { code: 'hi', label: 'हिन्दी (Hindi)', short: 'हिन्दी', region: 'Pan Odisha', dir: 'ltr' },
    { code: 'te', label: 'తెలుగు (Telugu)', short: 'తెలుగు', region: 'South Odisha', dir: 'ltr' },
    { code: 'bn', label: 'বাংলা (Bengali)', short: 'বাংলা', region: 'North Odisha', dir: 'ltr' },
    { code: 'sbp', label: 'ସମ୍ବଲପୁରୀ (Sambalpuri)', short: 'ସମ୍ବଲପୁରୀ', region: 'West Odisha', dir: 'ltr' },
    { code: 'ur', label: 'اردو (Urdu)', short: 'اردو', region: 'Coastal Odisha', dir: 'rtl' },
    { code: 'sat', label: 'ᱥᱟᱱᱛᱟᱲᱤ (Santali)', short: 'Santali', region: 'Mayurbhanj / Keonjhar', dir: 'ltr' },
  ];

  const MULTILINGUAL_CONTRACTS = {
    kitchen: {
      en: {
        title: 'Progy Cloud Kitchen B2B Liability & FSSAI Agreement',
        agree: 'I accept the automated 50% refund penalty for verified spoilage, spills, missing items, poor preparation, or excessive oiliness.',
        sig: 'Digital Signature (Full Name) *',
        clauses: [
          ['Clause 1 — Mandatory FSSAI Compliance', 'Upload a valid FSSAI license ID and certificate photo; kept open to Owner audit.'],
          ['Clause 2 — Automated 50% Refund Penalty', 'Photo-verified quality failures (spoilage, spills, missing items, poor prep, excessive oiliness) incur an automatic 50% penalty deducted from the settlement ledger.'],
          ['Clause 3 — Dual-Mode Heat Guarantee', 'Scheduled Daily Lunches use thermal-retention bags; On-Demand single orders (≤ 3.5 km) require food-grade foil wrapping.'],
          ['Clause 4 — Tamper-Evident Sealing', 'Every bag must carry a unique Progy seal code before rider handover.'],
        ],
      },
      or: {
        title: 'ପ୍ରୋଗି କ୍ଲାଉଡ୍ କିଚେନ୍ B2B ଦାୟିତ୍ୱ ଏବଂ FSSAI ଚୁକ୍ତି',
        agree: 'ପ୍ରମାଣିତ ଗୁଣବତ୍ତା ତ୍ରୁଟି (ନଷ୍ଟ, ପଡ଼ିଯିବା, କମ୍ ଆଇଟମ୍, ଖରାପ ପ୍ରସ୍ତୁତି, ଅଧିକ ତେଲ) ହେଲେ ସ୍ୱୟଂଚାଳିତ ୫୦% ଜରିମାନା ମୁଁ ଗ୍ରହଣ କରୁଛି।',
        sig: 'ଡିଜିଟାଲ୍ ଦସ୍ତଖତ (ପୂର୍ଣ୍ଣ ନାମ) *',
        clauses: [
          ['ଧାରା ୧ — ବାଧ୍ୟତାମୂଳକ FSSAI ନିୟମ', 'ବୈଧ FSSAI ଲାଇସେନ୍ସ ନମ୍ବର ଓ ପ୍ରମାଣପତ୍ର ଫଟୋ ଅପଲୋଡ୍ ବାଧ୍ୟତାମୂଳକ; ମାଲିକଙ୍କ ଯାଞ୍ଚ ପାଇଁ ଖୋଲା ରହିବ।'],
          ['ଧାରା ୨ — ସ୍ୱୟଂଚାଳିତ ୫୦% ଜରିମାନା', 'ଫଟୋ ପ୍ରମାଣିତ ତ୍ରୁଟି (ନଷ୍ଟ, ପଡ଼ିଯିବା, କମ୍ ଆଇଟମ୍, ଅଧିକ ତେଲ) ହେଲେ କିଚେନ୍ ଲେଜର୍‌ରୁ ୫୦% କ୍ୟାଶବ୍ୟାକ୍ କଟାଯିବ।'],
          ['ଧାରା ୩ — ଉତ୍ତାପ ଗ୍ୟାରେଣ୍ଟି', 'ଦୈନିକ ମଧ୍ୟାହ୍ନ ଭୋଜନ ପାଇଁ ଥର୍ମାଲ୍ ବ୍ୟାଗ୍ ଏବଂ ଅନ୍-ଡିମାଣ୍ଡ (≤ ୩.୫ କିମି) ପାଇଁ ଫଏଲ୍ ରାପ୍ ବାଧ୍ୟତାମୂଳକ।'],
          ['ଧାରା ୪ — ଟ୍ୟାମ୍ପର-ସିଲ୍ ସୁରକ୍ଷା', 'ରାଇଡର୍‌ଙ୍କୁ ଦେବା ପୂର୍ବରୁ ପ୍ରତ୍ୟେକ ବ୍ୟାଗ୍‌ରେ ପ୍ରୋଗି ସିଲ୍ କୋଡ୍ ଲଗାଇବା ଆବଶ୍ୟକ।'],
        ],
      },
      hi: {
        title: 'प्रोगी क्लाउड किचन B2B दायित्व और FSSAI समझौता',
        agree: 'मैं सत्यापित गुणवत्ता त्रुटियों (खराब भोजन, छलकना, कम आइटम, खराब तैयारी, अधिक तेल) पर स्वचालित 50% रिफंड जुर्माना स्वीकार करता/करती हूँ।',
        sig: 'डिजिटल हस्ताक्षर (पूरा नाम) *',
        clauses: [
          ['धारा 1 — अनिवार्य FSSAI अनुपालन', 'वैध FSSAI लाइसेंस नंबर व प्रमाणपत्र फोटो अपलोड करना अनिवार्य है और मालिक के ऑडिट हेतु खुला रहेगा।'],
          ['धारा 2 — स्वचालित 50% रिफंड जुर्माना', 'फोटो प्रमाणित त्रुटियों (खराब भोजन, छलकना, कम आइटम, अधिक तेल) पर लेजर से 50% जुर्माना स्वतः कटेगा।'],
          ['धारा 3 — दोहरा हीट गारंटी मोड', 'निर्धारित दैनिक लंच के लिए थर्मल बैग और ऑन-डिमांड (≤ 3.5 किमी) ऑर्डर के लिए फूड-ग्रेड फॉयल रैप अनिवार्य है।'],
          ['धारा 4 — टैम्पर-एविडेंट सीलिंग', 'राइडर को सौंपने से पहले हर बैग पर अनूठा प्रोगी सील कोड लगाना आवश्यक है।'],
        ],
      },
      te: {
        title: 'ప్రోగీ క్లౌడ్ కిచెన్ B2B బాధ్యత మరియు FSSAI ఒప్పందం',
        agree: 'నిర్ధారించబడిన నాణ్యత లోపాలకు (చెడిపోవడం, ఒలికిపోవడం, తక్కువ వస్తువులు, అధిక నూనె) ఆటోమేటిక్ 50% రిఫండ్ జరిమానాకు నేను అంగీకరిస్తున్నాను.',
        sig: 'డిజిటల్ సంతకం (పూర్తి పేరు) *',
        clauses: [
          ['నిబంధన 1 — తప్పనిసరి FSSAI నియమం', 'చెల్లుబాటు అయ్యే FSSAI లైసెన్స్ నంబర్ & సర్టిఫికెట్ ఫోటో అప్‌లోడ్ చేయడం తప్పనిసరి; యజమాని తనిఖీకి అందుబాటులో ఉండాలి.'],
          ['నిబంధన 2 — ఆటోమేటిక్ 50% జరిమానా', 'ఫోటో ఆధారంతో నిర్ధారించబడిన లోపాలకు (చెడిపోవడం, ఒలికిపోవడం, తక్కువ వస్తువులు, అధిక నూనె) లెడ్జర్ నుండి 50% కట్ అవుతుంది.'],
          ['నిబంధన 3 — డ్యూయల్-మోడ్ హీట్ గ్యారెంటీ', 'డైలీ లంచ్‌లకు థర్మల్ బ్యాగ్ మరియు ఆన్-డిమాండ్ (≤ 3.5 కి.మీ) ఆర్డర్లకు ఫాయిల్ ర్యాప్ తప్పనిసరి.'],
          ['నిబంధన 4 — ట్యాంపర్-సీల్ భద్రత', 'రైడర్‌కు ఇచ్చే ముందు ప్రతి బ్యాగ్‌కు ప్రత్యేకమైన ప్రోగీ సీల్ కోడ్ వేయాలి.'],
        ],
      },
      bn: {
        title: 'প্রোগি ক্লাউড কিচেন B2B দায়বদ্ধতা ও FSSAI চুক্তি',
        agree: 'প্রমাণিত মানের ত্রুটির (নষ্ট খাবার, পড়ে যাওয়া, কম আইটেম, অতিরিক্ত তেল) জন্য স্বয়ংক্রিয় ৫০% জরিমানা আমি মেনে নিচ্ছি।',
        sig: 'ডিজিটাল স্বাক্ষর (পূর্ণ নাম) *',
        clauses: [
          ['ধারা ১ — বাধ্যতামূলক FSSAI নিয়ম', 'বৈধ FSSAI লাইসেন্স নম্বর ও শংসাপত্রের ছবি আপলোড করা বাধ্যতামূলক এবং মালিকের অডিটের জন্য উন্মুক্ত থাকবে।'],
          ['ধারা ২ — স্বয়ংক্রিয় ৫০% রিফান্ড জরিমানা', 'ছবির প্রমাণসহ নিশ্চিত ত্রুটির ক্ষেত্রে (নষ্ট, পড়ে যাওয়া, কম আইটেম, অতিরিক্ত তেল) লেজার থেকে ৫০% কাটা হবে।'],
          ['ধারা ৩ — তাপ গ্যারান্টি নিয়ম', 'দৈনিক লাঞ্চের জন্য থার্মাল ব্যাগ এবং অন-ডিমান্ড (≤ ৩.৫ কিমি) অর্ডারের জন্য ফয়েল র‍্যাপ বাধ্যতামূলক।'],
          ['ধারা ৪ — ট্যাম্পার-এভিডেন্ট সিল', 'রাইডারের হাতে দেওয়ার আগে প্রতিটি ব্যাগে ইউনিক প্রোগি সিল কোড লাগাতে হবে।'],
        ],
      },
      sbp: {
        title: 'ପ୍ରୋଗି କ୍ଲାଉଡ୍ କିଚେନ୍ B2B ଦାୟିତ୍ୱ ଆରୁ FSSAI ଚୁକ୍ତି (ସମ୍ବଲପୁରୀ)',
        agree: 'ଖାନା ଖରାପ୍, ପଡ଼ିଯିବା, କମ୍ ଆଇଟମ୍ କିମ୍ବା ବେଶୀ ତେଲ୍ ପ୍ରମାଣିତ ହେଲେ ଆପେ ଆପେ ୫୦% ଜରିମାନା ମୁଇଁ ମାନୁଛେଁ।',
        sig: 'ଡିଜିଟାଲ୍ ଦସ୍ତଖତ (ପୁରା ନାଁ) *',
        clauses: [
          ['ଧାରା ୧ — ଜରୁରୀ FSSAI ନିୟମ୍', 'ଠିକ୍ FSSAI ଲାଇସେନ୍ସ ନମ୍ବର୍ ଆରୁ ସାର୍ଟିଫିକେଟ୍ ଫଟୋ ଅପଲୋଡ୍ କର୍‌ବାର୍‌ଟା ଜରୁରୀ ଆଏ।'],
          ['ଧାରା ୨ — ଆପେ ଆପେ ୫୦% ଜରିମାନା', 'ଫଟୋ ପ୍ରମାଣ ସାଙ୍ଗେ ଖାନା ଖରାପ୍, ପଡ଼ିଯିବା, କମ୍ ଆଇଟମ୍ କିମ୍ବା ବେଶୀ ତେଲ୍ ହେଲେ ୫୦% ଟଁକା କଟ୍‌ବା।'],
          ['ଧାରା ୩ — ଗରମ୍ ରଖବାର୍ ନିୟମ୍', 'ଡେଲି ଲଞ୍ଚ୍ ଲାଗି ଥର୍ମାଲ୍ ବ୍ୟାଗ୍ ଆରୁ ଅନ୍-ଡିମାଣ୍ଡ (≤ ୩.୫ କିମି) ଲାଗି ଫଏଲ୍ ରାପ୍ ଜରୁରୀ।'],
          ['ଧାରା ୪ — ଟ୍ୟାମ୍ପର-ସିଲ୍ ସୁରକ୍ଷା', 'ଡେଲିଭରି ପିଲାକେ ଦେବାର୍ ଆଗ୍‌ରୁ ସବୁ ବ୍ୟାଗ୍‌ନେ ପ୍ରୋଗି ସିଲ୍ କୋଡ୍ ଲଗାବାର୍ ଜରୁରୀ।'],
        ],
      },
      ur: {
        title: 'پروگی کلاؤڈ کچن B2B ذمہ داری اور FSSAI معاہدہ',
        agree: 'میں ثابت شدہ معیار کی غلطیوں (خراب کھانا، گرنا، کم اشیاء، زیادہ تیل) پر خودکار 50% جرمانہ قبول کرتا/کرتی ہوں۔',
        sig: 'ڈیجیٹل دستخط (پورا نام) *',
        clauses: [
          ['شق 1 — لازمی FSSAI تعمیل', 'درست FSSAI لائسنس نمبر اور سرٹیفکیٹ کی تصویر اپلوڈ کرنا لازمی ہے اور مالک کے آڈٹ کے لیے دستیاب رہے گی۔'],
          ['شق 2 — خودکار 50% ریفنڈ جرمانہ', 'تصویری ثبوت کے ساتھ ثابت شدہ نقائص پر سیٹلمنٹ لیجر سے خودکار 50% جرمانہ کٹے گا۔'],
          ['شق 3 — حرارت کی ضمانت', 'روزانہ لنچ کے لیے تھرمل بیگ اور آن ڈیمانڈ (≤ 3.5 کلومیٹر) آرڈرز پر فوڈ گریڈ فوائل ریپ لازم ہے۔'],
          ['شق 4 — ٹیمپر ایویڈنٹ سیل', 'رائیڈر کے حوالے کرنے سے پہلے ہر بیگ پر منفرد پروگی سیل کوڈ لگانا ضروری ہے۔'],
        ],
      },
      sat: {
        title: 'ᱥᱟᱱᱛᱟᱲᱤ — Progy Kitchen B2B Chuki ar FSSAI Niyom',
        agree: 'Proman akan bhul (kharap joma, chhiriyau, kom item, barti sunum) lagit 50% refund juryamana in manao-eta.',
        sig: 'Digital Dastakhat (Pura Nutum) *',
        clauses: [
          ['Dhara 1 — Jaruri FSSAI Niyom', 'Thik FSSAI license ID ar certificate photo upload do jaruri ge, ar Malik audit lagit khula tahena.'],
          ['Dhara 2 — 50% Juryamana', 'Photo proman te joma kharap, chhiriyau, kom item, ba barti sunum lenkhan 50% taka ledger khon katok’a.'],
          ['Dhara 3 — Lolorok’ Guarantee', 'Daily Lunch lagit thermal bag ar On-Demand (≤ 3.5 km) order re food-grade foil wrap jaruri ge.'],
          ['Dhara 4 — Tamper-Seal Rakhya', 'Rider thec em lahare joto bag re Progy seal code lagao jaruri ge.'],
        ],
      },
    },
    delivery: {
      en: {
        title: 'Progy Delivery Partner Physical Handling Protocol',
        agree: 'I confirm I will follow upright transit, liquid-lid & tamper-seal checks, foil-wrap/thermal verification, and smooth braking.',
        sig: 'Digital Signature (Full Name) *',
        clauses: [
          ['Checkpoint 1 — Upright Transit', 'Keep containers flat and level inside the carrier; never tilt liquid curries.'],
          ['Checkpoint 2 — Liquid & Seal Check', 'Inspect tamper-evident seals and liquid lids intact before departure.'],
          ['Checkpoint 3 — Heat Mode Verification', 'Confirm foil wrapping on On-Demand (≤ 3.5 km) or thermal bag on Scheduled Lunches.'],
          ['Checkpoint 4 — Safe Braking', 'Brake smoothly over bumps and turns to prevent spills.'],
        ],
      },
      or: {
        title: 'ପ୍ରୋଗି ଡେଲିଭରି ପାର୍ଟନର ଖାଦ୍ୟ ସୁରକ୍ଷା ପ୍ରୋଟୋକଲ୍',
        agree: 'ମୁଁ ଖାଦ୍ୟ ନ ପଡ଼ିବା, ସିଧା ରଖିବା, ଫଏଲ୍ ରାପ୍ ଏବଂ ଥର୍ମାଲ୍ ବ୍ୟାଗ୍ ନିୟମ ମାନିବି ବୋଲି ନିଶ୍ଚିତ କରୁଛି।',
        sig: 'ଡିଜିଟାଲ୍ ଦସ୍ତଖତ (ପୂର୍ଣ୍ଣ ନାମ) *',
        clauses: [
          ['ଚେକପଏଣ୍ଟ ୧ — ସିଧା ପରିବହନ', 'ବ୍ୟାଗ୍ ଭିତରେ ଡବାଗୁଡ଼ିକୁ ସିଧା ରଖନ୍ତୁ; ତରଳ ତରକାରୀକୁ ଢାଳନ୍ତୁ ନାହିଁ।'],
          ['ଚେକପଏଣ୍ଟ ୨ — ଢାଙ୍କୁଣି ଓ ସିଲ୍ ଯାଞ୍ଚ', 'ବାହାରିବା ପୂର୍ବରୁ ଟ୍ୟାମ୍ପର-ସିଲ୍ ଏବଂ ଢାଙ୍କୁଣି ଠିକ୍ ଅଛି କି ନାହିଁ ଯାଞ୍ଚ କରନ୍ତୁ।'],
          ['ଚେକପଏଣ୍ଟ ୩ — ଉତ୍ତାପ ମୋଡ୍ ଯାଞ୍ଚ', 'ଅନ୍-ଡିମାଣ୍ଡ (≤ ୩.୫ କିମି) ଅର୍ଡରରେ ଫଏଲ୍ ରାପ୍ ଏବଂ ମଧ୍ୟାହ୍ନ ଭୋଜନରେ ଥର୍ମାଲ୍ ବ୍ୟାଗ୍ ନିଶ୍ଚିତ କରନ୍ତୁ।'],
          ['ଚେକପଏଣ୍ଟ ୪ — ସୁରକ୍ଷିତ ବ୍ରେକିଂ', 'ଖାଦ୍ୟ ନ ପଡ଼ିବା ପାଇଁ ହମ୍ପ୍ ଏବଂ ମୋଡ଼ରେ ଧୀରେ ବ୍ରେକ୍ ଲଗାନ୍ତୁ।'],
        ],
      },
      hi: {
        title: 'प्रोगी डिलीवरी पार्टनर भौतिक हैंडलिंग प्रोटोकॉल',
        agree: 'मैं सीधा परिवहन, टैम्पर-सील जांच, फॉयल रैप/थर्मल बैग और सुरक्षित ब्रेकिंग के सभी नियमों का पालन करूँगा/करूँगी।',
        sig: 'डिजिटल हस्ताक्षर (पूरा नाम) *',
        clauses: [
          ['चेकपॉइंट 1 — सीधा परिवहन', 'डिब्बों को बैग में सीधा और समतल रखें; तरल करी को कभी न झुकाएं।'],
          ['चेकपॉइंट 2 — ढक्कन और सील जांच', 'निकलने से पहले टैम्पर-सील और ढक्कन सुरक्षित जांचें।'],
          ['चेकपॉइंट 3 — हीट मोड सत्यापन', 'ऑन-डिमांड (≤ 3.5 किमी) पर फॉयल रैप और लंच पर थर्मल बैग सुनिश्चित करें।'],
          ['चेकपॉइंट 4 — सुरक्षित ब्रेकिंग', 'स्पीड ब्रेकर पर धीरे ब्रेक लगाएं ताकि खाना न छलके।'],
        ],
      },
      te: {
        title: 'ప్రోగీ డెలివరీ పార్ట్‌నర్ ఫిజికల్ హ్యాండ్లింగ్ ప్రోటోకాల్',
        agree: 'ఆహారం ఒలికిపోకుండా నివారించడం, నిలువు రవాణా, ఫాయిల్ ర్యాప్ & థర్మల్ బ్యాగ్ నియమాలన్నీ పాటిస్తానని నిర్ధారిస్తున్నాను.',
        sig: 'డిజిటల్ సంతకం (పూర్తి పేరు) *',
        clauses: [
          ['చెక్‌పాయింట్ 1 — నిలువు రవాణా', 'కంటైనర్లను బ్యాగ్ లోపల నిటారుగా ఉంచండి; లిక్విడ్ కూరలను వంచవద్దు.'],
          ['చెక్‌పాయింట్ 2 — మూత & సీల్ తనిఖీ', 'బయలుదేరే ముందు ట్యాంపర్ సీల్ & మూతలు సురక్షితంగా ఉన్నాయని నిర్ధారించండి.'],
          ['చెక్‌పాయింట్ 3 — హీట్ మోడ్ తనిఖీ', 'ఆన్-డిమాండ్ (≤ 3.5 కి.మీ) కు ఫాయిల్ ర్యాప్, డైలీ లంచ్‌కు థర్మల్ బ్యాగ్ తనిఖీ చేయండి.'],
          ['చెక్‌పాయింట్ 4 — సురక్షిత బ్రేకింగ్', 'స్పీడ్ బ్రేకర్ల వద్ద నెమ్మదిగా బ్రేక్ వేయండి.'],
        ],
      },
      bn: {
        title: 'প্রোগি ডেলিভারি পার্টনার ফিজিক্যাল হ্যান্ডলিং প্রোটোকল',
        agree: 'আমি খাবার পড়া রোধ, সোজা পরিবহন, ফয়েল র‍্যাপ ও থার্মাল ব্যাগের সব নিয়ম মেনে চলব বলে নিশ্চিত করছি।',
        sig: 'ডিজিটাল স্বাক্ষর (পূর্ণ নাম) *',
        clauses: [
          ['চেকপয়েন্ট ১ — সোজা পরিবহন', 'ব্যাগের ভেতরে পাত্রগুলো সমান ও সোজা রাখুন।'],
          ['চেকপয়েন্ট ২ — ঢাকনা ও সিল পরীক্ষা', 'রওনা হওয়ার আগে ট্যাম্পার সিল ও ঢাকনা অক্ষত আছে কিনা দেখুন।'],
          ['চেকপয়েন্ট ৩ — তাপ মোড যাচাই', 'অন-ডিমান্ড (≤ ৩.৫ কিমি) অর্ডারে ফয়েল র‍্যাপ এবং লাঞ্চে থার্মাল ব্যাগ নিশ্চিত করুন।'],
          ['চেকপয়েন্ট ৪ — নিরাপদ ব্রেকিং', 'বাম্প ও বাঁকে ধীরে ব্রেক করুন যাতে খাবার না পড়ে।'],
        ],
      },
      sbp: {
        title: 'ପ୍ରୋଗି ଡେଲିଭରି ପାର୍ଟନର ଖାନା ସୁରକ୍ଷା ନିୟମ୍ (ସମ୍ବଲପୁରୀ)',
        agree: 'ମୁଇଁ ଖାନା ନାଇ ପଡ଼୍‌ବାର୍, ସିଧା ରଖବାର୍, ଫଏଲ୍ ରାପ୍ ଆରୁ ଥର୍ମାଲ୍ ବ୍ୟାଗ୍ ନିୟମ୍ ମାନ୍‌ମି ବୋଲି ପକ୍କା କରୁଛେଁ।',
        sig: 'ଡିଜିଟାଲ୍ ଦସ୍ତଖତ (ପୁରା ନାଁ) *',
        clauses: [
          ['ଚେକପଏଣ୍ଟ ୧ — ସିଧା ନେବା', 'ବ୍ୟାଗ୍ ଭିତ୍‌ରେ ଡବାକେ ସିଧା ରଖୁନ୍; ଝୋଲ୍ ତୁନ୍‌କେ ତେର୍‌ଛା ନାଇ କର୍‌ବେ।'],
          ['ଚେକପଏଣ୍ଟ ୨ — ଢାଙ୍କୁଣି ଆରୁ ସିଲ୍ ଦେଖବା', 'ବାହାର୍‌ବାର୍ ଆଗ୍‌ରୁ ଟ୍ୟାମ୍ପର-ସିଲ୍ ଆରୁ ଢାଙ୍କୁଣି ଯାଞ୍ଚ୍ କରୁନ୍।'],
          ['ଚେକପଏଣ୍ଟ ୩ — ଗରମ୍ ମୋଡ୍ ଦେଖବା', 'ଅନ୍-ଡିମାଣ୍ଡ (≤ ୩.୫ କିମି) ଅର୍ଡର୍‌ନେ ଫଏଲ୍ ରାପ୍ ଆରୁ ଡେଲି ଲଞ୍ଚ୍‌ନେ ଥର୍ମାଲ୍ ବ୍ୟାଗ୍ ଦେଖୁନ୍।'],
          ['ଚେକପଏଣ୍ଟ ୪ — ଠିକ୍ ବ୍ରେକ୍ ମାର୍‌ବା', 'ହମ୍ପ୍‌ନେ ଧୀରେ ବ୍ରେକ୍ ମାରୁନ୍ ଯେନ୍ତା ଖାନା ନାଇ ଛିଟ୍‌କୁ।'],
        ],
      },
      ur: {
        title: 'پروگی ڈیلیوری پارٹنر فزیکل ہینڈلنگ پروٹوکول',
        agree: 'میں کھانا نہ گرنے، سیدھا رکھنے، فوائل ریپ اور تھرمل بیگ کے تمام اصولوں پر عمل کروں گا/گی۔',
        sig: 'ڈیجیٹل دستخط (پورا نام) *',
        clauses: [
          ['چیک پوائنٹ 1 — سیدھا نقل و حمل', 'ڈبوں کو بیگ میں سیدھا رکھیں؛ سالن کو کبھی نہ جھکائیں۔'],
          ['چیک پوائنٹ 2 — ڈھکن اور سیل جانچ', 'روانہ ہونے سے پہلے ٹیمپر سیل اور ڈھکن محفوظ چیک کریں۔'],
          ['چیک پوائنٹ 3 — ہیٹ موڈ تصدیق', 'آن ڈیمانڈ پر فوائل ریپ اور لنچ پر تھرمل بیگ چیک کریں۔'],
          ['چیک پوائنٹ 4 — محفوظ بریکنگ', 'اسپیڈ بریکر پر آہستہ بریک لگائیں تاکہ کھانا نہ گرے۔'],
        ],
      },
      sat: {
        title: 'ᱥᱟᱱᱛᱟᱲᱤ — Progy Delivery Physical Handling Protocol',
        agree: 'In sure-eta je in chhiriyau ban hoi, sojhe idi, foil wrap ar thermal bag joto checkpoint in manao-eta.',
        sig: 'Digital Dastakhat (Pura Nutum) *',
        clauses: [
          ['Checkpoint 1 — Sojhe Idi', 'Container ko bag bhitar sojhe doho me; ras/jhol utu alo bankao me.'],
          ['Checkpoint 2 — Seal ar Dhakna Nel', 'Chakhao lahare tamper seal ar dhakna thik mena’a se ban nel me.'],
          ['Checkpoint 3 — Heat Mode Nel', 'On-Demand (≤ 3.5 km) re foil wrap ar Daily Lunch re thermal bag check me.'],
          ['Checkpoint 4 — Safe Braking', 'Bump ar ghurao thec bai-bai te brake lagao me.'],
        ],
      },
    },
  };

  const KITCHEN_CLAUSES = MULTILINGUAL_CONTRACTS.kitchen.en.clauses;
  const DELIVERY_CLAUSES = MULTILINGUAL_CONTRACTS.delivery.en.clauses;

  function activeBrandLogo() {
    const c = (typeof data !== 'undefined' && data && data.appConfig) ? data.appConfig : {};
    if (c.logoDataUrl && /^data:image\/(png|jpeg|jpg|webp);base64,/i.test(c.logoDataUrl)) return c.logoDataUrl;
    if (c.logoUrl && /^https:\/\//i.test(c.logoUrl)) return c.logoUrl;
    return './assets/logo.jpg';
  }

  function progyEmblemHtml(isSmall = false) {
    const bName = (typeof data !== 'undefined' && data && data.appConfig && data.appConfig.brandName) ? data.appConfig.brandName : 'Progy';
    return `
      <div class="progy-orbit-emblem ${isSmall ? 'sm' : ''}">
        <div class="aura"></div>
        <svg class="orbit-svg" viewBox="0 0 100 100" aria-hidden="true">
          <g class="progy-orbit-ring">
            <circle cx="50" cy="50" r="44" fill="none" stroke="#047857" stroke-width="2.4" stroke-dasharray="10 12" stroke-linecap="round" opacity="0.9" />
            <circle cx="94" cy="50" r="3.6" fill="#10B981" />
          </g>
          <g class="progy-orbit-ring-rev">
            <circle cx="50" cy="50" r="36" fill="none" stroke="#090D0B" stroke-width="1.6" stroke-dasharray="16 20" stroke-linecap="round" opacity="0.55" />
          </g>
          <path class="progy-steam-wisp" d="M38 22 C35 16, 41 12, 38 6" fill="none" stroke="#10B981" stroke-width="2.1" stroke-linecap="round" />
          <path class="progy-steam-wisp" d="M50 20 C47 14, 53 10, 50 4" fill="none" stroke="#059669" stroke-width="2.1" stroke-linecap="round" />
          <path class="progy-steam-wisp" d="M62 22 C59 16, 65 12, 62 6" fill="none" stroke="#34D399" stroke-width="2.1" stroke-linecap="round" />
        </svg>
        <img src="${esc(activeBrandLogo())}" alt="${esc(bName)} logo" />
      </div>
    `;
  }

  function renderMultilingualContractBox(type, toneClass = 'crimson') {
    const langMeta = ODISHA_LANGS.find((l) => l.code === ui.contractLang) || ODISHA_LANGS[0];
    const doc = MULTILINGUAL_CONTRACTS[type][langMeta.code] || MULTILINGUAL_CONTRACTS[type].en;
    return `
      <div class="stack contract-lang-wrap">
        <div class="progy-thermal-ribbon"></div>
        <div class="row-between">
          <strong class="small" style="color:var(--saffron-dark);">🌐 Read in Odisha Language (${ODISHA_LANGS.length} languages)</strong>
          <span class="chip-badge ${type === 'kitchen' ? 'badge-crimson' : 'badge-emerald'}">${type === 'kitchen' ? '50% Penalty Clause' : 'Handling Protocol'}</span>
        </div>
        <div class="contract-lang-bar">
          ${ODISHA_LANGS.map((l) => `<button type="button" class="contract-lang-chip ${l.code === langMeta.code ? 'active' : ''} lang-${l.code}" data-act="set-contract-lang" data-lang="${l.code}">${esc(l.short)}</button>`).join('')}
        </div>
        <div class="callout ${toneClass} stack contract-body-anim lang-${langMeta.code}" dir="${langMeta.dir}">
          <strong>${esc(doc.title)}</strong>
          ${doc.clauses.map(([h, b]) => `<div><strong>${esc(h)}</strong><div class="small">${esc(b)}</div></div>`).join('')}
        </div>
      </div>
    `;
  }

  const S = window.ProgySettingsStore;
  const BROWSE_FILTERS = ['All', 'Favorites', 'Veg', 'Non-Veg', 'Vegan', 'Jain / No Onion-Garlic', 'Under 25 min', 'Top Rated', 'Daily Tiffin', 'Biryani', 'North Indian', 'South Indian', 'Healthy Bowls', 'Fresh Vegetables'];
  const PAYMENT_METHODS = [
    { id: 'PhonePe UPI', label: 'PhonePe', icon: '🟣', type: 'UPI' },
    { id: 'Google Pay UPI', label: 'Google Pay', icon: '🔵', type: 'UPI' },
    { id: 'Paytm UPI', label: 'Paytm', icon: '💠', type: 'UPI' },
    { id: 'Card', label: 'Card', icon: '💳', type: 'CARD' },
    { id: 'Cash on Delivery', label: 'Cash on Delivery', icon: '💵', type: 'COD' },
  ];
  const PROMO_CODES = {
    PROGY50: { code: 'PROGY50', label: '₹50 off orders ₹199+', minSubtotal: 199, flat: 50 },
    FIRSTFREE: { code: 'FIRSTFREE', label: 'Free delivery on any order', minSubtotal: 0, freeDelivery: true },
    ODISHA10: { code: 'ODISHA10', label: '10% off (up to ₹80)', minSubtotal: 120, pct: 0.1, maxOff: 80 },
  };
  const SCHEDULE_SLOTS = [
    'Today, 12:30 PM – 1:15 PM',
    'Today, 1:30 PM – 2:15 PM',
    'Today, 7:30 PM – 8:30 PM',
    'Tomorrow, 12:30 PM – 1:15 PM',
  ];
  const SERVING_SIZES = [
    { id: 'Solo', mult: 1, label: 'Solo (1x)' },
    { id: 'Share', mult: 1.85, label: 'Share (2x • Save 7%)' },
    { id: 'Family', mult: 3.4, label: 'Family (4x • Save 15%)' },
  ];
  const SIDES_ADDONS = [
    { id: 'side_raita', name: 'Boondi & Mint Raita', desc: 'Chilled spiced curd cup with roasted cumin & fresh mint.', price: 45, isVeg: true, isVegan: false, isJain: true, category: 'Dips & Raita' },
    { id: 'side_chutney', name: 'Kacha Mango & Mint Chutney', desc: 'Stone-ground zero-oil dip ideal for biryani & tiffin.', price: 30, isVeg: true, isVegan: true, isJain: true, category: 'Chutneys' },
    { id: 'side_salad', name: 'Crisp Kachumber Farm Salad', desc: 'Cucumber, tomato, carrot & lemon toss from Khordha farms.', price: 55, isVeg: true, isVegan: true, isJain: true, category: 'Fresh Vegetables' },
    { id: 'side_sabzi', name: 'Seasonal Stir-Fry Greens', desc: 'Lightly tossed palak, beans & baby carrots with jeera.', price: 75, isVeg: true, isVegan: true, isJain: true, category: 'Vegetables' },
    { id: 'side_chaas', name: 'Masala Smoked Chaas', desc: 'Cooling buttermilk infused with curry leaves & ginger.', price: 40, isVeg: true, isVegan: false, isJain: true, category: 'Drinks' },
    { id: 'side_nimbu', name: 'Fresh Pudina Nimbu Pani', desc: 'House lemon cooler with crushed mint & black salt.', price: 35, isVeg: true, isVegan: true, isJain: true, category: 'Drinks' },
  ];
  const RATING_TAGS = ['Great Taste', 'Hot & Fresh', 'Intact Packaging', 'Fast Speed', 'Generous Portion'];
  const DISPUTE_REASONS = [
    'Spilled Food',
    'Missing Items',
    'Damaged Packaging',
    'Spoilage / Poor Preparation',
    'Excessive Oiliness',
  ];

  const DAILY_TEMPLATES = [
    { id: 'tpl_home_tiffin', title: 'Everyday Home Tiffin', price: 120, kitchenId: 'kit_ghar', kitchenName: 'Ghar Ka Tiffin', sub: 'Seasonal sabzi, dal tadka, 4 phulkas, jeera rice & salad', cal: '580 kcal' },
    { id: 'tpl_protein_bowl', title: 'High-Protein Office Bowl', price: 180, kitchenId: 'kit_ghar', kitchenName: 'Ghar Ka Tiffin', sub: 'Grilled paneer/soya tikki, quinoa pulao, sprouts chaat & curd', cal: '640 kcal • 34g protein' },
    { id: 'tpl_south_breakfast', title: 'South Indian Breakfast Box', price: 90, kitchenId: 'kit_dakshin', kitchenName: 'Dakshin Spice Kitchen', sub: 'Soft idlis, crisp medu vada, drumstick sambar & coconut chutney', cal: '440 kcal' },
  ];

  const PRODUCE_BUNDLES = [
    { id: 'veg_daily', name: 'Daily Essential Veg Basket', weight: '3.5 kg', price: 199, farm: 'Khordha Green Co-op', note: 'Harvested 5:00 AM • Direct farm gate', items: 'Tomatoes, Spinach, Carrots, Brinjal, Okra, Coriander' },
    { id: 'veg_greens', name: 'Leafy Greens & Herbs Crate', weight: '1.4 kg', price: 149, farm: 'Puri Hydro Farms', note: 'Pesticide-free lab lot • Rinse-ready', items: 'Palak, Mint, Curry Leaves, Methi, Coriander, Spring Onion' },
    { id: 'veg_family', name: 'Weekly Family Kitchen Box', weight: '6.5 kg', price: 349, farm: 'Cuttack Riverbelt Growers', note: 'Zero cold-storage • QR farm tag', items: 'Onions, Potatoes, Gourds, Cauliflower, Capsicum, Lemon' },
  ];

  const STATUS_STEPS = [
    { key: 'PLACED', label: 'Placed', idx: 0 },
    { key: 'ACCEPTED', label: 'Accepted', idx: 1 },
    { key: 'PREPARING', label: 'Preparing', idx: 2 },
    { key: 'QUALITY_CHECKED', label: 'Seal Check', idx: 3 },
    { key: 'READY_FOR_PICKUP', label: 'Seal Check', idx: 3 },
    { key: 'PICKED_UP', label: 'Picked Up', idx: 4 },
    { key: 'DELIVERED', label: 'Delivered', idx: 5 },
  ];

  const esc = (s) =>
    String(s ?? '').replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));

  const statusMeta = (key) => STATUS_STEPS.find((s) => s.key === key) || STATUS_STEPS[0];
  const nowStr = () => new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
  const dateStr = () => new Date().toLocaleString([], { day: '2-digit', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit' });

  function createInitialState() {
    const addresses = [
      { id: 'addr_home', label: 'Home', street: 'Plot 14, Sample Colony', landmark: 'Near Park', area: 'Saheed Nagar', pinCode: '751001' },
      { id: 'addr_office', label: 'School/Office', street: 'Block B, Main Road', landmark: 'Opposite Library', area: 'Jaydev Vihar', pinCode: '751002' },
    ];
    const fmtAddr = (a) => [a.street, a.landmark, a.area].filter(Boolean).join(', ') + ' - ' + a.pinCode;
    return {
      customerProfile: { name: '', brandName: '', email: '', phone: '', isGuest: false },
      ownerProfile: { name: 'Progy Admin', brandName: 'Progy Odisha HQ', email: '', phone: '' },
      activeKitchenId: 'kit_royal',
      activePartnerId: 'dp_aarav',
      addresses,
      branches: [
        { id: 'br_bbsr_central', name: 'Bhubaneswar Central', code: 'BBSR-C', area: 'Saheed Nagar', city: 'Bhubaneswar', pinCode: '751007', phone: '98000-10001', manager: 'Anirudh Patnaik', openHours: '7:00 AM – 10:30 PM', active: true },
        { id: 'br_bbsr_patia', name: 'Patia Tech Hub', code: 'BBSR-P', area: 'Patia / KIIT', city: 'Bhubaneswar', pinCode: '751024', phone: '98000-10002', manager: 'Smita Sahoo', openHours: '8:00 AM – 11:00 PM', active: true },
        { id: 'br_ctc_main', name: 'Cuttack Badambadi', code: 'CTC-M', area: 'Badambadi', city: 'Cuttack', pinCode: '753012', phone: '98000-10003', manager: 'Bikash Mohanty', openHours: '7:30 AM – 10:00 PM', active: true },
      ],
      appConfig: {
        brandName: 'Progy',
        logoUrl: '',
        logoDataUrl: '',
        merchantUpiId: '',
        merchantPayeeName: '',
        upiEnabled: true,
        cardEnabled: true,
        codEnabled: true,
        paymentGatewayNote: '',
        announcementBanner: '🎉 Use code PROGY50 for ₹50 off ₹199+ • Live thermal tracking active across Odisha!',
        deliveryFee: 29,
        packagingFee: 10,
        freeDeliveryThreshold: 499,
        gstPercent: 5,
        onDemandMaxKm: 3.5,
        supportEmail: SUPPORT_EMAIL,
        supportPhone: '+91-674-555-0192',
        refundPolicyText: REFUND_RULE,
      },
      favorites: ['m_gt_1', 'm_rb_2'],
      loyaltyCredits: 40,
      referralCode: 'PROGY-OD-2026',
      kitchens: [
        {
          id: 'kit_royal',
          branchId: 'br_bbsr_central',
          name: 'Royal Handi Biryani',
          ownerName: 'Farhan Qureshi',
          phoneOrId: '+91 98000 11223',
          hygieneId: 'FSSAI-OD-2026-88412',
          pickupAddress: 'Unit 7, Spice Plaza, Bapuji Nagar, 751009',
          specialty: 'Biryani • North Indian',
          rating: 4.8,
          ratingCount: 128,
          eta: 28,
          busyMode: false,
          prepDelayMin: 0,
          onboarded: true,
          contractSigned: true,
          signedAt: '18 Dec 2026, 10:15 AM',
          signature: 'Farhan Qureshi',
          img: './assets/biryani.jpg',
          tags: ['Biryani', 'North Indian', 'Top Rated', 'Fast Delivery'],
          menuItems: [
            { id: 'm_rb_1', name: 'Nizami Chicken Dum Biryani', desc: 'Slow-cooked aged basmati layered with saffron, mint & spiced chicken. Served with raita & salan.', price: 280, isVeg: false, isVegan: false, isJain: false, prepMin: 26, available: true, dailySpecial: true, stockCount: 18, category: 'Biryani', options: ['Regular Handi', 'Mild Spice', 'Extra Masala'], batchTrace: { kitchenPrepTime: '12:10 PM Today', chefName: 'Chef Imran Ali', sourcedFrom: 'Farm Poultry #FP-21 • Local Mill Basmati', tempCheck: '74°C (Passed)', fssaiBatchId: 'NV-B-20261222-04', sealLog: 'Dual tamper collar' } },
            { id: 'm_rb_2', name: 'Subz Saffron Paneer Handi Biryani', desc: 'Grilled malai paneer & seasonal veggies dum-sealed under crisp dough crust.', price: 240, isVeg: true, isVegan: false, isJain: true, prepMin: 22, available: true, dailySpecial: false, stockCount: 22, category: 'Biryani', options: ['Regular Handi', 'No Onion/Garlic', 'Extra Raita'], batchTrace: { kitchenPrepTime: '12:22 PM Today', chefName: 'Chef Meera Nair', sourcedFrom: 'Kalinga Dairy #KD-09 • Khordha Veggies', tempCheck: '72°C (Passed)', fssaiBatchId: 'NV-B-20261222-07', sealLog: 'Foil + NV security tape' } },
            { id: 'm_rb_3', name: 'Smoky Dal Makhani & Garlic Naan', desc: '18-hour simmered black lentils with cultured butter & 2 tandoori garlic naans.', price: 210, isVeg: true, isVegan: false, isJain: false, prepMin: 20, available: true, dailySpecial: false, stockCount: 15, category: 'North Indian', options: ['2 Garlic Naan', '2 Butter Roti', 'With Jeera Rice'], batchTrace: { kitchenPrepTime: '11:55 AM Today', chefName: 'Chef Imran Ali', sourcedFrom: 'Organic Urad #OU-14 • A2 Butter', tempCheck: '76°C (Passed)', fssaiBatchId: 'NV-B-20261222-02', sealLog: 'Locked tub + NV seal' } },
          ],
        },
        {
          id: 'kit_ghar',
          branchId: 'br_bbsr_central',
          name: 'Ghar Ka Tiffin',
          ownerName: 'Sunita Mohanty',
          phoneOrId: '+91 98000 44556',
          hygieneId: 'FSSAI-OD-2026-66201',
          pickupAddress: 'House 22, Lane 3, Saheed Nagar, 751007',
          specialty: 'Daily Tiffin • Healthy Bowls • Pure Veg',
          rating: 4.9,
          ratingCount: 214,
          eta: 22,
          busyMode: false,
          prepDelayMin: 0,
          onboarded: true,
          contractSigned: true,
          signedAt: '14 Dec 2026, 09:40 AM',
          signature: 'Sunita Mohanty',
          img: './assets/tiffin.jpg',
          tags: ['Daily Tiffin', 'Healthy Bowls', 'Pure Veg', 'Top Rated', 'Fast Delivery'],
          menuItems: [
            { id: 'm_gt_1', name: 'Everyday Home Veg Thali', desc: 'Dal tadka, paneer matar, dry sabzi, 4 phulkas, jeera rice & fresh salad.', price: 150, isVeg: true, isVegan: false, isJain: true, prepMin: 18, available: true, dailySpecial: true, stockCount: 30, category: 'Daily Tiffin', options: ['4 Phulkas', 'Light Rice Only', 'No Onion/Garlic'], batchTrace: { kitchenPrepTime: '11:40 AM Today', chefName: 'Chef Sunita Mohanty', sourcedFrom: 'Khordha Green Co-op • Chakki Wheat #CW-11', tempCheck: '69°C (Passed)', fssaiBatchId: 'NV-G-20261222-11', sealLog: 'Band-sealed steel latch' } },
            { id: 'm_gt_2', name: 'High-Protein Quinoa Paneer Bowl', desc: 'Herbed grilled paneer, roasted chickpeas, quinoa-moong pulao & curd.', price: 195, isVeg: true, isVegan: true, isJain: true, prepMin: 16, available: true, dailySpecial: false, stockCount: 16, category: 'Healthy Bowls', options: ['Classic Curd', 'Plant Curd (Vegan)', 'Extra Sprouts'], batchTrace: { kitchenPrepTime: '12:05 PM Today', chefName: 'Chef Ritu Das', sourcedFrom: 'Puri Hydro Farms • Quinoa #QN-03', tempCheck: 'Cold cup 6°C / Bowl 65°C', fssaiBatchId: 'NV-G-20261222-15', sealLog: 'Crimped tamper ring' } },
            { id: 'm_gt_3', name: 'Rajma Chawal Comfort Box', desc: 'Jammu red kidney beans cooked gently over aromatic basmati rice.', price: 135, isVeg: true, isVegan: true, isJain: false, prepMin: 15, available: true, dailySpecial: false, stockCount: 20, category: 'North Indian', options: ['Regular Bowl', 'Add Raita', 'Extra Pickle'], batchTrace: { kitchenPrepTime: '11:30 AM Today', chefName: 'Chef Sunita Mohanty', sourcedFrom: 'Hill Harvest Rajma #HH-08', tempCheck: '71°C (Passed)', fssaiBatchId: 'NV-G-20261222-09', sealLog: 'Paper tamper bridge seal' } },
          ],
        },
        {
          id: 'kit_dakshin',
          branchId: 'br_bbsr_patia',
          name: 'Dakshin Spice Kitchen',
          ownerName: 'Karthik Iyer',
          phoneOrId: '+91 98000 77889',
          hygieneId: 'FSSAI-OD-2026-99104',
          pickupAddress: '112 Temple Road, Patia, 751024',
          specialty: 'South Indian • Pure Veg',
          rating: 4.6,
          ratingCount: 41,
          eta: 24,
          busyMode: false,
          prepDelayMin: 0,
          onboarded: false,
          contractSigned: false,
          signedAt: null,
          signature: null,
          img: './assets/tiffin.jpg',
          tags: ['South Indian', 'Pure Veg'],
          menuItems: [
            { id: 'm_dk_1', name: 'Ghee Podi Idli & Sambar Box', desc: '4 fluffy fermented idlis tossed in house podi & ghee with sambar & chutney.', price: 110, isVeg: true, isVegan: true, isJain: true, prepMin: 14, available: true, dailySpecial: true, stockCount: 25, category: 'South Indian', options: ['Regular', 'No Ghee (Vegan)', 'Extra Chutney'], batchTrace: { kitchenPrepTime: '08:15 AM Today', chefName: 'Chef Karthik Iyer', sourcedFrom: 'Ponni Rice #PR-12', tempCheck: 'Pending Contract', fssaiBatchId: 'NV-D-DRAFT-01', sealLog: 'Awaiting onboarding' } },
          ],
        },
      ],
      deliveryPartners: [
        { id: 'dp_aarav', fullName: 'Aarav Verma', phoneOrId: '+91 97000 33445', vehicleType: 'Bike', licenseOrId: 'DL-OD-2026-8412', serviceArea: 'Saheed Nagar & Central', onboarded: true, contractSigned: true, signedAt: '15 Dec 2026, 08:20 AM', signature: 'Aarav Verma', completedDeliveries: 14, earnings: 1890, onTimeStreak: 9 },
      ],
      subscriptions: [
        { id: 'sub_101', planName: 'Everyday Home Tiffin', price: 120, mealType: 'Lunch', daysPerWeek: 5, durationLabel: '14-day', timeSlot: '12:30 PM – 1:15 PM', kitchenId: 'kit_ghar', kitchenName: 'Ghar Ka Tiffin', deliveryAddress: fmtAddr(addresses[0]), status: 'Active', upcomingDates: ['Wed, 23 Dec', 'Thu, 24 Dec', 'Fri, 25 Dec', 'Mon, 28 Dec', 'Tue, 29 Dec'] },
      ],
      orders: [
        {
          id: 'ORD-8401', branchId: 'br_bbsr_central', kitchenId: 'kit_royal', kitchenName: 'Royal Handi Biryani',
          items: [{ name: 'Nizami Chicken Dum Biryani', qty: 1, price: 280, opt: 'Regular Handi', isVeg: false }, { name: 'Smoky Dal Makhani & Garlic Naan', qty: 1, price: 210, opt: '2 Garlic Naan', isVeg: true }],
          subtotal: 490, packagingFee: 10, deliveryFee: 29, discount: 0, gst: 25, total: 554, orderType: 'INSTANT', scheduledSlot: '', fulfillmentMode: 'DELIVERY',
          customerName: 'Guest Customer', customerPhone: '', maskedPhone: '+91-80-6192-4801', paymentMethod: 'PhonePe UPI',
          pickupAddress: 'Unit 7, Spice Plaza, Bapuji Nagar, 751009', dropOffAddress: fmtAddr(addresses[0]),
          status: 'PREPARING', sealVerified: false, tamperSealCode: 'NV-4829', deliveryPartnerId: null, deliveryPartnerName: null, etaMinutes: 24,
          handoffPhoto: null, chatLog: [{ sender: 'Kitchen', text: 'Fresh batch started, tamper seal NV-4829 queued.', time: '12:15 PM' }],
          batchTrace: { kitchenPrepTime: '12:18 PM Today', chefName: 'Chef Imran Ali', sourcedFrom: 'Farm Poultry #FP-21 • Local Mill Basmati', tempCheck: '74°C • Active dum-cook', fssaiBatchId: 'NV-B-20261222-04', sealLog: 'Seal NV-4829 assigned' },
          createdAt: 'Today, 12:14 PM', rating: null, ratingTags: [], hasTrustBadge: false,
        },
        {
          id: 'ORD-8392', branchId: 'br_bbsr_central', kitchenId: 'kit_ghar', kitchenName: 'Ghar Ka Tiffin',
          items: [{ name: 'Everyday Home Veg Thali', qty: 2, price: 150, opt: '4 Phulkas', isVeg: true }],
          subtotal: 300, packagingFee: 10, deliveryFee: 29, discount: 0, gst: 15, total: 354, orderType: 'DAILY_MEAL', scheduledSlot: '12:30 PM – 1:15 PM', fulfillmentMode: 'DELIVERY',
          customerName: 'Guest Customer', customerPhone: '', maskedPhone: '+91-80-6192-3712', paymentMethod: 'Google Pay UPI',
          pickupAddress: 'House 22, Lane 3, Saheed Nagar, 751007', dropOffAddress: fmtAddr(addresses[1]),
          status: 'DELIVERED', sealVerified: true, tamperSealCode: 'NV-3712', deliveryPartnerId: 'dp_aarav', deliveryPartnerName: 'Aarav Verma', etaMinutes: 0,
          handoffPhoto: null, chatLog: [],
          batchTrace: { kitchenPrepTime: '11:40 AM Yesterday', chefName: 'Chef Sunita Mohanty', sourcedFrom: 'Khordha Green Co-op', tempCheck: '69°C • Delivered hot', fssaiBatchId: 'NV-G-20261221-11', sealLog: 'Verified intact by Aarav Verma' },
          createdAt: 'Yesterday, 11:32 AM', rating: null, ratingTags: [], hasTrustBadge: false,
        },
      ],
      disputes: [],
      notifications: [
        { id: 'n_1', roleTarget: 'CUSTOMER', title: 'Order ORD-8401 is Being Prepared', message: 'Royal Handi Biryani started batch NV-B-20261222-04. Seal NV-4829 queued.', timestamp: '4m ago', read: false, type: 'ORDER' },
        { id: 'n_2', roleTarget: 'KITCHEN', title: 'Contract Verification Active', message: 'Royal Handi Biryani & Ghar Ka Tiffin are verified under the 50% penalty pledge.', timestamp: '2h ago', read: false, type: 'CONTRACT' },
        { id: 'n_3', roleTarget: 'ALL', title: 'Daily Meal Subscription Active', message: 'Everyday Home Tiffin (Lunch) scheduled for Wed, 23 Dec • 12:30 PM.', timestamp: '1d ago', read: true, type: 'DELIVERY' },
      ],
    };
  }

  function loadState() {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      return raw ? JSON.parse(raw) : createInitialState();
    } catch {
      return createInitialState();
    }
  }

  function loadAuthSession() {
    try {
      const raw = sessionStorage.getItem(AUTH_SESSION_KEY);
      return raw ? JSON.parse(raw) : null;
    } catch {
      return null;
    }
  }

  function saveAuthSession(session) {
    try {
      if (session) sessionStorage.setItem(AUTH_SESSION_KEY, JSON.stringify(session));
      else sessionStorage.removeItem(AUTH_SESSION_KEY);
    } catch {}
  }

  const PERMANENT_OWNER_EMAIL = 'ddeditsanime67@gmail.com';

  function isPermanentOwnerEmail(email) {
    return String(email || '').trim().toLowerCase() === PERMANENT_OWNER_EMAIL;
  }

  function isVerifiedOwner() {
    if (ui.ownerToken && ui.authSession?.role === 'OWNER') return true;
    const fbUser = typeof AuthService !== 'undefined' ? AuthService.getFirebaseAuth()?.currentUser : null;
    if (fbUser && fbUser.emailVerified && isPermanentOwnerEmail(fbUser.email)) return true;
    return false;
  }

  function currentUserEmail() {
    const fbUser = typeof AuthService !== 'undefined' ? AuthService.getFirebaseAuth()?.currentUser : null;
    return String(fbUser?.email || ui.authSession?.email || S.get().email || '').trim().toLowerCase();
  }

  function findTeamMemberByEmail(email) {
    const target = String(email || '').trim().toLowerCase();
    if (!target || !Array.isArray(data.teamMembers)) return null;
    return data.teamMembers.find((m) => String(m.email || '').trim().toLowerCase() === target) || null;
  }

  function isPromotedAdmin() {
    if (isVerifiedOwner()) return true;
    const me = findTeamMemberByEmail(currentUserEmail());
    return Boolean(me && !me.kicked && me.adminLevel === 'ADMIN');
  }

  function isCurrentUserKicked() {
    if (isVerifiedOwner()) return false;
    const me = findTeamMemberByEmail(currentUserEmail());
    return Boolean(me && me.kicked);
  }

  function clearAuthSessionOnly() {
    saveAuthSession(null);
    ui.ownerToken = null;
    ui.authSession = null;
    ui.auth = createFreshAuthState();
    ui.role = 'CUSTOMER';
    ui.showLoginGate = true;
    try { AuthService.fbSignOut(); } catch {}
  }

  function createFreshAuthState() {
    return {
      mode: 'LOGIN', // LOGIN | SIGNUP | FORGOT
      step: 1, // 1 = credentials/details, 2 = email OTP verification
      role: 'CUSTOMER', // CUSTOMER | KITCHEN | DELIVERY
      showPassword: false,
      showConfirmPassword: false,
      _pendingPassword: '', // Strictly in-memory only for the active OTP step; never stored.
      email: '',
      fullName: '',
      businessName: '',
      ownerName: '',
      contactEmail: '',
      phone: '',
      fssaiNumber: '',
      vehicleType: 'Bike',
      vehicleNumber: '',
      otpInput: '',
      otpToken: '',
      otpSending: false,
      otpVerifying: false,
      otpSent: false,
      otpVerified: false,
      otpResendSec: 0,
      submitting: false,
      showResendVerify: false,
      fssaiDoc: null, // { name, type, size, previewUrl }
      idDoc: null,
      errors: {},
      notice: null, // { kind: 'info'|'success'|'error', text }
    };
  }

  let otpTimerHandle = null;
  let pwResetTimerHandle = null;
  function startOtpCooldown(seconds = 60) {
    if (otpTimerHandle) clearInterval(otpTimerHandle);
    ui.auth.otpResendSec = seconds;
    otpTimerHandle = setInterval(() => {
      ui.auth.otpResendSec = Math.max(0, (ui.auth.otpResendSec || 0) - 1);
      const btn = document.getElementById('auth-send-otp-btn');
      if (btn) {
        btn.disabled = ui.auth.otpSending || ui.auth.otpResendSec > 0;
        btn.textContent = ui.auth.otpResendSec > 0
          ? `Resend OTP (${ui.auth.otpResendSec}s)`
          : (ui.auth.otpSent ? 'Resend 6-digit OTP' : 'Send 6-digit OTP');
      }
      if (ui.auth.otpResendSec <= 0) {
        clearInterval(otpTimerHandle);
        otpTimerHandle = null;
      }
    }, 1000);
  }

  let data = loadState();
  const initSettings = S.get();
  const restoredSession = loadAuthSession();
  const safeRestored = restoredSession?.role === 'OWNER' ? null : restoredSession;
  const ui = {
    role: safeRestored?.role || 'CUSTOMER',
    ownerToken: null, // Strictly in-memory only; never stored in localStorage or sessionStorage.
    authSession: safeRestored,
    showLoginGate: !safeRestored,
    auth: createFreshAuthState(),
    customerTab: 'BROWSE',
    kitchenTab: 'ACTIVE_ORDERS',
    deliveryTab: 'PICKUPS',
    ownerTab: 'OVERVIEW',
    selectedAddressId: data.addresses[0]?.id || '',
    filter: initSettings.defaultDietaryFilter || 'All',
    search: '',
    cart: [],
    paymentMethod: PAYMENT_METHODS[0].id,
    fulfillmentMode: 'DELIVERY', // DELIVERY | PICKUP
    scheduleMode: 'INSTANT', // INSTANT | SCHEDULED
    scheduledSlot: SCHEDULE_SLOTS[0],
    promoCode: '',
    appliedPromo: null,
    useCredits: false,
    trackedOrderId: data.orders[0]?.id || null,
    modal: null,
    drawerOpen: false,
    drawerErrors: {},
    drawerShowAllLangs: false,
    subConfig: { mealType: 'Lunch', duration: '14-day', slot: '12:30 PM – 1:15 PM' },
    newKitchenMode: false,
    newPartnerMode: false,
    deferredPrompt: null,
    contractLang: initSettings.language || 'en',
    hubContractType: 'kitchen',
    selectedServingSize: 'Solo',
    comboSideId: SIDES_ADDONS[0].id,
    comboDrinkId: SIDES_ADDONS[4].id,
    ratingTagsSelected: ['Great Taste', 'Intact Packaging'],
    handoffPendingPhoto: null,
    kitchenFssaiPhoto: null,
    deliveryIdPhoto: null,
    jobFssaiPhoto: null,
    jobContractPhoto: null,
    jobAppPhone: '',
    jobAppRole: 'KITCHEN',
    updateAvailable: null,
    updateDismissed: false,
    checkingUpdates: false,
    lastUpdateCheck: null,
    pendingLogoDataUrl: null,
    resetLogoRequested: false,
    prevTab: null,
    pwResetOpen: false,
    pwResetEmail: '',
    pwResetOtpToken: '',
    pwResetOtpSent: false,
    pwResetOtpSending: false,
    pwResetResendSec: 0,
    pwResetNotice: null,
    pwChangeNotice: null,
    showPwCur: false,
    showPwNew: false,
    showPwConf: false,
    showSettingsLangs: false,
    groupSplitCount: 2,
    kdsMode: false,
    isOnline: typeof navigator !== 'undefined' ? navigator.onLine !== false : true,
    editKitchenId: null,
    editMenuTarget: null,
    editBranchId: null,
  };

  function evaluatePasswordStrength(pw) {
    const val = String(pw || '');
    const checks = {
      length: val.length >= 8,
      upper: /[A-Z]/.test(val),
      lower: /[a-z]/.test(val),
      digit: /\d/.test(val),
      special: /[^A-Za-z0-9]/.test(val),
    };
    const score = Object.values(checks).filter(Boolean).length;
    const label = score <= 1 ? 'Weak' : score <= 3 ? 'Fair' : score === 4 ? 'Good' : 'Strong';
    const color = score <= 1 ? '#DC2626' : score <= 3 ? '#047857' : '#10B981';
    return { checks, score, pct: (score / 5) * 100, label, color, valid: score >= 4 && checks.length };
  }

  function validateUploadFile(file) {
    if (!file) return 'Please select a file.';
    if (!ALLOWED_UPLOAD_TYPES.includes(file.type)) return 'Allowed formats: PNG, JPG, WEBP, or PDF.';
    if (file.size > MAX_UPLOAD_BYTES) return 'File must be 5 MB or smaller.';
    return null;
  }

  let _fbAuthInstance = null;
  let _fbDbInstance = null;
  let _fbConfigUnsub = null;
  let _cloudSyncState = 'idle'; // idle | live | error | local
  let _cloudSyncError = '';
  let _fbInitAttempted = false;

  function applyRemoteAppConfig(remote) {
    if (!remote || typeof remote !== 'object') return;
    const rawLogoB64 = typeof remote.appLogoBase64 === 'string' ? remote.appLogoBase64.trim() : '';
    const logoDataUrl = rawLogoB64
      ? (rawLogoB64.startsWith('data:image/') ? rawLogoB64 : `data:image/jpeg;base64,${rawLogoB64}`)
      : '';
    data.appConfig = {
      ...data.appConfig,
      brandName: typeof remote.appBrandName === 'string' && remote.appBrandName.trim() ? remote.appBrandName.trim() : (data.appConfig.brandName || 'Progy'),
      logoUrl: typeof remote.appLogoUrl === 'string' ? remote.appLogoUrl.trim() : (data.appConfig.logoUrl || ''),
      logoDataUrl,
      announcementBanner: typeof remote.announcementBanner === 'string' ? remote.announcementBanner : (data.appConfig.announcementBanner || ''),
      deliveryFee: Number.isFinite(Number(remote.defaultDeliveryFee)) ? Number(remote.defaultDeliveryFee) : data.appConfig.deliveryFee,
      freeDeliveryThreshold: Number.isFinite(Number(remote.freeDeliveryThreshold)) ? Number(remote.freeDeliveryThreshold) : data.appConfig.freeDeliveryThreshold,
      gstPercent: Number.isFinite(Number(remote.gstPercent)) ? Number(remote.gstPercent) : data.appConfig.gstPercent,
      onDemandMaxKm: Number.isFinite(Number(remote.onDemandMaxKm)) ? Number(remote.onDemandMaxKm) : data.appConfig.onDemandMaxKm,
      supportEmail: typeof remote.supportEmail === 'string' ? remote.supportEmail : data.appConfig.supportEmail,
      supportPhone: typeof remote.supportPhone === 'string' ? remote.supportPhone : data.appConfig.supportPhone,
      refundPolicyText: typeof remote.refundPolicyText === 'string' && remote.refundPolicyText.trim() ? remote.refundPolicyText : data.appConfig.refundPolicyText,
      merchantUpiId: typeof remote.merchantUpiId === 'string' ? remote.merchantUpiId : '',
      merchantPayeeName: typeof remote.merchantPayeeName === 'string' ? remote.merchantPayeeName : '',
      upiEnabled: typeof remote.upiEnabled === 'boolean' ? remote.upiEnabled : true,
      cardEnabled: typeof remote.cardEnabled === 'boolean' ? remote.cardEnabled : true,
      codEnabled: typeof remote.codEnabled === 'boolean' ? remote.codEnabled : true,
      paymentGatewayNote: typeof remote.paymentGatewayNote === 'string' ? remote.paymentGatewayNote : '',
    };
    if (typeof remote.multiBranchEnabled === 'boolean') {
      S.update({ multiBranchEnabled: remote.multiBranchEnabled });
    }
    save();
    render();
  }

  function startCloudConfigSync() {
    const auth = AuthService.getFirebaseAuth();
    const db = AuthService.getFirestoreDb();
    if (!auth || !db) {
      _cloudSyncState = 'local';
      return;
    }
    if (typeof auth.onAuthStateChanged !== 'function') return;
    auth.onAuthStateChanged((user) => {
      if (_fbConfigUnsub) { _fbConfigUnsub(); _fbConfigUnsub = null; }
      if (!user) {
        _cloudSyncState = 'idle';
        _cloudSyncError = '';
        return;
      }
      try {
        _fbConfigUnsub = db.collection('appConfig').doc('global').onSnapshot(
          (snap) => {
            _cloudSyncState = 'live';
            _cloudSyncError = '';
            if (snap && snap.exists) {
              applyRemoteAppConfig(snap.data());
            } else {
              render();
            }
          },
          (err) => {
            _cloudSyncState = 'error';
            _cloudSyncError = err?.message || 'Permission denied reading cloud settings.';
            console.warn('[PROGY_CLOUD_SYNC_READ]', _cloudSyncError);
            render();
          }
        );
      } catch (err) {
        _cloudSyncState = 'error';
        _cloudSyncError = err?.message || 'Cloud sync unavailable.';
      }
    });
  }

  async function saveCloudAppConfig(cfgObj) {
    const auth = AuthService.getFirebaseAuth();
    const db = AuthService.getFirestoreDb();
    if (!auth || !db) return { ok: false, reason: 'Firebase Firestore is not configured.' };
    if (!auth.currentUser) {
      return { ok: false, reason: 'Sign in with your Owner Firebase account to sync across all sites.' };
    }
    const pureB64 = cfgObj.logoDataUrl
      ? String(cfgObj.logoDataUrl).replace(/^data:image\/[a-zA-Z+]+;base64,/, '').slice(0, 158000)
      : '';
    const payload = {
      appBrandName: String(cfgObj.brandName || 'Progy').trim().slice(0, 60) || 'Progy',
      announcementBanner: String(cfgObj.announcementBanner || '').trim().slice(0, 240),
      multiBranchEnabled: Boolean(S.get().multiBranchEnabled),
      defaultDeliveryFee: Math.max(0, Math.min(2000, Math.round(Number(cfgObj.deliveryFee ?? 29)))),
      freeDeliveryThreshold: Math.max(0, Math.min(50000, Math.round(Number(cfgObj.freeDeliveryThreshold ?? 499)))),
      gstPercent: Math.max(0, Math.min(40, Math.round(Number(cfgObj.gstPercent ?? 5)))),
      onDemandMaxKm: Math.max(0.5, Math.min(100, Number(cfgObj.onDemandMaxKm ?? 3.5))),
      supportEmail: String(cfgObj.supportEmail || SUPPORT_EMAIL).trim().slice(0, 160),
      supportPhone: String(cfgObj.supportPhone || '').trim().slice(0, 24),
      refundPolicyText: String(cfgObj.refundPolicyText || REFUND_RULE).trim().slice(0, 500),
      appLogoUrl: cfgObj.logoUrl && /^https:\/\//i.test(cfgObj.logoUrl) ? cfgObj.logoUrl.trim().slice(0, 300) : '',
      appLogoBase64: pureB64,
      merchantUpiId: String(cfgObj.merchantUpiId || '').trim().slice(0, 100),
      merchantPayeeName: String(cfgObj.merchantPayeeName || '').trim().slice(0, 80),
      upiEnabled: Boolean(cfgObj.upiEnabled !== false),
      cardEnabled: Boolean(cfgObj.cardEnabled !== false),
      codEnabled: Boolean(cfgObj.codEnabled !== false),
      paymentGatewayNote: String(cfgObj.paymentGatewayNote || '').trim().slice(0, 200),
      updatedAt: window.firebase.firestore.FieldValue.serverTimestamp(),
    };
    try {
      await db.collection('appConfig').doc('global').set(payload, { merge: true });
      _cloudSyncState = 'live';
      _cloudSyncError = '';
      return { ok: true };
    } catch (err) {
      const msg = err?.code === 'permission-denied'
        ? 'Cloud save blocked: deploy firestore.rules to Firebase project ' + (window.PROGY_FIREBASE_CONFIG?.projectId || '') + ' and sign in with Owner account.'
        : (err?.message || 'Failed to sync settings to Cloud Firestore.');
      _cloudSyncState = 'error';
      _cloudSyncError = msg;
      return { ok: false, reason: msg };
    }
  }

  function compressLogoToDataUrl(file, maxDim = 192, quality = 0.78) {
    return new Promise((resolve, reject) => {
      const reader = new FileReader();
      reader.onerror = () => reject(new Error('Could not read file.'));
      reader.onload = () => {
        if (typeof Image === 'undefined' || typeof document === 'undefined' || !document.createElement) {
          resolve(String(reader.result || '').slice(0, 150000));
          return;
        }
        const img = new Image();
        img.onerror = () => resolve(String(reader.result || '').slice(0, 150000));
        img.onload = () => {
          try {
            const scale = Math.min(maxDim / img.width, maxDim / img.height, 1);
            const w = Math.max(1, Math.round(img.width * scale));
            const h = Math.max(1, Math.round(img.height * scale));
            const canvas = document.createElement('canvas');
            canvas.width = w;
            canvas.height = h;
            const ctx2 = canvas.getContext('2d');
            if (!ctx2) { resolve(String(reader.result || '').slice(0, 150000)); return; }
            ctx2.drawImage(img, 0, 0, w, h);
            resolve(canvas.toDataURL('image/jpeg', quality));
          } catch {
            resolve(String(reader.result || '').slice(0, 150000));
          }
        };
        img.src = String(reader.result || '');
      };
      reader.readAsDataURL(file);
    });
  }
  function mapFirebaseAuthError(err) {
    const code = err?.code || '';
    if (code === 'auth/invalid-credential' || code === 'auth/wrong-password' || code === 'auth/user-not-found') {
      return 'Incorrect email or password. Please check and try again.';
    }
    if (code === 'auth/email-already-in-use') {
      return 'An account with this email already exists. Please Sign In instead.';
    }
    if (code === 'auth/weak-password') {
      return 'Password is too weak. Use at least 8 characters with uppercase, lowercase, a digit, and a symbol.';
    }
    if (code === 'auth/invalid-email') {
      return 'Please enter a valid email address.';
    }
    if (code === 'auth/too-many-requests') {
      return 'Too many attempts. Please wait a few minutes and try again.';
    }
    if (code === 'auth/network-request-failed') {
      return 'Network error. Check your internet connection and try again.';
    }
    if (code === 'auth/requires-recent-login') {
      return 'Please sign out and sign back in before changing your password.';
    }
    if (code === 'auth/operation-not-allowed') {
      return 'Enable Email/Password sign-in in Firebase Console → Authentication → Sign-in method.';
    }
    if (code === 'auth/unauthorized-domain') {
      return 'Add this website domain in Firebase Console → Authentication → Settings → Authorized domains.';
    }
    return err?.message || 'Authentication failed. Please try again.';
  }

  /**
   * Backend Auth Service Hooks
   * Uses Firebase Auth (compat SDK) automatically when web-pwa/firebase-config.js is present.
   * Falls back cleanly to /api/otp + /api/owner-auth when unconfigured.
   * Never hardcode OTPs, passwords, or API keys in client code.
   */
  const AuthService = {
    getFirebaseAuth() {
      if (_fbAuthInstance) return _fbAuthInstance;
      const cfgObj = typeof window !== 'undefined' ? window.PROGY_FIREBASE_CONFIG : null;
      if (!cfgObj || !cfgObj.apiKey || typeof window.firebase === 'undefined' || !window.firebase.auth) {
        return null;
      }
      try {
        if (!window.firebase.apps || window.firebase.apps.length === 0) {
          window.firebase.initializeApp(cfgObj);
        }
        _fbAuthInstance = window.firebase.auth();
        _fbInitAttempted = true;
        return _fbAuthInstance;
      } catch (err) {
        console.warn('[PROGY_FIREBASE_INIT]', err?.message || err);
        return null;
      }
    },
    getFirestoreDb() {
      if (_fbDbInstance) return _fbDbInstance;
      const auth = this.getFirebaseAuth();
      if (!auth || typeof window.firebase === 'undefined' || !window.firebase.firestore) return null;
      try {
        _fbDbInstance = window.firebase.firestore();
        return _fbDbInstance;
      } catch (err) {
        console.warn('[PROGY_FIRESTORE_INIT]', err?.message || err);
        return null;
      }
    },
    isFirebaseActive() {
      return Boolean(this.getFirebaseAuth());
    },
    async fbSignIn(email, password) {
      const auth = this.getFirebaseAuth();
      if (!auth) throw new Error('Firebase Auth is not configured.');
      try {
        const cred = await auth.signInWithEmailAndPassword(email, password);
        return { user: cred.user, verified: Boolean(cred.user?.emailVerified) };
      } catch (err) {
        throw new Error(mapFirebaseAuthError(err));
      }
    },
    async fbSignUp(email, password, displayName) {
      const auth = this.getFirebaseAuth();
      if (!auth) throw new Error('Firebase Auth is not configured.');
      try {
        const cred = await auth.createUserWithEmailAndPassword(email, password);
        if (displayName && cred.user?.updateProfile) {
          await cred.user.updateProfile({ displayName }).catch(() => {});
        }
        if (cred.user?.sendEmailVerification) {
          await cred.user.sendEmailVerification();
        }
        return { user: cred.user };
      } catch (err) {
        throw new Error(mapFirebaseAuthError(err));
      }
    },
    async fbResendVerification() {
      const auth = this.getFirebaseAuth();
      if (!auth || !auth.currentUser) throw new Error('Please sign in first to resend the verification email.');
      try {
        await auth.currentUser.sendEmailVerification();
      } catch (err) {
        throw new Error(mapFirebaseAuthError(err));
      }
    },
    async fbSendReset(email) {
      const auth = this.getFirebaseAuth();
      if (!auth) throw new Error('Firebase Auth is not configured.');
      try {
        await auth.sendPasswordResetEmail(email);
      } catch (err) {
        throw new Error(mapFirebaseAuthError(err));
      }
    },
    async fbChangePassword(currentPassword, newPassword) {
      const auth = this.getFirebaseAuth();
      const user = auth?.currentUser;
      if (!user || !user.email) throw new Error('No active Firebase session.');
      try {
        const cred = window.firebase.auth.EmailAuthProvider.credential(user.email, currentPassword);
        await user.reauthenticateWithCredential(cred);
        await user.updatePassword(newPassword);
      } catch (err) {
        throw new Error(mapFirebaseAuthError(err));
      }
    },
    async fbSignOut() {
      const auth = this.getFirebaseAuth();
      if (auth) await auth.signOut().catch(() => {});
    },
    async sendEmailOtp(email) {
      const resp = await fetch('/api/otp', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ action: 'send-email', email }),
      });
      const json = await resp.json().catch(() => ({}));
      if (!resp.ok || !json.ok) {
        const msg = json.error || 'Could not send OTP right now. Check server email OTP configuration.';
        throw new Error(msg);
      }
      return json;
    },
    async verifyEmailOtp(email, otp, token) {
      const resp = await fetch('/api/otp', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ action: 'verify-email', email, otp, token }),
      });
      const json = await resp.json().catch(() => ({}));
      if (!resp.ok || !json.ok || !json.verified) {
        throw new Error(json.error || 'Invalid or expired 6-digit OTP.');
      }
      return json;
    },
    async tryOwnerLogin(email, password) {
      // Checks private server-side owner credentials only (never hardcoded in client or repo).
      try {
        const resp = await fetch('/api/owner-auth', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ action: 'login', email, password }),
        });
        if (!resp.ok) return { matched: false, rateLimited: resp.status === 429 };
        const json = await resp.json().catch(() => ({}));
        if (json.ok && json.role === 'OWNER' && json.token) {
          return { matched: true, data: json };
        }
        return { matched: false };
      } catch {
        return { matched: false };
      }
    },
    async submitAuth(endpoint, payload) {
      const resp = await fetch(endpoint, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload),
      });
      if (!resp.ok) {
        const errBody = await resp.json().catch(() => ({}));
        throw new Error(errBody.error || `Auth endpoint ${endpoint} is not connected yet. Configure backend auth routes before going live.`);
      }
      return resp.json();
    },
  };

  function ensureOwnerProfile() {
    if (!data.ownerProfile) {
      data.ownerProfile = { name: 'Progy Admin', brandName: 'Progy Odisha HQ', email: '', phone: '' };
    }
    if (typeof data.customerProfile.email !== 'string') data.customerProfile.email = '';
    if (typeof data.customerProfile.brandName !== 'string') data.customerProfile.brandName = '';
    if (!Array.isArray(data.branches) || !data.branches.length) {
      data.branches = createInitialState().branches;
    }
    if (!data.appConfig) data.appConfig = createInitialState().appConfig;
    if (!Array.isArray(data.favorites)) data.favorites = [];
    if (typeof data.loyaltyCredits !== 'number') data.loyaltyCredits = 40;
    if (!data.referralCode) data.referralCode = 'PROGY-OD-2026';
    data.kitchens.forEach((k, idx) => {
      if (typeof k.busyMode !== 'boolean') k.busyMode = false;
      if (typeof k.prepDelayMin !== 'number') k.prepDelayMin = 0;
      if (!k.branchId) k.branchId = data.branches[0]?.id || 'br_bbsr_central';
      if (!k.img || !String(k.img).trim()) {
        k.img = idx % 2 === 0 ? './assets/biryani.jpg' : './assets/tiffin.jpg';
      }
      (k.menuItems || []).forEach((m) => {
        if (typeof m.available !== 'boolean') m.available = true;
        if (typeof m.isVegan !== 'boolean') m.isVegan = false;
        if (typeof m.isJain !== 'boolean') m.isJain = false;
        if (typeof m.prepMin !== 'number') m.prepMin = k.eta || 22;
        if (typeof m.stockCount !== 'number') m.stockCount = 20;
      });
    });
    if (!Array.isArray(data.teamMembers) || !data.teamMembers.length) {
      data.teamMembers = [
        {
          id: 'tm_owner',
          name: 'Progy Owner',
          email: PERMANENT_OWNER_EMAIL,
          role: 'OWNER',
          adminLevel: 'SUPER_ADMIN',
          rankTitle: 'Permanent Owner',
          rankScore: 5,
          kitchenId: data.kitchens[0]?.id || 'kit_royal',
          branchId: data.branches[0]?.id || 'br_bbsr_central',
          kicked: false,
          permanent: true,
        },
        ...data.kitchens.map((k, idx) => ({
          id: 'tm_' + k.id,
          name: k.ownerName || k.name,
          email: `${k.id}@kitchen.progy.local`,
          role: 'KITCHEN',
          adminLevel: idx === 0 ? 'MANAGER' : 'WORKER',
          rankTitle: idx === 0 ? 'Branch Manager' : 'Kitchen Chef',
          rankScore: idx === 0 ? 4 : 3,
          kitchenId: k.id,
          branchId: k.branchId || data.branches[0]?.id || 'br_bbsr_central',
          kicked: false,
          permanent: false,
        })),
      ];
    }
    if (!Array.isArray(data.kitchenPosts) || !data.kitchenPosts.length) {
      data.kitchenPosts = [
        {
          id: 'kp_sample_raja',
          title: 'Raja & Festive Combo Week',
          body: 'Bundle Pitha, Kanika & Dalma in sealed festive boxes across Odisha branches. Upload your own festive banner using the form above!',
          category: 'FESTIVE_SCHEME',
          bannerUrl: './assets/hero.jpg',
          authorName: 'Progy HQ',
          authorRank: 'Permanent Owner',
          authorEmail: PERMANENT_OWNER_EMAIL,
          kitchenName: 'All Branches',
          status: 'FEATURED',
          likes: 12,
          createdAt: 'Sample Scheme',
        },
        {
          id: 'kp_sample_handi',
          title: 'Weekend Family Handi Pack Idea',
          body: 'Offer a 4-serving thermal-sealed biryani handi with raita & salan for faster packing and stronger weekend orders.',
          category: 'IDEA',
          bannerUrl: './assets/biryani.jpg',
          authorName: 'Royal Handi Kitchen',
          authorRank: 'Branch Manager',
          authorEmail: 'kit_royal@kitchen.progy.local',
          kitchenName: 'Royal Handi Biryani',
          status: 'PUBLISHED',
          likes: 7,
          createdAt: 'Sample Idea',
        },
      ];
    }
    if (!Array.isArray(data.jobApplications)) {
      data.jobApplications = [];
    }
    if (!ui.hubTab) ui.hubTab = 'POSTS';
  }
  ensureOwnerProfile();

  const LAST_ORDER_CACHE_KEY = 'progy_last_order_cache_v1';
  const save = () => {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(data));
      if (data.orders?.[0]) localStorage.setItem(LAST_ORDER_CACHE_KEY, JSON.stringify(data.orders[0]));
    } catch {}
  };

  function reportAlert(type, message, orderId) {
    console.warn('[PROGY_CLIENT_ALERT]', type, message, orderId || '');
    if (!navigator.onLine) return;
    fetch('/api/alerts', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ type, message, orderId, role: ui.role }),
    }).catch(() => {});
  }

  function orderOtpCode(order) {
    if (order?.deliveryOtp && /^\d{4}$/.test(String(order.deliveryOtp))) return String(order.deliveryOtp);
    let h = 2166136261;
    const s = String(order?.id || 'PROGY');
    for (let i = 0; i < s.length; i++) h = Math.imul(h ^ s.charCodeAt(i), 16777619);
    return String(1000 + ((h >>> 0) % 9000));
  }

  function fuzzyTokenMatch(haystack, token) {
    if (!token) return true;
    const text = String(haystack || '').toLowerCase();
    if (text.includes(token)) return true;
    if (token.length < 3) return false;
    // Typo-tolerant 1-edit sliding window check over words
    const words = text.split(/[^a-z0-9]+/).filter(Boolean);
    for (const w of words) {
      if (Math.abs(w.length - token.length) > 1) continue;
      if (w.startsWith(token.slice(0, 2))) {
        let edits = 0, i = 0, j = 0;
        while (i < w.length && j < token.length) {
          if (w[i] === token[j]) { i++; j++; continue; }
          edits++;
          if (edits > 1) break;
          if (w.length > token.length) i++;
          else if (token.length > w.length) j++;
          else { i++; j++; }
        }
        edits += (w.length - i) + (token.length - j);
        if (edits <= 1) return true;
      }
    }
    return false;
  }

  function matchesSearch(kitchen, query) {
    if (!query) return true;
    const tokens = query.toLowerCase().trim().split(/\s+/).filter(Boolean);
    const bag = [
      kitchen.name,
      kitchen.specialty,
      ...(kitchen.tags || []),
      ...(kitchen.menuItems || []).flatMap((m) => [m.name, m.desc, m.category, ...(m.options || []), m.batchTrace?.sourcedFrom || '']),
    ].join(' ');
    return tokens.every((tk) => fuzzyTokenMatch(bag, tk));
  }

  function getRuleBasedPairings(cartItems) {
    const names = cartItems.map((c) => c.name.toLowerCase()).join(' ');
    const ids = new Set(cartItems.map((c) => c.id));
    const picks = [];
    if (names.includes('biryani') || names.includes('pulao')) picks.push('side_raita', 'side_chaas', 'side_mint');
    else if (names.includes('thali') || names.includes('dal') || names.includes('rajma')) picks.push('side_salad', 'side_chaas', 'side_papad');
    else picks.push('side_mint', 'side_salad', 'side_chaas');
    const suggested = picks
      .map((id) => SIDES_ADDONS.find((sd) => sd.id === id))
      .filter((sd) => sd && !ids.has(sd.id))
      .slice(0, 2);
    if (!suggested.length) return SIDES_ADDONS.filter((sd) => !ids.has(sd.id)).slice(0, 2);
    return suggested;
  }

  function buildGroupCartLink() {
    try {
      const payload = btoa(unescape(encodeURIComponent(JSON.stringify(ui.cart.map((c) => ({
        id: c.id, kitchenId: c.kitchenId, kitchenName: c.kitchenName, name: c.name, price: c.price, qty: c.qty, opt: c.opt, isVeg: c.isVeg,
      }))))));
      const base = window.location.href.split('?')[0].split('#')[0];
      return `${base}?groupCart=${encodeURIComponent(payload)}`;
    } catch {
      return window.location.href;
    }
  }

  function importGroupCartFromUrl() {
    try {
      const params = new URLSearchParams(window.location.search);
      const raw = params.get('groupCart');
      if (!raw) return;
      const items = JSON.parse(decodeURIComponent(escape(atob(raw))));
      if (Array.isArray(items) && items.length) {
        ui.cart = items.filter((it) => it && it.name && Number(it.price) > 0 && Number(it.qty) > 0);
        ui.role = 'CUSTOMER';
        ui.customerTab = 'BROWSE';
        ui.showLoginGate = false;
        showToast(`Loaded shared group cart (${ui.cart.length} items)!`, 'success');
      }
    } catch {}
  }

  const pushNotif = (roleTarget, title, message, type) => {
    data.notifications.unshift({
      id: 'n_' + Date.now() + Math.floor(Math.random() * 99),
      roleTarget, title, message, timestamp: 'Just now • ' + nowStr(), read: false, type,
    });
    const st = S.get();
    if (st.orderAlerts) {
      S.playBeep(type === 'PENALTY' ? 'error' : roleTarget === 'KITCHEN' ? 'kds' : 'success');
      if (typeof Notification !== 'undefined' && Notification.permission === 'granted') {
        try { new Notification(title, { body: message, icon: './assets/icon-192.png' }); } catch {}
      }
    }
  };

  let toastTimer = null;
  function showToast(msg, variant = 'info') {
    const root = document.getElementById('toast-root');
    if (!root) return;
    root.innerHTML = `<div class="toast ${esc(variant)}">${esc(msg)}</div>`;
    if (variant === 'error') S.playBeep('error');
    else if (variant === 'success') S.playBeep('success');
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => { root.innerHTML = ''; }, 3000);
  }

  window.addEventListener('online', () => { ui.isOnline = true; showToast('Back online!', 'success'); render(); });
  window.addEventListener('offline', () => { ui.isOnline = false; showToast('Offline mode — showing cached menu & orders', 'info'); render(); });
  importGroupCartFromUrl();

  const L = () => S.getLabels(ui.contractLang);
  const cfg = () => data.appConfig;
  const activeBranch = () => data.branches.find((b) => b.id === S.get().activeBranchId) || data.branches[0];
  const fmtAddr = (a) => [a.street, a.landmark, a.area].filter(Boolean).join(', ') + ' - ' + a.pinCode;
  const activeKitchen = () => data.kitchens.find((k) => k.id === data.activeKitchenId) || data.kitchens[0];
  const activePartner = () => data.deliveryPartners.find((p) => p.id === data.activePartnerId) || data.deliveryPartners[0];
  const selectedAddress = () => data.addresses.find((a) => a.id === ui.selectedAddressId) || data.addresses[0];
  const cartSubtotal = () => ui.cart.reduce((s, c) => s + c.price * c.qty, 0);
  const cartPackagingFee = () => (ui.cart.length ? Number(cfg().packagingFee ?? 10) : 0);
  const cartPromoObj = () => (ui.appliedPromo ? PROMO_CODES[ui.appliedPromo] : null);
  const cartDeliveryFee = () => {
    if (!ui.cart.length || ui.fulfillmentMode === 'PICKUP') return 0;
    const promo = cartPromoObj();
    if (promo?.freeDelivery) return 0;
    return cartSubtotal() < Number(cfg().freeDeliveryThreshold ?? FREE_DELIVERY_THRESHOLD) ? Number(cfg().deliveryFee ?? DELIVERY_FEE) : 0;
  };
  const cartDiscount = () => {
    const sub = cartSubtotal();
    let d = 0;
    const promo = cartPromoObj();
    if (promo && sub >= promo.minSubtotal) {
      if (promo.flat) d += promo.flat;
      else if (promo.pct) d += Math.min(promo.maxOff || 100, Math.round(sub * promo.pct));
    }
    if (ui.useCredits && data.loyaltyCredits > 0) {
      d += Math.min(data.loyaltyCredits, Math.max(0, sub - d));
    }
    return Math.min(sub, d);
  };
  const cartGst = () => Math.round(Math.max(0, cartSubtotal() - cartDiscount()) * ((Number(cfg().gstPercent ?? 5)) / 100));
  const cartTotal = () => (ui.cart.length ? Math.max(0, cartSubtotal() - cartDiscount()) + cartPackagingFee() + cartDeliveryFee() + cartGst() : 0);
  const cartCount = () => ui.cart.reduce((s, c) => s + c.qty, 0);
  const unreadCount = () => data.notifications.filter((n) => !n.read && (n.roleTarget === 'ALL' || n.roleTarget === ui.role)).length;
  const isFav = (id) => data.favorites.includes(id);

  function drawQr(canvas, seed) {
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    const size = canvas.width;
    const grid = 15;
    const cell = size / grid;
    ctx.fillStyle = '#FFFFFF';
    ctx.fillRect(0, 0, size, size);
    ctx.fillStyle = '#0F172A';
    let h = 2166136261;
    for (let i = 0; i < seed.length; i++) h = Math.imul(h ^ seed.charCodeAt(i), 16777619);
    const finder = (lr, lc) => lr === 0 || lr === 4 || lc === 0 || lc === 4 || (lr === 2 && lc === 2);
    for (let r = 0; r < grid; r++) {
      for (let c = 0; c < grid; c++) {
        let on = false;
        if (r < 5 && c < 5) on = finder(r, c);
        else if (r < 5 && c >= grid - 5) on = finder(r, c - (grid - 5));
        else if (r >= grid - 5 && c < 5) on = finder(r - (grid - 5), c);
        else on = (((h ^ Math.imul(r + 1, 73856093) ^ Math.imul(c + 1, 19349663)) & 3) % 2 === 0);
        if (on) ctx.fillRect(c * cell, r * cell, Math.ceil(cell), Math.ceil(cell));
      }
    }
  }

  // Register Service Worker, Detect Site Updates & Capture Install Prompt
  let swRegistration = null;
  let swRefreshing = false;

  function renderUpdateBanner(asCard = false) {
    const info = ui.updateAvailable;
    if (!info || (ui.updateDismissed && !info.mandatory)) return '';
    const title = info.version
      ? `New Progy Update Available (${esc(info.version)})`
      : 'New Progy Site Update Ready';
    const notes = info.notes
      ? esc(info.notes)
      : 'Tap Update Now to load the latest features, fixes, and security updates.';
    const hasApk = info.apkUrl && /^https:\/\//i.test(info.apkUrl) && info.apkVersionName;
    return `
      <div class="update-banner ${asCard ? 'update-banner-card' : ''}" role="alert" data-testid="update-banner">
        <div class="update-banner-text">
          <strong>🚀 ${title}</strong>
          <small>${notes}</small>
        </div>
        <div class="update-banner-actions">
          ${hasApk ? `<a class="btn-update-later" href="${esc(info.apkUrl)}" target="_blank" rel="noopener">APK v${esc(info.apkVersionName)}</a>` : ''}
          <button type="button" class="btn-update-now" data-act="apply-update">Update Now</button>
          ${info.mandatory ? '' : `<button type="button" class="btn-update-later" data-act="dismiss-update">Later</button>`}
        </div>
      </div>
    `;
  }

  function setSwUpdateAvailable(worker) {
    if (!ui.updateAvailable) {
      ui.updateAvailable = {
        version: 'Latest',
        notes: 'A new version of Progy is ready. Refresh to apply it immediately.',
        mandatory: false,
        swWaiting: worker || null,
      };
    } else {
      ui.updateAvailable.swWaiting = worker || ui.updateAvailable.swWaiting;
    }
    ui.updateDismissed = false;
    render();
  }

  async function checkForWebUpdates(manual = false) {
    if (ui.checkingUpdates) return;
    ui.checkingUpdates = true;
    if (manual) render();
    try {
      if (swRegistration && typeof swRegistration.update === 'function') {
        swRegistration.update().catch(() => {});
      }
      const res = await fetch(`${VERSION_MANIFEST_URL}?t=${Date.now()}`, { cache: 'no-store' });
      if (res && res.ok) {
        const json = await res.json();
        ui.lastUpdateCheck = new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
        const remoteVer = typeof json.webVersion === 'string' ? json.webVersion.trim() : '';
        if (remoteVer && remoteVer !== APP_WEB_VERSION) {
          ui.updateAvailable = {
            version: remoteVer,
            notes: typeof json.releaseNotes === 'string' ? json.releaseNotes : '',
            mandatory: Boolean(json.mandatory),
            apkVersionName: typeof json.apkVersionName === 'string' ? json.apkVersionName : '',
            apkUrl: typeof json.apkUrl === 'string' && /^https:\/\//i.test(json.apkUrl) ? json.apkUrl : '',
            swWaiting: swRegistration?.waiting || ui.updateAvailable?.swWaiting || null,
          };
          ui.updateDismissed = false;
          if (manual) showToast(`Update available: ${remoteVer}`, 'info');
        } else if (swRegistration?.waiting) {
          setSwUpdateAvailable(swRegistration.waiting);
        } else if (manual) {
          showToast(`You're on the latest version (${APP_WEB_VERSION})!`, 'success');
        }
      } else if (manual) {
        showToast('Unable to check updates right now. Please try again.', 'error');
      }
    } catch {
      if (manual) showToast('Offline or update server unreachable.', 'error');
    } finally {
      ui.checkingUpdates = false;
      render();
    }
  }

  async function applyWebUpdate() {
    const waiting = ui.updateAvailable?.swWaiting || swRegistration?.waiting;
    if (waiting) {
      try { waiting.postMessage({ type: 'SKIP_WAITING' }); } catch {}
    }
    try {
      if ('caches' in window) {
        const keys = await caches.keys();
        await Promise.all(keys.map((k) => caches.delete(k)));
      }
    } catch {}
    if (!swRefreshing) {
      swRefreshing = true;
      setTimeout(() => { window.location.reload(); }, 180);
    }
  }

  if ('serviceWorker' in navigator) {
    navigator.serviceWorker.addEventListener('controllerchange', () => {
      if (swRefreshing) return;
      swRefreshing = true;
      window.location.reload();
    });
    navigator.serviceWorker.register('./sw.js').then((reg) => {
      swRegistration = reg;
      if (reg.waiting && navigator.serviceWorker.controller) {
        setSwUpdateAvailable(reg.waiting);
      }
      reg.addEventListener('updatefound', () => {
        const nw = reg.installing;
        if (!nw) return;
        nw.addEventListener('statechange', () => {
          if (nw.state === 'installed' && navigator.serviceWorker.controller) {
            setSwUpdateAvailable(nw);
          }
        });
      });
    }).catch(() => {});
  }
  setTimeout(() => { checkForWebUpdates(false); }, 1500);
  setInterval(() => {
    if (!document.hidden) checkForWebUpdates(false);
  }, 5 * 60 * 1000);
  if (typeof document !== 'undefined' && document.addEventListener) {
    document.addEventListener('visibilitychange', () => {
      if (!document.hidden) checkForWebUpdates(false);
    });
  }
  startCloudConfigSync();
  window.addEventListener('beforeinstallprompt', (e) => {
    e.preventDefault();
    ui.deferredPrompt = e;
    render();
  });
  window.addEventListener('appinstalled', () => {
    ui.deferredPrompt = null;
    showToast('Progy installed! Launch it anytime from your Home Screen or Desktop.');
    render();
  });

  async function triggerInstall() {
    if (ui.deferredPrompt) {
      ui.deferredPrompt.prompt();
      const res = await ui.deferredPrompt.userChoice;
      if (res.outcome === 'accepted') showToast('Installing Progy...');
      ui.deferredPrompt = null;
      render();
    } else {
      ui.modal = { type: 'INSTALL' };
      renderModal();
    }
  }

  // ---- Cart HTML Fragment (reused in Desktop sidebar & Mobile modal) ----
  function renderCartHtml(isModal = false) {
    if (!ui.cart.length) {
      return `<div class="stack" style="text-align:center;padding:18px 8px;">
        <div style="font-size:32px;">🛍️</div>
        <strong>Your cart is empty</strong>
        <span class="muted">Select a kitchen, favorite a dish, or add sides &amp; combos to order.</span>
        <button class="pill-btn soft" style="align-self:center;" data-act="set-filter" data-filter="Favorites">❤️ View Favorites</button>
      </div>`;
    }
    const addr = selectedAddress();
    const sub = cartSubtotal();
    const thresh = Number(cfg().freeDeliveryThreshold ?? FREE_DELIVERY_THRESHOLD);
    const remaining = Math.max(0, thresh - sub);
    const meterPct = Math.min(100, Math.round((sub / Math.max(1, thresh)) * 100));
    const disc = cartDiscount();
    const pack = cartPackagingFee();
    const deliv = cartDeliveryFee();
    const gst = cartGst();
    const total = cartTotal();
    return `
      <div class="stack">
        <div class="row-between">
          <div>
            <h3>${esc(L().cartTitle)}</h3>
            <span class="small" style="color:var(--saffron-dark);font-weight:600;">${esc(ui.cart[0].kitchenName)}</span>
          </div>
          <div class="row">
            <button class="pill-btn" data-act="clear-cart" style="color:var(--crimson);">Clear</button>
            ${isModal ? `<button class="pill-btn" data-act="close-modal">✕</button>` : ''}
          </div>
        </div>

        <div class="free-meter">
          <div class="row-between small">
            <strong>${ui.fulfillmentMode === 'PICKUP' ? '🏃 Self-Pickup: Delivery Fee Waived!' : remaining === 0 ? '🎉 Free Delivery Unlocked!' : `Add ₹${remaining} more for Free Delivery`}</strong>
            <span>${meterPct}%</span>
          </div>
          <div class="free-meter-bar"><div class="free-meter-fill" style="width:${ui.fulfillmentMode === 'PICKUP' ? 100 : meterPct}%;"></div></div>
        </div>

        ${ui.cart.map((c, idx) => `
          <div class="row-between" style="padding:8px 0;border-bottom:1px solid var(--slate-100);">
            <div style="flex:1;min-width:130px;">
              <div class="row"><span class="veg-dot ${c.isVeg ? '' : 'nonveg'}"></span><strong>${esc(c.name)}</strong></div>
              <div class="muted small">${esc(c.opt)} • ₹${c.price}</div>
            </div>
            <div class="row">
              <button class="pill-btn" data-act="cart-qty" data-idx="${idx}" data-delta="-1" aria-label="Decrease quantity">−</button>
              <strong>${c.qty}</strong>
              <button class="pill-btn" data-act="cart-qty" data-idx="${idx}" data-delta="1" aria-label="Increase quantity">+</button>
            </div>
          </div>
        `).join('')}

        ${(() => {
          const pairings = getRuleBasedPairings(ui.cart);
          if (!pairings.length) return '';
          return `
            <div class="pairing-strip">
              <div class="row-between"><strong class="small">🥗 Suggested Sides &amp; Spice Tweaks</strong><span class="chip-badge badge-emerald-soft">Quick Pair</span></div>
              <div class="row" style="flex-wrap:wrap;gap:6px;">
                ${pairings.map((p) => `<button type="button" class="pill-btn" data-act="add-side" data-side="${esc(p.id)}">+ ${esc(p.name)} (₹${p.price})</button>`).join('')}
              </div>
              <div class="small muted">Tip: Switch any dish option to <em>Mild Spice</em> or <em>No Onion/Garlic</em> inside its menu.</div>
            </div>
          `;
        })()}

        <div class="group-cart-box">
          <div class="row-between">
            <strong class="small">👥 Group / Shared Cart &amp; Bill Split</strong>
            <button type="button" class="pill-btn soft" data-act="share-group-cart">🔗 Copy Share Link</button>
          </div>
          <div class="row-between small">
            <span>Split equally among:</span>
            <div class="row">
              <button type="button" class="pill-btn" data-act="split-delta" data-delta="-1" aria-label="Fewer people">−</button>
              <strong>${ui.groupSplitCount}</strong>
              <button type="button" class="pill-btn" data-act="split-delta" data-delta="1" aria-label="More people">+</button>
            </div>
          </div>
          <div class="row-between small">
            <span class="muted">Estimated share per person</span>
            <strong style="color:var(--saffron-dark);">₹${Math.ceil(total / Math.max(1, ui.groupSplitCount))} / person</strong>
          </div>
        </div>

        <div class="stack" style="gap:6px;">
          <label class="field-label">Fulfillment &amp; Delivery Timing</label>
          <div class="segmented-3" style="grid-template-columns:1fr 1fr;">
            <button type="button" class="seg-btn ${ui.fulfillmentMode === 'DELIVERY' ? 'active' : ''}" data-act="set-fulfillment" data-mode="DELIVERY">🛵 Delivery</button>
            <button type="button" class="seg-btn ${ui.fulfillmentMode === 'PICKUP' ? 'active' : ''}" data-act="set-fulfillment" data-mode="PICKUP">🏪 Self-Pickup (₹0)</button>
          </div>
          <div class="segmented-3" style="grid-template-columns:1fr 1fr;">
            <button type="button" class="seg-btn ${ui.scheduleMode === 'INSTANT' ? 'active' : ''}" data-act="set-schedule" data-mode="INSTANT">⚡ Instant</button>
            <button type="button" class="seg-btn ${ui.scheduleMode === 'SCHEDULED' ? 'active' : ''}" data-act="set-schedule" data-mode="SCHEDULED">🗓 Schedule Slot</button>
          </div>
          ${ui.scheduleMode === 'SCHEDULED' ? `
            <select id="checkout-slot">
              ${SCHEDULE_SLOTS.map((sl) => `<option value="${esc(sl)}" ${sl === ui.scheduledSlot ? 'selected' : ''}>${esc(sl)}</option>`).join('')}
            </select>
          ` : ''}
        </div>

        ${ui.fulfillmentMode === 'DELIVERY' ? `
          <div>
            <label class="field-label">Delivery Address</label>
            <select id="checkout-address">
              ${data.addresses.map((a) => `<option value="${esc(a.id)}" ${a.id === ui.selectedAddressId ? 'selected' : ''}>${esc(a.label)} — ${esc(a.pinCode)}</option>`).join('')}
            </select>
            <div class="small muted" style="margin-top:4px;">${addr ? esc(fmtAddr(addr)) : ''}</div>
            <button class="pill-btn soft" style="margin-top:6px;" data-act="open-address">+ Add New Address</button>
          </div>
        ` : `<div class="callout emerald small"><strong>Self-Pickup Counter:</strong> ${esc(data.kitchens.find((k) => k.id === ui.cart[0].kitchenId)?.pickupAddress || '')}</div>`}

        <div>
          <label class="field-label">Contact Phone (Masked to Riders)</label>
          <input class="input" id="checkout-phone" value="${esc(S.get().phone || data.customerProfile.phone)}" placeholder="10-digit phone" />
        </div>

        <div class="stack" style="gap:6px;">
          <label class="field-label">Promo Code &amp; Loyalty Credits</label>
          <div class="promo-row">
            <input class="input" id="promo-input" value="${esc(ui.promoCode)}" placeholder="PROGY50 / FIRSTFREE / ODISHA10" />
            <button type="button" class="btn outline" data-act="apply-promo">Apply</button>
          </div>
          ${ui.appliedPromo ? `<div class="row-between small" style="color:var(--emerald);"><strong>✓ ${esc(ui.appliedPromo)} applied</strong><button type="button" class="pill-btn" data-act="remove-promo">Remove</button></div>` : `<div class="small muted">Try: <strong>PROGY50</strong>, <strong>FIRSTFREE</strong>, or <strong>ODISHA10</strong></div>`}
          <label class="toggle-row small" style="min-height:36px;">
            <span>🎁 Use Loyalty Credits (<strong>₹${data.loyaltyCredits}</strong> available)</span>
            <span class="switch"><input type="checkbox" id="toggle-credits" ${ui.useCredits ? 'checked' : ''} /><span class="switch-slider"></span></span>
          </label>
        </div>

        <div class="stack" style="gap:6px;">
          <label class="field-label">Payment Method (UPI / Cards / COD)</label>
          ${(() => {
            const c = cfg();
            const allowed = PAYMENT_METHODS.filter((pm) => (pm.type === 'UPI' ? c.upiEnabled !== false : pm.type === 'CARD' ? c.cardEnabled !== false : c.codEnabled !== false));
            const list = allowed.length ? allowed : PAYMENT_METHODS.filter((pm) => pm.type === 'COD');
            if (!list.some((x) => x.id === ui.paymentMethod) && list[0]) ui.paymentMethod = list[0].id;
            const isUpi = list.find((x) => x.id === ui.paymentMethod)?.type === 'UPI';
            const upiId = (c.merchantUpiId || '').trim();
            const upiLink = upiId && upiId.includes('@')
              ? `upi://pay?pa=${encodeURIComponent(upiId)}&pn=${encodeURIComponent(c.merchantPayeeName || c.brandName || 'Progy')}&am=${total}&cu=INR`
              : '';
            return `
              <div class="upi-grid">
                ${list.map((pm) => `<button type="button" class="upi-tile ${ui.paymentMethod === pm.id ? 'active' : ''}" data-act="pick-payment" data-pay="${esc(pm.id)}"><span>${pm.icon}</span><span>${esc(pm.label)}</span></button>`).join('')}
              </div>
              ${isUpi && upiId ? `
                <div class="callout emerald small stack" style="gap:6px;">
                  <div class="row-between" style="flex-wrap:wrap;gap:6px;">
                    <span><strong>UPI ID:</strong> <span class="mono">${esc(upiId)}</span></span>
                    <button type="button" class="pill-btn" data-act="copy-merchant-upi">Copy UPI</button>
                  </div>
                  ${upiLink ? `<a class="btn emerald full" href="${esc(upiLink)}">Pay ₹${total} via UPI App</a>` : ''}
                </div>` : ''}
              ${c.paymentGatewayNote ? `<div class="small muted">${esc(c.paymentGatewayNote)}</div>` : ''}
            `;
          })()}
        </div>

        <div class="callout slate">
          <div class="row-between" style="margin-bottom:4px;"><span class="chip emerald">✓ Fee Transparency</span><span class="chip blue">No Hidden Charges</span></div>
          <div class="row-between"><span>Subtotal</span><strong>₹${sub}</strong></div>
          <div class="row-between"><span>Packaging Fee</span><strong>₹${pack}</strong></div>
          <div class="row-between"><span>Delivery ${ui.fulfillmentMode === 'PICKUP' ? '(Self-Pickup)' : `(Free ₹${thresh}+)`}</span><strong>${deliv === 0 ? 'FREE' : '₹' + deliv}</strong></div>
          ${disc > 0 ? `<div class="row-between" style="color:var(--emerald);"><span>Promo / Credits Discount</span><strong>−₹${disc}</strong></div>` : ''}
          <div class="row-between"><span>GST (${Number(cfg().gstPercent ?? 5)}%)</span><strong>₹${gst}</strong></div>
          <div class="divider"></div>
          <div class="row-between" style="font-size:15px;"><strong>To Pay</strong><strong style="color:var(--saffron-dark);">₹${total}</strong></div>
        </div>
        <button class="btn full" data-act="place-order">${esc(L().placeOrder)} • ₹${total}</button>
      </div>
    `;
  }

  function activeTabForHeader() {
    return ui.role === 'OWNER' ? ui.ownerTab : ui.role === 'CUSTOMER' ? ui.customerTab : ui.role === 'KITCHEN' ? ui.kitchenTab : ui.deliveryTab;
  }

  function renderHeader() {
    ensureOwnerProfile();
    const st = S.get();
    const br = activeBranch();
    const addr = selectedAddress();
    const activeLangMeta = ODISHA_LANGS.find((l) => l.code === ui.contractLang) || ODISHA_LANGS[0];
    const who = ui.role === 'OWNER'
      ? `${data.ownerProfile.name} • ${data.ownerProfile.email}`
      : ui.role === 'CUSTOMER'
        ? (st.fullName || data.customerProfile.name)
        : ui.role === 'KITCHEN'
          ? activeKitchen().name
          : activePartner().fullName;
    const unread = unreadCount();
    const marqueeItems = [
      'English', 'ଓଡ଼ିଆ (Odia)', 'हिन्दी (Hindi)', 'తెలుగు (Telugu)', 'বাংলা (Bengali)',
      'ସମ୍ବଲପୁରୀ (Sambalpuri)', 'اردو (Urdu)', 'ᱥᱟᱱᱛᱟᱲᱤ (Santali)',
      'PhonePe • GPay • Paytm • COD', '50% Quality Penalty Protection', 'Verified FSSAI Partner Kitchens',
    ];
    const marqueeHtml = marqueeItems.map((t) => `<span><span class="progy-marquee-dot">●</span>${esc(t)}</span>`).join('');
    const lb = L();
    const roleControlHtml = isVerifiedOwner()
      ? `<div class="role-pills">
          ${['OWNER', 'CUSTOMER', 'KITCHEN', 'DELIVERY'].map((r) => `
            <button class="role-pill ${ui.role === r ? 'active' : ''}" data-act="set-role" data-role="${r}">
              ${r === 'OWNER' ? '👑 ' + esc(lb.roleOwner) : r === 'CUSTOMER' ? esc(lb.roleCustomer) : r === 'KITCHEN' ? esc(lb.roleKitchen) : esc(lb.roleDelivery)}
            </button>
          `).join('')}
        </div>`
      : `<span class="chip-badge badge-saffron">${ui.role === 'KITCHEN' ? '🍳 ' + esc(lb.roleKitchen) : ui.role === 'DELIVERY' ? '🛵 ' + esc(lb.roleDelivery) : '🍽️ ' + esc(lb.roleCustomer)}</span>`;
    return `
      <header class="topbar">
        <div class="topbar-inner">
          <div class="topbar-row">
            <div class="brand">
              ${progyEmblemHtml(true)}
              <div>
                <div class="brand-title">${esc(cfg().brandName || 'Progy')}</div>
                <div class="brand-sub">${esc(who)}${st.multiBranchEnabled && br ? ` • ${esc(br.code)}` : ''}</div>
              </div>
            </div>
            ${roleControlHtml}
            <div class="header-actions">
              <button type="button" class="profile-icon-btn ${activeTabForHeader() === 'PROFILE_SETTINGS' ? 'active' : ''}" data-act="open-profile-settings" aria-label="${esc(lb.profileSettings)}" title="${esc(lb.profileSettings)}">
                <span class="profile-avatar-circle">${esc((who || 'U').trim().charAt(0).toUpperCase())}</span>
                <span class="profile-icon-label">${esc((who || 'Profile').split('•')[0].trim().split(' ')[0])}</span>
              </button>
              <button class="pill-btn soft btn-gear-icon" data-act="open-drawer" aria-label="${esc(lb.settings)}" title="${esc(lb.settings)}">⚙ ${esc(lb.settings)}</button>
              <button class="pill-btn" data-act="toggle-theme" title="${esc(lb.darkTheme)}" aria-label="${esc(lb.darkTheme)}">${st.theme === 'dark' ? '☀️' : '🌙'}</button>
              <a class="pill-btn emerald" href="${APK_FILE}" download="${APK_FILENAME}">⬇ APK</a>
              ${ui.role === 'CUSTOMER' ? `<button class="pill-btn" data-act="open-address">📍 ${addr ? esc(addr.label + ' • ' + addr.pinCode) : 'PIN'}</button>` : ''}
              <button class="pill-btn" data-act="open-notifs" aria-label="Notifications">🔔 ${unread ? `<span class="badge-count">${unread}</span>` : ''}</button>
            </div>
          </div>
        </div>
      </header>
      ${!ui.isOnline ? `<div class="offline-banner">📡 ${esc(lb.offlineNotice)}</div>` : ''}
      <div class="progy-marquee" aria-label="Supported Odisha languages and guarantees">
        <div class="progy-marquee-track">${marqueeHtml}${marqueeHtml}</div>
      </div>
    `;
  }

  function renderTabs() {
    const lb = L();
    const tabs = ui.role === 'OWNER' && isVerifiedOwner()
      ? [['OVERVIEW', '👑 ' + lb.overview], ['KITCHEN_HUB', '🎉 Kitchen Hub'], ['BRANCHES', '🏢 ' + lb.branches], ['FSSAI', '🛡 ' + lb.fssaiAudit], ['DISPUTES', lb.disputes], ['SETTINGS', '⚙ ' + lb.settings], ['DOWNLOAD', '⬇ APK']]
      : ui.role === 'CUSTOMER'
        ? [['BROWSE', lb.browse], ['DAILY_MEALS', lb.dailyMeals], ['TRACK_TRACE', lb.trackTrace], ['ORDERS', lb.orders], ['SETTINGS', '⚙ ' + lb.settings], ['DOWNLOAD', '⬇ ' + lb.downloadApp]]
        : ui.role === 'KITCHEN'
          ? [['CONTRACT', lb.contract], ['ACTIVE_ORDERS', lb.activeOrders], ['MENU_MGMT', lb.menuStock], ['KITCHEN_HUB', '🎉 Hub'], ['DAILY_MEALS', lb.dailyMeals], ['PAYOUT_LEDGER', lb.payoutLedger], ['JOB', '💼 ' + lb.job], ['SETTINGS', '⚙ ' + lb.settings]]
          : [['CONTRACT', lb.contract], ['PICKUPS', lb.pickups], ['ACTIVE_DELIVERY', lb.activeDelivery], ['RETURNS_EARNINGS', lb.earnings], ['JOB', '💼 ' + lb.job], ['SETTINGS', '⚙ ' + lb.settings]];
    const current = ui.role === 'OWNER' ? ui.ownerTab : ui.role === 'CUSTOMER' ? ui.customerTab : ui.role === 'KITCHEN' ? ui.kitchenTab : ui.deliveryTab;
    return `<div class="tabs-bar">${tabs.map(([k, lbl]) => `<button class="tab-btn ${current === k ? 'active' : ''}" data-act="set-tab" data-tab="${k}">${lbl}</button>`).join('')}</div>`;
  }

  function renderMobileBottomNav() {
    const lb = L();
    const current = ui.role === 'OWNER' ? ui.ownerTab : ui.role === 'CUSTOMER' ? ui.customerTab : ui.role === 'KITCHEN' ? ui.kitchenTab : ui.deliveryTab;
    const items = ui.role === 'CUSTOMER'
      ? [['BROWSE', '🍽️', lb.browse], ['DAILY_MEALS', '🗓', lb.dailyMeals], ['TRACK_TRACE', '📍', lb.trackTrace], ['ORDERS', '📦', lb.orders]]
      : ui.role === 'KITCHEN'
        ? [['ACTIVE_ORDERS', '🔥', lb.activeOrders], ['MENU_MGMT', '📋', lb.menuStock], ['KITCHEN_HUB', '🎉', 'Hub'], ['JOB', '💼', lb.job]]
        : ui.role === 'DELIVERY'
          ? [['PICKUPS', '🛵', lb.pickups], ['ACTIVE_DELIVERY', '📍', lb.activeDelivery], ['JOB', '💼', lb.job], ['RETURNS_EARNINGS', '💰', lb.earnings]]
          : [['OVERVIEW', '👑', lb.overview], ['KITCHEN_HUB', '🎉', 'Hub'], ['BRANCHES', '🏢', lb.branches], ['DISPUTES', '⚖️', lb.disputes]];
    return `
      <nav class="mobile-bottom-nav" aria-label="Primary mobile navigation">
        ${items.map(([tab, ico, lbl]) => `<button type="button" class="mobile-nav-btn ${current === tab ? 'active' : ''}" data-act="set-tab" data-tab="${tab}"><span class="ico">${ico}</span><span>${esc(lbl)}</span></button>`).join('')}
        <button type="button" class="mobile-nav-btn ${ui.drawerOpen ? 'active' : ''}" data-act="open-drawer" aria-label="${esc(lb.settings)}"><span class="ico">⚙</span><span>${esc(lb.settings)}</span></button>
      </nav>
    `;
  }

  function renderCustomerBrowse() {
    const st = S.get();
    const q = ui.search.trim().toLowerCase();
    const activeBrId = st.multiBranchEnabled ? st.activeBranchId : null;
    const list = data.kitchens.filter((k) => {
      const mBranch = !activeBrId || k.branchId === activeBrId || !k.branchId;
      const mQ = matchesSearch(k, q);
      const mF = ui.filter === 'All' || ui.filter === 'Fresh Vegetables'
        || (ui.filter === 'Favorites' && k.menuItems.some((m) => isFav(m.id)))
        || (ui.filter === 'Veg' && k.menuItems.some((m) => m.isVeg))
        || (ui.filter === 'Non-Veg' && k.menuItems.some((m) => !m.isVeg))
        || (ui.filter === 'Vegan' && k.menuItems.some((m) => m.isVegan))
        || ((ui.filter === 'Jain / No Onion-Garlic' || ui.filter === 'No Onion-Garlic') && k.menuItems.some((m) => m.isJain))
        || (ui.filter === 'Under 25 min' && (k.eta + (k.prepDelayMin || 0)) <= 25)
        || (ui.filter === 'Top Rated' && k.rating >= 4.7)
        || k.tags.includes(ui.filter) || k.specialty.toLowerCase().includes(ui.filter.toLowerCase());
      return mBranch && mQ && mF;
    });

    const filteredSides = SIDES_ADDONS.filter((sd) => {
      if (ui.filter === 'Vegan') return sd.isVegan;
      if (ui.filter === 'Jain / No Onion-Garlic' || ui.filter === 'No Onion-Garlic') return sd.isJain;
      return true;
    });

    const sidesSection = `
      <div class="stack" style="margin-top:6px;">
        <div class="row-between">
          <div><h3>🥗 ${esc(L().sidesHeading)}</h3><div class="muted">Vegetables, raita, chutneys &amp; cooling drinks — cleanly separated from main dishes</div></div>
          <span class="chip-badge badge-emerald-soft">${filteredSides.length} items</span>
        </div>
        <div class="sides-grid">
          ${filteredSides.map((sd) => `
            <div class="side-card">
              <div class="row-between">
                <span class="chip-badge badge-slate">${esc(sd.category)}</span>
                <strong style="color:var(--saffron-dark);">₹${sd.price}</strong>
              </div>
              <div class="row"><span class="veg-dot"></span><strong class="small">${esc(sd.name)}</strong></div>
              <div class="small muted">${esc(sd.desc)}</div>
              <div class="row" style="margin-top:auto;">
                ${sd.isVegan ? '<span class="chip-badge badge-emerald-soft">Vegan</span>' : ''}
                ${sd.isJain ? '<span class="chip-badge badge-amber">No Onion/Garlic</span>' : ''}
              </div>
              <button class="btn outline full" style="min-height:40px;margin-top:4px;" data-act="add-side" data-side="${esc(sd.id)}">+ Add Side</button>
            </div>
          `).join('')}
        </div>
      </div>
    `;

    const produceSection = `
      <div class="stack" style="margin-top:8px;">
        <div class="row-between">
          <div><h3>Fresh Vegetables</h3><div class="muted">Farm-direct bundles with QR harvest tracing</div></div>
          <span class="chip-badge badge-emerald">Farm Direct</span>
        </div>
        <div class="grid-3">
          ${PRODUCE_BUNDLES.map((b) => `
            <div class="card" style="padding:0;overflow:hidden;border-color:var(--emerald-100);">
              <div style="position:relative;height:110px;">
                <img src="./assets/veggies.jpg" alt="${esc(b.name)}" style="width:100%;height:100%;object-fit:cover;" onerror="this.onerror=null;this.src='./assets/tiffin.jpg';" />
                <span class="chip-badge badge-emerald" style="position:absolute;top:8px;left:8px;">Fresh Sample</span>
              </div>
              <div style="padding:12px;" class="stack">
                <strong>${esc(b.name)}</strong>
                <div style="color:var(--saffron-dark);font-weight:700;font-size:13px;">${esc(b.weight)} • Est. ₹${b.price}</div>
                <span class="chip-badge badge-emerald-soft" style="align-self:flex-start;">${esc(b.farm)}</span>
                <div class="small muted">${esc(b.note)}</div>
                <div class="small mono muted">${esc(b.items)}</div>
              </div>
            </div>
          `).join('')}
        </div>
      </div>
    `;

    return `
      <div class="desktop-split with-cart">
        <div class="stack">
          ${cfg().announcementBanner ? `<div class="ann-banner"><span>📢</span><span>${esc(cfg().announcementBanner)}</span></div>` : ''}

          ${st.multiBranchEnabled ? `
            <div class="card row-between" style="padding:10px 14px;">
              <div class="small"><strong>🏢 Active Branch:</strong> ${esc(activeBranch()?.name || '')} <span class="muted">(${esc(activeBranch()?.area || '')})</span></div>
              <div class="chips-scroll" style="padding:0;">
                ${data.branches.filter((b) => b.active).map((b) => `<button type="button" class="filter-chip ${b.id === st.activeBranchId ? 'active' : ''}" data-act="select-branch" data-id="${esc(b.id)}">${esc(b.code)}</button>`).join('')}
              </div>
            </div>
          ` : ''}

          <div class="hero anim-rise">
            <img src="./assets/hero.jpg" alt="Progy meals" onerror="this.onerror=null;this.src='./assets/biryani.jpg';" />
            <div class="hero-overlay">
              <div class="hero-animated-wrap">
                ${progyEmblemHtml(false)}
                <div class="stack" style="gap:6px;flex:1;min-width:220px;">
                  <span class="chip-badge badge-emerald" style="align-self:flex-start;">50% BREACH PENALTY • 8 ODISHA LANGUAGES</span>
                  <h1>Contract-Verified Kitchens. Full Meal Traceability. Fair Refunds.</h1>
                </div>
              </div>
              <p>Order via PhonePe, GPay, Paytm, Card or COD with live map tracking, combos &amp; group cart bill-splitting.</p>
              <div class="row">
                <button class="btn" data-act="set-filter" data-filter="Favorites">❤️ ${esc(L().favorites)}</button>
                <a class="btn emerald" href="${APK_FILE}" download="${APK_FILENAME}">⬇ Android APK</a>
                <button class="btn outline" style="color:#fff;border-color:rgba(255,255,255,0.65);" data-act="set-tab" data-tab="TRACK_TRACE">${esc(L().trackTrace)}</button>
              </div>
            </div>
          </div>

          <input class="search-input" id="browse-search" value="${esc(ui.search)}" placeholder="${esc(L().searchPlaceholder)}" />

          ${st.allergyExclusions.length ? `<div class="row small"><span class="chip-badge badge-emerald">Active Exclusions:</span>${st.allergyExclusions.map((al) => `<span class="chip-badge badge-amber">${esc(al)}</span>`).join('')}<button class="pill-btn" data-act="open-drawer">Edit</button></div>` : ''}

          <div class="chips-scroll">
            ${BROWSE_FILTERS.map((f) => `<button class="filter-chip ${ui.filter === f ? 'active' : ''}" data-act="set-filter" data-filter="${esc(f)}">${f === 'Favorites' ? '❤️ ' : f === 'Fresh Vegetables' ? '🥬 ' : f === 'Vegan' ? '🌱 ' : ''}${esc(f)}</button>`).join('')}
          </div>

          ${ui.filter === 'Fresh Vegetables' ? produceSection : `
            <div class="row-between">
              <div><h3>Main Kitchens &amp; Meals</h3><div class="muted">${list.length} kitchen(s) • Sealed &amp; traceable</div></div>
              ${st.multiBranchEnabled ? `<button class="pill-btn" data-act="show-all-branches">View All Areas</button>` : ''}
            </div>
            <div class="grid-kitchens">
              ${list.length ? list.map((k) => {
                const effEta = k.eta + (k.busyMode ? (k.prepDelayMin || 15) : 0);
                return `
                  <div class="kitchen-card" data-act="open-menu" data-id="${esc(k.id)}">
                    <div class="kitchen-media">
                      <img src="${esc(k.img || './assets/tiffin.jpg')}" alt="${esc(k.name)}" onerror="this.onerror=null;this.src='./assets/tiffin.jpg';" />
                      <div class="top-left">${k.contractSigned ? `<span class="chip-badge badge-emerald">✓ Verified</span>` : `<span class="chip-badge badge-amber">Pending</span>`} ${k.busyMode ? `<span class="busy-badge">Busy +${k.prepDelayMin || 15}m</span>` : ''}</div>
                      <div class="bot-right">★ ${k.rating}</div>
                    </div>
                    <div class="kitchen-body">
                      <div class="row-between"><strong>${esc(k.name)}</strong><span class="chip-badge badge-slate">${effEta} min</span></div>
                      <div class="muted">${esc(k.specialty)}</div>
                      <div class="small muted">📍 ${esc(k.pickupAddress)}</div>
                      <div class="row-between" style="margin-top:4px;">
                        <span class="chip-badge badge-emerald-soft">Combos &amp; Sides</span>
                        <span style="color:var(--saffron);font-weight:700;font-size:12.5px;">View Menu →</span>
                      </div>
                    </div>
                  </div>
                `;
              }).join('') : `<div class="card stack"><div class="muted">No kitchens match this branch/filter.</div><button class="btn outline" data-act="set-filter" data-filter="All">Show All Kitchens</button></div>`}
            </div>
            ${sidesSection}
            ${produceSection}
          `}
        </div>
        <aside class="sticky-cart card">${renderCartHtml(false)}</aside>
      </div>
    `;
  }

  function renderDailyMeals() {
    const sc = ui.subConfig;
    return `
      <div class="stack">
        <div class="row-between">
          <div><h2>Daily Meal Subscriptions</h2><div class="muted">Fixed-slot tiffins from contract-verified kitchens</div></div>
          <span class="chip-badge badge-amber">Daily Meal</span>
        </div>
        ${data.subscriptions.map((s) => `
          <div class="card" style="border-color:${s.status === 'Active' ? 'var(--amber-bright)' : 'var(--slate-200)'};background:${s.status === 'Active' ? 'var(--amber-soft)' : 'var(--surface)'};">
            <div class="row-between">
              <div><h3>${esc(s.planName)}</h3><div class="muted">${esc(s.kitchenName)} • ${esc(s.mealType)} • ${esc(s.durationLabel)}</div></div>
              <span class="chip-badge ${s.status === 'Active' ? 'badge-emerald' : 'badge-slate'}">${esc(s.status)}</span>
            </div>
            <div class="small" style="margin-top:6px;"><strong>Slot:</strong> ${esc(s.timeSlot)} &nbsp;|&nbsp; <strong>₹${s.price}/meal</strong> &nbsp;|&nbsp; ${esc(s.deliveryAddress)}</div>
            <div class="chips-scroll" style="margin-top:8px;">
              ${s.upcomingDates.map((d, idx) => `<span class="chip-badge ${idx === 0 && s.status !== 'Active' ? 'badge-crimson' : 'badge-slate'}">${esc(d)}${idx === 0 && s.status !== 'Active' ? ' (Paused)' : ''}</span>`).join('')}
            </div>
            <div style="margin-top:10px;text-align:right;">
              <button class="btn outline" data-act="toggle-sub" data-id="${esc(s.id)}">${s.status === 'Active' ? 'Pause Tomorrow' : 'Resume Tomorrow'}</button>
            </div>
          </div>
        `).join('')}
        <div class="card stack">
          <h3>Configure New Plan</h3>
          <div class="grid-3">
            <div><label class="field-label">Meal Type</label><select id="sub-meal">${['Lunch', 'Dinner', 'Both'].map((v) => `<option ${sc.mealType === v ? 'selected' : ''}>${v}</option>`).join('')}</select></div>
            <div><label class="field-label">Duration</label><select id="sub-dur">${['5-day', '14-day', '30-day'].map((v) => `<option ${sc.duration === v ? 'selected' : ''}>${v}</option>`).join('')}</select></div>
            <div><label class="field-label">Time Slot</label><select id="sub-slot">${['8:00 AM – 8:45 AM', '12:30 PM – 1:15 PM', '7:30 PM – 8:15 PM'].map((v) => `<option ${sc.slot === v ? 'selected' : ''}>${v}</option>`).join('')}</select></div>
          </div>
        </div>
        <div class="grid-3">
          ${DAILY_TEMPLATES.map((t) => `
            <div class="card stack">
              <div class="row-between"><strong>${esc(t.title)}</strong><span style="color:var(--saffron-dark);font-weight:700;">₹${t.price}/meal</span></div>
              <div class="small" style="color:var(--emerald);font-weight:600;">${esc(t.cal)} • ${esc(t.kitchenName)}</div>
              <div class="muted">${esc(t.sub)}</div>
              <button class="btn full" data-act="subscribe" data-id="${esc(t.id)}">Subscribe Plan</button>
            </div>
          `).join('')}
        </div>
      </div>
    `;
  }

  function renderTrackTrace() {
    const order = data.orders.find((o) => o.id === ui.trackedOrderId) || data.orders[0];
    if (!order) return `<div class="card">No orders yet. Browse kitchens to place an order!</div>`;
    const meta = statusMeta(order.status);
    const pct = Math.round((meta.idx / 5) * 100);
    const lb = L();
    const steps = [lb.statusPlaced, 'Accepted', lb.statusPreparing, lb.statusReady, lb.statusOut, lb.statusDelivered];
    const otp = orderOtpCode(order);
    const riderX = 48 + Math.round((meta.idx / 5) * 264);
    const bt = order.batchTrace;
    const gmapsUrl = `https://www.google.com/maps/dir/?api=1&origin=${encodeURIComponent(order.pickupAddress)}&destination=${encodeURIComponent(order.dropOffAddress)}`;
    const mapplsUrl = `https://maps.mappls.com/direction?from=${encodeURIComponent(order.pickupAddress)}&to=${encodeURIComponent(order.dropOffAddress)}`;
    return `
      <div class="stack">
        <div class="row-between">
          <div><h2>${esc(L().trackTrace)}</h2><div class="muted">Live route map, tamper seal log, masked contact &amp; Meal Passport</div></div>
          ${data.orders.length > 1 ? `<select id="track-select" style="width:auto;">${data.orders.map((o) => `<option value="${esc(o.id)}" ${o.id === order.id ? 'selected' : ''}>${esc(o.id)} • ${esc(o.status)}</option>`).join('')}</select>` : ''}
        </div>

        <div class="card stack">
          <div class="row-between">
            <div><h3>${esc(order.id)} • ${esc(order.kitchenName)}</h3><div style="color:var(--saffron-dark);font-weight:700;">${esc(order.status.replace(/_/g, ' '))} ${order.scheduledSlot ? `• 🗓 ${esc(order.scheduledSlot)}` : ''} ${order.fulfillmentMode === 'PICKUP' ? '• 🏪 Self-Pickup' : ''}</div></div>
            <span class="chip-badge ${order.status === 'DELIVERED' ? 'badge-emerald' : 'badge-saffron'}">${order.status === 'DELIVERED' ? 'Delivered' : `ETA ${order.etaMinutes} min`}</span>
          </div>

          <div class="stepper">
            ${steps.map((lbl, i) => `<div class="step ${i < meta.idx ? 'done' : i === meta.idx ? 'current' : ''}"><div class="step-dot">${i <= meta.idx ? '✓' : i + 1}</div><span>${lbl}</span></div>`).join('')}
          </div>
          <div class="progress-track"><div class="progress-fill ${order.status === 'DELIVERED' ? 'done' : ''}" style="width:${pct}%;"></div></div>

          <div class="live-map-card">
            <svg class="live-map-svg" viewBox="0 0 360 150" role="img" aria-label="Live delivery route preview">
              <defs>
                <pattern id="grid" width="24" height="24" patternUnits="userSpaceOnUse">
                  <path d="M 24 0 L 0 0 0 24" fill="none" stroke="rgba(16,185,129,0.16)" stroke-width="1"/>
                </pattern>
              </defs>
              <rect width="360" height="150" fill="url(#grid)" />
              <path d="M 48 102 C 115 26, 235 124, 312 52" fill="none" stroke="rgba(15,23,42,0.16)" stroke-width="6" stroke-linecap="round" />
              <path d="M 48 102 C 115 26, 235 124, 312 52" fill="none" stroke="#10B981" stroke-width="3.5" stroke-dasharray="7 6" stroke-linecap="round" />
              <circle cx="48" cy="102" r="9" fill="#047857" />
              <text x="48" y="125" text-anchor="middle" font-size="10" font-weight="700" fill="#047857">Kitchen</text>
              <circle cx="312" cy="52" r="9" fill="#059669" />
              <text x="312" y="36" text-anchor="middle" font-size="10" font-weight="700" fill="#059669">You</text>
              <circle class="rider-pulse" cx="${riderX}" cy="${Math.round(78 + Math.sin(meta.idx) * 14)}" r="10" fill="rgba(2,132,199,0.3)" />
              <circle cx="${riderX}" cy="${Math.round(78 + Math.sin(meta.idx) * 14)}" r="6" fill="#0284C7" />
              <text x="${riderX}" y="${Math.round(62 + Math.sin(meta.idx) * 14)}" text-anchor="middle" font-size="10" font-weight="700" fill="#0284C7">🛵</text>
            </svg>
            <div class="row-between" style="padding:10px 14px;background:rgba(15,23,42,0.04);">
              <span class="small"><strong>Live Map Tracking:</strong> ${esc(order.deliveryPartnerName || 'Assigning Rider')}</span>
              <div class="row">
                <a class="pill-btn" href="${gmapsUrl}" target="_blank" rel="noopener">Google Maps ↗</a>
                <a class="pill-btn" href="${mapplsUrl}" target="_blank" rel="noopener">MapmyIndia ↗</a>
              </div>
            </div>
          </div>

          <div class="row-between" style="flex-wrap:wrap;gap:8px;">
            <span class="masked-call-badge">🔒 Masked Call: ${esc(order.maskedPhone || '+91-80-6192-XXXX')}</span>
            <div class="row">
              <button class="pill-btn soft" data-act="open-masked-call" data-id="${esc(order.id)}">📞 Masked Call / Chat</button>
              <button class="pill-btn" data-act="reorder" data-id="${esc(order.id)}">↻ ${esc(L().reorder)}</button>
            </div>
          </div>

          <div class="callout amber row-between" style="flex-wrap:wrap;gap:10px;">
            <div>
              <strong class="small">🔐 4-Digit Delivery Verification OTP</strong>
              <div class="small muted">Share this code with your rider only after inspecting the intact tamper seal.</div>
            </div>
            <span class="otp-badge">${esc(otp)}</span>
          </div>

          <div class="grid-3">
            <div class="callout slate"><div class="small muted">PICKUP</div><strong>${esc(order.pickupAddress)}</strong></div>
            <div class="callout slate"><div class="small muted">DROP-OFF</div><strong>${esc(order.dropOffAddress)}</strong></div>
            <div class="callout ${order.sealVerified ? 'emerald' : 'amber'}"><div class="small">TAMPER SEAL CODE</div><strong class="mono" style="font-size:16px;">${esc(order.tamperSealCode)}</strong><div class="small">${order.sealVerified ? 'Verified intact' : 'Pending pickup check'}</div></div>
          </div>
          ${order.handoffPhoto ? `<div class="callout emerald stack"><strong class="small">📸 Proof of Pickup / Delivery Handoff</strong><img src="${order.handoffPhoto}" class="thumb-preview" alt="Handoff proof photo" /></div>` : ''}
        </div>

        <div class="desktop-split two-col">
          <div class="card stack" style="border-color:var(--emerald-100);">
            <div class="row-between"><h3>Trace This Meal</h3><span class="chip-badge badge-emerald-soft">Traceable Batch</span></div>
            <div><span class="small muted">Ingredient Source</span><div><strong>${esc(bt.sourcedFrom)}</strong></div></div>
            <div><span class="small muted">FSSAI Batch ID &amp; Prep Time</span><div><strong class="mono">${esc(bt.fssaiBatchId)}</strong> • ${esc(bt.kitchenPrepTime)}</div></div>
            <div><span class="small muted">Chef &amp; Hygiene Temp Check</span><div><strong>${esc(bt.chefName)}</strong> • ${esc(bt.tempCheck)}</div></div>
            <div><span class="small muted">Tamper Seal Log</span><div>${esc(bt.sealLog)}</div></div>
          </div>
          <div class="card stack" style="border:1.5px solid var(--slate-200);">
            <div class="row-between">
              <div><div class="small mono" style="color:var(--saffron-dark);">MEAL PASSPORT &amp; RECEIPT</div><h2>${esc(order.id)}</h2><div class="muted">${esc(order.paymentMethod)} • ${esc(order.createdAt)}</div></div>
              <canvas id="passport-qr" width="84" height="84" style="border:1px solid var(--slate-200);border-radius:8px;"></canvas>
            </div>
            <div class="divider"></div>
            ${order.items.map((it) => `<div class="row-between"><span>${it.qty}x ${esc(it.name)}</span><strong>₹${it.price * it.qty}</strong></div>`).join('')}
            <div class="divider"></div>
            <div class="row-between small"><span>Packaging Fee</span><span>₹${order.packagingFee ?? 10}</span></div>
            <div class="row-between small"><span>Delivery Fee</span><span>${order.deliveryFee === 0 ? 'FREE' : '₹' + order.deliveryFee}</span></div>
            ${order.discount > 0 ? `<div class="row-between small" style="color:var(--emerald);"><span>Discount / Credits</span><span>−₹${order.discount}</span></div>` : ''}
            <div class="row-between small"><span>GST</span><span>₹${order.gst}</span></div>
            <div class="row-between"><strong>Total Paid</strong><strong style="color:var(--saffron-dark);">₹${order.total}</strong></div>
            <div class="callout slate mono small">Seal: ${esc(order.tamperSealCode)} • Batch: ${esc(bt.fssaiBatchId)} • Phone Protected</div>
          </div>
        </div>
      </div>
    `;
  }

  function renderOrders() {
    return `
      <div class="stack">
        <div class="row-between">
          <div><h2>${esc(L().orders)} &amp; Fair Returns</h2><div class="muted">1-tap reorder, loyalty credits (₹${data.loyaltyCredits}), &amp; proof-based refunds</div></div>
          <span class="chip-badge badge-emerald">Referral: ${esc(data.referralCode)}</span>
        </div>
        <div class="callout amber">${esc(cfg().refundPolicyText || REFUND_RULE)}</div>
        ${data.orders.map((o) => {
          const dsp = data.disputes.find((d) => d.orderId === o.id);
          return `
            <div class="card stack">
              <div class="row-between">
                <div><h3>${esc(o.id)} • ${esc(o.kitchenName)}</h3><div class="muted">${esc(o.createdAt)} • ${esc(o.paymentMethod)}${o.scheduledSlot ? ' • 🗓 ' + esc(o.scheduledSlot) : ''}</div></div>
                <span class="chip-badge ${o.status === 'DELIVERED' ? 'badge-emerald' : 'badge-saffron'}">${esc(o.status.replace(/_/g, ' '))}</span>
              </div>
              <div>${o.items.map((i) => `${i.qty}x ${esc(i.name)}`).join(', ')}</div>
              <div class="small"><strong>₹${o.total}</strong> • Seal <span class="mono">${esc(o.tamperSealCode)}</span> • <span class="masked-call-badge">🔒 ${esc(o.maskedPhone || '+91-80-6192-XXXX')}</span></div>
              ${o.hasTrustBadge ? `<div class="row"><span class="chip-badge badge-saffron">★ Customer Trust Badge</span><span class="muted small">Food ${o.rating.food}★ • Seal ${o.rating.seal}★ • Speed ${o.rating.speed}★</span>${(o.ratingTags || []).map((t) => `<span class="chip-badge badge-emerald-soft">${esc(t)}</span>`).join('')}</div>` : ''}
              ${dsp ? `<div class="callout ${dsp.status === 'VERIFIED_BREACH' ? 'crimson' : dsp.status === 'REJECTED' ? 'slate' : 'amber'}"><strong>Claim ${esc(dsp.id)}: ${esc(dsp.status)}</strong><div>${esc(dsp.reason)}</div><div class="small">${esc(dsp.resolutionNote || 'Awaiting owner verification')}</div></div>` : ''}
              <div class="row">
                <button class="btn emerald" data-act="reorder" data-id="${esc(o.id)}">↻ ${esc(L().reorder)}</button>
                <button class="btn outline" data-act="track-order" data-id="${esc(o.id)}">Map &amp; Passport</button>
                <button class="pill-btn soft" data-act="open-masked-call" data-id="${esc(o.id)}">📞 Support / Chat</button>
                ${o.status === 'DELIVERED' && !o.rating ? `<button class="btn" data-act="open-rating" data-id="${esc(o.id)}">★ Rate &amp; Earn ₹15</button>` : ''}
                ${o.status === 'DELIVERED' && !dsp ? `<button class="btn outline-crimson" data-act="open-dispute" data-id="${esc(o.id)}">Refund / Claim</button>` : ''}
              </div>
            </div>
          `;
        }).join('')}
      </div>
    `;
  }

  function renderKitchenForm(existing) {
    return `
      <form class="card stack" id="kitchen-contract-form" data-existing="${existing ? esc(existing.id) : ''}">
        <h3>Partner Kitchen Onboarding, KYC / FSSAI &amp; Payout Bank Details</h3>
        ${existing ? '' : `
          <div class="grid-3">
            <div><label class="field-label">Kitchen Name *</label><input class="input" name="name" required /></div>
            <div><label class="field-label">Owner Name *</label><input class="input" name="owner" required /></div>
            <div><label class="field-label">Phone</label><input class="input" name="phone" value="98000-00001" /></div>
          </div>
          <div><label class="field-label">Specialty</label><input class="input" name="specialty" value="North Indian • Daily Tiffin" /></div>
        `}
        <div class="grid-3">
          <div><label class="field-label">FSSAI / Hygiene ID *</label><input class="input" name="hygiene" value="${existing ? esc(existing.hygieneId) : 'FSSAI-OD-2026-'}" required /></div>
          <div><label class="field-label">${esc(L().uploadFssai)} *</label><input class="input" type="file" accept="image/png,image/jpeg,image/webp,application/pdf" id="kitchen-fssai-file" />
            <div class="small" id="kitchen-fssai-status" style="margin-top:4px;color:${ui.kitchenFssaiPhoto || existing?.fssaiCertUrl ? 'var(--emerald)' : 'var(--crimson)'};">
              ${ui.kitchenFssaiPhoto || existing?.fssaiCertUrl ? '✓ ' + esc(L().jobProofAttached) : '⚠ ' + esc(L().jobProofMissing)}
            </div>
            ${(ui.kitchenFssaiPhoto || existing?.fssaiCertUrl) && String(ui.kitchenFssaiPhoto || existing?.fssaiCertUrl).startsWith('data:image/')
              ? `<img src="${ui.kitchenFssaiPhoto || existing.fssaiCertUrl}" class="thumb-preview" style="margin-top:6px;max-height:110px;" alt="FSSAI proof preview" />`
              : ''}
          </div>
          <div><label class="field-label">Pickup Address</label><input class="input" name="address" value="${existing ? esc(existing.pickupAddress) : ''}" /></div>
        </div>
        <div class="callout slate stack" style="gap:8px;">
          <strong class="small">🏦 Payout Bank &amp; Settlement Details</strong>
          <div class="grid-3">
            <div><label class="field-label">Account Holder Name</label><input class="input" name="bankHolder" value="${esc(existing?.bankDetails?.holder || existing?.ownerName || '')}" placeholder="Name as per bank" /></div>
            <div><label class="field-label">Account Number</label><input class="input" name="bankAccount" value="${esc(existing?.bankDetails?.account || '')}" placeholder="e.g. 50100234567890" /></div>
            <div><label class="field-label">IFSC Code / UPI ID</label><input class="input" name="bankIfsc" value="${esc(existing?.bankDetails?.ifsc || '')}" placeholder="SBIN0001234 / name@upi" /></div>
          </div>
        </div>
        ${renderMultilingualContractBox('kitchen', 'crimson')}
        <div class="callout amber small">
          <strong>Bilingual Acceptance (English &amp; Odia):</strong><br/>
          EN: I accept the 50% automated refund penalty for verified spoilage, spills, or missing items.<br/>
          OR: ପ୍ରମାଣିତ ନଷ୍ଟ, ଛିଡ଼ିଯିବା ବା କମ୍ ଆଇଟମ୍ ପାଇଁ ମୁଁ ୫୦% ସ୍ୱୟଂଚାଳିତ ଜରିମାନା ସ୍ୱୀକାର କରୁଛି।
        </div>
        <label class="row" style="cursor:pointer;"><input type="checkbox" name="agreed" required /> <span class="small lang-${esc(ui.contractLang)}" dir="${ui.contractLang === 'ur' ? 'rtl' : 'ltr'}">${esc((MULTILINGUAL_CONTRACTS.kitchen[ui.contractLang] || MULTILINGUAL_CONTRACTS.kitchen.en).agree)}</span></label>
        <div><label class="field-label lang-${esc(ui.contractLang)}">${esc((MULTILINGUAL_CONTRACTS.kitchen[ui.contractLang] || MULTILINGUAL_CONTRACTS.kitchen.en).sig)}</label><input class="input" name="signature" placeholder="Type full name to sign" required /></div>
        <button class="btn emerald full" type="submit">Sign Contract &amp; Activate Kitchen</button>
      </form>
    `;
  }

  function renderKitchenHub() {
    ensureOwnerProfile();
    const canEnter = isVerifiedOwner() || ui.role === 'KITCHEN' || isPromotedAdmin();
    if (!canEnter) {
      return `<div class="card stack"><h3>Restricted Area</h3><div class="muted">The Kitchen Community Hub is only available to Kitchen team members, Branch Admins, and the Owner.</div></div>`;
    }
    const ownerMode = isVerifiedOwner();
    const adminMode = isPromotedAdmin();
    const posts = data.kitchenPosts || [];
    const jobApps = [...(data.jobApplications || [])].sort((a, b) => (a.status === 'PENDING' ? 0 : 1) - (b.status === 'PENDING' ? 0 : 1));
    const pendingJobsCount = jobApps.filter((a) => a.status === 'PENDING').length;
    const team = [...(data.teamMembers || [])].sort((a, b) => (b.permanent ? 10 : b.adminLevel === 'ADMIN' ? 5 : 0) + (b.rankScore || 0) - ((a.permanent ? 10 : a.adminLevel === 'ADMIN' ? 5 : 0) + (a.rankScore || 0)));
    const catLabels = { FESTIVE_SCHEME: '🎉 Festive Scheme', IDEA: '💡 New Idea', OFFER: '🏷 Promo / Banner', UPDATE: '📢 Kitchen Update' };
    const activeSub = (ui.hubTab === 'JOBS' && adminMode) ? 'JOBS' : (ui.hubTab === 'TEAM' ? 'TEAM' : 'POSTS');

    return `
      <div class="stack anim-rise">
        <div class="card row-between" style="flex-wrap:wrap;gap:10px;">
          <div>
            <h2 style="margin:0;">🎉 Kitchen Community Hub</h2>
            <div class="muted small">Festive schemes, banners, team ranks${adminMode ? ' &amp; job applications' : ''} — Kitchen &amp; Admin only.</div>
          </div>
          <div class="chips-scroll" style="padding:0;gap:8px;">
            <button type="button" class="filter-chip ${activeSub === 'POSTS' ? 'active' : ''}" data-act="hub-subtab" data-sub="POSTS">📢 Schemes &amp; Ideas (${posts.length})</button>
            <button type="button" class="filter-chip ${activeSub === 'TEAM' ? 'active' : ''}" data-act="hub-subtab" data-sub="TEAM">👥 Team Ranks (${team.length})</button>
            ${adminMode ? `<button type="button" class="filter-chip ${activeSub === 'JOBS' ? 'active' : ''}" data-act="hub-subtab" data-sub="JOBS">📋 Job Apps (${pendingJobsCount > 0 ? pendingJobsCount + ' new' : jobApps.length})</button>` : ''}
          </div>
        </div>

        ${activeSub === 'JOBS' && adminMode ? `
          <div class="card stack">
            <h3 style="margin:0;">📋 Job Applications (Admins Only)</h3>
            <div class="muted small">Inspect uploaded FSSAI code photo, signed contract paper photo, 50% cashback consent &amp; call approved applicants directly.</div>
          </div>
          ${jobApps.length === 0 ? `
            <div class="card stack" style="text-align:center;padding:28px 16px;">
              <div style="font-size:32px;">📂</div>
              <strong>No job applications submitted yet</strong>
              <div class="small muted">When kitchen or delivery applicants tap the Job button, upload their FSSAI code photo, contract paper photo, and phone number, they will appear here for Admin review.</div>
            </div>
          ` : `
            <div class="stack">
              ${jobApps.map((app) => {
                const stCls = app.status === 'APPROVED' ? 'badge-emerald' : app.status === 'REJECTED' ? 'badge-crimson' : 'badge-amber';
                const digits = String(app.phone || '').replace(/\D/g, '');
                const dialHref = digits.length === 10 ? `tel:+91${digits}` : `tel:+${digits}`;
                return `
                  <div class="card stack" style="border-color:${app.status === 'APPROVED' ? 'var(--emerald)' : 'var(--slate-200)'};">
                    <div class="row-between" style="flex-wrap:wrap;gap:8px;">
                      <div>
                        <strong style="font-size:16px;">${esc(app.applicantName)}</strong>
                        <div class="small muted">${esc(app.applyingRole)} • ${esc(app.applicantEmail || '')} • ${esc(app.submittedAt || '')}</div>
                      </div>
                      <span class="chip-badge ${stCls}">${esc(app.status)}</span>
                    </div>
                    <div class="phone-call-bar">
                      <div>
                        <div class="small muted">Applicant Phone</div>
                        <strong class="mono" style="font-size:15px;">${esc(app.phone)}</strong>
                      </div>
                      <a class="btn emerald" href="${dialHref}" style="text-decoration:none;min-height:44px;padding:0 16px;display:inline-flex;align-items:center;gap:6px;">📞 Call</a>
                    </div>
                    ${app.fssaiCode ? `<div class="small"><strong>FSSAI Code:</strong> <span class="mono">${esc(app.fssaiCode)}</span></div>` : ''}
                    <div class="job-photo-grid">
                      <div class="stack" style="gap:4px;">
                        <div class="small muted"><strong>FSSAI Code Photo</strong></div>
                        ${app.fssaiPhotoUrl ? `<img src="${app.fssaiPhotoUrl}" alt="FSSAI code photo" class="thumb-preview" style="max-height:160px;width:100%;object-fit:cover;" />` : '<div class="callout slate small">No photo</div>'}
                      </div>
                      <div class="stack" style="gap:4px;">
                        <div class="small muted"><strong>Contract Paper Photo</strong></div>
                        ${app.contractPhotoUrl ? `<img src="${app.contractPhotoUrl}" alt="Contract paper photo" class="thumb-preview" style="max-height:160px;width:100%;object-fit:cover;" />` : '<div class="callout slate small">No photo</div>'}
                      </div>
                    </div>
                    <div class="row" style="gap:8px;flex-wrap:wrap;">
                      <span class="chip-badge ${app.agreed50Percent ? 'badge-emerald' : 'badge-crimson'}">${app.agreed50Percent ? '✓ 50% Cashback / Quality Penalty Agreed' : '50% Penalty Missing'}</span>
                    </div>
                    ${app.notes ? `<div class="small" style="color:var(--slate-700);"><strong>Notes:</strong> ${esc(app.notes)}</div>` : ''}
                    <div class="row" style="gap:8px;flex-wrap:wrap;">
                      ${app.status !== 'APPROVED' ? `<button type="button" class="btn emerald" style="flex:1 1 120px;min-height:44px;" data-act="hub-app-status" data-id="${esc(app.id)}" data-status="APPROVED">Approve</button>` : ''}
                      ${app.status !== 'REJECTED' ? `<button type="button" class="btn outline" style="flex:1 1 120px;min-height:44px;color:var(--crimson);border-color:var(--crimson);" data-act="hub-app-status" data-id="${esc(app.id)}" data-status="REJECTED">Reject</button>` : ''}
                      <button type="button" class="pill-btn" style="color:var(--crimson);min-height:44px;" data-act="hub-app-delete" data-id="${esc(app.id)}">Delete</button>
                    </div>
                  </div>
                `;
              }).join('')}
            </div>
          `}
        ` : activeSub === 'POSTS' ? `
          <div class="card stack">
            <h3>Post a Festive Scheme, Idea, or Banner</h3>
            <form class="stack" id="kitchen-hub-post-form">
              <div class="grid-2" style="gap:10px;">
                <div>
                  <label class="field-label" for="hub-post-title">Title *</label>
                  <input class="input" id="hub-post-title" name="title" placeholder="e.g., Raja Festival Thali Combo" required />
                </div>
                <div>
                  <label class="field-label" for="hub-post-category">Category *</label>
                  <select class="input" id="hub-post-category" name="category">
                    <option value="FESTIVE_SCHEME">Festive Scheme</option>
                    <option value="IDEA">New Idea</option>
                    <option value="OFFER">Promo / Banner</option>
                    <option value="UPDATE">Kitchen Update</option>
                  </select>
                </div>
              </div>
              <div>
                <label class="field-label" for="hub-post-body">Details / Proposal *</label>
                <textarea class="input" id="hub-post-body" name="body" rows="3" placeholder="Share your dish idea, festive packaging plan, or branch discount proposal..." required></textarea>
              </div>
              <div class="row-between" style="flex-wrap:wrap;gap:10px;align-items:center;">
                <div style="flex:1 1 220px;">
                  <label class="field-label" for="hub-post-banner">Photo / Banner (Optional — PNG/JPG/WEBP ≤ 5 MB)</label>
                  <input class="input" id="hub-post-banner" type="file" accept="image/png,image/jpeg,image/webp" />
                  ${ui.hubPostBanner ? `<div class="small" style="color:var(--emerald);margin-top:4px;">✓ Banner attached</div>` : ''}
                </div>
                <button type="submit" class="btn emerald" style="min-height:46px;">Publish Post</button>
              </div>
              ${ui.hubPostBanner ? `<img src="${ui.hubPostBanner}" class="thumb-preview" style="max-height:180px;" alt="Banner preview" />` : ''}
            </form>
          </div>

          <div class="grid-2" style="gap:14px;">
            ${posts.map((p) => `
              <div class="card stack" style="border-color:${p.status === 'FEATURED' ? 'var(--saffron)' : 'var(--slate-200)'};">
                ${p.bannerUrl ? `<img src="${esc(p.bannerUrl)}" alt="${esc(p.title)}" class="thumb-preview" style="max-height:180px;width:100%;object-fit:cover;" onerror="this.onerror=null;this.src='./assets/hero.jpg';" />` : ''}
                <div class="row-between" style="gap:6px;flex-wrap:wrap;">
                  <div class="row" style="gap:6px;flex-wrap:wrap;">
                    <span class="chip-badge ${p.status === 'FEATURED' ? 'badge-saffron' : 'badge-emerald'}">${esc(catLabels[p.category] || p.category)}</span>
                    ${p.status === 'FEATURED' ? '<span class="chip-badge badge-saffron">★ FEATURED</span>' : ''}
                  </div>
                  <span class="small muted">${esc(p.createdAt || '')}</span>
                </div>
                <strong style="font-size:16px;">${esc(p.title)}</strong>
                <div class="small" style="color:var(--slate-700);white-space:pre-wrap;">${esc(p.body)}</div>
                <div class="small muted">By <strong>${esc(p.authorName)}</strong> (${esc(p.authorRank || 'Kitchen')}) • ${esc(p.kitchenName || 'All Branches')}</div>
                <div class="row-between" style="flex-wrap:wrap;gap:8px;margin-top:auto;">
                  <button type="button" class="pill-btn" data-act="hub-like-post" data-id="${esc(p.id)}">❤ Support (${p.likes || 0})</button>
                  <div class="row" style="gap:6px;">
                    ${adminMode ? `<button type="button" class="pill-btn soft" data-act="hub-feature-post" data-id="${esc(p.id)}">${p.status === 'FEATURED' ? 'Unfeature' : 'Feature'}</button>` : ''}
                    ${adminMode || p.authorEmail === currentUserEmail() ? `<button type="button" class="pill-btn" style="color:var(--crimson);" data-act="hub-delete-post" data-id="${esc(p.id)}">Delete</button>` : ''}
                  </div>
                </div>
              </div>
            `).join('')}
          </div>
        ` : `
          ${adminMode ? `
            <div class="card stack">
              <h3>Add Branch Manager / Kitchen Member</h3>
              <form class="grid-3" id="hub-add-member-form" style="gap:10px;align-items:end;">
                <div><label class="field-label">Full Name *</label><input class="input" name="name" placeholder="Manager or chef name" required /></div>
                <div><label class="field-label">Email *</label><input class="input" name="email" type="email" placeholder="member@domain.com" required /></div>
                <div><label class="field-label">Title / Badge</label><input class="input" name="rankTitle" placeholder="Branch Manager / Chef" value="Branch Manager" /></div>
                <div><label class="field-label">Level</label>
                  <select class="input" name="adminLevel">
                    ${ownerMode ? '<option value="ADMIN">Admin</option>' : ''}
                    <option value="MANAGER">Branch Manager</option>
                    <option value="WORKER">Worker</option>
                  </select>
                </div>
                <div><label class="field-label">Rank (1–5)</label>
                  <select class="input" name="rankScore">
                    <option value="5">5 ★</option><option value="4" selected>4 ★</option><option value="3">3 ★</option><option value="2">2 ★</option><option value="1">1 ★</option>
                  </select>
                </div>
                <button type="submit" class="btn emerald" style="min-height:44px;">+ Add to Roster</button>
              </form>
            </div>
          ` : ''}

          <div class="stack">
            ${team.map((m) => {
              const isPerm = Boolean(m.permanent || isPermanentOwnerEmail(m.email));
              const badgeText = m.kicked ? 'REMOVED' : isPerm ? 'PERMANENT OWNER' : m.adminLevel === 'ADMIN' ? 'ADMIN' : m.adminLevel === 'MANAGER' ? 'BRANCH MANAGER' : 'WORKER';
              const badgeCls = m.kicked ? 'badge-crimson' : isPerm ? 'badge-saffron' : m.adminLevel === 'ADMIN' ? 'badge-emerald' : 'badge-slate';
              const canEdit = !isPerm && (ownerMode || (adminMode && m.adminLevel !== 'ADMIN'));
              const stars = '★'.repeat(Math.max(1, Math.min(5, m.rankScore || 3))) + '☆'.repeat(Math.max(0, 5 - Math.max(1, Math.min(5, m.rankScore || 3))));
              const kName = data.kitchens.find((k) => k.id === m.kitchenId)?.name || 'All Branches';
              return `
                <div class="card stack" style="border-color:${m.kicked ? 'var(--crimson)' : 'var(--slate-200)'};">
                  <div class="row-between" style="flex-wrap:wrap;gap:8px;">
                    <div>
                      <strong>${esc(m.name)}</strong>
                      <div class="small muted">${isPerm ? 'Verified Super Admin' : esc(m.email)} • ${esc(m.rankTitle || 'Kitchen Team')} • ${esc(kName)}</div>
                    </div>
                    <span class="chip-badge ${badgeCls}">${badgeText}</span>
                  </div>
                  <div class="row-between" style="flex-wrap:wrap;gap:8px;align-items:center;">
                    <span class="small" style="color:var(--saffron-dark);font-weight:700;">Rank: ${stars} (${m.rankScore || 3}/5)</span>
                    ${canEdit ? `
                      <div class="row" style="gap:6px;flex-wrap:wrap;">
                        ${[1, 2, 3, 4, 5].map((sc) => `<button type="button" class="pill-btn ${m.rankScore === sc ? 'primary' : ''}" data-act="hub-rank-member" data-id="${esc(m.id)}" data-score="${sc}">${sc}★</button>`).join('')}
                        ${ownerMode && m.adminLevel !== 'ADMIN' ? `<button type="button" class="pill-btn soft" data-act="hub-level-member" data-id="${esc(m.id)}" data-level="ADMIN">Promote Admin</button>` : ''}
                        ${m.adminLevel !== 'MANAGER' ? `<button type="button" class="pill-btn" data-act="hub-level-member" data-id="${esc(m.id)}" data-level="MANAGER">Set Manager</button>` : ''}
                        ${m.adminLevel !== 'WORKER' ? `<button type="button" class="pill-btn" data-act="hub-level-member" data-id="${esc(m.id)}" data-level="WORKER">Set Worker</button>` : ''}
                        <button type="button" class="pill-btn" style="color:${m.kicked ? 'var(--emerald)' : 'var(--crimson)'};" data-act="hub-toggle-kick" data-id="${esc(m.id)}">${m.kicked ? 'Restore' : 'Kick Out'}</button>
                      </div>
                    ` : ''}
                  </div>
                </div>
              `;
            }).join('')}
          </div>
        `}
      </div>
    `;
  }

  function renderKitchenView() {
    const k = activeKitchen();
    const kOrders = data.orders.filter((o) => o.kitchenId === k.id);
    const kDisputes = data.disputes.filter((d) => d.kitchenId === k.id && d.status === 'VERIFIED_BREACH');
    const gross = kOrders.reduce((s, o) => s + o.total, 0);
    const penalties = kDisputes.reduce((s, d) => s + d.penaltyAmount, 0);
    const net = Math.max(0, gross - penalties);

    const pendingBanner = ui.authSession?.verificationStatus === 'Pending Verification' && ui.role === 'KITCHEN'
      ? `<div class="pending-banner"><div><strong>⏳ Account Status: Pending Verification</strong><div class="small">Your FSSAI license &amp; business profile are awaiting admin approval before going live to customers.</div></div><span class="chip-badge badge-amber">Pending Verification</span></div>`
      : '';
    const switcher = `${pendingBanner}
      <div class="card stack">
        <div class="row-between">
          <div><h2>${esc(k.name)}</h2><div class="muted">${esc(k.hygieneId)} • ${esc(k.ownerName)} • ETA ${k.eta + (k.busyMode ? (k.prepDelayMin || 15) : 0)}m</div></div>
          <div class="row">
            ${k.busyMode ? `<span class="busy-badge">Busy +${k.prepDelayMin || 15}m</span>` : ''}
            ${k.contractSigned ? `<span class="chip-badge badge-emerald">✓ Verified</span>` : `<span class="chip-badge badge-amber">Pending</span>`}
          </div>
        </div>
        <div class="row-between" style="flex-wrap:wrap;gap:8px;padding:8px 12px;border-radius:12px;background:var(--slate-100);">
          <label class="toggle-row" style="min-height:36px;flex:1;">
            <span class="small"><strong>🔥 Busy Mode (+15 min prep delay)</strong> — prevents cancellations during peak rush</span>
            <span class="switch"><input type="checkbox" data-act="toggle-busy-mode" data-id="${esc(k.id)}" ${k.busyMode ? 'checked' : ''} /><span class="switch-slider"></span></span>
          </label>
        </div>
        ${isVerifiedOwner() ? `
        <div class="chips-scroll">
          ${data.kitchens.map((it) => `<button class="filter-chip ${it.id === k.id && !ui.newKitchenMode ? 'active' : ''}" data-act="select-kitchen" data-id="${esc(it.id)}">${esc(it.name)}${it.contractSigned ? '' : ' (Unsigned)'}</button>`).join('')}
          <button class="filter-chip ${ui.newKitchenMode ? 'active' : ''}" data-act="toggle-new-kitchen">+ New Kitchen Onboarding</button>
        </div>` : ''}
      </div>
    `;

    if (ui.newKitchenMode) return `<div class="stack">${switcher}${renderKitchenForm(null)}</div>`;
    if (!k.contractSigned || ui.kitchenTab === 'CONTRACT') {
      return `<div class="stack">${switcher}${!k.contractSigned
        ? `<div class="callout amber">Mandatory Step: Sign the Progy Quality Assurance Contract (50% penalty clause) to unlock Active Orders &amp; Payouts.</div>${renderKitchenForm(k)}`
        : `<div class="card stack" style="border-color:var(--emerald-bright);">
            <div class="row-between"><h3>Signed Quality Assurance Contract</h3><span class="chip-badge badge-emerald">Verified</span></div>
            <div class="callout emerald"><strong>${esc(k.name)}</strong> • Signed by <strong>${esc(k.signature)}</strong> on ${esc(k.signedAt)}</div>
            ${renderMultilingualContractBox('kitchen', 'crimson')}
          </div>`}</div>`;
    }
    if (ui.kitchenTab === 'MENU_MGMT') {
      return `<div class="stack">${switcher}
        <div class="row-between">
          <div><h3>Daily Menu, Stock &amp; One-Tap "Out of Stock"</h3><div class="muted">Pause dishes immediately, star today's specials, or add new items</div></div>
          <button class="btn emerald" data-act="open-add-menu" data-kit="${esc(k.id)}">+ Add Daily Dish</button>
        </div>
        ${k.menuItems.map((it) => `
          <div class="card stack ${it.available === false ? 'oos-card' : ''}">
            <div class="row-between">
              <div class="row"><span class="veg-dot ${it.isVeg ? '' : 'nonveg'}"></span><strong>${esc(it.name)}</strong>${it.dailySpecial ? '<span class="chip-badge badge-saffron">★ Special</span>' : ''}${it.available === false ? '<span class="chip-badge badge-crimson">Out of Stock</span>' : ''}</div>
              <strong>₹${it.price}</strong>
            </div>
            <div class="small muted">${esc(it.desc)}</div>
            <div class="row-between" style="flex-wrap:wrap;gap:8px;">
              <label class="toggle-row small" style="min-height:36px;">
                <span>${it.available === false ? 'Paused (Out of Stock)' : 'Available Now'}</span>
                <span class="switch"><input type="checkbox" data-act="toggle-item-stock" data-kit="${esc(k.id)}" data-item="${esc(it.id)}" ${it.available !== false ? 'checked' : ''} /><span class="switch-slider"></span></span>
              </label>
              <div class="row">
                <button class="pill-btn" data-act="toggle-special" data-kit="${esc(k.id)}" data-item="${esc(it.id)}">★ Special</button>
                <button class="pill-btn soft" data-act="refresh-today" data-kit="${esc(k.id)}" data-item="${esc(it.id)}">Today</button>
                <button class="pill-btn" data-act="delete-menu" data-kit="${esc(k.id)}" data-item="${esc(it.id)}" style="color:var(--crimson);">Delete</button>
              </div>
            </div>
          </div>
        `).join('')}
      </div>`;
    }
    if (ui.kitchenTab === 'DAILY_MEALS') {
      const subs = data.subscriptions.filter((s) => s.kitchenId === k.id);
      return `<div class="stack">${switcher}
        <div class="row-between"><h3>Daily Meal Prep Schedule</h3><button class="btn emerald" data-act="batch-ready">Batch Mark Ready</button></div>
        ${subs.length ? subs.map((s) => `<div class="card row-between"><div><strong>${esc(s.planName)}</strong><div class="muted">${esc(s.mealType)} • ${esc(s.timeSlot)} • ${esc(s.deliveryAddress)}</div></div><span class="chip-badge ${s.status === 'Active' ? 'badge-emerald' : 'badge-slate'}">${esc(s.status)}</span></div>`).join('') : `<div class="card muted">No active daily meal subscriptions assigned to ${esc(k.name)}.</div>`}
      </div>`;
    }
    if (ui.kitchenTab === 'PAYOUT_LEDGER') {
      const commission = Math.round(gross * 0.12);
      const netAfterComm = Math.max(0, gross - commission - penalties);
      return `<div class="stack">${switcher}
        <div class="grid-3">
          <div class="card"><div class="metric-lbl">Gross Sales</div><div class="metric-val">₹${gross}</div></div>
          <div class="card"><div class="metric-lbl">Platform Commission (12%)</div><div class="metric-val" style="color:var(--saffron-dark);">-₹${commission}</div></div>
          <div class="card"><div class="metric-lbl">50% Quality Penalties</div><div class="metric-val" style="color:var(--crimson);">-₹${penalties}</div></div>
        </div>
        <div class="card row-between" style="border-color:var(--emerald);">
          <div>
            <div class="metric-lbl">Net Daily Payout</div>
            <div class="metric-val" style="color:var(--emerald);">₹${netAfterComm}</div>
          </div>
          <div class="small muted" style="text-align:right;">
            <strong>Settlement Account:</strong><br/>
            ${esc(k.bankDetails?.holder || k.ownerName)}<br/>
            ${esc(k.bankDetails?.account || 'Add bank details in Contract tab')} ${k.bankDetails?.ifsc ? `(${esc(k.bankDetails.ifsc)})` : ''}
          </div>
        </div>
        <div class="card table-wrap">
          <h3>Daily Order Payout Breakdown</h3>
          <table><thead><tr><th>Order</th><th>Status</th><th>Seal</th><th>Amount</th><th>Commission</th><th>Penalty</th></tr></thead><tbody>
            ${kOrders.map((o) => {
              const b = kDisputes.find((d) => d.orderId === o.id);
              const comm = Math.round(o.total * 0.12);
              return `<tr><td class="mono">${esc(o.id)}</td><td>${esc(o.status)}</td><td class="mono">${esc(o.tamperSealCode)}</td><td>₹${o.total}</td><td>-₹${comm}</td><td style="color:${b ? 'var(--crimson)' : 'var(--emerald)'};">${b ? `-₹${b.penaltyAmount} (50%)` : 'Clean'}</td></tr>`;
            }).join('') || '<tr><td colspan="6" class="muted">No orders yet.</td></tr>'}
          </tbody></table>
        </div>
      </div>`;
    }
    const kdsToolbar = `
      <div class="card row-between" style="flex-wrap:wrap;gap:8px;padding:10px 14px;">
        <div class="row">
          <button type="button" class="btn ${ui.kdsMode ? 'emerald' : 'outline'}" data-act="toggle-kds">${ui.kdsMode ? '🖥 KDS Large-Text ON' : '🖥 Open Kitchen Display (KDS)'}</button>
          <button type="button" class="pill-btn soft" data-act="kds-chime">🔔 Test Audio Alert</button>
        </div>
        <span class="small muted">${kOrders.filter((o) => o.status !== 'DELIVERED').length} active tickets</span>
      </div>
    `;
    if (ui.kdsMode) {
      const kdsOrders = kOrders.filter((o) => o.status !== 'DELIVERED');
      return `<div class="stack">${switcher}${kdsToolbar}
        <div class="kds-board">
          <div class="row-between">
            <h2 style="color:#fff;margin:0;">🍳 ${esc(L().kdsTitle)}</h2>
            <span class="chip-badge badge-amber">AUDIO ALERTS ACTIVE</span>
          </div>
          <div class="kds-grid">
            ${kdsOrders.length ? kdsOrders.map((o) => {
              const cls = o.status === 'PLACED' ? 'urgent' : o.status === 'READY_FOR_PICKUP' ? 'ready' : '';
              return `
                <div class="kds-ticket ${cls}">
                  <div class="row-between">
                    <span class="kds-ticket-title">${esc(o.id)}</span>
                    <span class="chip-badge ${o.status === 'READY_FOR_PICKUP' ? 'badge-emerald' : 'badge-amber'}">${esc(o.status.replace(/_/g, ' '))}</span>
                  </div>
                  <div class="stack" style="gap:4px;">
                    ${o.items.map((i) => `<div class="kds-item-line">${i.qty}× ${esc(i.name)}</div>`).join('')}
                  </div>
                  <div class="small" style="opacity:0.8;">Seal: <strong class="mono">${esc(o.tamperSealCode)}</strong> • ${esc(o.scheduledSlot || o.fulfillmentMode || 'INSTANT')}</div>
                  ${o.status === 'PLACED' ? `<button class="btn kds-big-btn" data-act="k-advance" data-id="${esc(o.id)}" data-next="ACCEPTED">ACCEPT ORDER</button>` : ''}
                  ${o.status === 'ACCEPTED' ? `<button class="btn amber kds-big-btn" data-act="k-advance" data-id="${esc(o.id)}" data-next="PREPARING">START COOKING</button>` : ''}
                  ${o.status === 'PREPARING' ? `<button class="btn emerald kds-big-btn" data-act="k-seal" data-id="${esc(o.id)}">PACKED &amp; SEAL READY</button>` : ''}
                  ${o.status === 'QUALITY_CHECKED' ? `<button class="btn emerald kds-big-btn" data-act="k-seal" data-id="${esc(o.id)}">SEAL BAG &amp; READY</button>` : ''}
                </div>
              `;
            }).join('') : '<div class="muted" style="color:#CBD5E1;font-size:18px;">All caught up! Zero pending kitchen tickets.</div>'}
          </div>
        </div>
      </div>`;
    }
    return `<div class="stack">${switcher}${kdsToolbar}
      ${kOrders.length ? kOrders.map((o) => `
        <div class="card stack">
          <div class="row-between"><strong>${esc(o.id)} • ₹${o.total}</strong><span class="chip-badge badge-saffron">${esc(o.status.replace(/_/g, ' '))}</span></div>
          <div>${o.items.map((i) => `${i.qty}x ${esc(i.name)}`).join(', ')}</div>
          <div class="callout slate small"><strong>${esc(o.customerName)}</strong> • Masked: ${esc(o.maskedPhone || '+91-80-6192-XXXX')} • ${esc(o.paymentMethod)}<br/>Deliver to: ${esc(o.dropOffAddress)}</div>
          <div class="row-between" style="flex-wrap:wrap;gap:8px;">
            <span class="small mono" style="color:var(--emerald);">Batch: ${esc(o.batchTrace.fssaiBatchId)} • Seal: ${esc(o.tamperSealCode)}</span>
            <div class="row">
              <button class="pill-btn soft" data-act="open-masked-call" data-id="${esc(o.id)}">📞 Masked Chat</button>
              ${o.status === 'PLACED' ? `<button class="btn" data-act="k-advance" data-id="${esc(o.id)}" data-next="ACCEPTED">Accept Order</button>` : ''}
              ${o.status === 'ACCEPTED' ? `<button class="btn" data-act="k-advance" data-id="${esc(o.id)}" data-next="PREPARING">Start Preparing</button>` : ''}
              ${o.status === 'PREPARING' ? `<button class="btn amber" data-act="k-advance" data-id="${esc(o.id)}" data-next="QUALITY_CHECKED">Quality &amp; Temp Check</button>` : ''}
              ${o.status === 'QUALITY_CHECKED' ? `<button class="btn emerald" data-act="k-seal" data-id="${esc(o.id)}">Seal Bag &amp; Ready</button>` : ''}
            </div>
          </div>
        </div>
      `).join('') : `<div class="card muted">No orders for ${esc(k.name)} yet. Place one in Customer mode!</div>`}
    </div>`;
  }

  function renderDeliveryForm(existing) {
    const idProof = ui.deliveryIdPhoto || existing?.idProofUrl || '';
    return `
      <form class="card stack" id="delivery-contract-form" data-existing="${existing ? esc(existing.id) : ''}">
        <h3>Progy Delivery Partner Handling &amp; Seal Contract</h3>
        <div class="grid-3">
          <div><label class="field-label">Full Name *</label><input class="input" name="fullName" value="${existing ? esc(existing.fullName) : ''}" placeholder="Enter full legal name" required /></div>
          <div><label class="field-label">Phone Number (10 digits)</label><input class="input" name="phone" inputmode="numeric" maxlength="10" value="${existing ? esc(existing.phoneOrId) : ''}" placeholder="10-digit mobile" required /></div>
          <div><label class="field-label">Vehicle</label><select name="vehicle">${['Bike', 'Scooter', 'EV Cycle'].map((v) => `<option ${existing?.vehicleType === v ? 'selected' : ''}>${v}</option>`).join('')}</select></div>
        </div>
        <div class="grid-3">
          <div><label class="field-label">ID / License Ref</label><input class="input" name="license" value="${existing ? esc(existing.licenseOrId) : ''}" placeholder="DL / ID Number" required /></div>
          <div style="grid-column:span 2;"><label class="field-label">Service Area</label><input class="input" name="area" value="${existing ? esc(existing.serviceArea) : ''}" placeholder="e.g. Saheed Nagar &amp; Central" required /></div>
        </div>
        <div class="upload-box">
          <div class="row-between" style="flex-wrap:wrap;gap:6px;">
            <label class="field-label" style="margin:0;">${esc(L().uploadId)}</label>
            <span class="chip-badge ${idProof ? 'badge-emerald' : 'badge-amber'}">${idProof ? '✓ ' + esc(L().jobProofAttached) : esc(L().jobProofMissing)}</span>
          </div>
          <input class="input" id="job-proof-file" type="file" data-proof-role="DELIVERY" accept="image/png,image/jpeg,image/webp,application/pdf" />
          ${idProof && idProof.startsWith('data:image/') ? `<img src="${idProof}" class="thumb-preview" style="max-height:140px;" alt="ID proof preview" />` : ''}
        </div>
        ${renderMultilingualContractBox('delivery', 'emerald')}
        <label class="row" style="cursor:pointer;"><input type="checkbox" name="agreed" required /> <span class="small lang-${esc(ui.contractLang)}" dir="${ui.contractLang === 'ur' ? 'rtl' : 'ltr'}">${esc((MULTILINGUAL_CONTRACTS.delivery[ui.contractLang] || MULTILINGUAL_CONTRACTS.delivery.en).agree)}</span></label>
        <div><label class="field-label lang-${esc(ui.contractLang)}">${esc((MULTILINGUAL_CONTRACTS.delivery[ui.contractLang] || MULTILINGUAL_CONTRACTS.delivery.en).sig)}</label><input class="input" name="signature" placeholder="Type full name to sign" required /></div>
        <button class="btn emerald full" type="submit">Sign Handling Contract &amp; Join</button>
      </form>
    `;
  }

  function renderDeliveryView() {
    const p = activePartner();
    const pendingBanner = ui.authSession?.verificationStatus === 'Pending Verification' && ui.role === 'DELIVERY'
      ? `<div class="pending-banner"><div><strong>⏳ Account Status: Pending Verification</strong><div class="small">Your identity/driving license is awaiting admin approval before accepting live deliveries.</div></div><span class="chip-badge badge-amber">Pending Verification</span></div>`
      : '';
    const switcher = `${pendingBanner}
      <div class="card stack">
        <div class="row-between">
          <div><h2>${esc(p.fullName)}</h2><div class="muted">${esc(p.vehicleType)} • ${esc(p.licenseOrId)}</div></div>
          ${p.contractSigned ? `<span class="chip-badge badge-emerald">✓ Contract Verified</span>` : `<span class="chip-badge badge-amber">Pending Contract</span>`}
        </div>
        ${isVerifiedOwner() ? `
        <div class="chips-scroll">
          ${data.deliveryPartners.map((it) => `<button class="filter-chip ${it.id === p.id && !ui.newPartnerMode ? 'active' : ''}" data-act="select-partner" data-id="${esc(it.id)}">${esc(it.fullName)}</button>`).join('')}
          <button class="filter-chip ${ui.newPartnerMode ? 'active' : ''}" data-act="toggle-new-partner">+ New Partner</button>
        </div>` : ''}
      </div>
    `;
    if (ui.newPartnerMode) return `<div class="stack">${switcher}${renderDeliveryForm(null)}</div>`;
    if (!p.contractSigned || ui.deliveryTab === 'CONTRACT') {
      return `<div class="stack">${switcher}${!p.contractSigned ? renderDeliveryForm(p) : `<div class="card stack" style="border-color:var(--emerald-bright);"><h3>Signed Handling & Seal Contract</h3><div class="callout emerald">Signed by <strong>${esc(p.signature)}</strong> • ${esc(p.signedAt)}</div>${renderMultilingualContractBox('delivery', 'emerald')}</div>`}</div>`;
    }
    if (ui.deliveryTab === 'ACTIVE_DELIVERY') {
      const active = data.orders.filter((o) => o.deliveryPartnerId === p.id && o.status !== 'DELIVERED');
      return `<div class="stack">${switcher}
        ${active.length ? active.map((o) => `
          <div class="card stack">
            <div class="row-between"><h3>${esc(o.id)} • ${esc(o.kitchenName)}</h3><span class="chip-badge ${o.sealVerified ? 'badge-emerald' : 'badge-amber'}">${o.sealVerified ? 'Seal Verified' : 'Check Seal'}</span></div>
            <div class="progress-track"><div class="progress-fill" style="width:${o.status === 'PICKED_UP' ? '78' : '35'}%;"></div></div>
            <div class="small"><strong>Tamper Seal:</strong> <span class="mono">${esc(o.tamperSealCode)}</span> • Masked: <span class="mono">${esc(o.maskedPhone || '+91-80-6192-XXXX')}</span> • ${esc(o.paymentMethod)}${o.batchGroupId ? ' • <span class="chip-badge badge-emerald-soft">Batched +₹20</span>' : ''}</div>
            <div class="row">
              <button class="pill-btn" data-act="copy" data-text="${esc(o.pickupAddress)}">📋 Copy Pickup</button>
              <button class="pill-btn" data-act="copy" data-text="${esc(o.dropOffAddress)}">📋 Copy Drop-off</button>
              <button class="pill-btn soft" data-act="open-masked-call" data-id="${esc(o.id)}">📞 Masked Call / Chat</button>
            </div>
            <div class="callout emerald small stack">
              <strong>📸 Proof of Pickup / Delivery Photo (Prevents Spillage Disputes)</strong>
              <input type="file" accept="image/*" class="handoff-file" data-order-id="${esc(o.id)}" />
              ${o.handoffPhoto ? `<img src="${o.handoffPhoto}" class="thumb-preview" alt="Uploaded handoff proof" />` : '<span class="muted">Optional photo proof attached directly to this order.</span>'}
            </div>
            ${o.status !== 'PICKED_UP'
              ? `<button class="btn emerald full" data-act="confirm-pickup" data-id="${esc(o.id)}">Confirm Tamper Seal Intact &amp; Pick Up</button>`
              : `
                <div class="callout amber row-between" style="flex-wrap:wrap;gap:8px;">
                  <div>
                    <strong class="small">🔐 Enter Customer 4-Digit Delivery OTP</strong>
                    <div class="small muted">Protects against wrong-address handoffs</div>
                  </div>
                  <div class="row">
                    <input class="otp-input" type="text" inputmode="numeric" maxlength="4" id="otp-input-${esc(o.id)}" placeholder="0000" aria-label="4-digit Delivery OTP" />
                    <button class="btn" data-act="verify-deliver-otp" data-id="${esc(o.id)}">Verify &amp; Deliver (+₹${o.batchGroupId ? 65 : 45})</button>
                  </div>
                </div>
              `}
          </div>
        `).join('') : `<div class="card muted">No active deliveries. Accept a pickup or use Auto-Assign Batch on the Pickups tab.</div>`}
      </div>`;
    }
    if (ui.deliveryTab === 'RETURNS_EARNINGS') {
      const incentive = Math.floor((p.onTimeStreak || 0) / 3) * 30;
      const basePay = (p.completedDeliveries || 0) * 45;
      return `<div class="stack">${switcher}
        <div class="grid-3">
          <div class="card"><div class="metric-lbl">Completed Drops</div><div class="metric-val">${p.completedDeliveries}</div></div>
          <div class="card"><div class="metric-lbl">Today's Earnings</div><div class="metric-val" style="color:var(--emerald);">₹${p.earnings}</div></div>
          <div class="card"><div class="metric-lbl">On-Time Streak</div><div class="metric-val" style="color:var(--saffron-dark);">${p.onTimeStreak} 🔥</div></div>
        </div>
        <div class="callout emerald row-between" style="flex-wrap:wrap;gap:8px;">
          <div class="small"><strong>Per-Drop Incentive Breakdown:</strong> Base ₹45/drop (₹${basePay}) • Batch Bonus +₹20/batch • 3-Drop Streak Bonus ₹30 (Earned: ₹${incentive})</div>
          <span class="chip-badge badge-emerald">Next bonus: ${3 - ((p.onTimeStreak || 0) % 3)} drop(s)</span>
        </div>
        <h3>Disputed Return Verification</h3>
        ${data.disputes.length ? data.disputes.map((d) => `
          <div class="card stack">
            <div class="row-between"><strong>${esc(d.id)} • Order ${esc(d.orderId)}</strong><span class="chip-badge ${d.status === 'VERIFIED_BREACH' ? 'badge-crimson' : d.status === 'REJECTED' ? 'badge-slate' : 'badge-amber'}">${esc(d.status)}</span></div>
            <div>Reason: ${esc(d.reason)}</div>
            <div style="color:var(--crimson-dark);font-weight:700;">50% Kitchen Penalty Impact: ₹${d.penaltyAmount}</div>
            ${d.photoUrl ? `<img src="${d.photoUrl}" class="thumb-preview" alt="Proof photo" />` : ''}
            ${d.status === 'PENDING' ? `
              <button class="btn crimson full" data-act="resolve-dispute" data-id="${esc(d.id)}" data-approve="1">Verify Uneaten Meal → Approve 50% Kitchen Penalty</button>
              <button class="btn outline full" data-act="resolve-dispute" data-id="${esc(d.id)}" data-approve="0">Meal Finished → Reject Cashback</button>
            ` : `<div class="muted">${esc(d.resolutionNote)}</div>`}
          </div>
        `).join('') : `<div class="card muted">No disputed return claims yet. File one on a delivered order in Customer mode!</div>`}
      </div>`;
    }
    const pickups = data.orders.filter((o) => o.status === 'READY_FOR_PICKUP' && !o.deliveryPartnerId);
    return `<div class="stack">${switcher}
      ${pickups.length ? `
        <div class="callout sky row-between" style="flex-wrap:wrap;gap:8px;">
          <div class="small"><strong>⚡ Auto-Assignment &amp; Batching Ready:</strong> ${pickups.length} sealed order(s) waiting in your zone. Batch up to 2 for +₹20 bonus!</div>
          <button class="btn emerald" data-act="auto-batch-assign">Auto-Assign Best Batch</button>
        </div>
      ` : ''}
      ${pickups.length ? pickups.map((o) => `
        <div class="card stack">
          <div class="row-between"><strong>${esc(o.id)} • ${esc(o.kitchenName)}</strong><span class="chip-badge badge-emerald mono">Seal ${esc(o.tamperSealCode)}</span></div>
          <div class="small" style="color:var(--saffron-dark);">${esc(o.maskedPhone || '+91-80-6192-XXXX')} • ${esc(o.paymentMethod)}</div>
          <div class="callout slate small"><strong>Pickup:</strong> ${esc(o.pickupAddress)} <button class="pill-btn" data-act="copy" data-text="${esc(o.pickupAddress)}">Copy</button></div>
          <div class="callout slate small"><strong>Drop-off:</strong> ${esc(o.dropOffAddress)} <button class="pill-btn" data-act="copy" data-text="${esc(o.dropOffAddress)}">Copy</button></div>
          <button class="btn full" data-act="accept-pickup" data-id="${esc(o.id)}">Accept Pickup (+₹45)</button>
        </div>
      `).join('') : `<div class="card muted">No sealed pickups waiting right now. Seal an order in Cloud Kitchen mode!</div>`}
    </div>`;
  }

  function renderDownloadPage() {
    return `
      <div class="stack">
        <div class="dl-hero anim-rise">
          <div class="dl-hero-top">
            ${progyEmblemHtml(false)}
            <div style="flex:1;min-width:220px;">
              <h1 style="font-size:clamp(22px,3vw,30px);margin-bottom:6px;">Download Progy for Android</h1>
              <div class="dl-meta">
                <span>Version 1.0</span>
                <span>•</span>
                <span>File: <strong class="mono">${APK_FILENAME}</strong></span>
                <span>•</span>
                <span>Size: <strong>${APK_SIZE_LABEL}</strong></span>
                <span>•</span>
                <span>8 Odisha Languages</span>
              </div>
            </div>
          </div>

          <div class="trust-pill-bar">
            <span class="trust-pill">✓ 100% Free to Download</span>
            <span class="trust-pill">🔒 Secure &amp; Ad-Free Build</span>
            <span class="trust-pill">₹0 Hidden Charges</span>
            <span class="trust-pill">✗ No Mandatory Subscriptions</span>
          </div>

          <div class="dl-cta-row">
            <a class="btn btn-download-lg" href="${APK_FILE}" download="${APK_FILENAME}">⬇ Download Android APK (${APK_SIZE_LABEL})</a>
            <button class="btn outline" style="color:#fff;border-color:rgba(255,255,255,0.55);padding:12px 18px;border-radius:14px;" data-act="install-app">Install Web App (iPhone / PC)</button>
          </div>
          <div style="font-size:12px;color:rgba(255,255,255,0.76);">Direct download hosted from this site — no external redirect, no account required to download.</div>
        </div>

        <div class="row-between" style="margin-top:4px;">
          <div>
            <h2>Why Downloading Progy Is Safe</h2>
            <div class="muted">Clear, honest guarantees before you install</div>
          </div>
        </div>

        <div class="trust-grid">
          <div class="trust-card">
            <div class="trust-icon">₹0</div>
            <h4>100% Free</h4>
            <p>Completely free to download, install, and explore all three modes (Customer, Cloud Kitchen, Delivery Partner).</p>
          </div>
          <div class="trust-card">
            <div class="trust-icon">🛡️</div>
            <h4>Secure &amp; Verified</h4>
            <p>Built directly from this clean Android Kotlin source with zero third-party ad SDKs and a verifiable SHA-256 checksum below.</p>
          </div>
          <div class="trust-card">
            <div class="trust-icon">✓</div>
            <h4>No Hidden Charges</h4>
            <p>Transparent billing with zero surprise app fees, unlock charges, or automatic billing across every order.</p>
          </div>
          <div class="trust-card">
            <div class="trust-icon">∞</div>
            <h4>No Subscriptions Required</h4>
            <p>Never locks you into a paid app subscription. Daily meal schedules are completely optional for convenience.</p>
          </div>
        </div>

        <div class="card stack">
          <h3>File Integrity Check (SHA-256)</h3>
          <div class="muted">Compare this checksum after downloading to verify your copy of <strong>${APK_FILENAME}</strong> matches the exact build packaged here.</div>
          <div class="checksum-box">
            <span class="checksum-val">${APK_SHA256}</span>
            <button class="pill-btn soft" data-act="copy" data-text="${APK_SHA256}">📋 Copy SHA-256</button>
          </div>
        </div>

        <div class="stack">
          <h3>How to Install on Android</h3>
          <div class="grid-3">
            <div class="step-card">
              <div class="step-num">1</div>
              <div><strong>Tap Download APK</strong><div class="muted">Save <strong>${APK_FILENAME}</strong> (${APK_SIZE_LABEL}) directly to your phone's Downloads folder.</div></div>
            </div>
            <div class="step-card">
              <div class="step-num">2</div>
              <div><strong>Allow Browser Install</strong><div class="muted">Tap the downloaded file. If Android asks, enable <em>Allow from this source</em> for your browser.</div></div>
            </div>
            <div class="step-card">
              <div class="step-num">3</div>
              <div><strong>Install &amp; Open Progy</strong><div class="muted">Tap <strong>Install</strong>, then open Progy — 100% free with no login wall or hidden fees.</div></div>
            </div>
          </div>
        </div>
        <div class="card stack anim-rise">
          <div class="row-between">
            <div>
              <h3>Multilingual Contracts &amp; Safety Hub (All Odisha Languages)</h3>
              <div class="muted">Read every partner &amp; handling rule clearly in English, Odia, Hindi, Telugu, Bengali, Sambalpuri, Urdu, or Santali.</div>
            </div>
            <div class="row">
              <button type="button" class="filter-chip ${ui.hubContractType === 'kitchen' ? 'active' : ''}" data-act="set-hub-contract" data-type="kitchen">Kitchen Liability</button>
              <button type="button" class="filter-chip ${ui.hubContractType === 'delivery' ? 'active' : ''}" data-act="set-hub-contract" data-type="delivery">Delivery Handling</button>
            </div>
          </div>
          ${renderMultilingualContractBox(ui.hubContractType, ui.hubContractType === 'kitchen' ? 'crimson' : 'emerald')}
        </div>
      </div>
    `;
  }

  function renderAuthUploadBox(fieldKey, label, docState, errText) {
    const isPdf = docState?.type === 'application/pdf';
    return `
      <div class="upload-box">
        <label class="field-label" style="margin:0;">${esc(label)} *</label>
        <input class="input auth-doc-input" type="file" data-doc-key="${esc(fieldKey)}" accept="image/png,image/jpeg,image/webp,application/pdf" />
        <div class="small muted">Accepted: PNG, JPG, WEBP, or PDF • Max 5 MB</div>
        ${docState ? `
          <div class="upload-preview">
            ${isPdf ? `<span style="font-size:28px;">📄</span>` : `<img src="${docState.previewUrl}" alt="${esc(docState.name)} preview" />`}
            <div style="flex:1;min-width:140px;">
              <div class="small"><strong>${esc(docState.name)}</strong></div>
              <div class="small muted">${(docState.size / 1024).toFixed(0)} KB • Ready for secure upload</div>
            </div>
            <button type="button" class="pill-btn" data-act="auth-remove-doc" data-doc-key="${esc(fieldKey)}" style="color:var(--crimson);">Remove</button>
          </div>
        ` : ''}
        ${errText ? `<div class="auth-err">${esc(errText)}</div>` : ''}
      </div>
    `;
  }

  function renderPasswordField(id, name, label, value, showFlag, errText, showStrength = false) {
    const st = showStrength ? evaluatePasswordStrength(value) : null;
    return `
      <div>
        <label class="field-label" for="${esc(id)}">${esc(label)}</label>
        <div class="pw-wrap">
          <input class="input" id="${esc(id)}" name="${esc(name)}" type="${showFlag ? 'text' : 'password'}" value="${esc(value || '')}" autocomplete="${showStrength ? 'new-password' : 'current-password'}" placeholder="${showStrength ? 'Min 8 chars, upper, lower, number, symbol' : 'Enter password'}" required />
          <button type="button" class="pw-toggle" data-act="auth-toggle-pw" data-target="${esc(name === 'confirmPassword' ? 'confirm' : 'primary')}" aria-label="${showFlag ? 'Hide password' : 'Show password'}">${showFlag ? '🙈' : '👁'}</button>
        </div>
        ${showStrength ? `
          <div class="pw-strength-bar"><div class="pw-strength-fill" id="pw-strength-fill" style="width:${st.pct}%;background:${st.color};"></div></div>
          <div class="small muted" id="pw-strength-text" style="margin-top:3px;">Strength: ${st.label} (needs 8+ chars, uppercase, lowercase, digit &amp; symbol)</div>
        ` : ''}
        ${errText ? `<div class="auth-err">${esc(errText)}</div>` : ''}
      </div>
    `;
  }

  function renderLoginGate() {
    ensureOwnerProfile();
    const a = ui.auth;
    const errs = a.errors || {};
    const st = S.get();
    const lb = L();
    const isSignup = a.mode === 'SIGNUP';
    const isForgot = a.mode === 'FORGOT';
    const isStep2 = a.step === 2;
    const fbActive = AuthService.isFirebaseActive();
    const otpDisabled = a.otpSending || a.otpResendSec > 0;
    const otpBtnText = a.otpSending
      ? 'Sending...'
      : a.otpResendSec > 0
        ? `Resend OTP (${a.otpResendSec}s)`
        : 'Resend 6-digit OTP';

    return `
      <div class="login-gate">
        <div class="login-card login-simple">
          ${renderUpdateBanner(true)}
          <div class="progy-thermal-ribbon"></div>
          <div class="row-between" style="gap:10px;align-items:center;">
            <div class="row" style="gap:10px;align-items:center;">
              ${progyEmblemHtml(false)}
              <div>
                <h1 style="font-size:22px;margin:0;">${esc(cfg().brandName || 'Progy')}</h1>
                <div class="muted small">${esc(isForgot ? lb.forgotPassword : isSignup ? lb.createAccount : lb.signIn)}</div>
              </div>
            </div>
            <div class="row" style="gap:6px;">
              <button type="button" class="pill-btn" data-act="toggle-theme" aria-label="Toggle Theme">${st.theme === 'dark' ? '☀️' : '🌙'}</button>
            </div>
          </div>

          <div class="segmented-3" aria-label="Language">
            <button type="button" class="seg-btn ${st.language === 'en' ? 'active' : ''}" data-act="set-contract-lang" data-lang="en">English</button>
            <button type="button" class="seg-btn ${st.language === 'or' ? 'active' : ''}" data-act="set-contract-lang" data-lang="or">ଓଡ଼ିଆ</button>
            <button type="button" class="seg-btn ${st.language === 'hi' ? 'active' : ''}" data-act="set-contract-lang" data-lang="hi">हिन्दी</button>
          </div>

          ${fbActive ? `
            <div class="row-between" style="align-items:center;">
              <div class="auth-step-indicator">
                <span class="auth-step-dot active"></span>
                <span>Secured by Firebase Auth</span>
              </div>
            </div>
          ` : `
            <div class="row-between" style="align-items:center;">
              <div class="auth-step-indicator">
                <span class="auth-step-dot ${isStep2 ? 'done' : 'active'}"></span>
                <span class="auth-step-dot ${isStep2 ? 'active' : ''}"></span>
                <span>${isStep2 ? 'Step 2 / 2 • Email OTP' : 'Step 1 / 2'}</span>
              </div>
              ${isStep2 ? `<button type="button" class="link-btn" data-act="auth-step-back">← ${esc(lb.backToLogin)}</button>` : ''}
            </div>
          `}

          ${!isStep2 && !isForgot ? `
            <div class="auth-mode-tabs" style="grid-template-columns:1fr 1fr;" role="tablist" aria-label="Authentication Mode">
              <button type="button" role="tab" aria-selected="${a.mode === 'LOGIN'}" class="auth-mode-tab ${a.mode === 'LOGIN' ? 'active' : ''}" data-act="auth-mode" data-mode="LOGIN">${esc(lb.signIn)}</button>
              <button type="button" role="tab" aria-selected="${a.mode === 'SIGNUP'}" class="auth-mode-tab ${a.mode === 'SIGNUP' ? 'active' : ''}" data-act="auth-mode" data-mode="SIGNUP">${esc(lb.createAccount)}</button>
            </div>

            <div class="role-select-3">
              <button type="button" class="role-option-card ${a.role === 'CUSTOMER' ? 'selected' : ''}" data-act="auth-role" data-role="CUSTOMER">
                <strong>🍽️ ${esc(lb.roleCustomer)}</strong>
              </button>
              <button type="button" class="role-option-card ${a.role === 'KITCHEN' ? 'selected' : ''}" data-act="auth-role" data-role="KITCHEN">
                <strong>🍳 ${esc(lb.roleKitchen)}</strong>
              </button>
              <button type="button" class="role-option-card ${a.role === 'DELIVERY' ? 'selected' : ''}" data-act="auth-role" data-role="DELIVERY">
                <strong>🛵 ${esc(lb.roleDelivery)}</strong>
              </button>
            </div>
          ` : ''}

          ${a.notice ? `
            <div class="auth-notice ${esc(a.notice.kind || 'info')}">
              <div>${esc(a.notice.text)}</div>
              ${a.showResendVerify ? `<button type="button" class="pill-btn" style="margin-top:8px;" data-act="fb-resend-verify" ${a.otpSending ? 'disabled' : ''}>${a.otpSending ? 'Sending...' : 'Resend Verification Email'}</button>` : ''}
            </div>
          ` : ''}

          ${isStep2 ? `
            <form class="stack" id="auth-otp-step-form" novalidate>
              <div class="stack" style="gap:6px;text-align:center;">
                <h2 style="margin:0;font-size:20px;">${esc(lb.otpStepTitle)}</h2>
                <div class="muted small">${esc(lb.otpStepDesc)}<br/><strong style="color:var(--slate-900);">${esc(a.email)}</strong></div>
              </div>

              <div>
                <label class="field-label" for="auth-otp-input" style="text-align:center;">6-Digit OTP</label>
                <input class="input mono otp-big-input" id="auth-otp-input" name="otp" type="text" inputmode="numeric" maxlength="6" value="${esc(a.otpInput)}" placeholder="••••••" autocomplete="one-time-code" autofocus required />
                ${errs.otp ? `<div class="auth-err" style="text-align:center;">${esc(errs.otp)}</div>` : ''}
              </div>

              ${isForgot ? `
                ${renderPasswordField('auth-password', 'password', lb.newPassword + ' *', '', a.showPassword, errs.password, true)}
                ${renderPasswordField('auth-confirm-password', 'confirmPassword', lb.confirmPassword + ' *', '', a.showConfirmPassword, errs.confirmPassword, false)}
              ` : ''}

              <button type="submit" class="btn emerald full" style="min-height:48px;font-size:15px;" ${a.otpVerifying || a.submitting ? 'disabled' : ''}>
                ${a.otpVerifying || a.submitting ? 'Please wait...' : (isForgot ? esc(lb.resetPasswordBtn) : esc(lb.verifyContinue))}
              </button>

              <div class="row-between" style="flex-wrap:wrap;gap:8px;">
                <button type="button" class="link-btn" data-act="auth-step-back">← Change Email</button>
                <button type="button" id="auth-send-otp-btn" class="pill-btn" data-act="auth-send-otp" ${otpDisabled ? 'disabled' : ''}>${esc(otpBtnText)}</button>
              </div>
            </form>
          ` : `
            <form class="stack" id="auth-main-form" novalidate>
              ${isSignup && a.role === 'CUSTOMER' ? `
                <div>
                  <label class="field-label" for="auth-fullname">Full Name *</label>
                  <input class="input" id="auth-fullname" name="fullName" value="${esc(a.fullName)}" placeholder="Enter your full name" autocomplete="name" required />
                  ${errs.fullName ? `<div class="auth-err">${esc(errs.fullName)}</div>` : ''}
                </div>
              ` : ''}

              ${isSignup && a.role === 'KITCHEN' ? `
                <div class="grid-2" style="gap:10px;">
                  <div>
                    <label class="field-label" for="auth-business-name">Kitchen Name *</label>
                    <input class="input" id="auth-business-name" name="businessName" value="${esc(a.businessName)}" placeholder="Business name" required />
                    ${errs.businessName ? `<div class="auth-err">${esc(errs.businessName)}</div>` : ''}
                  </div>
                  <div>
                    <label class="field-label" for="auth-owner-name">Owner Name *</label>
                    <input class="input" id="auth-owner-name" name="ownerName" value="${esc(a.ownerName)}" placeholder="Full legal name" required />
                    ${errs.ownerName ? `<div class="auth-err">${esc(errs.ownerName)}</div>` : ''}
                  </div>
                </div>
              ` : ''}

              ${isSignup && a.role === 'DELIVERY' ? `
                <div>
                  <label class="field-label" for="auth-fullname">Full Name *</label>
                  <input class="input" id="auth-fullname" name="fullName" value="${esc(a.fullName)}" placeholder="Enter your full legal name" autocomplete="name" required />
                  ${errs.fullName ? `<div class="auth-err">${esc(errs.fullName)}</div>` : ''}
                </div>
              ` : ''}

              <div>
                <label class="field-label" for="auth-email">${esc(lb.emailAddress)} *</label>
                <input class="input" id="auth-email" name="email" type="email" inputmode="email" value="${esc(a.email)}" placeholder="name@domain.com" autocomplete="email" required />
                ${errs.email ? `<div class="auth-err">${esc(errs.email)}</div>` : ''}
              </div>

              ${isSignup ? `
                <div>
                  <label class="field-label" for="auth-phone">${esc(lb.phoneNumber)} (10 digits) *</label>
                  <input class="input" id="auth-phone" name="phone" type="tel" inputmode="numeric" maxlength="10" value="${esc(a.phone)}" placeholder="10-digit mobile number" autocomplete="tel" required />
                  ${errs.phone ? `<div class="auth-err">${esc(errs.phone)}</div>` : ''}
                </div>
              ` : ''}

              ${isSignup && a.role === 'KITCHEN' ? `
                <div>
                  <label class="field-label" for="auth-fssai-num">FSSAI License (14 digits) *</label>
                  <input class="input mono" id="auth-fssai-num" name="fssaiNumber" type="text" inputmode="numeric" maxlength="14" value="${esc(a.fssaiNumber)}" placeholder="14-digit FSSAI code" required />
                  ${errs.fssaiNumber ? `<div class="auth-err">${esc(errs.fssaiNumber)}</div>` : ''}
                </div>
                ${renderAuthUploadBox('fssaiDoc', lb.uploadFssai, a.fssaiDoc, errs.fssaiDoc)}
              ` : ''}

              ${isSignup && a.role === 'DELIVERY' ? `
                <div class="grid-2" style="gap:10px;">
                  <div>
                    <label class="field-label" for="auth-vehicle-type">Vehicle *</label>
                    <select class="input" id="auth-vehicle-type" name="vehicleType">
                      ${['Bike', 'Scooter', 'EV Cycle', 'Car'].map((v) => `<option value="${esc(v)}" ${a.vehicleType === v ? 'selected' : ''}>${esc(v)}</option>`).join('')}
                    </select>
                  </div>
                  <div>
                    <label class="field-label" for="auth-vehicle-number">Vehicle No. *</label>
                    <input class="input mono" id="auth-vehicle-number" name="vehicleNumber" value="${esc(a.vehicleNumber)}" placeholder="OD02AB1234" required />
                    ${errs.vehicleNumber ? `<div class="auth-err">${esc(errs.vehicleNumber)}</div>` : ''}
                  </div>
                </div>
                ${renderAuthUploadBox('idDoc', lb.uploadId, a.idDoc, errs.idDoc)}
              ` : ''}

              ${!isForgot ? renderPasswordField('auth-password', 'password', 'Password *', '', a.showPassword, errs.password, isSignup) : ''}
              ${isSignup ? renderPasswordField('auth-confirm-password', 'confirmPassword', lb.confirmPassword + ' *', '', a.showConfirmPassword, errs.confirmPassword, false) : ''}

              ${!isSignup && !isForgot ? `
                <div class="row-between" style="margin-top:-6px;">
                  <span class="small muted">${fbActive ? 'Verified email required.' : 'OTP is sent to your email next.'}</span>
                  <button type="button" class="link-btn" data-act="auth-mode" data-mode="FORGOT">${esc(lb.forgotPassword)}</button>
                </div>
              ` : ''}

              <button type="submit" class="btn emerald full" style="min-height:48px;font-size:15px;" ${a.submitting || a.otpSending ? 'disabled' : ''}>
                ${a.submitting || a.otpSending ? 'Please wait...' : (fbActive ? (isForgot ? 'Send Password Reset Link' : isSignup ? 'Create Account & Verify Email' : esc(lb.signIn)) : (isForgot ? esc(lb.sendResetOtp) : esc(lb.continueSendOtp)))}
              </button>

              ${isForgot ? `
                <div style="text-align:center;">
                  <button type="button" class="link-btn" data-act="auth-mode" data-mode="LOGIN">← ${esc(lb.backToLogin)} to ${esc(lb.signIn)}</button>
                </div>
              ` : ''}
            </form>
          `}

          <div class="small muted" style="text-align:center;">
            Passwords are always hidden and verified on the server.
          </div>
        </div>
      </div>
    `;
  }

  function renderOwnerView() {
    ensureOwnerProfile();
    const totalGross = data.orders.reduce((s, o) => s + o.total, 0);
    const totalPenalties = data.disputes.filter((d) => d.status === 'VERIFIED_BREACH').reduce((s, d) => s + d.penaltyAmount, 0);
    const pendingDisputes = data.disputes.filter((d) => d.status === 'PENDING');
    if (ui.ownerTab === 'BRANCHES') {
      return `<div class="stack">
        <div class="row-between">
          <div><h2>🏢 Multi-Branch System Manager</h2><div class="muted">Add, edit, toggle or remove branches anytime.</div></div>
          <label class="toggle-row small" style="min-height:36px;">
            <span>Multi-Branch Active</span>
            <span class="switch"><input type="checkbox" data-act="toggle-multibranch" ${S.get().multiBranchEnabled ? 'checked' : ''} /><span class="switch-slider"></span></span>
          </label>
        </div>
        <div class="grid-3">
          ${data.branches.map((b) => `
            <div class="card stack">
              <div class="row-between">
                <strong>${esc(b.name)}</strong>
                <span class="chip-badge ${b.active ? 'badge-emerald' : 'badge-slate'}">${b.active ? 'Active' : 'Paused'}</span>
              </div>
              <div class="small mono">${esc(b.code)} • PIN ${esc(b.pinCode)}</div>
              <div class="small muted">${esc(b.area)}, ${esc(b.city)}</div>
              <div class="small">Mgr: ${esc(b.manager)} • ${esc(b.openHours)}</div>
              <div class="row">
                <button class="pill-btn" data-act="toggle-branch-active" data-id="${esc(b.id)}">${b.active ? 'Pause' : 'Activate'}</button>
                <button class="pill-btn" data-act="delete-branch" data-id="${esc(b.id)}" style="color:var(--crimson);">Delete</button>
              </div>
            </div>
          `).join('')}
        </div>
        <form class="card stack" id="add-branch-form">
          <h3>+ Add New Branch</h3>
          <div class="grid-3">
            <div><label class="field-label">Branch Name *</label><input class="input" name="name" placeholder="Puri Beach Kitchen Hub" required /></div>
            <div><label class="field-label">Code *</label><input class="input" name="code" placeholder="PURI-1" required /></div>
            <div><label class="field-label">PIN Code *</label><input class="input" name="pinCode" placeholder="752001" required /></div>
          </div>
          <div class="grid-3">
            <div><label class="field-label">Area *</label><input class="input" name="area" placeholder="Marine Drive" required /></div>
            <div><label class="field-label">City *</label><input class="input" name="city" value="Puri" required /></div>
            <div><label class="field-label">Manager Name</label><input class="input" name="manager" placeholder="Manager" /></div>
          </div>
          <button class="btn emerald full" type="submit">Add Branch</button>
        </form>
      </div>`;
    }
    if (ui.ownerTab === 'FSSAI') {
      return `<div class="stack">
        <div class="row-between"><div><h2>${esc(L().fssaiAudit)}</h2><div class="muted">Review uploaded FSSAI proof photos &amp; kitchen compliance</div></div></div>
        ${data.kitchens.map((k) => {
          const proof = k.fssaiCertUrl || '';
          const isImg = proof.startsWith('data:image/') || proof.startsWith('http');
          return `
          <div class="card stack">
            <div class="row-between" style="flex-wrap:wrap;gap:8px;">
              <div>
                <strong>${esc(k.name)}</strong>
                <div class="small muted">${esc(k.ownerName)} • ${esc(k.hygieneId)} • ${esc(k.pickupAddress)}</div>
              </div>
              <div class="row">
                <span class="chip-badge ${proof ? 'badge-emerald' : 'badge-crimson'}">${proof ? '✓ ' + esc(L().jobProofAttached) : '⚠ Missing FSSAI Photo'}</span>
                <span class="chip-badge ${k.contractSigned ? 'badge-emerald' : 'badge-amber'}">${k.contractSigned ? '✓ Contract Signed' : 'Pending'}</span>
              </div>
            </div>
            ${isImg ? `<img src="${proof}" class="thumb-preview" style="max-height:200px;" alt="FSSAI certificate proof for ${esc(k.name)}" />`
              : proof ? `<div class="callout emerald small">📄 PDF FSSAI certificate proof attached for audit.</div>`
                : `<div class="callout amber small">No FSSAI photo proof uploaded yet. Kitchen must submit photo proof in the <strong>Job</strong> or <strong>Contract</strong> tab.</div>`}
          </div>`;
        }).join('')}
      </div>`;
    }
    if (ui.ownerTab === 'DISPUTES') {
      return `<div class="stack">
        <h2>Disputes &amp; 50% Penalty Ledger</h2>
        ${data.disputes.map((d) => `
          <div class="card stack">
            <div class="row-between"><strong>${esc(d.id)} • Order ${esc(d.orderId)}</strong><span class="chip-badge ${d.status === 'VERIFIED_BREACH' ? 'badge-crimson' : d.status === 'PENDING' ? 'badge-amber' : 'badge-slate'}">${esc(d.status)}</span></div>
            <div class="small">Reason: <strong>${esc(d.reason)}</strong> • 50% Penalty: <strong>₹${d.penaltyAmount}</strong></div>
            ${d.photoUrl ? `<img src="${d.photoUrl}" class="thumb-preview" alt="Dispute proof" />` : ''}
            ${d.status === 'PENDING' ? `<div class="row"><button class="btn crimson" data-act="resolve-dispute" data-id="${esc(d.id)}" data-approve="1">Approve 50% Penalty</button><button class="btn outline" data-act="resolve-dispute" data-id="${esc(d.id)}" data-approve="0">Reject</button></div>` : `<div class="muted small">${esc(d.resolutionNote)}</div>`}
          </div>
        `).join('') || '<div class="card muted">No disputes logged yet.</div>'}
      </div>`;
    }
    return `<div class="stack">
      <div class="card stack anim-rise">
        <div class="progy-thermal-ribbon"></div>
        <div class="row-between">
          <div>
            <h2>👑 Company Owner Console</h2>
            <div class="muted">${esc(data.ownerProfile.name)} • <span class="mono">${esc(data.ownerProfile.email)}</span></div>
          </div>
          <div class="row">
            <button class="pill-btn" data-act="set-tab" data-tab="BRANCHES">🏢 Branches (${data.branches.length})</button>
            <button class="pill-btn soft" data-act="open-drawer">⚙ Settings Drawer</button>
          </div>
        </div>
      </div>
      <div class="grid-3">
        <div class="card"><div class="metric-lbl">Gross Orders</div><div class="metric-val">₹${totalGross}</div></div>
        <div class="card"><div class="metric-lbl">50% Penalties Logged</div><div class="metric-val" style="color:var(--crimson);">-₹${totalPenalties}</div></div>
        <div class="card"><div class="metric-lbl">Pending Disputes</div><div class="metric-val">${pendingDisputes.length}</div></div>
      </div>

      <form class="card stack" id="owner-config-form">
        <div class="row-between" style="flex-wrap:wrap;gap:8px;align-items:center;">
          <h3 style="margin:0;">🛠 Brand, Logo &amp; Global Settings (Owner Only)</h3>
          <span class="chip ${_cloudSyncState === 'live' ? 'emerald' : _cloudSyncState === 'error' ? 'crimson' : 'slate'}">
            ${_cloudSyncState === 'live'
              ? `● Live Cloud Sync (${esc(window.PROGY_FIREBASE_CONFIG?.projectId || 'Firestore')})`
              : _cloudSyncState === 'error'
                ? '⚠ Cloud Sync Error'
                : '○ Local Browser Only'}
          </span>
        </div>
        ${_cloudSyncError ? `<div class="callout crimson small">${esc(_cloudSyncError)}</div>` : ''}
        <div class="row" style="gap:12px;align-items:center;flex-wrap:wrap;">
          <img src="${esc(ui.resetLogoRequested ? './assets/logo.jpg' : (ui.pendingLogoDataUrl || activeBrandLogo()))}" alt="Brand logo preview" style="width:54px;height:54px;border-radius:14px;object-fit:cover;border:2px solid var(--saffron);" />
          <div class="stack" style="gap:6px;flex:1 1 200px;">
            <label class="field-label" for="owner-logo-file">Upload Custom Brand Logo (PNG/JPG/WEBP ≤ 5 MB)</label>
            <input class="input" id="owner-logo-file" type="file" accept="image/png,image/jpeg,image/webp" />
          </div>
          <button type="button" class="pill-btn" data-act="reset-brand-logo">Reset Logo</button>
        </div>
        <div class="grid-3">
          <div><label class="field-label">Brand Name</label><input class="input" name="brandName" value="${esc(cfg().brandName || 'Progy')}" required /></div>
          <div style="grid-column:span 2;"><label class="field-label">Logo Image URL (Optional HTTPS)</label><input class="input" name="logoUrl" value="${esc(cfg().logoUrl || '')}" placeholder="https://example.com/logo.png" /></div>
        </div>
        <div class="grid-3">
          <div><label class="field-label">Delivery Fee (₹)</label><input class="input" type="number" name="deliveryFee" value="${cfg().deliveryFee}" min="0" /></div>
          <div><label class="field-label">Packaging Fee (₹)</label><input class="input" type="number" name="packagingFee" value="${cfg().packagingFee ?? 10}" min="0" /></div>
          <div><label class="field-label">Free Delivery Above (₹)</label><input class="input" type="number" name="freeDeliveryThreshold" value="${cfg().freeDeliveryThreshold}" min="0" /></div>
        </div>
        <div class="grid-3">
          <div><label class="field-label">GST %</label><input class="input" type="number" name="gstPercent" value="${cfg().gstPercent}" min="0" max="40" /></div>
          <div><label class="field-label">On-Demand Zone (km)</label><input class="input" type="number" step="0.5" name="onDemandMaxKm" value="${cfg().onDemandMaxKm}" min="0.5" /></div>
          <div><label class="field-label">Support Phone</label><input class="input" name="supportPhone" value="${esc(cfg().supportPhone || '')}" /></div>
        </div>
        <div class="divider"></div>
        <h4 style="margin:0;">💳 Safe Checkout Payment Settings</h4>
        <div class="callout emerald small">
          <strong>Security Rule:</strong> Only enter public checkout display details here (UPI ID, payee name, and method toggles). Never enter Razorpay/Stripe secret keys, API secrets, or bank passwords inside the site or app — keep gateway secrets strictly on a secure server backend.
        </div>
        <div class="grid-2">
          <div><label class="field-label">Merchant UPI ID (Public)</label><input class="input" name="merchantUpiId" value="${esc(cfg().merchantUpiId || '')}" placeholder="yourbusiness@okaxis" /></div>
          <div><label class="field-label">Payee Display Name</label><input class="input" name="merchantPayeeName" value="${esc(cfg().merchantPayeeName || '')}" placeholder="Your Brand Name" /></div>
        </div>
        <div class="row" style="gap:14px;flex-wrap:wrap;">
          <label class="row small" style="gap:6px;"><input type="checkbox" name="upiEnabled" ${cfg().upiEnabled !== false ? 'checked' : ''} /> Enable UPI</label>
          <label class="row small" style="gap:6px;"><input type="checkbox" name="cardEnabled" ${cfg().cardEnabled !== false ? 'checked' : ''} /> Enable Card</label>
          <label class="row small" style="gap:6px;"><input type="checkbox" name="codEnabled" ${cfg().codEnabled !== false ? 'checked' : ''} /> Enable Cash on Delivery</label>
        </div>
        <div><label class="field-label">Checkout Payment Note (Optional)</label><input class="input" name="paymentGatewayNote" value="${esc(cfg().paymentGatewayNote || '')}" placeholder="e.g. Direct UPI QR or Cash on Delivery accepted" /></div>
        <div><label class="field-label">Live Announcement Banner</label><input class="input" name="announcementBanner" value="${esc(cfg().announcementBanner || '')}" /></div>
        <div><label class="field-label">Refund Policy Copy</label><textarea class="input" name="refundPolicyText" rows="2">${esc(cfg().refundPolicyText || REFUND_RULE)}</textarea></div>
        <button class="btn emerald full" type="submit">Save Brand, Logo &amp; Payment Settings</button>
      </form>

      <div class="card stack">
        <h3>Order Status Override (Owner Control)</h3>
        ${data.orders.map((o) => `
          <div class="row-between" style="padding:8px 0;border-bottom:1px solid var(--slate-100);flex-wrap:wrap;gap:8px;">
            <div><strong>${esc(o.id)}</strong> • ${esc(o.kitchenName)} • ₹${o.total}</div>
            <select class="owner-order-status" data-order-id="${esc(o.id)}" style="width:auto;">
              ${['PLACED', 'ACCEPTED', 'PREPARING', 'QUALITY_CHECKED', 'READY_FOR_PICKUP', 'PICKED_UP', 'DELIVERED'].map((st) => `<option value="${st}" ${o.status === st ? 'selected' : ''}>${st}</option>`).join('')}
            </select>
          </div>
        `).join('')}
      </div>

      <div class="card stack">
        <h3>Merchant Settlement Snapshot</h3>
        <div class="table-wrap">
          <table><thead><tr><th>Kitchen</th><th>FSSAI ID</th><th>Orders</th><th>Gross</th><th>Penalties</th><th>Net</th></tr></thead><tbody>
            ${data.kitchens.map((k) => {
              const ko = data.orders.filter((o) => o.kitchenId === k.id);
              const g = ko.reduce((s, o) => s + o.total, 0);
              const p = data.disputes.filter((d) => d.kitchenId === k.id && d.status === 'VERIFIED_BREACH').reduce((s, d) => s + d.penaltyAmount, 0);
              return `<tr><td><strong>${esc(k.name)}</strong></td><td class="mono small">${esc(k.hygieneId)}</td><td>${ko.length}</td><td>₹${g}</td><td style="color:var(--crimson);">-₹${p}</td><td style="color:var(--emerald);font-weight:700;">₹${Math.max(0, g - p)}</td></tr>`;
            }).join('')}
          </tbody></table>
        </div>
      </div>
    </div>`;
  }

  function renderJobArea() {
    const lb = L();
    const st = S.get();
    const role = ui.role;
    const isKitchen = role === 'KITCHEN';
    const isDelivery = role === 'DELIVERY';
    const activeLang = st.language || ui.contractLang || 'en';
    const steps = isKitchen ? (lb.jobKitchenSteps || []) : isDelivery ? (lb.jobDeliverySteps || []) : (lb.jobCustomerSteps || []);
    const heading = isKitchen ? lb.jobKitchenHeading : isDelivery ? lb.jobDeliveryHeading : lb.jobCustomerHeading;
    const k = activeKitchen();
    const p = activePartner();
    const proofUrl = isKitchen ? (ui.kitchenFssaiPhoto || k?.fssaiCertUrl || '') : isDelivery ? (ui.deliveryIdPhoto || p?.idProofUrl || '') : '';
    const proofHeading = isKitchen ? lb.jobFssaiHeading : lb.jobIdHeading;
    const isImg = proofUrl && proofUrl.startsWith('data:image/');
    return `
      <div class="stack anim-rise lang-${esc(activeLang)}" dir="${activeLang === 'ur' ? 'rtl' : 'ltr'}">
        <div class="card stack">
          <div class="progy-thermal-ribbon"></div>
          <div class="row-between" style="flex-wrap:wrap;gap:10px;">
            <div>
              <h2 style="font-size:22px;">💼 ${esc(lb.jobTitle)}</h2>
              <div class="muted" style="font-size:14px;">${esc(lb.jobSub)}</div>
            </div>
            <span class="chip-badge badge-saffron">${isKitchen ? '🍳 ' + esc(lb.roleKitchen) : isDelivery ? '🛵 ' + esc(lb.roleDelivery) : '🍽️ ' + esc(lb.roleCustomer)}</span>
          </div>
          <div class="stack" style="gap:6px;">
            <strong class="small">🌐 ${esc(lb.languageSection)}</strong>
            <div class="segmented-3">
              <button type="button" class="seg-btn ${activeLang === 'en' ? 'active' : ''}" data-act="set-contract-lang" data-lang="en">English</button>
              <button type="button" class="seg-btn ${activeLang === 'or' ? 'active' : ''}" data-act="set-contract-lang" data-lang="or">ଓଡ଼ିଆ</button>
              <button type="button" class="seg-btn ${activeLang === 'hi' ? 'active' : ''}" data-act="set-contract-lang" data-lang="hi">हिन्दी</button>
            </div>
          </div>
        </div>

        <div class="card stack">
          <h3 style="font-size:18px;">${esc(heading)}</h3>
          <div class="stack" style="gap:10px;">
            ${steps.map((txt, idx) => `
              <div class="step-card">
                <span class="step-num">${idx + 1}</span>
                <div style="font-size:15.5px;line-height:1.5;font-weight:600;color:var(--slate-900);">${esc(txt)}</div>
              </div>
            `).join('')}
          </div>
        </div>

        <div class="card stack" style="border-color:var(--saffron);">
          <div class="row-between" style="flex-wrap:wrap;gap:8px;">
            <div>
              <h3 style="font-size:18px;margin:0;">📝 Apply for Job — Upload FSSAI &amp; Contract Paper</h3>
              <div class="small muted">Submitted to Admins only. If approved, an Admin will call your formatted phone number.</div>
            </div>
            <span class="chip-badge badge-saffron">Admin Review</span>
          </div>
          <form class="stack" id="job-application-form">
            <div class="grid-2" style="gap:10px;">
              <div>
                <label class="field-label" for="job-app-role">Applying For *</label>
                <select class="input" id="job-app-role" name="applyingRole">
                  <option value="KITCHEN" ${isDelivery ? '' : 'selected'}>Cloud Kitchen / Chef</option>
                  <option value="DELIVERY" ${isDelivery ? 'selected' : ''}>Delivery Partner</option>
                </select>
              </div>
              <div>
                <label class="field-label" for="job-app-name">Full Name *</label>
                <input class="input" id="job-app-name" name="applicantName" value="${esc(st.fullName || ui.authSession?.name || '')}" placeholder="Your full name" required />
              </div>
            </div>
            <div class="grid-2" style="gap:10px;">
              <div>
                <label class="field-label" for="job-app-phone">Phone Number (+91 XXXXX XXXXX) *</label>
                <input class="input mono" id="job-app-phone" name="phone" type="tel" inputmode="tel" value="${esc(ui.jobAppPhone || st.phone || '')}" placeholder="+91 98765 43210" required />
                <div class="small muted">We will call this number if your application is approved.</div>
              </div>
              <div>
                <label class="field-label" for="job-app-fssai-code">FSSAI License / Code ID (Optional)</label>
                <input class="input mono" id="job-app-fssai-code" name="fssaiCode" placeholder="e.g., 12026001001234" />
              </div>
            </div>
            <div class="job-photo-grid">
              <div class="upload-box">
                <label class="field-label" for="job-fssai-file">📷 Upload Photo of FSSAI Code *</label>
                <input class="input" id="job-fssai-file" type="file" accept="image/png,image/jpeg,image/webp" />
                <div class="small" style="color:${ui.jobFssaiPhoto ? 'var(--emerald)' : 'var(--crimson)'};">${ui.jobFssaiPhoto ? '✓ FSSAI photo attached' : '⚠ Required (PNG/JPG/WEBP ≤ 5 MB)'}</div>
                ${ui.jobFssaiPhoto ? `<img src="${ui.jobFssaiPhoto}" class="thumb-preview" style="max-height:140px;width:100%;object-fit:cover;" alt="FSSAI code preview" />` : ''}
              </div>
              <div class="upload-box">
                <label class="field-label" for="job-contract-file">📄 Upload Photo of Contract Paper *</label>
                <input class="input" id="job-contract-file" type="file" accept="image/png,image/jpeg,image/webp" />
                <div class="small" style="color:${ui.jobContractPhoto ? 'var(--emerald)' : 'var(--crimson)'};">${ui.jobContractPhoto ? '✓ Contract paper attached' : '⚠ Required (PNG/JPG/WEBP ≤ 5 MB)'}</div>
                ${ui.jobContractPhoto ? `<img src="${ui.jobContractPhoto}" class="thumb-preview" style="max-height:140px;width:100%;object-fit:cover;" alt="Contract paper preview" />` : ''}
              </div>
            </div>
            <div>
              <label class="field-label" for="job-app-notes">Experience / Area Notes (Optional)</label>
              <textarea class="input" id="job-app-notes" name="notes" rows="2" placeholder="Your branch area, cooking specialty, or delivery experience..."></textarea>
            </div>
            <div class="callout amber stack" style="gap:6px;">
              <strong>50% Cashback &amp; Quality Breach Penalty Policy</strong>
              <div class="small">Verified photo-proof issues (spilled food, missing items, damaged packaging, spoilage, or excessive oiliness) trigger a 50% cashback deducted from the kitchen settlement ledger. Thermal bags (Scheduled Lunches), food-grade foil wrap (On-Demand ≤ 3.5 km), and tamper-evident seals are mandatory.</div>
              <label class="row" style="gap:8px;align-items:flex-start;cursor:pointer;margin-top:4px;">
                <input type="checkbox" name="agreed50" id="job-app-agree50" style="width:20px;height:20px;margin-top:2px;" required />
                <span class="small" style="font-weight:700;color:var(--slate-900);">I agree to the 50% cashback penalty clause &amp; FSSAI contract terms.</span>
              </label>
            </div>
            <button type="submit" class="btn emerald full" style="min-height:48px;font-size:15px;">Submit Job Application to Admins</button>
          </form>
        </div>

        ${isKitchen || isDelivery ? `
          <div class="card stack" style="border-color:${proofUrl ? 'var(--emerald)' : 'var(--amber)'};">
            <div class="row-between" style="flex-wrap:wrap;gap:8px;">
              <h3 style="font-size:18px;">${isKitchen ? '📄 ' : '🪪 '}${esc(proofHeading)}</h3>
              <span class="chip-badge ${proofUrl ? 'badge-emerald' : 'badge-crimson'}">${proofUrl ? '✓ ' + esc(lb.jobProofAttached) : '⚠ ' + esc(lb.jobProofMissing)}</span>
            </div>
            <div class="upload-box">
              <label class="field-label" for="job-proof-file" style="font-size:14px;">${esc(isKitchen ? lb.uploadFssai : lb.uploadId)}</label>
              <input class="input" id="job-proof-file" type="file" data-proof-role="${isKitchen ? 'KITCHEN' : 'DELIVERY'}" accept="image/png,image/jpeg,image/webp,application/pdf" />
              <div class="small muted">PNG, JPG, WEBP, PDF • Max 5 MB</div>
              ${isImg ? `<img src="${proofUrl}" class="thumb-preview" style="max-height:220px;" alt="Proof photo preview" />`
                : proofUrl ? `<div class="callout emerald small">📄 PDF ${esc(lb.jobProofAttached)}</div>` : ''}
            </div>
            <button type="button" class="btn emerald full" style="min-height:48px;font-size:15px;" data-act="save-job-proof">${esc(lb.jobSaveProof)}</button>
          </div>
        ` : ''}
      </div>
    `;
  }

  function renderSettingsBoard() {
    ensureOwnerProfile();
    const lb = L();
    const st = S.get();
    const isOwnerRole = ui.role === 'OWNER' && isVerifiedOwner();
    const profile = isOwnerRole ? data.ownerProfile : data.customerProfile;
    const displayName = (ui.role === 'KITCHEN' ? activeKitchen()?.name : ui.role === 'DELIVERY' ? activePartner()?.fullName : (st.fullName || profile.name)) || 'User';
    const displayEmail = st.email || ui.authSession?.email || profile.email || '';
    const displayPhone = st.phone || profile.phone || '';
    const addr = selectedAddress() || { label: 'Home', street: '', landmark: '', area: '', pinCode: '' };
    const langMeta = ODISHA_LANGS.find((l) => l.code === ui.contractLang) || ODISHA_LANGS[0];
    const isKitchen = ui.role === 'KITCHEN';
    const isDelivery = ui.role === 'DELIVERY';
    const proofAttached = isKitchen ? Boolean(ui.kitchenFssaiPhoto || activeKitchen()?.fssaiCertUrl) : isDelivery ? Boolean(ui.deliveryIdPhoto || activePartner()?.idProofUrl) : true;
    const roleLabel = isOwnerRole ? lb.roleOwner : isKitchen ? lb.roleKitchen : isDelivery ? lb.roleDelivery : lb.roleCustomer;
    const verifyStatus = ui.authSession?.verificationStatus || 'Verified';

    return `
      <div class="stack anim-rise">
        <div class="card profile-hero-card">
          <div class="profile-hero-info">
            <div class="profile-avatar-lg">${esc(displayName.trim().charAt(0).toUpperCase() || 'U')}</div>
            <div class="stack" style="gap:4px;">
              <div class="row" style="gap:8px;flex-wrap:wrap;align-items:center;">
                <h2 style="margin:0;">${esc(displayName)}</h2>
                <span class="chip-badge badge-saffron">${esc(roleLabel)}</span>
                <span class="chip-badge ${verifyStatus === 'Verified' ? 'badge-emerald' : 'badge-amber'}">${verifyStatus === 'Verified' ? '✓ ' + esc(lb.emailVerified) : esc(verifyStatus)}</span>
              </div>
              <div class="muted small">${esc(displayEmail || 'No email saved')}${displayPhone ? ' • ' + esc((st.countryCode || '+91') + ' ' + displayPhone) : ''}</div>
              <div class="small muted">${esc(lb.savedDeviceNote)}</div>
            </div>
          </div>
          <div class="row" style="gap:8px;flex-wrap:wrap;">
            ${ui.prevTab ? `<button type="button" class="pill-btn" data-act="back-from-profile">← ${esc(lb.backToLogin)}</button>` : ''}
            <button type="button" class="pill-btn primary" data-act="open-job">💼 ${esc(lb.job)}</button>
            <button type="button" class="pill-btn" data-act="logout-session">🚪 ${esc(lb.logout)}</button>
          </div>
        </div>

        <div class="settings-grid">
          <div class="card stack">
            <div class="row-between"><h3>🌐 ${esc(lb.languageSection)}</h3><span class="chip-badge badge-emerald">${esc(langMeta.short)}</span></div>
            <div class="segmented-3">
              <button type="button" class="seg-btn ${st.language === 'en' ? 'active' : ''}" data-act="set-contract-lang" data-lang="en">English</button>
              <button type="button" class="seg-btn ${st.language === 'or' ? 'active' : ''}" data-act="set-contract-lang" data-lang="or">ଓଡ଼ିଆ</button>
              <button type="button" class="seg-btn ${st.language === 'hi' ? 'active' : ''}" data-act="set-contract-lang" data-lang="hi">हिन्दी</button>
            </div>
            <button type="button" class="pill-btn" data-act="toggle-settings-langs">${ui.showSettingsLangs ? '▲' : '▼'} 8 Odisha Languages</button>
            ${ui.showSettingsLangs ? `
              <div class="contract-lang-bar">
                ${ODISHA_LANGS.map((l) => `<button type="button" class="contract-lang-chip ${l.code === langMeta.code ? 'active' : ''} lang-${l.code}" data-act="set-contract-lang" data-lang="${l.code}">${esc(l.label)}</button>`).join('')}
              </div>
            ` : ''}
          </div>

          <div class="card stack">
            <h3>💼 ${esc(lb.jobTitle)}</h3>
            <div class="muted small">${esc(lb.jobSub)}</div>
            ${isKitchen || isDelivery ? `
              <div class="callout ${proofAttached ? 'emerald' : 'amber'} small">
                ${proofAttached ? '✓ ' + esc(lb.jobProofAttached) : '⚠ ' + esc(lb.jobProofMissing)}
              </div>
            ` : ''}
            <button type="button" class="btn primary full" style="min-height:46px;" data-act="open-job">💼 ${esc(lb.jobOpenBtn)}</button>
          </div>

          <form class="card stack" id="settings-profile-form" novalidate>
            <h3>👤 ${esc(lb.accountDetails)}</h3>
            <div><label class="field-label">${esc(lb.fullName)} *</label><input class="input" name="name" value="${esc(displayName)}" required /></div>
            <div><label class="field-label">Business / Brand Name</label><input class="input" name="brandName" value="${esc(profile.brandName || '')}" placeholder="e.g. Progy Odisha Kitchen" /></div>
            <div><label class="field-label">${esc(lb.emailAddress)} *</label><input class="input" name="email" type="email" inputmode="email" value="${esc(displayEmail)}" required /></div>
            <div class="phone-split">
              <div>
                <label class="field-label">Code</label>
                <select class="input" name="countryCode" aria-label="Country Code">
                  ${S.COUNTRY_CODES.map((c) => `<option value="${esc(c.code)}" ${(st.countryCode || '+91') === c.code ? 'selected' : ''}>${esc(c.label)}</option>`).join('')}
                </select>
              </div>
              <div>
                <label class="field-label">${esc(lb.phoneNumber)} (10 digits) *</label>
                <input class="input" name="phone" type="tel" inputmode="numeric" maxlength="10" value="${esc(displayPhone)}" placeholder="10-digit mobile" required />
              </div>
            </div>
            <button class="btn emerald full" type="submit" style="min-height:46px;">${esc(lb.saveSettings)}</button>
          </form>

          <form class="card stack" id="settings-address-form">
            <h3>📍 ${esc(lb.defaultAddress)}</h3>
            <div class="grid-3">
              <div><label class="field-label">Label</label><input class="input" name="label" value="${esc(addr.label)}" /></div>
              <div style="grid-column:span 2;"><label class="field-label">PIN Code *</label><input class="input" name="pinCode" inputmode="numeric" maxlength="6" value="${esc(addr.pinCode)}" required /></div>
            </div>
            <div><label class="field-label">Street / Plot *</label><input class="input" name="street" value="${esc(addr.street)}" required /></div>
            <div><label class="field-label">Landmark</label><input class="input" name="landmark" value="${esc(addr.landmark || '')}" /></div>
            <div><label class="field-label">Area / City</label><input class="input" name="area" value="${esc(addr.area || '')}" /></div>
            <button class="btn full" type="submit" style="min-height:46px;">Save Default Address</button>
          </form>

          <div class="card stack" style="grid-column:1 / -1;">
            <div class="row-between" style="flex-wrap:wrap;gap:8px;">
              <h3 style="margin:0;">🔒 ${esc(lb.changePassword)}</h3>
              <button type="button" class="link-btn" data-act="toggle-pw-reset">${esc(lb.forgotResetTitle)}</button>
            </div>
            ${ui.pwChangeNotice ? `<div class="auth-notice ${esc(ui.pwChangeNotice.kind)}">${esc(ui.pwChangeNotice.text)}</div>` : ''}
            <form class="grid-3" id="settings-change-pw-form" style="gap:10px;align-items:end;" novalidate>
              <div>
                <label class="field-label" for="set-pw-cur">${esc(lb.currentPassword)} *</label>
                <div class="pw-wrap">
                  <input class="input" id="set-pw-cur" name="currentPassword" type="${ui.showPwCur ? 'text' : 'password'}" autocomplete="current-password" placeholder="••••••" required />
                  <button type="button" class="pw-toggle" data-act="pw-toggle-settings" data-field="cur" aria-label="Show or hide password">${ui.showPwCur ? '🙈' : '👁'}</button>
                </div>
              </div>
              <div>
                <label class="field-label" for="set-pw-new">${esc(lb.newPassword)} *</label>
                <div class="pw-wrap">
                  <input class="input" id="set-pw-new" name="newPassword" type="${ui.showPwNew ? 'text' : 'password'}" autocomplete="new-password" placeholder="8+ chars, A-z, 0-9, symbol" required />
                  <button type="button" class="pw-toggle" data-act="pw-toggle-settings" data-field="new" aria-label="Show or hide password">${ui.showPwNew ? '🙈' : '👁'}</button>
                </div>
              </div>
              <div>
                <label class="field-label" for="set-pw-conf">${esc(lb.confirmPassword)} *</label>
                <div class="pw-wrap">
                  <input class="input" id="set-pw-conf" name="confirmPassword" type="${ui.showPwConf ? 'text' : 'password'}" autocomplete="new-password" placeholder="Repeat new password" required />
                  <button type="button" class="pw-toggle" data-act="pw-toggle-settings" data-field="conf" aria-label="Show or hide password">${ui.showPwConf ? '🙈' : '👁'}</button>
                </div>
              </div>
              <div style="grid-column:1 / -1;">
                <button type="submit" class="btn emerald" style="min-height:46px;">${esc(lb.updatePassword)}</button>
              </div>
            </form>

            ${ui.pwResetOpen ? `
              <div class="pw-reset-box stack">
                <div class="row-between" style="flex-wrap:wrap;gap:8px;">
                  <strong>📧 ${AuthService.isFirebaseActive() ? 'Forgot password? Reset via Email Link' : esc(lb.forgotResetTitle)}</strong>
                  <button type="button" class="pill-btn" data-act="toggle-pw-reset">Close</button>
                </div>
                ${ui.pwResetNotice ? `<div class="auth-notice ${esc(ui.pwResetNotice.kind)}">${esc(ui.pwResetNotice.text)}</div>` : ''}
                <form class="stack" id="settings-reset-pw-form" novalidate>
                  <div class="otp-verify-row">
                    <input class="input" id="set-reset-email" name="email" type="email" value="${esc(ui.pwResetEmail || displayEmail)}" placeholder="name@domain.com" required />
                    <button type="button" id="set-reset-send-btn" class="btn slate" data-act="pw-reset-send-otp" ${ui.pwResetOtpSending || ui.pwResetResendSec > 0 ? 'disabled' : ''}>
                      ${ui.pwResetOtpSending ? 'Sending...' : ui.pwResetResendSec > 0 ? `Resend (${ui.pwResetResendSec}s)` : (AuthService.isFirebaseActive() ? 'Send Reset Link' : esc(lb.sendResetOtp))}
                    </button>
                  </div>
                  ${ui.pwResetOtpSent ? `
                    <div class="grid-3" style="gap:10px;">
                      <div>
                        <label class="field-label" for="set-reset-otp">6-Digit OTP *</label>
                        <input class="input mono" id="set-reset-otp" name="otp" inputmode="numeric" maxlength="6" placeholder="123456" required />
                      </div>
                      <div>
                        <label class="field-label" for="set-reset-new">${esc(lb.newPassword)} *</label>
                        <input class="input" id="set-reset-new" name="newPassword" type="password" placeholder="8+ chars, A-z, 0-9, symbol" required />
                      </div>
                      <div>
                        <label class="field-label" for="set-reset-conf">${esc(lb.confirmPassword)} *</label>
                        <input class="input" id="set-reset-conf" name="confirmPassword" type="password" placeholder="Confirm password" required />
                      </div>
                    </div>
                    <button type="submit" class="btn emerald full" style="min-height:46px;">${esc(lb.resetPasswordBtn)}</button>
                  ` : ''}
                </form>
              </div>
            ` : ''}
          </div>

          <div class="card stack">
            <h3>🔔 ${esc(lb.notificationsSection)}</h3>
            <label class="toggle-row">
              <span class="small"><strong>${esc(lb.orderAlerts)}</strong></span>
              <span class="switch"><input type="checkbox" data-act="toggle-pref" data-key="orderAlerts" ${st.orderAlerts ? 'checked' : ''} /><span class="switch-slider"></span></span>
            </label>
            <label class="toggle-row">
              <span class="small"><strong>${esc(lb.soundEffects)}</strong></span>
              <span class="switch"><input type="checkbox" data-act="toggle-pref" data-key="soundEffects" ${st.soundEffects ? 'checked' : ''} /><span class="switch-slider"></span></span>
            </label>
            <label class="toggle-row">
              <span class="small"><strong>${esc(lb.darkTheme)}</strong></span>
              <span class="switch"><input type="checkbox" data-act="toggle-theme-switch" ${st.theme === 'dark' ? 'checked' : ''} /><span class="switch-slider"></span></span>
            </label>
            <label class="toggle-row">
              <span class="small"><strong>${esc(lb.multiBranch)}</strong></span>
              <span class="switch"><input type="checkbox" data-act="toggle-multibranch" ${st.multiBranchEnabled ? 'checked' : ''} /><span class="switch-slider"></span></span>
            </label>
            ${st.multiBranchEnabled ? `
              <select id="settings-branch-select" aria-label="Active Branch">
                ${data.branches.filter((b) => b.active).map((b) => `<option value="${esc(b.id)}" ${b.id === st.activeBranchId ? 'selected' : ''}>${esc(b.name)} (${esc(b.code)})</option>`).join('')}
              </select>
            ` : ''}
          </div>

          <div class="card stack">
            <h3>🥗 ${esc(lb.dietaryDefaults)}</h3>
            <div class="diet-seg-grid">
              ${S.DEFAULT_DIET_FILTERS.map((df) => `<button type="button" class="seg-btn ${st.defaultDietaryFilter === df ? 'active' : ''}" data-act="set-default-diet" data-diet="${esc(df)}">${esc(df)}</button>`).join('')}
            </div>
            <label class="field-label">${esc(lb.allergyExclusions)}</label>
            <div class="contract-lang-bar">
              ${S.ALLERGY_OPTIONS.map((al) => `<button type="button" class="contract-lang-chip ${st.allergyExclusions.includes(al) ? 'active' : ''}" data-act="toggle-allergy" data-val="${esc(al)}">${esc(al)}</button>`).join('')}
            </div>
          </div>

          <div class="card stack" style="grid-column:1 / -1;">
            <h3>🛡 ${esc(lb.supportLegal)}</h3>
            <div class="small muted">Web Version: <strong>${esc(APP_WEB_VERSION)}</strong>${ui.lastUpdateCheck ? ` • Checked ${esc(ui.lastUpdateCheck)}` : ''}</div>
            <div class="row" style="gap:10px;flex-wrap:wrap;">
              <button type="button" class="btn emerald" data-act="check-updates" ${ui.checkingUpdates ? 'disabled' : ''}>🔄 ${ui.checkingUpdates ? 'Checking…' : 'Check for Updates'}</button>
              <button type="button" class="btn outline" data-act="open-help">❓ ${esc(lb.helpSupport)}</button>
              <button type="button" class="btn outline" data-act="open-privacy">📄 ${esc(lb.privacyPolicy)}</button>
              <button type="button" class="btn slate" data-act="logout-session">🚪 ${esc(lb.logout)}</button>
              <button type="button" class="btn outline-crimson" data-act="clear-local-logout">🗑 ${esc(lb.clearData)}</button>
            </div>
          </div>
        </div>
      </div>
    `;
  }

  function renderSettingsDrawer() {
    const root = document.getElementById('drawer-root');
    if (!root) return;
    if (!ui.drawerOpen) { root.innerHTML = ''; return; }
    const st = S.get();
    const errs = ui.drawerErrors || {};
    root.innerHTML = `
      <div class="settings-drawer-backdrop" data-act="close-drawer-backdrop">
        <aside class="settings-drawer" role="dialog" aria-modal="true" aria-label="${esc(L().settings)}">
          <div class="settings-drawer-head">
            <div>
              <h3 style="margin:0;">⚙ ${esc(L().settings)}</h3>
              <div class="small muted">${esc(L().savedDeviceNote)}</div>
            </div>
            <button type="button" class="pill-btn btn-gear-icon" data-act="close-drawer" aria-label="Close">✕</button>
          </div>
          <div class="settings-drawer-body">
            <form class="drawer-section" id="drawer-account-form" novalidate>
              <div class="drawer-section-title"><span>👤 ${esc(L().accountDetails)}</span></div>
              <div>
                <label class="field-label">${esc(L().fullName)} *</label>
                <input class="input" name="fullName" value="${esc(st.fullName)}" placeholder="${esc(L().fullName)}" required />
                ${errs.fullName ? `<div class="field-err">${esc(errs.fullName)}</div>` : ''}
              </div>
              <div>
                <label class="field-label">${esc(L().emailAddress)} *</label>
                <input class="input" name="email" type="email" inputmode="email" value="${esc(st.email)}" placeholder="name@example.com" required />
                ${errs.email ? `<div class="field-err">${esc(errs.email)}</div>` : ''}
              </div>
              <div>
                <label class="field-label">${esc(L().phoneNumber)} *</label>
                <div class="phone-input-group">
                  <select name="countryCode" aria-label="Country code">
                    ${S.COUNTRY_CODES.map((c) => `<option value="${esc(c.code)}" ${st.countryCode === c.code ? 'selected' : ''}>${esc(c.code)}</option>`).join('')}
                  </select>
                  <input class="input" name="phone" type="tel" inputmode="numeric" maxlength="10" value="${esc(st.phone)}" placeholder="9876543210" required />
                </div>
                ${errs.phone ? `<div class="field-err">${esc(errs.phone)}</div>` : ''}
              </div>
              <button type="submit" class="btn emerald full" style="min-height:46px;">${esc(L().saveSettings)}</button>
            </form>

            <div class="drawer-section">
              <div class="drawer-section-title"><span>🌐 ${esc(L().languageSection)}</span><span class="chip-badge badge-saffron">${esc(st.language.toUpperCase())}</span></div>
              <div class="segmented-3">
                <button type="button" class="seg-btn ${st.language === 'en' ? 'active' : ''}" data-act="set-contract-lang" data-lang="en">English</button>
                <button type="button" class="seg-btn ${st.language === 'or' ? 'active' : ''}" data-act="set-contract-lang" data-lang="or">ଓଡ଼ିଆ</button>
                <button type="button" class="seg-btn ${st.language === 'hi' ? 'active' : ''}" data-act="set-contract-lang" data-lang="hi">हिन्दी</button>
              </div>
              <button type="button" class="btn primary full" style="min-height:46px;" data-act="open-job">💼 ${esc(L().jobOpenBtn)}</button>
              <button type="button" class="pill-btn" data-act="toggle-drawer-langs">${ui.drawerShowAllLangs ? '▲' : '▼'} 8 Odisha Languages</button>
              ${ui.drawerShowAllLangs ? `
                <div class="contract-lang-bar">
                  ${ODISHA_LANGS.map((l) => `<button type="button" class="contract-lang-chip ${st.language === l.code ? 'active' : ''}" data-act="set-contract-lang" data-lang="${l.code}">${esc(l.label)}</button>`).join('')}
                </div>
              ` : ''}
            </div>

            <div class="drawer-section">
              <div class="drawer-section-title"><span>🔔 ${esc(L().notificationsSection)}</span></div>
              <label class="toggle-row">
                <span class="small"><strong>${esc(L().orderAlerts)}</strong></span>
                <span class="switch"><input type="checkbox" data-act="toggle-pref" data-key="orderAlerts" ${st.orderAlerts ? 'checked' : ''} /><span class="switch-slider"></span></span>
              </label>
              <label class="toggle-row">
                <span class="small"><strong>${esc(L().soundEffects)}</strong></span>
                <span class="switch"><input type="checkbox" data-act="toggle-pref" data-key="soundEffects" ${st.soundEffects ? 'checked' : ''} /><span class="switch-slider"></span></span>
              </label>
              <label class="toggle-row">
                <span class="small"><strong>${esc(L().darkTheme)}</strong></span>
                <span class="switch"><input type="checkbox" data-act="toggle-theme-switch" ${st.theme === 'dark' ? 'checked' : ''} /><span class="switch-slider"></span></span>
              </label>
              <label class="toggle-row">
                <span class="small"><strong>${esc(L().multiBranch)}</strong></span>
                <span class="switch"><input type="checkbox" data-act="toggle-multibranch" ${st.multiBranchEnabled ? 'checked' : ''} /><span class="switch-slider"></span></span>
              </label>
              ${st.multiBranchEnabled ? `
                <select id="drawer-branch-select" aria-label="Active Branch">
                  ${data.branches.filter((b) => b.active).map((b) => `<option value="${esc(b.id)}" ${b.id === st.activeBranchId ? 'selected' : ''}>${esc(b.name)} (${esc(b.code)})</option>`).join('')}
                </select>
              ` : ''}
            </div>

            <div class="drawer-section">
              <div class="drawer-section-title"><span>🥗 ${esc(L().dietaryDefaults)}</span></div>
              <label class="field-label">${esc(L().dietaryDefaults)}</label>
              <div class="diet-seg-grid">
                ${S.DEFAULT_DIET_FILTERS.map((df) => `<button type="button" class="seg-btn ${st.defaultDietaryFilter === df ? 'active' : ''}" data-act="set-default-diet" data-diet="${esc(df)}">${esc(df)}</button>`).join('')}
              </div>
              <label class="field-label">${esc(L().allergyExclusions)}</label>
              <div class="contract-lang-bar">
                ${S.ALLERGY_OPTIONS.map((al) => `<button type="button" class="contract-lang-chip ${st.allergyExclusions.includes(al) ? 'active' : ''}" data-act="toggle-allergy" data-val="${esc(al)}">${esc(al)}</button>`).join('')}
              </div>
              <input class="input" id="drawer-custom-allergy" value="${esc(st.customAllergy || '')}" placeholder="Other exclusion (e.g. No Peanuts, Less Salt)" />
            </div>

            <div class="drawer-section">
              <div class="drawer-section-title"><span>🛡 ${esc(L().supportLegal)}</span></div>
              <div class="small muted" style="margin-bottom:4px;">Version: <strong>${esc(APP_WEB_VERSION)}</strong>${ui.lastUpdateCheck ? ` • ${esc(ui.lastUpdateCheck)}` : ''}</div>
              <button type="button" class="btn emerald full" data-act="check-updates" ${ui.checkingUpdates ? 'disabled' : ''}>🔄 ${ui.checkingUpdates ? 'Checking…' : 'Check for Updates'}</button>
              <button type="button" class="btn outline full" data-act="open-help">❓ ${esc(L().helpSupport)}</button>
              <button type="button" class="btn outline full" data-act="open-privacy">📄 ${esc(L().privacyPolicy)}</button>
              <button type="button" class="btn slate full" data-act="logout-session">🚪 ${esc(L().logout || 'Log Out')}</button>
              <button type="button" class="btn outline-crimson full" data-act="clear-local-logout">🗑 ${esc(L().clearData)}</button>
            </div>
          </div>
        </aside>
      </div>
    `;
  }

  function render() {
    if (typeof document !== 'undefined' && cfg()?.brandName) {
      document.title = `${cfg().brandName} — Multilingual Food Delivery & Quality Accountability`;
    }
    if (ui.showLoginGate) {
      document.getElementById('app').innerHTML = renderLoginGate();
      renderSettingsDrawer();
      const pwInput = document.getElementById('auth-password');
      if (pwInput) {
        pwInput.addEventListener('input', () => {
          const fill = document.getElementById('pw-strength-fill');
          const txt = document.getElementById('pw-strength-text');
          if (fill && txt) {
            const st = evaluatePasswordStrength(pwInput.value);
            fill.style.width = `${st.pct}%`;
            fill.style.background = st.color;
            txt.textContent = `Strength: ${st.label} (needs 8+ chars, uppercase, lowercase, digit & symbol)`;
          }
        });
      }
      const syncFields = ['auth-email', 'auth-otp-input', 'auth-fullname', 'auth-business-name', 'auth-owner-name', 'auth-contact-email', 'auth-phone', 'auth-fssai-num', 'auth-vehicle-type', 'auth-vehicle-number'];
      syncFields.forEach((fid) => {
        const el = document.getElementById(fid);
        if (!el) return;
        el.addEventListener('input', () => {
          const map = {
            'auth-email': 'email',
            'auth-otp-input': 'otpInput',
            'auth-fullname': 'fullName',
            'auth-business-name': 'businessName',
            'auth-owner-name': 'ownerName',
            'auth-contact-email': 'contactEmail',
            'auth-phone': 'phone',
            'auth-fssai-num': 'fssaiNumber',
            'auth-vehicle-type': 'vehicleType',
            'auth-vehicle-number': 'vehicleNumber',
          };
          const key = map[fid];
          if (key) ui.auth[key] = el.value;
        });
      });
      return;
    }

    if (isCurrentUserKicked()) {
      document.getElementById('app').innerHTML = `
        <div class="login-gate">
          <div class="login-card stack" style="text-align:center;">
            <h2 style="color:var(--crimson);margin:0;">Access Removed</h2>
            <p class="muted">Your kitchen team access has been removed by an administrator. Contact the company owner if this was a mistake.</p>
            <button type="button" class="btn emerald full" data-act="logout-session">Sign Out</button>
          </div>
        </div>
      `;
      return;
    }
    if (ui.role === 'OWNER' && !isVerifiedOwner()) {
      ui.role = ui.authSession?.role && ui.authSession.role !== 'OWNER' ? ui.authSession.role : 'CUSTOMER';
    }
    const activeTab = ui.role === 'OWNER' ? ui.ownerTab : ui.role === 'CUSTOMER' ? ui.customerTab : ui.role === 'KITCHEN' ? ui.kitchenTab : ui.deliveryTab;
    const body = activeTab === 'DOWNLOAD'
      ? renderDownloadPage()
      : activeTab === 'JOB'
        ? renderJobArea()
        : activeTab === 'KITCHEN_HUB'
          ? renderKitchenHub()
          : (activeTab === 'SETTINGS' || activeTab === 'PROFILE_SETTINGS')
            ? renderSettingsBoard()
            : ui.role === 'OWNER' && isVerifiedOwner()
              ? renderOwnerView()
              : ui.role === 'CUSTOMER'
                ? (ui.customerTab === 'BROWSE' ? renderCustomerBrowse() : ui.customerTab === 'DAILY_MEALS' ? renderDailyMeals() : ui.customerTab === 'TRACK_TRACE' ? renderTrackTrace() : renderOrders())
                : ui.role === 'KITCHEN' ? renderKitchenView() : renderDeliveryView();

    document.getElementById('app').innerHTML = `
      ${renderUpdateBanner(false)}
      ${renderHeader()}
      ${renderTabs()}
      <main class="container">${body}</main>
      ${renderMobileBottomNav()}
      ${ui.role === 'CUSTOMER' && cartCount() > 0 && activeTab !== 'DOWNLOAD' && activeTab !== 'SETTINGS' && activeTab !== 'PROFILE_SETTINGS' && activeTab !== 'JOB' ? `<button class="btn mobile-cart-fab" data-act="open-cart">🛍️ ${cartCount()} • ₹${cartTotal()}</button>` : ''}
    `;

    drawQr(document.getElementById('passport-qr'), (ui.trackedOrderId || 'PROGY') + '-PASSPORT');
    const settingsBranchSel = document.getElementById('settings-branch-select');
    if (settingsBranchSel) {
      settingsBranchSel.addEventListener('change', () => {
        S.update({ activeBranchId: settingsBranchSel.value });
        showToast(`Switched to ${activeBranch()?.name}`, 'success');
        render();
      });
    }
    const searchEl = document.getElementById('browse-search');
    if (searchEl) {
      searchEl.addEventListener('input', (e) => {
        ui.search = e.target.value;
        const pos = e.target.selectionStart;
        render();
        const next = document.getElementById('browse-search');
        if (next) { next.focus(); next.setSelectionRange(pos, pos); }
      });
    }
    const customAl = document.getElementById('drawer-custom-allergy');
    if (customAl) {
      customAl.addEventListener('change', (e) => { S.update({ customAllergy: e.target.value.trim() }); });
    }
    renderModal();
    renderSettingsDrawer();
  }

  function renderModal() {
    const root = document.getElementById('modal-root');
    if (!ui.modal) { root.innerHTML = ''; return; }
    let inner = '';
    const m = ui.modal;
    if (m.type === 'CART') {
      inner = renderCartHtml(true);
    } else if (m.type === 'INSTALL') {
      inner = `
        <div class="stack">
          <div class="row-between"><h3>Install Progy (Mobile / PC)</h3><button class="pill-btn" data-act="close-modal">✕</button></div>
          <div class="callout emerald"><strong>100% Free • Secure • No Hidden Charges • No Mandatory Subscriptions</strong></div>
          <a class="btn emerald full" href="${APK_FILE}" download="${APK_FILENAME}">⬇ Download Android APK (${APK_SIZE_LABEL})</a>
          <p class="muted" style="margin:0;">Or install the web app directly from your browser:</p>
          <div class="callout slate"><strong>Android (Chrome):</strong> Tap ⋮ Menu → <em>Install app</em> or <em>Add to Home screen</em>.</div>
          <div class="callout slate"><strong>iPhone / iPad (Safari):</strong> Tap Share ⎋ → <em>Add to Home Screen</em>.</div>
          <div class="callout slate"><strong>PC / Mac (Chrome / Edge):</strong> Click the Install icon in the right side of the address bar.</div>
          ${ui.deferredPrompt ? `<button class="btn full" data-act="install-app">Install Web App Now</button>` : ''}
        </div>`;
    } else if (m.type === 'HELP') {
      inner = `
        <div class="stack">
          <div class="row-between"><h3>❓ Help &amp; Support</h3><button class="pill-btn" data-act="close-modal">✕</button></div>
          <div class="callout emerald"><strong>Support Desk:</strong> ${esc(cfg().supportEmail || SUPPORT_EMAIL)}<br/><strong>Helpline:</strong> ${esc(cfg().supportPhone || '+91-674-555-0192')}</div>
          <div class="callout slate small"><strong>Strict Refund Policy:</strong> ${esc(cfg().refundPolicyText || REFUND_RULE)}</div>
          <button class="btn full" data-act="close-modal">Got It</button>
        </div>`;
    } else if (m.type === 'PRIVACY') {
      inner = `
        <div class="stack">
          <div class="row-between"><h3>📄 Privacy Policy</h3><button class="pill-btn" data-act="close-modal">✕</button></div>
          <div class="callout slate small stack">
            <div><strong>Masked Calling:</strong> Customer and rider phone numbers are routed via proxy numbers so personal numbers remain private.</div>
            <div><strong>Local Preferences &amp; Offline Cache:</strong> Contact details, language, theme, menu cache, and last order are stored locally for fast low-bandwidth access.</div>
            <div><strong>Delivery OTP &amp; Rate Limits:</strong> OTP verification and error alert hooks run through rate-limited server endpoints (<code>/api/otp</code>, <code>/api/alerts</code>) with zero exposed client API keys.</div>
          </div>
          <button class="btn full" data-act="close-modal">Close</button>
        </div>`;
    } else if (m.type === 'MASKED_CALL') {
      const o = data.orders.find((x) => x.id === m.id);
      if (!o) return;
      inner = `
        <div class="stack">
          <div class="row-between"><h3>🔒 Masked Calling &amp; Order Chat</h3><button class="pill-btn" data-act="close-modal">✕</button></div>
          <div class="callout sky small">Your real phone number is hidden. Calls bridge through Progy Proxy <strong class="mono">${esc(o.maskedPhone || '+91-80-6192-XXXX')}</strong>.</div>
          <a class="btn emerald full" href="tel:${esc((o.maskedPhone || '+918061924801').replace(/[^\d+]/g, ''))}">📞 Dial Masked Number (${esc(o.maskedPhone || '+91-80-6192-XXXX')})</a>
          <div class="stack" style="max-height:190px;overflow-y:auto;padding:8px;border:1px solid var(--slate-200);border-radius:12px;">
            ${(o.chatLog || []).length ? (o.chatLog || []).map((c) => `<div class="chat-bubble ${c.sender === ui.role ? 'user' : 'bot'}"><strong class="small">${esc(c.sender)}</strong> • ${esc(c.time)}<div>${esc(c.text)}</div></div>`).join('') : '<div class="muted small">No messages yet. Say hello without sharing your personal number.</div>'}
          </div>
          <form class="row" id="order-chat-form" data-id="${esc(o.id)}">
            <input class="input" name="msg" placeholder="Send masked message (e.g. Please leave at gate)" required style="flex:1;" />
            <button class="btn" type="submit">Send</button>
          </form>
        </div>`;
    } else if (m.type === 'ADD_MENU') {
      inner = `
        <form class="stack" id="add-menu-form" data-kit="${esc(m.kitId)}">
          <div class="row-between"><h3>+ Add Daily Dish</h3><button type="button" class="pill-btn" data-act="close-modal">✕</button></div>
          <input class="input" name="name" placeholder="Dish Name *" required />
          <textarea class="input" name="desc" placeholder="Description / Ingredients" rows="2"></textarea>
          <div class="grid-3">
            <input class="input" type="number" name="price" placeholder="Price ₹ *" min="1" required />
            <select name="isVeg"><option value="1">Veg</option><option value="0">Non-Veg</option></select>
            <input class="input" name="category" value="Daily Special" placeholder="Category" />
          </div>
          <div class="row">
            <label class="row small"><input type="checkbox" name="isVegan" /> Vegan</label>
            <label class="row small"><input type="checkbox" name="isJain" /> Jain / No Onion-Garlic</label>
            <label class="row small"><input type="checkbox" name="dailySpecial" checked /> ★ Special</label>
          </div>
          <button class="btn emerald full" type="submit">Save Dish to Daily Menu</button>
        </form>`;
    } else if (m.type === 'NOTIFS') {
      const list = data.notifications.filter((n) => n.roleTarget === 'ALL' || n.roleTarget === ui.role);
      inner = `
        <div class="stack">
          <div class="row-between"><h3>Live Notifications</h3><div class="row"><button class="pill-btn" data-act="mark-all-read">Mark all read</button><button class="pill-btn" data-act="close-modal">✕</button></div></div>
          ${list.map((n) => `<div class="callout ${n.read ? 'slate' : 'amber'}"><strong>${esc(n.title)}</strong><div class="small">${esc(n.message)}</div><div class="small mono muted">${esc(n.timestamp)}</div></div>`).join('') || '<div class="muted">All caught up!</div>'}
        </div>`;
    } else if (m.type === 'ADDRESS') {
      inner = `
        <form class="stack" id="addr-form">
          <div class="row-between"><h3>Add New Delivery Address</h3><button type="button" class="pill-btn" data-act="close-modal">✕</button></div>
          <input class="input" name="label" placeholder="Label (Home, Hostel, Office)" />
          <input class="input" name="street" placeholder="Street / Plot *" required />
          <input class="input" name="landmark" placeholder="Landmark" />
          <input class="input" name="area" placeholder="Area" />
          <input class="input" name="pinCode" placeholder="Pin Code *" required />
          <button class="btn full" type="submit">Save Address</button>
        </form>`;
    } else if (m.type === 'MENU') {
      const k = data.kitchens.find((x) => x.id === m.id);
      if (!k) return;
      const sz = SERVING_SIZES.find((s) => s.id === ui.selectedServingSize) || SERVING_SIZES[0];
      const main0 = k.menuItems.find((x) => x.available !== false) || k.menuItems[0];
      const sideObj = SIDES_ADDONS.find((s) => s.id === ui.comboSideId) || SIDES_ADDONS[0];
      const drinkObj = SIDES_ADDONS.find((s) => s.id === ui.comboDrinkId) || SIDES_ADDONS[4];
      const comboRaw = (main0?.price || 150) + sideObj.price + drinkObj.price;
      const comboPrice = Math.max(99, comboRaw - 35);
      inner = `
        <div class="stack">
          <div class="row-between"><div><h3>${esc(k.name)}</h3><div class="muted">${esc(k.specialty)} • ★ ${k.rating}${k.busyMode ? ` • Busy +${k.prepDelayMin || 15}m` : ''}</div></div><button class="pill-btn" data-act="close-modal">✕</button></div>
          <div class="stack" style="gap:6px;">
            <label class="field-label">Serving Size</label>
            <div class="segmented-3">
              ${SERVING_SIZES.map((s) => `<button type="button" class="seg-btn ${ui.selectedServingSize === s.id ? 'active' : ''}" data-act="set-serving" data-size="${s.id}" data-kit="${esc(k.id)}">${esc(s.label)}</button>`).join('')}
            </div>
          </div>
          <h4>Main Dishes</h4>
          ${k.menuItems.map((it) => {
            const p = Math.round(it.price * sz.mult);
            const oos = it.available === false;
            return `
              <div class="card stack ${oos ? 'oos-card' : ''}">
                <div class="row-between">
                  <div class="row"><span class="veg-dot ${it.isVeg ? '' : 'nonveg'}"></span><strong>${esc(it.name)}</strong>${it.dailySpecial ? '<span class="chip-badge badge-saffron">★</span>' : ''}${oos ? '<span class="chip-badge badge-crimson">Out of Stock</span>' : ''}</div>
                  <div class="row">
                    <button type="button" class="fav-btn ${isFav(it.id) ? 'active' : ''}" data-act="toggle-fav" data-id="${esc(it.id)}" data-kit="${esc(k.id)}" aria-label="Toggle favorite">${isFav(it.id) ? '♥' : '♡'}</button>
                    <strong style="color:var(--saffron-dark);">₹${p}</strong>
                  </div>
                </div>
                <div class="muted small">${esc(it.desc)}</div>
                <div class="row small">
                  ${it.isVegan ? '<span class="chip-badge badge-emerald-soft">Vegan</span>' : ''}
                  ${it.isJain ? '<span class="chip-badge badge-amber">Jain / No Onion-Garlic</span>' : ''}
                  <span class="chip-badge badge-slate">~${it.prepMin || k.eta} min</span>
                </div>
                <div class="row-between">
                  <select id="opt-${esc(it.id)}" style="width:auto;flex:1;" ${oos ? 'disabled' : ''}>${(it.options || ['Regular']).map((o) => `<option>${esc(o)}</option>`).join('')}</select>
                  <button class="btn" data-act="add-to-cart" data-kit="${esc(k.id)}" data-item="${esc(it.id)}" ${oos ? 'disabled' : ''}>${oos ? 'Paused' : '+ Add'}</button>
                </div>
              </div>
            `;
          }).join('')}

          ${main0 ? `
            <div class="combo-card">
              <div class="row-between"><strong>🍱 Combo Builder (Save ₹35!)</strong><span class="chip-badge badge-saffron">₹${comboPrice} <s style="opacity:0.65;">₹${comboRaw}</s></span></div>
              <div class="small muted">Bundle <strong>${esc(main0.name)}</strong> with a side/chutney + drink:</div>
              <div class="grid-3" style="grid-template-columns:1fr 1fr;">
                <select id="combo-side-sel">${SIDES_ADDONS.filter((s) => s.category !== 'Drinks').map((s) => `<option value="${s.id}" ${s.id === sideObj.id ? 'selected' : ''}>${esc(s.name)} (₹${s.price})</option>`).join('')}</select>
                <select id="combo-drink-sel">${SIDES_ADDONS.filter((s) => s.category === 'Drinks').map((s) => `<option value="${s.id}" ${s.id === drinkObj.id ? 'selected' : ''}>${esc(s.name)} (₹${s.price})</option>`).join('')}</select>
              </div>
              <button type="button" class="btn emerald full" data-act="add-combo" data-kit="${esc(k.id)}" data-main="${esc(main0.id)}">+ Add Combo Bundle (₹${comboPrice})</button>
            </div>
          ` : ''}

          <h4>🥗 Sides, Dips &amp; Add-ons</h4>
          <div class="sides-grid">
            ${SIDES_ADDONS.map((sd) => `<div class="side-card"><div class="row-between"><strong class="small">${esc(sd.name)}</strong><strong>₹${sd.price}</strong></div><button type="button" class="btn outline full" style="min-height:38px;" data-act="add-side" data-side="${sd.id}">+ Add</button></div>`).join('')}
          </div>
          ${cartCount() ? `<button class="btn emerald full" data-act="open-cart">View Cart (${cartCount()} items • ₹${cartTotal()})</button>` : ''}
        </div>`;
    } else if (m.type === 'RATING') {
      inner = `
        <form class="stack" id="rating-form" data-id="${esc(m.id)}">
          <div class="row-between"><h3>Rate Order ${esc(m.id)} &amp; Earn ₹15 Credits</h3><button type="button" class="pill-btn" data-act="close-modal">✕</button></div>
          <label class="field-label">Food Quality (1-5 ★)</label><select name="food"><option>5</option><option>4</option><option>3</option><option>2</option><option>1</option></select>
          <label class="field-label">Tamper Seal Integrity (1-5 ★)</label><select name="seal"><option>5</option><option>4</option><option>3</option><option>2</option><option>1</option></select>
          <label class="field-label">Delivery Speed (1-5 ★)</label><select name="speed"><option>5</option><option>4</option><option>3</option><option>2</option><option>1</option></select>
          <div>
            <label class="field-label">Quick Feedback Tags</label>
            <div class="contract-lang-bar">
              ${RATING_TAGS.map((tg) => `<button type="button" class="rating-tag-chip ${ui.ratingTagsSelected.includes(tg) ? 'active' : ''}" data-act="toggle-rating-tag" data-tag="${esc(tg)}">${esc(tg)}</button>`).join('')}
            </div>
          </div>
          <button class="btn full" type="submit">Submit &amp; Earn Trust Badge (+₹15 Credits)</button>
        </form>`;
    } else if (m.type === 'DISPUTE') {
      inner = `
        <form class="stack" id="dispute-form" data-id="${esc(m.id)}">
          <div class="row-between"><h3>Strict Refund Request</h3><button type="button" class="pill-btn" data-act="close-modal">✕</button></div>
          <div class="callout crimson">${esc(cfg().refundPolicyText || REFUND_RULE)}</div>
          <div><label class="field-label">Verifiable Issue Reason</label><select name="reason">${DISPUTE_REASONS.map((r) => `<option>${esc(r)}</option>`).join('')}</select></div>
          <div><label class="field-label">Mandatory Photo Proof</label><input type="file" accept="image/*" id="dispute-photo" required /><img id="dispute-preview" class="thumb-preview" style="display:none;margin-top:8px;" alt="Preview" /></div>
          <label class="row" style="cursor:pointer;"><input type="checkbox" name="unconsumed" required /> <span class="small">I understand physical returns &amp; taste complaints are disabled and claims need manual admin approval.</span></label>
          <button class="btn crimson full" type="submit">Submit for Admin Review</button>
        </form>`;
    } else if (m.type === 'SEAL') {
      const o = data.orders.find((x) => x.id === m.id);
      inner = `
        <form class="stack" id="seal-form" data-id="${esc(m.id)}">
          <div class="row-between"><h3>Seal Bag &amp; Mark Ready</h3><button type="button" class="pill-btn" data-act="close-modal">✕</button></div>
          <div><label class="field-label">FSSAI Batch ID</label><input class="input" name="batch" value="${esc(o?.batchTrace?.fssaiBatchId || '')}" /></div>
          <div><label class="field-label">Temperature Check</label><input class="input" name="temp" value="74°C (Passed hot-hold)" /></div>
          <div><label class="field-label">Tamper Seal Code</label><input class="input mono" name="seal" value="${esc(o?.tamperSealCode || '')}" /></div>
          <button class="btn emerald full" type="submit">Seal &amp; Dispatch to Pickups</button>
        </form>`;
    }
    root.innerHTML = `<div class="modal-backdrop" data-act="backdrop"><div class="modal">${inner}</div></div>`;
    const fileInput = document.getElementById('dispute-photo');
    if (fileInput) {
      fileInput.addEventListener('change', () => {
        const f = fileInput.files?.[0];
        if (!f) return;
        const reader = new FileReader();
        reader.onload = () => {
          ui.pendingPhoto = reader.result;
          const img = document.getElementById('dispute-preview');
          if (img) { img.src = reader.result; img.style.display = 'block'; }
        };
        reader.readAsDataURL(f);
      });
    }
  }

  document.addEventListener('click', (e) => {
    const el = e.target.closest('[data-act]');
    if (!el) return;
    const act = el.dataset.act;
    if (act === 'backdrop' && e.target === el) { ui.modal = null; renderModal(); return; }
    if (act === 'close-modal') { ui.modal = null; renderModal(); return; }
    if (act === 'open-drawer') { ui.drawerOpen = true; ui.drawerErrors = {}; renderSettingsDrawer(); return; }
    if (act === 'close-drawer') { ui.drawerOpen = false; renderSettingsDrawer(); return; }
    if (act === 'close-drawer-backdrop' && e.target === el) { ui.drawerOpen = false; renderSettingsDrawer(); return; }
    if (act === 'toggle-drawer-langs') { ui.drawerShowAllLangs = !ui.drawerShowAllLangs; renderSettingsDrawer(); return; }
    if (act === 'toggle-theme') {
      const next = S.get().theme === 'dark' ? 'light' : 'dark';
      S.update({ theme: next });
      showToast(next === 'dark' ? 'Dark theme enabled' : 'Light theme enabled', 'success');
      render(); return;
    }
    if (act === 'toggle-theme-switch') {
      S.update({ theme: el.checked ? 'dark' : 'light' });
      render(); return;
    }
    if (act === 'toggle-pref') {
      const key = el.dataset.key;
      S.update({ [key]: el.checked });
      if (key === 'orderAlerts' && el.checked && typeof Notification !== 'undefined' && Notification.permission === 'default') {
        Notification.requestPermission().catch(() => {});
      }
      showToast('Preference saved', 'success');
      return;
    }
    if (act === 'toggle-multibranch') {
      S.update({ multiBranchEnabled: el.checked });
      showToast(el.checked ? 'Multi-Branch System ON' : 'Single Unified View', 'success');
      render(); return;
    }
    if (act === 'set-default-diet') {
      S.update({ defaultDietaryFilter: el.dataset.diet });
      ui.filter = el.dataset.diet;
      showToast(`Default diet: ${el.dataset.diet}`, 'success');
      render(); return;
    }
    if (act === 'toggle-allergy') {
      S.toggleAllergy(el.dataset.val);
      render(); return;
    }
    if (act === 'select-branch') {
      S.update({ activeBranchId: el.dataset.id });
      showToast(`Switched to ${activeBranch()?.name}`, 'success');
      render(); return;
    }
    if (act === 'show-all-branches') {
      S.update({ multiBranchEnabled: false });
      showToast('Showing kitchens from all branches', 'info');
      render(); return;
    }
    if (act === 'check-updates') { checkForWebUpdates(true); return; }
    if (act === 'apply-update') { applyWebUpdate(); return; }
    if (act === 'dismiss-update') { ui.updateDismissed = true; render(); return; }
    if (act === 'reset-brand-logo') {
      ui.pendingLogoDataUrl = null;
      ui.resetLogoRequested = true;
      showToast('Logo reset to default. Click Save to apply.', 'info');
      render(); return;
    }
    if (act === 'copy-merchant-upi') {
      const upi = (cfg().merchantUpiId || '').trim();
      if (upi && navigator.clipboard) navigator.clipboard.writeText(upi).catch(() => {});
      showToast(upi ? `Copied UPI ID: ${upi}` : 'No UPI ID configured yet.', upi ? 'success' : 'info');
      return;
    }
    if (act === 'open-help') { ui.drawerOpen = false; ui.modal = { type: 'HELP' }; renderSettingsDrawer(); renderModal(); return; }
    if (act === 'open-privacy') { ui.drawerOpen = false; ui.modal = { type: 'PRIVACY' }; renderSettingsDrawer(); renderModal(); return; }
    if (act === 'open-job') {
      if (ui.role === 'OWNER') ui.ownerTab = 'JOB';
      else if (ui.role === 'CUSTOMER') ui.customerTab = 'JOB';
      else if (ui.role === 'KITCHEN') ui.kitchenTab = 'JOB';
      else if (ui.role === 'DELIVERY') ui.deliveryTab = 'JOB';
      ui.drawerOpen = false;
      ui.modal = null;
      window.scrollTo({ top: 0, behavior: 'smooth' });
      render(); return;
    }
    if (act === 'save-job-proof') {
      if (ui.role === 'KITCHEN') {
        const k = activeKitchen();
        const url = ui.kitchenFssaiPhoto || k?.fssaiCertUrl || '';
        if (!url) { showToast(L().jobProofMissing, 'error'); return; }
        if (k) k.fssaiCertUrl = url;
        save(); showToast(L().jobProofAttached + '!', 'success'); render(); return;
      }
      if (ui.role === 'DELIVERY') {
        const p = activePartner();
        const url = ui.deliveryIdPhoto || p?.idProofUrl || '';
        if (!url) { showToast(L().jobProofMissing, 'error'); return; }
        if (p) p.idProofUrl = url;
        save(); showToast(L().jobProofAttached + '!', 'success'); render(); return;
      }
      showToast(L().jobProofAttached + '!', 'success'); return;
    }
    if (act === 'logout-session') {
      clearAuthSessionOnly();
      ui.drawerOpen = false;
      ui.modal = null;
      showToast('Signed out cleanly. Your preferences are preserved.', 'info');
      render(); return;
    }
    if (act === 'clear-local-logout') {
      localStorage.removeItem(STORAGE_KEY);
      S.reset();
      clearAuthSessionOnly();
      data = createInitialState();
      ui.cart = []; ui.appliedPromo = null; ui.useCredits = false; ui.drawerOpen = false; ui.modal = null;
      showToast('Local data cleared & signed out', 'info');
      render(); return;
    }
    if (act === 'share-group-cart') {
      const url = buildGroupCartLink();
      navigator.clipboard?.writeText(url).catch(() => {});
      showToast('Group cart link copied! Share to split the bill.', 'success');
      return;
    }
    if (act === 'split-delta') {
      ui.groupSplitCount = Math.max(1, Math.min(20, ui.groupSplitCount + Number(el.dataset.delta || 0)));
      render(); return;
    }
    if (act === 'toggle-kds') {
      ui.kdsMode = !ui.kdsMode;
      if (ui.kdsMode) S.playBeep('kds');
      render(); return;
    }
    if (act === 'kds-chime') {
      S.playBeep('kds');
      showToast('Kitchen audio alert played!', 'info');
      return;
    }
    if (act === 'auto-batch-assign') {
      const ready = data.orders.filter((o) => o.status === 'READY_FOR_PICKUP' && !o.deliveryPartnerId);
      const p = activePartner();
      const batch = ready.slice(0, 2);
      if (!batch.length) { showToast('No sealed pickups available.', 'error'); return; }
      const batchId = batch.length > 1 ? 'BATCH-' + Math.floor(100 + Math.random() * 899) : null;
      batch.forEach((o) => { o.deliveryPartnerId = p.id; o.deliveryPartnerName = p.fullName; o.batchGroupId = batchId; });
      ui.deliveryTab = 'ACTIVE_DELIVERY';
      save();
      showToast(batchId ? `Auto-assigned batch of ${batch.length} orders (+₹20 bonus)!` : `Assigned ${batch[0].id}`, 'success');
      render(); return;
    }
    if (act === 'verify-deliver-otp') {
      const o = data.orders.find((x) => x.id === el.dataset.id);
      const p = activePartner();
      const entered = String(document.getElementById('otp-input-' + el.dataset.id)?.value || '').replace(/\D/g, '');
      const expected = orderOtpCode(o);
      if (!o) return;
      if (entered !== expected) {
        reportAlert('OTP_VERIFY_FAILED', `Wrong delivery OTP entered for ${o.id}`, o.id);
        showToast('Incorrect 4-digit OTP. Ask customer to check Track & Trace.', 'error');
        return;
      }
      const payout = o.batchGroupId ? 65 : 45;
      o.status = 'DELIVERED'; o.etaMinutes = 0; o.otpVerified = true;
      p.completedDeliveries += 1; p.earnings += payout; p.onTimeStreak += 1;
      if (p.onTimeStreak % 3 === 0) { p.earnings += 30; showToast(`Delivered + Streak Bonus! Earned ₹${payout + 30}`, 'success'); }
      else { showToast(`OTP verified & delivered! +₹${payout} earned`, 'success'); }
      pushNotif('CUSTOMER', `Order ${o.id} Delivered`, 'OTP verified. Rate quality to earn ₹15 loyalty credits!', 'DELIVERY');
      save(); render(); return;
    }
    if (act === 'install-app') { triggerInstall(); return; }
    if (act === 'open-download') {
      if (ui.role === 'OWNER') ui.ownerTab = 'DOWNLOAD';
      else if (ui.role === 'CUSTOMER') ui.customerTab = 'DOWNLOAD';
      else if (ui.role === 'KITCHEN') ui.kitchenTab = 'DOWNLOAD';
      else ui.deliveryTab = 'DOWNLOAD';
      ui.modal = null;
      window.scrollTo({ top: 0, behavior: 'smooth' });
      render(); return;
    }
    if (act === 'open-settings') {
      if (ui.role === 'OWNER') ui.ownerTab = 'SETTINGS';
      else if (ui.role === 'CUSTOMER') ui.customerTab = 'SETTINGS';
      else if (ui.role === 'KITCHEN') ui.kitchenTab = 'SETTINGS';
      else ui.deliveryTab = 'SETTINGS';
      ui.modal = null;
      window.scrollTo({ top: 0, behavior: 'smooth' });
      render(); return;
    }
    if (act === 'open-profile-settings') {
      const currentTab = activeTabForHeader();
      if (currentTab !== 'PROFILE_SETTINGS' && currentTab !== 'SETTINGS') ui.prevTab = currentTab;
      if (ui.role === 'OWNER') ui.ownerTab = 'PROFILE_SETTINGS';
      else if (ui.role === 'CUSTOMER') ui.customerTab = 'PROFILE_SETTINGS';
      else if (ui.role === 'KITCHEN') ui.kitchenTab = 'PROFILE_SETTINGS';
      else ui.deliveryTab = 'PROFILE_SETTINGS';
      ui.drawerOpen = false;
      ui.modal = null;
      window.scrollTo({ top: 0, behavior: 'smooth' });
      render(); return;
    }
    if (act === 'back-from-profile') {
      const backTab = ui.prevTab || (ui.role === 'OWNER' ? 'OVERVIEW' : ui.role === 'CUSTOMER' ? 'BROWSE' : ui.role === 'KITCHEN' ? 'ACTIVE_ORDERS' : 'PICKUPS');
      if (ui.role === 'OWNER') ui.ownerTab = backTab;
      else if (ui.role === 'CUSTOMER') ui.customerTab = backTab;
      else if (ui.role === 'KITCHEN') ui.kitchenTab = backTab;
      else ui.deliveryTab = backTab;
      ui.prevTab = null;
      window.scrollTo({ top: 0, behavior: 'smooth' });
      render(); return;
    }
    if (act === 'toggle-settings-langs') { ui.showSettingsLangs = !ui.showSettingsLangs; render(); return; }
    if (act === 'toggle-pw-reset') {
      ui.pwResetOpen = !ui.pwResetOpen;
      ui.pwResetNotice = null;
      if (ui.pwResetOpen && !ui.pwResetEmail) {
        ui.pwResetEmail = S.get().email || ui.authSession?.email || '';
      }
      render(); return;
    }
    if (act === 'pw-toggle-settings') {
      const fld = el.dataset.field;
      const id = fld === 'cur' ? 'set-pw-cur' : fld === 'new' ? 'set-pw-new' : 'set-pw-conf';
      if (fld === 'cur') ui.showPwCur = !ui.showPwCur;
      if (fld === 'new') ui.showPwNew = !ui.showPwNew;
      if (fld === 'conf') ui.showPwConf = !ui.showPwConf;
      const shown = fld === 'cur' ? ui.showPwCur : fld === 'new' ? ui.showPwNew : ui.showPwConf;
      const input = document.getElementById(id);
      if (input) input.type = shown ? 'text' : 'password';
      el.textContent = shown ? '🙈' : '👁';
      return;
    }
    if (act === 'pw-reset-send-otp') {
      const email = String(document.getElementById('set-reset-email')?.value || ui.pwResetEmail || '').trim().toLowerCase();
      ui.pwResetEmail = email;
      if (!S.validateEmail(email)) {
        ui.pwResetNotice = { kind: 'error', text: 'Enter a valid email address.' };
        render(); return;
      }
      ui.pwResetOtpSending = true;
      ui.pwResetNotice = null;
      render();
      if (AuthService.isFirebaseActive()) {
        AuthService.fbSendReset(email)
          .then(() => {
            ui.pwResetOtpSending = false;
            const sender = window.PROGY_FIREBASE_CONFIG?.authDomain ? `noreply@${window.PROGY_FIREBASE_CONFIG.authDomain}` : 'Firebase';
            ui.pwResetNotice = { kind: 'success', text: `If an account exists for ${email}, a reset link was sent from ${sender}. Check Inbox & Spam/Promotions.` };
            showToast('Reset request sent!', 'success');
            render();
          })
          .catch((err) => {
            ui.pwResetOtpSending = false;
            ui.pwResetNotice = { kind: 'error', text: err.message || 'Failed to send reset link.' };
            render();
          });
        return;
      }
      AuthService.sendEmailOtp(email)
        .then((res) => {
          ui.pwResetOtpSending = false;
          ui.pwResetOtpSent = true;
          ui.pwResetOtpToken = res.token || '';
          ui.pwResetNotice = { kind: 'success', text: `6-digit reset code sent to ${email}.` };
          ui.pwResetResendSec = res.resendAfterSec || 60;
          if (pwResetTimerHandle) clearInterval(pwResetTimerHandle);
          pwResetTimerHandle = setInterval(() => {
            ui.pwResetResendSec = Math.max(0, (ui.pwResetResendSec || 0) - 1);
            const btn = document.getElementById('set-reset-send-btn');
            if (btn) {
              btn.disabled = ui.pwResetOtpSending || ui.pwResetResendSec > 0;
              btn.textContent = ui.pwResetResendSec > 0 ? `Resend (${ui.pwResetResendSec}s)` : L().sendResetOtp;
            }
            if (ui.pwResetResendSec <= 0) { clearInterval(pwResetTimerHandle); pwResetTimerHandle = null; }
          }, 1000);
          render();
        })
        .catch((err) => {
          ui.pwResetOtpSending = false;
          ui.pwResetNotice = { kind: 'error', text: err.message || 'Failed to send reset OTP.' };
          render();
        });
      return;
    }
    if (act === 'open-login-gate') { ui.modal = null; ui.drawerOpen = false; ui.showLoginGate = true; window.scrollTo({ top: 0, behavior: 'smooth' }); render(); return; }
    if (act === 'auth-mode') {
      ui.auth.mode = el.dataset.mode;
      ui.auth.step = 1;
      ui.auth._pendingPassword = '';
      ui.auth.otpInput = '';
      ui.auth.otpToken = '';
      ui.auth.otpSent = false;
      ui.auth.otpVerified = false;
      ui.auth.errors = {};
      ui.auth.notice = null;
      ui.auth.showResendVerify = false;
      render(); return;
    }
    if (act === 'fb-resend-verify') {
      ui.auth.otpSending = true;
      render();
      AuthService.fbResendVerification()
        .then(() => {
          ui.auth.otpSending = false;
          ui.auth.notice = { kind: 'success', text: 'Verification email re-sent! Check your inbox and spam folder.' };
          render();
        })
        .catch((err) => {
          ui.auth.otpSending = false;
          ui.auth.notice = { kind: 'error', text: err.message || 'Could not resend verification email.' };
          render();
        });
      return;
    }
    if (act === 'auth-step-back') {
      ui.auth.step = 1;
      ui.auth._pendingPassword = '';
      ui.auth.otpInput = '';
      ui.auth.otpToken = '';
      ui.auth.otpSent = false;
      ui.auth.otpVerified = false;
      ui.auth.showResendVerify = false;
      ui.auth.errors = {};
      ui.auth.notice = null;
      render(); return;
    }
    if (act === 'auth-role') {
      ui.auth.role = el.dataset.role;
      ui.auth.errors = {};
      ui.auth.notice = null;
      render(); return;
    }
    if (act === 'auth-toggle-pw') {
      const isConfirm = el.dataset.target === 'confirm';
      const input = document.getElementById(isConfirm ? 'auth-confirm-password' : 'auth-password');
      if (isConfirm) ui.auth.showConfirmPassword = !ui.auth.showConfirmPassword;
      else ui.auth.showPassword = !ui.auth.showPassword;
      const shown = isConfirm ? ui.auth.showConfirmPassword : ui.auth.showPassword;
      if (input) input.type = shown ? 'text' : 'password';
      el.textContent = shown ? '🙈' : '👁';
      el.setAttribute('aria-label', shown ? 'Hide password' : 'Show password');
      return;
    }
    if (act === 'auth-remove-doc') {
      const k = el.dataset.docKey;
      if (k === 'fssaiDoc' || k === 'idDoc') {
        if (ui.auth[k]?.previewUrl) URL.revokeObjectURL(ui.auth[k].previewUrl);
        ui.auth[k] = null;
        render();
      }
      return;
    }
    if (act === 'auth-send-otp') {
      const email = String(document.getElementById('auth-email')?.value || ui.auth.email || '').trim().toLowerCase();
      ui.auth.email = email;
      if (!S.validateEmail(email)) {
        ui.auth.errors = { ...ui.auth.errors, email: 'Please enter a valid email address.' };
        render(); return;
      }
      ui.auth.errors = { ...ui.auth.errors, email: '', otp: '' };
      ui.auth.otpSending = true;
      ui.auth.notice = null;
      render();
      AuthService.sendEmailOtp(email)
        .then((res) => {
          ui.auth.otpSending = false;
          ui.auth.otpSent = true;
          ui.auth.otpToken = res.token || '';
          ui.auth.notice = { kind: 'success', text: `6-digit verification code sent to ${email}. Check your inbox (valid 10 min).` };
          startOtpCooldown(res.resendAfterSec || 60);
          render();
        })
        .catch((err) => {
          ui.auth.otpSending = false;
          ui.auth.notice = { kind: 'error', text: err.message || 'Failed to send OTP.' };
          render();
        });
      return;
    }
    if (act === 'auth-verify-otp') {
      const form = document.getElementById('auth-otp-step-form');
      if (form) form.requestSubmit();
      return;
    }
    if (act === 'set-role') {
      const targetRole = el.dataset.role;
      if (targetRole === 'OWNER' && !isVerifiedOwner()) {
        showToast('Access restricted.', 'error');
        return;
      }
      if (!isVerifiedOwner() && targetRole !== (ui.authSession?.role || 'CUSTOMER')) {
        return;
      }
      ui.role = targetRole;
      ui.newKitchenMode = false; ui.newPartnerMode = false;
      if (ui.role === 'KITCHEN' && !activeKitchen().contractSigned) ui.kitchenTab = 'CONTRACT';
      if (ui.role === 'DELIVERY' && !activePartner().contractSigned) ui.deliveryTab = 'CONTRACT';
      render(); return;
    }
    if (act === 'set-tab') {
      const targetTab = el.dataset.tab;
      if (targetTab === 'KITCHEN_HUB' && ui.role !== 'OWNER' && ui.role !== 'KITCHEN') {
        showToast('Kitchen Hub is restricted to Kitchen & Admin accounts.', 'error');
        return;
      }
      if (ui.role === 'OWNER') ui.ownerTab = targetTab;
      if (ui.role === 'CUSTOMER') ui.customerTab = targetTab;
      if (ui.role === 'KITCHEN') ui.kitchenTab = targetTab;
      if (ui.role === 'DELIVERY') ui.deliveryTab = targetTab;
      window.scrollTo({ top: 0, behavior: 'smooth' });
      render(); return;
    }
    if (act === 'hub-subtab') {
      if (ui.role !== 'OWNER' && ui.role !== 'KITCHEN') { showToast('Kitchen Hub is restricted to Kitchen & Admin accounts.', 'error'); return; }
      const sub = el.dataset.sub;
      if (sub === 'JOBS' && !isPromotedAdmin()) { showToast('Job Applications are visible to Admins only.', 'error'); return; }
      ui.hubTab = (sub === 'JOBS' || sub === 'TEAM') ? sub : 'POSTS';
      render(); return;
    }
    if (act === 'hub-app-status') {
      if (!isPromotedAdmin()) { showToast('Admin access required to review applications.', 'error'); return; }
      const app = (data.jobApplications || []).find((a) => a.id === el.dataset.id);
      if (!app) return;
      const next = el.dataset.status === 'APPROVED' ? 'APPROVED' : 'REJECTED';
      app.status = next;
      save();
      showToast(next === 'APPROVED' ? `Approved! Call ${app.applicantName} at ${app.phone}.` : `Marked ${app.applicantName} as Rejected.`, next === 'APPROVED' ? 'success' : 'info');
      render(); return;
    }
    if (act === 'hub-app-delete') {
      if (!isPromotedAdmin()) { showToast('Admin access required.', 'error'); return; }
      const idx = (data.jobApplications || []).findIndex((a) => a.id === el.dataset.id);
      if (idx < 0) return;
      data.jobApplications.splice(idx, 1);
      save(); showToast('Application deleted', 'success'); render(); return;
    }
    if (act === 'hub-like-post') {
      if (ui.role !== 'OWNER' && ui.role !== 'KITCHEN') { showToast('Kitchen Hub is restricted to Kitchen & Admin accounts.', 'error'); return; }
      const post = (data.kitchenPosts || []).find((p) => p.id === el.dataset.id);
      if (!post) return;
      post.likes = (post.likes || 0) + 1;
      save(); render(); return;
    }
    if (act === 'hub-feature-post') {
      if (!isPromotedAdmin()) { showToast('Admin access required to feature posts.', 'error'); return; }
      const post = (data.kitchenPosts || []).find((p) => p.id === el.dataset.id);
      if (!post) return;
      post.status = post.status === 'FEATURED' ? 'PUBLISHED' : 'FEATURED';
      save(); showToast(post.status === 'FEATURED' ? 'Post featured!' : 'Post unfeatured', 'success'); render(); return;
    }
    if (act === 'hub-delete-post') {
      if (ui.role !== 'OWNER' && ui.role !== 'KITCHEN') return;
      const idx = (data.kitchenPosts || []).findIndex((p) => p.id === el.dataset.id);
      if (idx < 0) return;
      const post = data.kitchenPosts[idx];
      if (!isPromotedAdmin() && post.authorEmail !== currentUserEmail()) {
        showToast('Only the author or an Admin can delete this post.', 'error'); return;
      }
      data.kitchenPosts.splice(idx, 1);
      save(); showToast('Post deleted', 'success'); render(); return;
    }
    if (act === 'hub-rank-member') {
      if (!isPromotedAdmin()) { showToast('Admin access required to rank team members.', 'error'); return; }
      const m = (data.teamMembers || []).find((x) => x.id === el.dataset.id);
      if (!m) return;
      if (m.permanent || isPermanentOwnerEmail(m.email)) { showToast('Permanent Owner cannot be modified.', 'error'); return; }
      if (!isVerifiedOwner() && m.adminLevel === 'ADMIN') { showToast('Only the Permanent Owner can modify an Admin.', 'error'); return; }
      m.rankScore = Math.max(1, Math.min(5, Number(el.dataset.score || 3)));
      save(); showToast(`Updated ${m.name}'s rank to ${m.rankScore}★!`, 'success'); render(); return;
    }
    if (act === 'hub-level-member') {
      if (!isPromotedAdmin()) { showToast('Admin access required to change roles.', 'error'); return; }
      const m = (data.teamMembers || []).find((x) => x.id === el.dataset.id);
      if (!m) return;
      if (m.permanent || isPermanentOwnerEmail(m.email)) { showToast('Permanent Owner cannot be modified.', 'error'); return; }
      const nextLevel = el.dataset.level;
      if (!['ADMIN', 'MANAGER', 'WORKER'].includes(nextLevel)) return;
      if (!isVerifiedOwner() && (nextLevel === 'ADMIN' || m.adminLevel === 'ADMIN')) {
        showToast('Only the Permanent Owner can promote or change Admins.', 'error'); return;
      }
      m.adminLevel = nextLevel;
      m.rankTitle = nextLevel === 'ADMIN' ? 'Branch Admin' : (nextLevel === 'MANAGER' ? 'Branch Manager' : 'Kitchen Worker');
      save(); showToast(`${m.name} is now ${m.rankTitle}!`, 'success'); render(); return;
    }
    if (act === 'hub-toggle-kick') {
      if (!isPromotedAdmin()) { showToast('Admin access required.', 'error'); return; }
      const m = (data.teamMembers || []).find((x) => x.id === el.dataset.id);
      if (!m) return;
      if (m.permanent || isPermanentOwnerEmail(m.email)) { showToast('Permanent Owner cannot be kicked out.', 'error'); return; }
      if (!isVerifiedOwner() && m.adminLevel === 'ADMIN') { showToast('Only the Permanent Owner can kick an Admin.', 'error'); return; }
      if (!m.kicked && typeof confirm === 'function' && !confirm(`Remove ${m.name} from the Kitchen Team & Hub?`)) return;
      m.kicked = !m.kicked;
      save(); showToast(m.kicked ? `${m.name} removed from Kitchen Hub.` : `${m.name} restored to Kitchen Hub.`, m.kicked ? 'info' : 'success'); render(); return;
    }
    if (act === 'set-filter') { ui.filter = el.dataset.filter; render(); return; }
    if (act === 'set-contract-lang') {
      ui.contractLang = el.dataset.lang;
      S.update({ language: el.dataset.lang });
      showToast(`Language updated`, 'success');
      render(); return;
    }
    if (act === 'set-hub-contract') { ui.hubContractType = el.dataset.type; render(); return; }
    if (act === 'open-menu') { ui.modal = { type: 'MENU', id: el.dataset.id }; renderModal(); return; }
    if (act === 'open-cart') { ui.modal = { type: 'CART' }; renderModal(); return; }
    if (act === 'open-notifs') { ui.modal = { type: 'NOTIFS' }; renderModal(); return; }
    if (act === 'open-login') { ui.showLoginGate = true; ui.modal = null; render(); return; }
    if (act === 'open-address') { ui.modal = { type: 'ADDRESS' }; renderModal(); return; }
    if (act === 'open-rating') { ui.modal = { type: 'RATING', id: el.dataset.id }; renderModal(); return; }
    if (act === 'open-dispute') { ui.pendingPhoto = null; ui.modal = { type: 'DISPUTE', id: el.dataset.id }; renderModal(); return; }
    if (act === 'open-masked-call') { ui.modal = { type: 'MASKED_CALL', id: el.dataset.id }; renderModal(); return; }
    if (act === 'open-add-menu') { ui.modal = { type: 'ADD_MENU', kitId: el.dataset.kit }; renderModal(); return; }
    if (act === 'k-seal') { ui.modal = { type: 'SEAL', id: el.dataset.id }; renderModal(); return; }
    if (act === 'set-serving') { ui.selectedServingSize = el.dataset.size; ui.modal = { type: 'MENU', id: el.dataset.kit }; renderModal(); return; }
    if (act === 'toggle-fav') {
      const id = el.dataset.id;
      const idx = data.favorites.indexOf(id);
      if (idx >= 0) { data.favorites.splice(idx, 1); showToast('Removed from Favorites'); }
      else { data.favorites.push(id); showToast('Saved to Favorites ♥', 'success'); }
      save(); renderModal(); return;
    }
    if (act === 'toggle-rating-tag') {
      const tg = el.dataset.tag;
      const idx = ui.ratingTagsSelected.indexOf(tg);
      if (idx >= 0) ui.ratingTagsSelected.splice(idx, 1);
      else ui.ratingTagsSelected.push(tg);
      renderModal(); return;
    }
    if (act === 'pick-payment') { ui.paymentMethod = el.dataset.pay; render(); return; }
    if (act === 'set-fulfillment') { ui.fulfillmentMode = el.dataset.mode; render(); return; }
    if (act === 'set-schedule') { ui.scheduleMode = el.dataset.mode; render(); return; }
    if (act === 'apply-promo') {
      const raw = String(document.getElementById('promo-input')?.value || '').trim().toUpperCase();
      ui.promoCode = raw;
      const p = PROMO_CODES[raw];
      if (!p) { showToast('Invalid promo code. Try PROGY50, FIRSTFREE, or ODISHA10.', 'error'); return; }
      if (cartSubtotal() < p.minSubtotal) { showToast(`Add ₹${p.minSubtotal - cartSubtotal()} more to use ${raw}.`, 'error'); return; }
      ui.appliedPromo = raw;
      showToast(`Promo ${raw} applied!`, 'success');
      render(); return;
    }
    if (act === 'remove-promo') { ui.appliedPromo = null; ui.promoCode = ''; render(); return; }
    if (act === 'add-to-cart') {
      const k = data.kitchens.find((x) => x.id === el.dataset.kit);
      const it = k?.menuItems.find((x) => x.id === el.dataset.item);
      if (!k || !it || it.available === false) return;
      const sz = SERVING_SIZES.find((s) => s.id === ui.selectedServingSize) || SERVING_SIZES[0];
      const price = Math.round(it.price * sz.mult);
      const optBase = document.getElementById('opt-' + it.id)?.value || (it.options || ['Regular'])[0];
      const opt = sz.id === 'Solo' ? optBase : `${optBase} • ${sz.id}`;
      if (ui.cart.length && ui.cart[0].kitchenId !== k.id) ui.cart = [];
      const found = ui.cart.find((c) => c.id === it.id && c.opt === opt);
      if (found) found.qty += 1;
      else ui.cart.push({ id: it.id, kitchenId: k.id, kitchenName: k.name, name: it.name, price, qty: 1, opt, isVeg: it.isVeg, trace: it.batchTrace });
      showToast(`Added ${it.name} (${sz.id})`, 'success');
      render(); return;
    }
    if (act === 'add-side') {
      const sd = SIDES_ADDONS.find((s) => s.id === el.dataset.side);
      if (!sd) return;
      const kId = ui.cart[0]?.kitchenId || activeKitchen().id;
      const kName = ui.cart[0]?.kitchenName || activeKitchen().name;
      const found = ui.cart.find((c) => c.id === sd.id);
      if (found) found.qty += 1;
      else ui.cart.push({ id: sd.id, kitchenId: kId, kitchenName: kName, name: sd.name, price: sd.price, qty: 1, opt: 'Side / Add-on', isVeg: sd.isVeg, trace: activeKitchen().menuItems[0]?.batchTrace || {} });
      showToast(`Added ${sd.name}`, 'success');
      render(); return;
    }
    if (act === 'add-combo') {
      const k = data.kitchens.find((x) => x.id === el.dataset.kit);
      const mainIt = k?.menuItems.find((x) => x.id === el.dataset.main);
      const sideId = document.getElementById('combo-side-sel')?.value || ui.comboSideId;
      const drinkId = document.getElementById('combo-drink-sel')?.value || ui.comboDrinkId;
      ui.comboSideId = sideId; ui.comboDrinkId = drinkId;
      const sd = SIDES_ADDONS.find((s) => s.id === sideId) || SIDES_ADDONS[0];
      const dr = SIDES_ADDONS.find((s) => s.id === drinkId) || SIDES_ADDONS[4];
      if (!k || !mainIt) return;
      const price = Math.max(99, mainIt.price + sd.price + dr.price - 35);
      if (ui.cart.length && ui.cart[0].kitchenId !== k.id) ui.cart = [];
      ui.cart.push({ id: `combo_${mainIt.id}_${sd.id}_${dr.id}`, kitchenId: k.id, kitchenName: k.name, name: `${mainIt.name} Combo`, price, qty: 1, opt: `+ ${sd.name} + ${dr.name} (Saved ₹35)`, isVeg: mainIt.isVeg, trace: mainIt.batchTrace });
      showToast('Combo added — Saved ₹35!', 'success');
      render(); return;
    }
    if (act === 'reorder') {
      const o = data.orders.find((x) => x.id === el.dataset.id);
      if (!o) return;
      ui.cart = o.items.map((it, idx) => ({ id: `re_${o.id}_${idx}`, kitchenId: o.kitchenId, kitchenName: o.kitchenName, name: it.name, price: it.price, qty: it.qty, opt: it.opt || 'Standard', isVeg: it.isVeg !== false, trace: o.batchTrace || {} }));
      ui.role = 'CUSTOMER'; ui.customerTab = 'BROWSE'; ui.modal = { type: 'CART' };
      showToast(`Loaded items from ${o.id} into cart`, 'success');
      render(); return;
    }
    if (act === 'cart-qty') {
      const idx = Number(el.dataset.idx);
      const d = Number(el.dataset.delta);
      ui.cart[idx].qty += d;
      if (ui.cart[idx].qty <= 0) ui.cart.splice(idx, 1);
      render(); return;
    }
    if (act === 'clear-cart') { ui.cart = []; ui.appliedPromo = null; render(); return; }
    if (act === 'place-order') {
      if (!ui.cart.length) return;
      const k = data.kitchens.find((x) => x.id === ui.cart[0].kitchenId) || activeKitchen();
      const addrId = document.getElementById('checkout-address')?.value || ui.selectedAddressId;
      ui.selectedAddressId = addrId;
      const addr = selectedAddress();
      const phone = document.getElementById('checkout-phone')?.value || S.get().phone || data.customerProfile.phone;
      const slot = ui.scheduleMode === 'SCHEDULED' ? (document.getElementById('checkout-slot')?.value || ui.scheduledSlot) : '';
      const disc = cartDiscount();
      const creditsUsed = ui.useCredits ? Math.min(data.loyaltyCredits, disc) : 0;
      const id = 'ORD-' + (8500 + Math.floor(Math.random() * 1400));
      const seal = 'NV-' + (1000 + Math.floor(Math.random() * 8999));
      const masked = '+91-80-6192-' + String(1000 + Math.floor(Math.random() * 8999));
      const order = {
        id, branchId: k.branchId || activeBranch()?.id, kitchenId: k.id, kitchenName: k.name,
        items: ui.cart.map((c) => ({ name: c.name, qty: c.qty, price: c.price, opt: c.opt, isVeg: c.isVeg })),
        subtotal: cartSubtotal(), packagingFee: cartPackagingFee(), deliveryFee: cartDeliveryFee(), discount: disc, gst: cartGst(), total: cartTotal(),
        orderType: slot ? 'SCHEDULED' : 'INSTANT', scheduledSlot: slot, fulfillmentMode: ui.fulfillmentMode,
        customerName: S.get().fullName || data.customerProfile.name, customerPhone: phone + ' (Masked)', maskedPhone: masked, paymentMethod: ui.paymentMethod,
        pickupAddress: k.pickupAddress, dropOffAddress: ui.fulfillmentMode === 'PICKUP' ? 'Self-Pickup at Kitchen Counter' : fmtAddr(addr),
        status: 'PLACED', sealVerified: false, tamperSealCode: seal, deliveryPartnerId: null, deliveryPartnerName: null,
        etaMinutes: k.eta + (k.busyMode ? (k.prepDelayMin || 15) : 0),
        handoffPhoto: null, chatLog: [{ sender: 'Kitchen', text: `Order received! Seal ${seal} reserved.`, time: nowStr() }],
        batchTrace: { ...(ui.cart[0].trace || {}), kitchenPrepTime: 'Queued • ' + nowStr(), sealLog: 'Reserved ' + seal },
        createdAt: 'Today, ' + nowStr(), rating: null, ratingTags: [], hasTrustBadge: false,
      };
      if (creditsUsed > 0) data.loyaltyCredits = Math.max(0, data.loyaltyCredits - creditsUsed);
      data.orders.unshift(order);
      pushNotif('KITCHEN', `New Order ${id}`, `₹${order.total} • ${ui.paymentMethod} • ${ui.fulfillmentMode}`, 'ORDER');
      pushNotif('CUSTOMER', `Order ${id} Placed`, `Tamper seal ${seal} reserved. Live map ready.`, 'ORDER');
      ui.cart = []; ui.appliedPromo = null; ui.useCredits = false; ui.modal = null; ui.trackedOrderId = id; ui.customerTab = 'TRACK_TRACE';
      save(); showToast(`Order ${id} placed via ${ui.paymentMethod}!`, 'success'); render(); return;
    }
    if (act === 'subscribe') {
      const tpl = DAILY_TEMPLATES.find((t) => t.id === el.dataset.id);
      const mealType = document.getElementById('sub-meal')?.value || 'Lunch';
      const duration = document.getElementById('sub-dur')?.value || '14-day';
      const slot = document.getElementById('sub-slot')?.value || '12:30 PM – 1:15 PM';
      const addr = selectedAddress();
      data.subscriptions.unshift({
        id: 'sub_' + Date.now(), planName: tpl.title, price: tpl.price, mealType, daysPerWeek: 5, durationLabel: duration,
        timeSlot: slot, kitchenId: tpl.kitchenId, kitchenName: tpl.kitchenName, deliveryAddress: fmtAddr(addr),
        status: 'Active', upcomingDates: ['Wed, 23 Dec', 'Thu, 24 Dec', 'Fri, 25 Dec', 'Sat, 26 Dec', 'Mon, 28 Dec'],
      });
      pushNotif('ALL', 'Daily Meal Subscribed', `${tpl.title} (${mealType} • ${duration})`, 'ORDER');
      save(); showToast('Subscribed to ' + tpl.title, 'success'); render(); return;
    }
    if (act === 'toggle-sub') {
      const s = data.subscriptions.find((x) => x.id === el.dataset.id);
      if (s) s.status = s.status === 'Active' ? 'Paused' : 'Active';
      save(); showToast('Subscription updated', 'success'); render(); return;
    }
    if (act === 'track-order') { ui.trackedOrderId = el.dataset.id; ui.customerTab = 'TRACK_TRACE'; render(); return; }
    if (act === 'select-kitchen') { if (!isVerifiedOwner()) return; data.activeKitchenId = el.dataset.id; ui.newKitchenMode = false; save(); render(); return; }
    if (act === 'toggle-new-kitchen') { if (!isVerifiedOwner()) return; ui.newKitchenMode = !ui.newKitchenMode; render(); return; }
    if (act === 'toggle-busy-mode') {
      const k = data.kitchens.find((x) => x.id === el.dataset.id);
      if (k) { k.busyMode = el.checked; k.prepDelayMin = el.checked ? 15 : 0; save(); showToast(el.checked ? 'Busy Mode ON (+15 min prep delay)' : 'Busy Mode OFF', 'info'); render(); }
      return;
    }
    if (act === 'toggle-item-stock') {
      const k = data.kitchens.find((x) => x.id === el.dataset.kit);
      const it = k?.menuItems.find((x) => x.id === el.dataset.item);
      if (it) { it.available = el.checked; save(); showToast(el.checked ? `${it.name} is back in stock` : `${it.name} paused (Out of Stock)`, 'info'); render(); }
      return;
    }
    if (act === 'toggle-special') {
      const k = data.kitchens.find((x) => x.id === el.dataset.kit);
      const it = k?.menuItems.find((x) => x.id === el.dataset.item);
      if (it) { it.dailySpecial = !it.dailySpecial; save(); showToast(it.dailySpecial ? 'Marked ★ Daily Special' : 'Removed Special badge', 'success'); render(); }
      return;
    }
    if (act === 'refresh-today') {
      const k = data.kitchens.find((x) => x.id === el.dataset.kit);
      const it = k?.menuItems.find((x) => x.id === el.dataset.item);
      if (it) { it.available = true; it.batchTrace = { ...(it.batchTrace || {}), kitchenPrepTime: 'Fresh • ' + nowStr() }; save(); showToast(`${it.name} refreshed for Today!`, 'success'); render(); }
      return;
    }
    if (act === 'delete-menu') {
      const k = data.kitchens.find((x) => x.id === el.dataset.kit);
      if (k) { k.menuItems = k.menuItems.filter((x) => x.id !== el.dataset.item); save(); showToast('Dish deleted', 'info'); render(); }
      return;
    }
    if (act === 'toggle-branch-active') {
      const b = data.branches.find((x) => x.id === el.dataset.id);
      if (b) { b.active = !b.active; save(); showToast(`${b.name} ${b.active ? 'activated' : 'paused'}`, 'success'); render(); }
      return;
    }
    if (act === 'delete-branch') {
      if (data.branches.length <= 1) { showToast('Keep at least one branch active.', 'error'); return; }
      data.branches = data.branches.filter((x) => x.id !== el.dataset.id);
      save(); showToast('Branch deleted', 'info'); render(); return;
    }
    if (act === 'select-partner') { if (!isVerifiedOwner()) return; data.activePartnerId = el.dataset.id; ui.newPartnerMode = false; save(); render(); return; }
    if (act === 'toggle-new-partner') { if (!isVerifiedOwner()) return; ui.newPartnerMode = !ui.newPartnerMode; render(); return; }
    if (act === 'k-advance') {
      const o = data.orders.find((x) => x.id === el.dataset.id);
      if (o) { o.status = el.dataset.next; pushNotif('CUSTOMER', `Order ${o.id}: ${o.status}`, 'Kitchen updated progress', 'ORDER'); save(); showToast(`Updated ${o.id}`, 'success'); render(); }
      return;
    }
    if (act === 'batch-ready') { pushNotif('DELIVERY', 'Daily Meal Batch Ready', 'Sealed tiffins ready for slot pickup.', 'DELIVERY'); save(); showToast('Daily Meal batch marked ready!', 'success'); render(); return; }
    if (act === 'accept-pickup') {
      const o = data.orders.find((x) => x.id === el.dataset.id);
      const p = activePartner();
      if (o) { o.deliveryPartnerId = p.id; o.deliveryPartnerName = p.fullName; ui.deliveryTab = 'ACTIVE_DELIVERY'; save(); showToast('Accepted pickup ' + o.id, 'success'); render(); }
      return;
    }
    if (act === 'confirm-pickup') {
      const o = data.orders.find((x) => x.id === el.dataset.id);
      if (o) { o.status = 'PICKED_UP'; o.sealVerified = true; o.batchTrace.sealLog = `Verified intact by ${activePartner().fullName} at ${nowStr()}`; pushNotif('CUSTOMER', 'Seal Verified & Picked Up', `${o.id} is on the way!`, 'DELIVERY'); save(); showToast('Tamper seal verified!', 'success'); render(); }
      return;
    }
    if (act === 'mark-delivered') {
      const o = data.orders.find((x) => x.id === el.dataset.id);
      const p = activePartner();
      if (o) { o.status = 'DELIVERED'; o.etaMinutes = 0; p.completedDeliveries += 1; p.earnings += 45; p.onTimeStreak += 1; pushNotif('CUSTOMER', `Order ${o.id} Delivered`, 'Rate quality to earn ₹15 loyalty credits!', 'DELIVERY'); save(); showToast('Delivered! +₹45 earned', 'success'); render(); }
      return;
    }
    if (act === 'resolve-dispute') {
      const d = data.disputes.find((x) => x.id === el.dataset.id);
      const approve = el.dataset.approve === '1';
      if (d) {
        d.status = approve ? 'VERIFIED_BREACH' : 'REJECTED';
        d.resolutionNote = approve ? `Verified breach. 50% penalty (₹${d.penaltyAmount}) deducted from kitchen ledger.` : 'Fair Refund Rule applied — claim rejected.';
        pushNotif('ALL', approve ? '50% Kitchen Penalty Logged' : 'Cashback Rejected', d.resolutionNote, approve ? 'PENALTY' : 'DISPUTE');
        save(); showToast(approve ? '50% penalty approved' : 'Claim rejected', approve ? 'success' : 'info'); render();
      }
      return;
    }
    if (act === 'copy') { navigator.clipboard?.writeText(el.dataset.text).catch(() => {}); showToast('Copied!', 'success'); return; }
    if (act === 'mark-all-read') { data.notifications.forEach((n) => { n.read = true; }); save(); render(); return; }
    if (act === 'reset-demo') {
      localStorage.removeItem(STORAGE_KEY);
      data = createInitialState();
      ui.cart = []; ui.appliedPromo = null; ui.role = 'CUSTOMER'; ui.customerTab = 'BROWSE'; ui.trackedOrderId = data.orders[0]?.id; ui.modal = null;
      save(); showToast('Demo data reset', 'info'); render();
    }
  });

  document.addEventListener('change', (e) => {
    if (e.target.id === 'track-select') { ui.trackedOrderId = e.target.value; render(); }
    if (e.target.id === 'toggle-credits') { ui.useCredits = e.target.checked; render(); }
    if (e.target.id === 'drawer-branch-select') { S.update({ activeBranchId: e.target.value }); render(); }
    if (e.target.id === 'checkout-slot') { ui.scheduledSlot = e.target.value; }
    if (e.target.classList?.contains('owner-order-status')) {
      const o = data.orders.find((x) => x.id === e.target.dataset.orderId);
      if (o) { o.status = e.target.value; save(); showToast(`Order ${o.id} → ${o.status}`, 'success'); render(); }
    }
    if (e.target.classList?.contains('auth-doc-input')) {
      const key = e.target.dataset.docKey;
      const f = e.target.files?.[0];
      if (!f || (key !== 'fssaiDoc' && key !== 'idDoc')) return;
      const err = validateUploadFile(f);
      if (err) {
        ui.auth.errors = { ...ui.auth.errors, [key]: err };
        e.target.value = '';
        render(); return;
      }
      if (ui.auth[key]?.previewUrl) URL.revokeObjectURL(ui.auth[key].previewUrl);
      ui.auth[key] = {
        name: f.name,
        type: f.type,
        size: f.size,
        previewUrl: f.type.startsWith('image/') ? URL.createObjectURL(f) : '',
      };
      ui.auth.errors = { ...ui.auth.errors, [key]: '' };
      showToast(`${f.name} attached`, 'success');
      render();
    }
    if (e.target.id === 'job-proof-file') {
      const f = e.target.files?.[0];
      const proofRole = e.target.dataset.proofRole || ui.role;
      const err = validateUploadFile(f);
      if (err) { showToast(err, 'error'); e.target.value = ''; return; }
      const reader = new FileReader();
      reader.onload = () => {
        if (proofRole === 'KITCHEN') {
          ui.kitchenFssaiPhoto = reader.result;
          const k = activeKitchen();
          if (k) k.fssaiCertUrl = reader.result;
        } else {
          ui.deliveryIdPhoto = reader.result;
          const p = activePartner();
          if (p) p.idProofUrl = reader.result;
        }
        save();
        showToast(L().jobProofAttached + '!', 'success');
        render();
      };
      reader.readAsDataURL(f);
    }
    if (e.target.id === 'job-fssai-file' || e.target.id === 'job-contract-file') {
      const f = e.target.files?.[0];
      if (!f) return;
      const err = validateUploadFile(f);
      if (err) { showToast(err, 'error'); e.target.value = ''; return; }
      if (!f.type.startsWith('image/')) { showToast('Please upload a PNG, JPG, or WEBP photo.', 'error'); e.target.value = ''; return; }
      const reader = new FileReader();
      reader.onload = () => {
        if (e.target.id === 'job-fssai-file') {
          ui.jobFssaiPhoto = reader.result;
          showToast('FSSAI code photo attached!', 'success');
        } else {
          ui.jobContractPhoto = reader.result;
          showToast('Contract paper photo attached!', 'success');
        }
        render();
      };
      reader.readAsDataURL(f);
      return;
    }
    if (e.target.id === 'owner-logo-file') {
      const f = e.target.files?.[0];
      if (!f) return;
      const err = validateUploadFile(f);
      if (err) { showToast(err, 'error'); e.target.value = ''; return; }
      if (!f.type.startsWith('image/')) { showToast('Please upload a PNG, JPG, or WEBP logo image.', 'error'); e.target.value = ''; return; }
      compressLogoToDataUrl(f, 192, 0.78).then((dataUrl) => {
        ui.pendingLogoDataUrl = dataUrl;
        ui.resetLogoRequested = false;
        showToast('New logo ready (compressed for live sync)! Click Save to apply.', 'success');
        render();
      }).catch(() => {
        showToast('Could not process logo image.', 'error');
      });
      return;
    }
    if (e.target.id === 'hub-post-banner') {
      const f = e.target.files?.[0];
      if (f) {
        const err = validateUploadFile(f);
        if (err) { showToast(err, 'error'); e.target.value = ''; return; }
        const reader = new FileReader();
        reader.onload = () => { ui.hubPostBanner = reader.result; showToast('Banner photo ready!', 'success'); render(); };
        reader.readAsDataURL(f);
      }
      return;
    }
    if (e.target.id === 'kitchen-fssai-file') {
      const f = e.target.files?.[0];
      if (f) {
        const err = validateUploadFile(f);
        if (err) { showToast(err, 'error'); e.target.value = ''; return; }
        const reader = new FileReader();
        reader.onload = () => { ui.kitchenFssaiPhoto = reader.result; showToast(L().jobProofAttached + '!', 'success'); render(); };
        reader.readAsDataURL(f);
      }
    }
    if (e.target.classList?.contains('handoff-file')) {
      const f = e.target.files?.[0];
      const o = data.orders.find((x) => x.id === e.target.dataset.orderId);
      if (f && o) {
        const reader = new FileReader();
        reader.onload = () => { o.handoffPhoto = reader.result; save(); showToast('Handoff photo proof saved!', 'success'); render(); };
        reader.readAsDataURL(f);
      }
    }
  });

  document.addEventListener('submit', (e) => {
    e.preventDefault();
    const f = e.target;
    const fd = new FormData(f);
    if (f.id === 'drawer-account-form') {
      const fullName = String(fd.get('fullName') || '').trim();
      const email = String(fd.get('email') || '').trim();
      const countryCode = String(fd.get('countryCode') || '+91');
      const phone = String(fd.get('phone') || '').replace(/\D/g, '');
      const errs = {};
      if (fullName.length < 2) errs.fullName = 'Please enter your full name.';
      if (!S.validateEmail(email)) errs.email = 'Please enter a valid email address.';
      if (!S.validatePhone10(phone)) errs.phone = 'Enter exactly 10 digits for your phone number.';
      if (Object.keys(errs).length) {
        ui.drawerErrors = errs;
        showToast('Please fix the highlighted fields.', 'error');
        renderSettingsDrawer(); return;
      }
      ui.drawerErrors = {};
      S.update({ fullName, email, countryCode, phone });
      data.customerProfile.name = fullName;
      data.customerProfile.email = email;
      data.customerProfile.phone = `${countryCode} ${phone}`;
      save();
      showToast('Account & contact details updated!', 'success');
      render();
    } else if (f.id === 'order-chat-form') {
      const o = data.orders.find((x) => x.id === f.dataset.id);
      const txt = String(fd.get('msg') || '').trim();
      if (o && txt) {
        if (!Array.isArray(o.chatLog)) o.chatLog = [];
        o.chatLog.push({ sender: ui.role, text: txt, time: nowStr() });
        save(); showToast('Masked message sent', 'success'); renderModal();
      }
    } else if (f.id === 'add-menu-form') {
      const k = data.kitchens.find((x) => x.id === f.dataset.kit);
      if (k) {
        k.menuItems.unshift({
          id: 'm_' + Date.now(), name: String(fd.get('name')).trim(), desc: String(fd.get('desc') || 'Prepared fresh daily.').trim(),
          price: Number(fd.get('price') || 120), isVeg: fd.get('isVeg') === '1', isVegan: Boolean(fd.get('isVegan')), isJain: Boolean(fd.get('isJain')),
          dailySpecial: Boolean(fd.get('dailySpecial')), available: true, prepMin: 20, stockCount: 20, category: String(fd.get('category') || 'Daily Special'),
          options: ['Regular', 'Mild Spice', 'Extra Masala'],
          batchTrace: { kitchenPrepTime: 'Fresh • ' + nowStr(), chefName: k.ownerName, sourcedFrom: 'Daily Market Lot', tempCheck: '72°C (Ready)', fssaiBatchId: 'NV-D-' + Math.floor(Math.random() * 999), sealLog: 'Ready' },
        });
        ui.modal = null; save(); showToast('New daily dish added!', 'success'); render();
      }
    } else if (f.id === 'add-branch-form') {
      data.branches.push({
        id: 'br_' + Date.now(), name: String(fd.get('name')).trim(), code: String(fd.get('code')).trim().toUpperCase(),
        area: String(fd.get('area')).trim(), city: String(fd.get('city')).trim(), pinCode: String(fd.get('pinCode')).trim(),
        phone: '98000-00000', manager: String(fd.get('manager') || 'Branch Lead').trim(), openHours: '8:00 AM – 10:30 PM', active: true,
      });
      save(); showToast('New branch added!', 'success'); render();
    } else if (f.id === 'owner-config-form') {
      const rawLogoUrl = String(fd.get('logoUrl') || '').trim();
      if (rawLogoUrl && !/^https:\/\//i.test(rawLogoUrl)) {
        showToast('Logo URL must start with https://', 'error');
        return;
      }
      const rawUpi = String(fd.get('merchantUpiId') || '').trim();
      if (rawUpi && !/^[a-zA-Z0-9._-]+@[a-zA-Z0-9._-]+$/.test(rawUpi)) {
        showToast('Enter a valid UPI ID (e.g., business@okaxis) or leave blank.', 'error');
        return;
      }
      const nextLogoDataUrl = ui.resetLogoRequested
        ? ''
        : (ui.pendingLogoDataUrl || data.appConfig.logoDataUrl || '');
      data.appConfig = {
        ...data.appConfig,
        brandName: String(fd.get('brandName') || 'Progy').trim(),
        logoUrl: ui.resetLogoRequested ? '' : rawLogoUrl,
        logoDataUrl: nextLogoDataUrl,
        merchantUpiId: rawUpi,
        merchantPayeeName: String(fd.get('merchantPayeeName') || '').trim(),
        upiEnabled: fd.get('upiEnabled') === 'on',
        cardEnabled: fd.get('cardEnabled') === 'on',
        codEnabled: fd.get('codEnabled') === 'on',
        paymentGatewayNote: String(fd.get('paymentGatewayNote') || '').trim(),
        deliveryFee: Number(fd.get('deliveryFee') || 29),
        packagingFee: Number(fd.get('packagingFee') || 10),
        freeDeliveryThreshold: Number(fd.get('freeDeliveryThreshold') || 499),
        gstPercent: Number(fd.get('gstPercent') || 5),
        onDemandMaxKm: Number(fd.get('onDemandMaxKm') || 3.5),
        supportPhone: String(fd.get('supportPhone') || data.appConfig.supportPhone || '').trim(),
        announcementBanner: String(fd.get('announcementBanner') || '').trim(),
        refundPolicyText: String(fd.get('refundPolicyText') || REFUND_RULE).trim(),
      };
      ui.pendingLogoDataUrl = null;
      ui.resetLogoRequested = false;
      save(); render();
      saveCloudAppConfig(data.appConfig).then((res) => {
        if (res.ok) {
          showToast('Saved & synced live to all open sites!', 'success');
        } else {
          showToast(`Saved locally only — ${res.reason}`, 'error');
        }
        render();
      });
    } else if (f.id === 'addr-form') {
      const addr = { id: 'addr_' + Date.now(), label: fd.get('label') || 'Saved Address', street: fd.get('street'), landmark: fd.get('landmark'), area: fd.get('area'), pinCode: fd.get('pinCode') };
      data.addresses.push(addr); ui.selectedAddressId = addr.id; ui.modal = null; save(); showToast('Address saved', 'success'); render();
    } else if (f.id === 'rating-form') {
      const o = data.orders.find((x) => x.id === f.dataset.id);
      if (o) {
        o.rating = { food: Number(fd.get('food')), seal: Number(fd.get('seal')), speed: Number(fd.get('speed')) };
        o.ratingTags = [...ui.ratingTagsSelected];
        o.hasTrustBadge = true;
        data.loyaltyCredits += 15;
      }
      ui.modal = null; save(); showToast('Trust Badge unlocked! +₹15 loyalty credits added!', 'success'); render();
    } else if (f.id === 'dispute-form') {
      const o = data.orders.find((x) => x.id === f.dataset.id);
      if (o) {
        const dsp = { id: 'DSP-' + (100 + Math.floor(Math.random() * 899)), orderId: o.id, kitchenId: o.kitchenId, reason: fd.get('reason'), photoUrl: ui.pendingPhoto || null, unconsumedConfirmed: true, status: 'PENDING', penaltyAmount: Math.round(o.total * 0.5), resolutionNote: '' };
        data.disputes.unshift(dsp);
        pushNotif('OWNER', `Dispute Claim: ${o.id}`, `Inspect photo proof for ₹${dsp.penaltyAmount} (50%) penalty review.`, 'DISPUTE');
      }
      ui.pendingPhoto = null; ui.modal = null; save(); showToast('Refund claim submitted for Owner review', 'success'); render();
    } else if (f.id === 'seal-form') {
      const o = data.orders.find((x) => x.id === f.dataset.id);
      if (o) {
        o.status = 'READY_FOR_PICKUP'; o.tamperSealCode = fd.get('seal') || o.tamperSealCode;
        o.batchTrace.fssaiBatchId = fd.get('batch') || o.batchTrace.fssaiBatchId;
        o.batchTrace.tempCheck = fd.get('temp') || '74°C (Passed)';
        o.batchTrace.sealLog = `Sealed ${o.tamperSealCode} at ${nowStr()}`;
        pushNotif('DELIVERY', `Pickup Ready: ${o.id}`, `Seal ${o.tamperSealCode} locked & temp passed.`, 'DELIVERY');
      }
      ui.modal = null; save(); showToast('Sealed & ready for pickup!', 'success'); render();
    } else if (f.id === 'kitchen-contract-form') {
      const exId = f.dataset.existing;
      const existingKitchen = exId ? data.kitchens.find((x) => x.id === exId) : null;
      if (!ui.kitchenFssaiPhoto && !existingKitchen?.fssaiCertUrl) {
        showToast(L().jobProofMissing, 'error');
        return;
      }
      const bankDetails = {
        holder: String(fd.get('bankHolder') || '').trim(),
        account: String(fd.get('bankAccount') || '').trim(),
        ifsc: String(fd.get('bankIfsc') || '').trim(),
      };
      if (exId) {
        const k = data.kitchens.find((x) => x.id === exId);
        if (k) {
          k.contractSigned = true; k.onboarded = true; k.signedAt = dateStr();
          k.signature = fd.get('signature'); k.hygieneId = fd.get('hygiene') || k.hygieneId;
          k.pickupAddress = fd.get('address') || k.pickupAddress;
          k.bankDetails = bankDetails;
          if (ui.kitchenFssaiPhoto) k.fssaiCertUrl = ui.kitchenFssaiPhoto;
        }
      } else {
        const nk = { id: 'kit_' + Date.now(), branchId: activeBranch()?.id, name: fd.get('name'), ownerName: fd.get('owner'), phoneOrId: fd.get('phone'), hygieneId: fd.get('hygiene'), pickupAddress: fd.get('address'), specialty: fd.get('specialty'), bankDetails, fssaiCertUrl: ui.kitchenFssaiPhoto || null, rating: 4.7, ratingCount: 1, eta: 26, busyMode: false, prepDelayMin: 0, onboarded: true, contractSigned: true, signedAt: dateStr(), signature: fd.get('signature'), img: './assets/tiffin.jpg', tags: ['Daily Tiffin'], menuItems: [{ id: 'm_' + Date.now(), name: fd.get('name') + ' Signature Thali', desc: 'Batch-traced fresh meal.', price: 160, isVeg: true, isVegan: false, isJain: true, available: true, prepMin: 20, stockCount: 20, category: 'Daily Tiffin', options: ['Standard', 'No Onion/Garlic'], batchTrace: { kitchenPrepTime: nowStr(), chefName: fd.get('owner'), sourcedFrom: 'Local Mandi Lot', tempCheck: '70°C (Passed)', fssaiBatchId: 'NV-NEW-01', sealLog: 'Contract verified' } }] };
        data.kitchens.unshift(nk); data.activeKitchenId = nk.id;
      }
      ui.kitchenFssaiPhoto = null;
      ui.newKitchenMode = false; ui.kitchenTab = 'ACTIVE_ORDERS'; save(); showToast('Kitchen KYC, Bank & Contract Verified!', 'success'); render();
    } else if (f.id === 'delivery-contract-form') {
      if (!ui.deliveryIdPhoto) {
        showToast(L().jobProofMissing, 'error');
        return;
      }
      const np = { id: 'dp_' + Date.now(), fullName: fd.get('fullName'), phoneOrId: fd.get('phone'), vehicleType: fd.get('vehicle'), licenseOrId: fd.get('license'), serviceArea: fd.get('area'), idProofUrl: ui.deliveryIdPhoto, onboarded: true, contractSigned: true, signedAt: dateStr(), signature: fd.get('signature'), completedDeliveries: 0, earnings: 0, onTimeStreak: 0 };
      data.deliveryPartners.unshift(np); data.activePartnerId = np.id;
      ui.deliveryIdPhoto = null;
      ui.newPartnerMode = false; ui.deliveryTab = 'PICKUPS'; save(); showToast('Partner Contract Verified!', 'success'); render();
    } else if (f.id === 'auth-main-form') {
      // Step 1: Validate Email & Password (plus Sign-Up fields), silently check private Owner login, then send Email OTP.
      const a = ui.auth;
      const mode = a.mode;
      const email = String(fd.get('email') || a.email || '').trim().toLowerCase();
      const password = String(fd.get('password') || '');
      const confirmPassword = String(fd.get('confirmPassword') || '');
      const clearPwInputs = () => {
        const p1 = document.getElementById('auth-password');
        const p2 = document.getElementById('auth-confirm-password');
        if (p1) { p1.value = ''; p1.type = 'password'; }
        if (p2) { p2.value = ''; p2.type = 'password'; }
        a.showPassword = false;
        a.showConfirmPassword = false;
      };
      const errs = {};

      if (!S.validateEmail(email)) errs.email = 'Please enter a valid email address.';
      if (mode === 'LOGIN') {
        if (!password) errs.password = 'Enter your password.';
      } else if (mode === 'SIGNUP') {
        const pwCheck = evaluatePasswordStrength(password);
        if (!pwCheck.valid) errs.password = 'Use 8+ chars including uppercase, lowercase, a digit, and a symbol.';
        if (password !== confirmPassword) errs.confirmPassword = 'Passwords do not match.';
        const phone = String(fd.get('phone') || '').replace(/\D/g, '');
        if (!S.validatePhone10(phone)) errs.phone = 'Enter exactly 10 digits for the phone number.';
        a.phone = phone;
        if (a.role === 'CUSTOMER') {
          const fullName = String(fd.get('fullName') || '').trim();
          a.fullName = fullName;
          if (fullName.length < 2) errs.fullName = 'Enter your full name.';
        } else if (a.role === 'KITCHEN') {
          const businessName = String(fd.get('businessName') || '').trim();
          const ownerName = String(fd.get('ownerName') || '').trim();
          const fssaiNumber = String(fd.get('fssaiNumber') || '').replace(/\D/g, '');
          Object.assign(a, { businessName, ownerName, fssaiNumber });
          if (businessName.length < 2) errs.businessName = 'Enter kitchen/business name.';
          if (ownerName.length < 2) errs.ownerName = 'Enter owner name.';
          if (!/^\d{14}$/.test(fssaiNumber)) errs.fssaiNumber = 'FSSAI license number must be exactly 14 digits.';
          if (!a.fssaiDoc) errs.fssaiDoc = 'Upload your FSSAI license photo or PDF.';
        } else if (a.role === 'DELIVERY') {
          const fullName = String(fd.get('fullName') || '').trim();
          const vehicleType = String(fd.get('vehicleType') || 'Bike');
          const vehicleNumber = String(fd.get('vehicleNumber') || '').trim().toUpperCase();
          Object.assign(a, { fullName, vehicleType, vehicleNumber });
          if (fullName.length < 2) errs.fullName = 'Enter your full name.';
          if (vehicleNumber.length < 4) errs.vehicleNumber = 'Enter a valid vehicle registration number.';
          if (!a.idDoc) errs.idDoc = 'Upload your Identity / Driving License photo or PDF.';
        }
      }

      a.email = email;
      if (Object.keys(errs).length) {
        a.errors = errs;
        a.notice = { kind: 'error', text: 'Please fix the highlighted fields above.' };
        render(); return;
      }

      a.errors = {};
      a.notice = null;

      const proceedToEmailOtp = () => {
        a.otpSending = true;
        render();
        AuthService.sendEmailOtp(email)
          .then((res) => {
            a.otpSending = false;
            a.otpSent = true;
            a.otpToken = res.token || '';
            a.otpInput = '';
            a.step = 2;
            a.notice = { kind: 'success', text: `6-digit OTP sent to ${email}. Enter it below to finish.` };
            startOtpCooldown(res.resendAfterSec || 60);
            render();
          })
          .catch((err) => {
            a.otpSending = false;
            a.notice = { kind: 'error', text: err.message || 'Could not send OTP to your email right now.' };
            render();
          });
      };

      if (mode === 'LOGIN') {
        a.submitting = true;
        a.showResendVerify = false;
        render();
        AuthService.tryOwnerLogin(email, password).then((ownerRes) => {
          if (ownerRes.matched) {
            a.submitting = false;
            ui.ownerToken = ownerRes.data.token;
            data.ownerProfile.email = ownerRes.data.email;
            ui.authSession = { role: 'OWNER', email: ownerRes.data.email, name: ownerRes.data.name || 'Owner', verificationStatus: 'Verified' };
            ui.role = 'OWNER';
            ui.showLoginGate = false;
            a._pendingPassword = '';
            clearPwInputs();
            showToast('Signed in successfully!', 'success');
            render();
            return;
          }
          if (ownerRes.rateLimited) {
            a.submitting = false;
            a._pendingPassword = '';
            a.notice = { kind: 'error', text: 'Too many sign-in attempts. Please wait 15 minutes.' };
            clearPwInputs();
            render();
            return;
          }
          if (AuthService.isFirebaseActive()) {
            AuthService.fbSignIn(email, password)
              .then(({ user, verified }) => {
                a.submitting = false;
                clearPwInputs();
                if (!verified) {
                  a.showResendVerify = true;
                  a.notice = { kind: 'error', text: `Please verify ${email} by clicking the link we sent to your inbox before signing in.` };
                  render();
                  return;
                }
                const isPermOwner = isPermanentOwnerEmail(user.email || email);
                const teamRec = findTeamMemberByEmail(user.email || email);
                if (!isPermOwner && teamRec?.kicked) {
                  a.notice = { kind: 'error', text: 'Your kitchen team access has been removed by an administrator.' };
                  render();
                  return;
                }
                const safeRole = isPermOwner
                  ? 'OWNER'
                  : teamRec?.adminLevel === 'ADMIN'
                    ? 'KITCHEN'
                    : (a.role === 'OWNER' ? 'CUSTOMER' : a.role);
                const session = {
                  role: safeRole,
                  uid: user.uid,
                  email: user.email || email,
                  name: isPermOwner ? 'Progy Owner' : (user.displayName || S.get().fullName || email.split('@')[0]),
                  verificationStatus: safeRole === 'CUSTOMER' || isPermOwner ? 'Verified' : 'Pending Verification',
                };
                if (isPermOwner) {
                  data.ownerProfile.email = session.email;
                  data.ownerProfile.name = session.name;
                }
                saveAuthSession(session);
                ui.authSession = session;
                ui.role = session.role;
                ui.showLoginGate = false;
                ui.auth = createFreshAuthState();
                S.update({ fullName: session.name, email: session.email });
                showToast(isPermOwner ? 'Welcome back, Permanent Owner!' : 'Signed in successfully!', 'success');
                render();
              })
              .catch((err) => {
                a.submitting = false;
                clearPwInputs();
                a.notice = { kind: 'error', text: err.message || 'Sign in failed.' };
                render();
              });
            return;
          }
          a.submitting = false;
          a._pendingPassword = password; // Hold strictly in JS memory for Step 2 verification.
          clearPwInputs();
          proceedToEmailOtp();
        });
        return;
      }

      if (AuthService.isFirebaseActive()) {
        a.submitting = true;
        a.showResendVerify = false;
        render();
        if (mode === 'FORGOT') {
          AuthService.fbSendReset(email)
            .then(() => {
              a.submitting = false;
              const sender = window.PROGY_FIREBASE_CONFIG?.authDomain ? `noreply@${window.PROGY_FIREBASE_CONFIG.authDomain}` : 'Firebase';
              a.notice = { kind: 'success', text: `If an account exists for ${email}, a reset link was sent from ${sender}. Check Inbox & Spam/Promotions (or Create Account first).` };
              render();
            })
            .catch((err) => {
              a.submitting = false;
              a.notice = { kind: 'error', text: err.message || 'Could not send reset email.' };
              render();
            });
          return;
        }
        const displayName = a.role === 'KITCHEN' ? a.businessName : a.fullName;
        AuthService.fbSignUp(email, password, displayName)
          .then(() => {
            a.submitting = false;
            clearPwInputs();
            a.mode = 'LOGIN';
            a.showResendVerify = true;
            a.notice = { kind: 'success', text: `Account created! Click the verification link sent to ${email}, then sign in.` };
            showToast('Verification email sent!', 'success');
            render();
          })
          .catch((err) => {
            a.submitting = false;
            clearPwInputs();
            a.notice = { kind: 'error', text: err.message || 'Could not create account.' };
            render();
          });
        return;
      }

      if (mode === 'SIGNUP') {
        a._pendingPassword = password;
        clearPwInputs();
      }
      proceedToEmailOtp();
    } else if (f.id === 'auth-otp-step-form') {
      // Step 2: Verify the 6-digit email OTP, then complete login / signup / password reset.
      const a = ui.auth;
      const mode = a.mode;
      const email = a.email;
      const otp = String(fd.get('otp') || a.otpInput || '').replace(/\D/g, '');
      const errs = {};
      if (!/^\d{6}$/.test(otp)) errs.otp = 'Enter the 6-digit numeric OTP sent to your email.';
      let finalPassword = a._pendingPassword || '';
      if (mode === 'FORGOT') {
        const np = String(fd.get('password') || '');
        const cp = String(fd.get('confirmPassword') || '');
        const pwCheck = evaluatePasswordStrength(np);
        if (!pwCheck.valid) errs.password = 'Use 8+ chars including uppercase, lowercase, a digit, and a symbol.';
        if (np !== cp) errs.confirmPassword = 'Passwords do not match.';
        finalPassword = np;
      }
      if (!a.otpToken) errs.otp = 'Please tap Resend OTP to receive a fresh code.';
      if (Object.keys(errs).length) {
        a.errors = errs;
        render(); return;
      }

      a.errors = {};
      a.otpVerifying = true;
      a.notice = null;
      render();

      AuthService.verifyEmailOtp(email, otp, a.otpToken)
        .then(() => {
          a.otpVerifying = false;
          a.otpVerified = true;
          a.submitting = true;
          render();
          const endpoint = mode === 'SIGNUP' ? '/api/auth/register' : mode === 'FORGOT' ? '/api/auth/reset-password' : '/api/auth/login';
          const payload = {
            role: a.role,
            email,
            otpToken: a.otpToken,
            password: finalPassword,
            ...(mode === 'SIGNUP' ? {
              phone: a.phone,
              fullName: a.role === 'KITCHEN' ? a.ownerName : a.fullName,
              businessName: a.role === 'KITCHEN' ? a.businessName : undefined,
              fssaiNumber: a.role === 'KITCHEN' ? a.fssaiNumber : undefined,
              vehicleType: a.role === 'DELIVERY' ? a.vehicleType : undefined,
              vehicleNumber: a.role === 'DELIVERY' ? a.vehicleNumber : undefined,
              verificationStatus: a.role === 'CUSTOMER' ? 'Verified' : 'Pending Verification',
              documentMeta: a.role === 'KITCHEN' ? (a.fssaiDoc ? { name: a.fssaiDoc.name, type: a.fssaiDoc.type, size: a.fssaiDoc.size } : null)
                : a.role === 'DELIVERY' ? (a.idDoc ? { name: a.idDoc.name, type: a.idDoc.type, size: a.idDoc.size } : null)
                  : null,
            } : {}),
          };
          return AuthService.submitAuth(endpoint, payload);
        })
        .then((res) => {
          a.submitting = false;
          a._pendingPassword = '';
          if (mode === 'FORGOT') {
            ui.auth = createFreshAuthState();
            ui.auth.notice = { kind: 'success', text: 'Password updated! Sign in with your new password.' };
            render(); return;
          }
          const safeRole = res.role === 'OWNER' ? 'CUSTOMER' : (res.role || a.role);
          const session = {
            role: safeRole,
            email,
            name: res.name || (safeRole === 'KITCHEN' ? a.businessName : a.fullName),
            verificationStatus: res.verificationStatus || (safeRole === 'CUSTOMER' ? 'Verified' : 'Pending Verification'),
          };
          saveAuthSession(session);
          ui.authSession = session;
          ui.role = session.role;
          ui.showLoginGate = false;
          ui.auth = createFreshAuthState();
          S.update({ fullName: session.name || S.get().fullName, email, phone: a.phone || S.get().phone });
          showToast(session.verificationStatus === 'Pending Verification' ? 'Submitted! Account is Pending Verification.' : 'Signed in successfully!', 'success');
          render();
        })
        .catch((err) => {
          a.otpVerifying = false;
          a.submitting = false;
          a.notice = { kind: 'error', text: err.message || 'Verification failed. Please try again.' };
          render();
        });
    } else if (f.id === 'settings-profile-form') {
      const name = String(fd.get('name') || '').trim();
      const brandName = String(fd.get('brandName') || '').trim();
      const email = String(fd.get('email') || '').trim().toLowerCase();
      const countryCode = String(fd.get('countryCode') || '+91');
      const phone = String(fd.get('phone') || '').replace(/\D/g, '');
      if (name.length < 2) { showToast('Enter your full name.', 'error'); return; }
      if (!S.validateEmail(email)) { showToast('Enter a valid email address.', 'error'); return; }
      if (!S.validatePhone10(phone)) { showToast('Enter a valid 10-digit phone number.', 'error'); return; }
      const target = (ui.role === 'OWNER' && isVerifiedOwner()) ? data.ownerProfile : data.customerProfile;
      target.name = name;
      target.brandName = brandName;
      target.email = email;
      target.phone = phone;
      S.update({ fullName: name, email, countryCode, phone });
      save(); showToast('Profile & settings saved!', 'success'); render();
    } else if (f.id === 'settings-change-pw-form') {
      const currentPassword = String(fd.get('currentPassword') || '');
      const newPassword = String(fd.get('newPassword') || '');
      const confirmPassword = String(fd.get('confirmPassword') || '');
      if (!currentPassword) { ui.pwChangeNotice = { kind: 'error', text: 'Enter your current password.' }; render(); return; }
      if (!evaluatePasswordStrength(newPassword).valid) { ui.pwChangeNotice = { kind: 'error', text: 'New password needs 8+ chars with upper, lower, digit, and symbol.' }; render(); return; }
      if (newPassword !== confirmPassword) { ui.pwChangeNotice = { kind: 'error', text: 'New passwords do not match.' }; render(); return; }
      const email = S.get().email || ui.authSession?.email || '';
      ui.pwChangeNotice = { kind: 'info', text: 'Updating password...' };
      render();
      const fbUser = AuthService.getFirebaseAuth()?.currentUser;
      const pwPromise = fbUser
        ? AuthService.fbChangePassword(currentPassword, newPassword)
        : AuthService.submitAuth('/api/auth/change-password', { email, currentPassword, newPassword });
      pwPromise
        .then(() => {
          ui.pwChangeNotice = { kind: 'success', text: 'Password updated successfully!' };
          showToast('Password updated!', 'success');
          render();
        })
        .catch((err) => {
          ui.pwChangeNotice = { kind: 'error', text: err.message || 'Could not update password. Use Forgot Password reset below.' };
          render();
        });
    } else if (f.id === 'settings-reset-pw-form') {
      const email = String(fd.get('email') || ui.pwResetEmail || '').trim().toLowerCase();
      if (AuthService.isFirebaseActive()) {
        if (!S.validateEmail(email)) {
          ui.pwResetNotice = { kind: 'error', text: 'Enter a valid email address.' };
          render(); return;
        }
        ui.pwResetEmail = email;
        ui.pwResetOtpSending = true;
        ui.pwResetNotice = null;
        render();
        AuthService.fbSendReset(email)
          .then(() => {
            ui.pwResetOtpSending = false;
            const sender = window.PROGY_FIREBASE_CONFIG?.authDomain ? `noreply@${window.PROGY_FIREBASE_CONFIG.authDomain}` : 'Firebase';
            ui.pwResetNotice = { kind: 'success', text: `If an account exists for ${email}, a reset link was sent from ${sender}. Check Inbox & Spam/Promotions.` };
            showToast('Reset request sent!', 'success');
            render();
          })
          .catch((err) => {
            ui.pwResetOtpSending = false;
            ui.pwResetNotice = { kind: 'error', text: err.message || 'Failed to send reset link.' };
            render();
          });
        return;
      }
      const otp = String(fd.get('otp') || '').replace(/\D/g, '');
      const newPassword = String(fd.get('newPassword') || '');
      const confirmPassword = String(fd.get('confirmPassword') || '');
      if (!/^\d{6}$/.test(otp)) { ui.pwResetNotice = { kind: 'error', text: 'Enter the 6-digit OTP sent to your email.' }; render(); return; }
      if (!evaluatePasswordStrength(newPassword).valid) { ui.pwResetNotice = { kind: 'error', text: 'Use 8+ chars with upper, lower, digit, and symbol.' }; render(); return; }
      if (newPassword !== confirmPassword) { ui.pwResetNotice = { kind: 'error', text: 'Passwords do not match.' }; render(); return; }
      AuthService.verifyEmailOtp(email, otp, ui.pwResetOtpToken)
        .then(() => AuthService.submitAuth('/api/auth/reset-password', { email, otpToken: ui.pwResetOtpToken, password: newPassword }))
        .then(() => {
          ui.pwResetOpen = false; ui.pwResetOtpSent = false; ui.pwResetOtpToken = '';
          ui.pwChangeNotice = { kind: 'success', text: 'Password reset via Email OTP!' };
          showToast('Password reset!', 'success');
          render();
        })
        .catch((err) => {
          ui.pwResetNotice = { kind: 'error', text: err.message || 'Could not reset password.' };
          render();
        });
    } else if (f.id === 'settings-address-form') {
      const addrObj = {
        id: ui.selectedAddressId || ('addr_' + Date.now()),
        label: String(fd.get('label') || 'Home').trim(),
        street: String(fd.get('street') || '').trim(),
        landmark: String(fd.get('landmark') || '').trim(),
        area: String(fd.get('area') || '').trim(),
        pinCode: String(fd.get('pinCode') || '').trim(),
      };
      const idx = data.addresses.findIndex((a) => a.id === addrObj.id);
      if (idx >= 0) data.addresses[idx] = addrObj;
      else data.addresses.unshift(addrObj);
      ui.selectedAddressId = addrObj.id;
      save(); showToast('Default address updated!', 'success'); render();
    } else if (f.id === 'kitchen-hub-post-form') {
      const title = String(fd.get('title') || '').trim();
      const bodyText = String(fd.get('body') || '').trim();
      const category = String(fd.get('category') || 'FESTIVE_SCHEME');
      if (title.length < 2 || bodyText.length < 2) { showToast('Enter a title and details for your post.', 'error'); return; }
      const me = findTeamMemberByEmail(currentUserEmail());
      data.kitchenPosts = data.kitchenPosts || [];
      data.kitchenPosts.unshift({
        id: 'kp_' + Date.now(),
        title,
        body: bodyText,
        category,
        bannerUrl: ui.hubPostBanner || null,
        authorName: isVerifiedOwner() ? 'Progy Owner' : (S.get().fullName || activeKitchen()?.ownerName || 'Kitchen Chef'),
        authorRank: isVerifiedOwner() ? 'Permanent Owner' : (me?.rankTitle || (isPromotedAdmin() ? 'Admin' : 'Kitchen Team')),
        authorEmail: currentUserEmail(),
        kitchenName: isVerifiedOwner() ? 'All Branches' : (activeKitchen()?.name || 'Kitchen'),
        status: 'PUBLISHED',
        likes: 0,
        createdAt: dateStr(),
      });
      ui.hubPostBanner = null;
      save(); showToast('Posted to Kitchen Community Hub!', 'success'); render();
    } else if (f.id === 'hub-add-member-form') {
      if (!isPromotedAdmin()) { showToast('Admin access required.', 'error'); return; }
      const name = String(fd.get('name') || '').trim();
      const email = String(fd.get('email') || '').trim().toLowerCase();
      const rankTitle = String(fd.get('rankTitle') || 'Branch Manager').trim();
      let adminLevel = String(fd.get('adminLevel') || 'WORKER');
      if (adminLevel === 'ADMIN' && !isVerifiedOwner()) adminLevel = 'MANAGER';
      const rankScore = Math.max(1, Math.min(5, Number(fd.get('rankScore') || 3)));
      if (name.length < 2 || !S.validateEmail(email)) { showToast('Enter a valid name and email.', 'error'); return; }
      if (isPermanentOwnerEmail(email)) { showToast('Permanent Owner is already in the roster.', 'error'); return; }
      data.teamMembers = data.teamMembers || [];
      const existingIdx = data.teamMembers.findIndex((m) => m.email.toLowerCase() === email);
      const record = {
        id: existingIdx >= 0 ? data.teamMembers[existingIdx].id : ('tm_' + Date.now()),
        name, email, role: 'KITCHEN', adminLevel, rankTitle, rankScore,
        kitchenId: activeKitchen()?.id || data.kitchens[0]?.id || '',
        branchId: activeBranch()?.id || data.branches[0]?.id || '',
        kicked: false, permanent: false,
      };
      if (existingIdx >= 0) data.teamMembers[existingIdx] = record;
      else data.teamMembers.push(record);
      save(); showToast(`${name} added as ${adminLevel}!`, 'success'); render();
    } else if (f.id === 'job-application-form') {
      const applicantName = String(fd.get('applicantName') || '').trim();
      const rawPhone = String(fd.get('phone') || '').trim();
      const digits = rawPhone.replace(/\D/g, '');
      const local10 = digits.length === 12 && digits.startsWith('91') ? digits.slice(2) : digits;
      if (applicantName.length < 2) { showToast('Enter your full name.', 'error'); return; }
      if (!/^[6-9]\d{9}$/.test(local10)) { showToast('Enter a valid 10-digit mobile number (e.g., +91 98765 43210).', 'error'); return; }
      if (!ui.jobFssaiPhoto) { showToast('Please upload a photo of your FSSAI code.', 'error'); return; }
      if (!ui.jobContractPhoto) { showToast('Please upload a photo of the signed contract paper.', 'error'); return; }
      if (!fd.get('agreed50')) { showToast('Please agree to the 50% cashback penalty clause.', 'error'); return; }
      const formattedPhone = `+91 ${local10.slice(0, 5)} ${local10.slice(5, 10)}`;
      data.jobApplications = data.jobApplications || [];
      data.jobApplications.unshift({
        id: 'ja_' + Date.now(),
        applicantName,
        applicantEmail: currentUserEmail() || String(S.get().email || ''),
        phone: formattedPhone,
        applyingRole: String(fd.get('applyingRole') || 'KITCHEN'),
        fssaiCode: String(fd.get('fssaiCode') || '').trim(),
        fssaiPhotoUrl: ui.jobFssaiPhoto,
        contractPhotoUrl: ui.jobContractPhoto,
        agreed50Percent: true,
        notes: String(fd.get('notes') || '').trim(),
        status: 'PENDING',
        submittedAt: dateStr(),
      });
      ui.jobFssaiPhoto = null;
      ui.jobContractPhoto = null;
      ui.jobAppPhone = '';
      save();
      showToast('Application submitted to Admins! If approved, we will call you.', 'success');
      render();
    }
  });

  document.addEventListener('input', (e) => {
    if (e.target && e.target.id === 'job-app-phone') {
      const digits = String(e.target.value || '').replace(/\D/g, '');
      const local = digits.length === 12 && digits.startsWith('91') ? digits.slice(2) : digits.slice(0, 10);
      const formatted = local.length === 0 ? '' : local.length <= 5 ? `+91 ${local}` : `+91 ${local.slice(0, 5)} ${local.slice(5, 10)}`;
      e.target.value = formatted;
      ui.jobAppPhone = formatted;
    }
  });

  render();
})();

