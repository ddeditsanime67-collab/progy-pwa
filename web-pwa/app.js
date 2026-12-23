(() => {
  'use strict';

  const STORAGE_KEY = 'progy_pwa_state_v1';
  const APK_FILE = './progy-android.apk';
  const APK_FILENAME = 'Progy.apk';
  const APK_SIZE_LABEL = '35 MB';
  const APK_SHA256 = '0cb3341ae8bb456fd27986c2829d494a1255d8d8ea42373227a4cac80774bbdb';
  const DELIVERY_FEE = 29;
  const FREE_DELIVERY_THRESHOLD = 499;
  const GST_RATE = 0.05;
  const OWNER_EMAIL = 'ddeditsanime67@gmail.com';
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

  function progyEmblemHtml(isSmall = false) {
    return `
      <div class="progy-orbit-emblem ${isSmall ? 'sm' : ''}">
        <div class="aura"></div>
        <svg class="orbit-svg" viewBox="0 0 100 100" aria-hidden="true">
          <g class="progy-orbit-ring">
            <circle cx="50" cy="50" r="44" fill="none" stroke="#EA580C" stroke-width="2.4" stroke-dasharray="10 12" stroke-linecap="round" opacity="0.85" />
            <circle cx="94" cy="50" r="3.6" fill="#10B981" />
          </g>
          <g class="progy-orbit-ring-rev">
            <circle cx="50" cy="50" r="36" fill="none" stroke="#10B981" stroke-width="1.5" stroke-dasharray="16 20" stroke-linecap="round" opacity="0.65" />
          </g>
          <path class="progy-steam-wisp" d="M38 22 C35 16, 41 12, 38 6" fill="none" stroke="#FB923C" stroke-width="2.1" stroke-linecap="round" />
          <path class="progy-steam-wisp" d="M50 20 C47 14, 53 10, 50 4" fill="none" stroke="#FBBF24" stroke-width="2.1" stroke-linecap="round" />
          <path class="progy-steam-wisp" d="M62 22 C59 16, 65 12, 62 6" fill="none" stroke="#34D399" stroke-width="2.1" stroke-linecap="round" />
        </svg>
        <img src="./assets/logo.jpg" alt="Progy emblem" />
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
    { id: 'Card (Mock)', label: 'Card', icon: '💳', type: 'CARD' },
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
      customerProfile: { name: 'Ananya Das (Demo)', brandName: '', email: 'ananya@progy.demo', phone: '90000-12345', isGuest: false },
      ownerProfile: { name: 'Progy Owner', brandName: 'Progy Odisha HQ', email: OWNER_EMAIL, phone: '98000-99999' },
      demoPasswordHash: '',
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
        announcementBanner: '🎉 Use code PROGY50 for ₹50 off ₹199+ • Live thermal tracking active across Odisha!',
        deliveryFee: 29,
        packagingFee: 10,
        freeDeliveryThreshold: 499,
        gstPercent: 5,
        onDemandMaxKm: 3.5,
        supportEmail: OWNER_EMAIL,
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
          phoneOrId: 'DEMO-KIT-101 • 98000-11223',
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
          phoneOrId: 'DEMO-KIT-204 • 98000-44556',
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
          phoneOrId: 'DEMO-KIT-309 • 98000-77889',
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
        { id: 'dp_aarav', fullName: 'Aarav Verma', phoneOrId: 'DEMO-DP-01 • 97000-33445', vehicleType: 'Bike', licenseOrId: 'DL-OD-2026-DEMO', serviceArea: 'Saheed Nagar & Central', onboarded: true, contractSigned: true, signedAt: '15 Dec 2026, 08:20 AM', signature: 'Aarav Verma', completedDeliveries: 14, earnings: 1890, onTimeStreak: 9 },
      ],
      subscriptions: [
        { id: 'sub_101', planName: 'Everyday Home Tiffin', price: 120, mealType: 'Lunch', daysPerWeek: 5, durationLabel: '14-day', timeSlot: '12:30 PM – 1:15 PM', kitchenId: 'kit_ghar', kitchenName: 'Ghar Ka Tiffin', deliveryAddress: fmtAddr(addresses[0]), status: 'Active', upcomingDates: ['Wed, 23 Dec', 'Thu, 24 Dec', 'Fri, 25 Dec', 'Mon, 28 Dec', 'Tue, 29 Dec'] },
      ],
      orders: [
        {
          id: 'ORD-8401', branchId: 'br_bbsr_central', kitchenId: 'kit_royal', kitchenName: 'Royal Handi Biryani',
          items: [{ name: 'Nizami Chicken Dum Biryani', qty: 1, price: 280, opt: 'Regular Handi', isVeg: false }, { name: 'Smoky Dal Makhani & Garlic Naan', qty: 1, price: 210, opt: '2 Garlic Naan', isVeg: true }],
          subtotal: 490, packagingFee: 10, deliveryFee: 29, discount: 0, gst: 25, total: 554, orderType: 'INSTANT', scheduledSlot: '', fulfillmentMode: 'DELIVERY',
          customerName: 'Ananya Das (Demo)', customerPhone: '90000-12345 (Demo)', maskedPhone: '+91-80-6192-4801', paymentMethod: 'PhonePe UPI',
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
          customerName: 'Ananya Das (Demo)', customerPhone: '90000-12345 (Demo)', maskedPhone: '+91-80-6192-3712', paymentMethod: 'Google Pay UPI',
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

  let data = loadState();
  const initSettings = S.get();
  const ui = {
    role: 'OWNER',
    showLoginGate: true,
    selectedDemoId: 'OWNER',
    selectedDemoKitchenId: data.kitchens[0]?.id || '',
    selectedDemoPartnerId: data.deliveryPartners[0]?.id || '',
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
    aiOpen: false,
    aiLoading: false,
    aiError: null,
    aiLastPrompt: null,
    aiMessages: [
      { role: 'bot', text: 'Hi! Ask me for meal picks under your budget, allergy-safe dishes, or cart pairings (sides, dips, drinks & spice swaps).' },
    ],
    selectedServingSize: 'Solo',
    comboSideId: SIDES_ADDONS[0].id,
    comboDrinkId: SIDES_ADDONS[4].id,
    ratingTagsSelected: ['Great Taste', 'Intact Packaging'],
    handoffPendingPhoto: null,
    editKitchenId: null,
    editMenuTarget: null,
    editBranchId: null,
  };

  async function hashDemoPassword(str) {
    try {
      if (window.crypto?.subtle && TextEncoder) {
        const buf = await window.crypto.subtle.digest('SHA-256', new TextEncoder().encode(str));
        return Array.from(new Uint8Array(buf)).map((b) => b.toString(16).padStart(2, '0')).join('');
      }
    } catch {}
    let h = 2166136261;
    for (let i = 0; i < str.length; i++) h = Math.imul(h ^ str.charCodeAt(i), 16777619);
    return 'local-' + (h >>> 0).toString(16);
  }

  function ensureOwnerProfile() {
    if (!data.ownerProfile) {
      data.ownerProfile = { name: 'Progy Owner', brandName: 'Progy Odisha HQ', email: OWNER_EMAIL, phone: '98000-99999' };
    }
    if (!data.customerProfile.email) data.customerProfile.email = 'ananya@progy.demo';
    if (typeof data.customerProfile.brandName !== 'string') data.customerProfile.brandName = '';
    if (!Array.isArray(data.branches) || !data.branches.length) {
      data.branches = createInitialState().branches;
    }
    if (!data.appConfig) data.appConfig = createInitialState().appConfig;
    if (!Array.isArray(data.favorites)) data.favorites = [];
    if (typeof data.loyaltyCredits !== 'number') data.loyaltyCredits = 40;
    if (!data.referralCode) data.referralCode = 'PROGY-OD-2026';
    data.kitchens.forEach((k) => {
      if (typeof k.busyMode !== 'boolean') k.busyMode = false;
      if (typeof k.prepDelayMin !== 'number') k.prepDelayMin = 0;
      if (!k.branchId) k.branchId = data.branches[0]?.id || 'br_bbsr_central';
      (k.menuItems || []).forEach((m) => {
        if (typeof m.available !== 'boolean') m.available = true;
        if (typeof m.isVegan !== 'boolean') m.isVegan = false;
        if (typeof m.isJain !== 'boolean') m.isJain = false;
        if (typeof m.prepMin !== 'number') m.prepMin = k.eta || 22;
        if (typeof m.stockCount !== 'number') m.stockCount = 20;
      });
    });
  }
  ensureOwnerProfile();

  const save = () => {
    try { localStorage.setItem(STORAGE_KEY, JSON.stringify(data)); } catch {}
  };

  const pushNotif = (roleTarget, title, message, type) => {
    data.notifications.unshift({
      id: 'n_' + Date.now() + Math.floor(Math.random() * 99),
      roleTarget, title, message, timestamp: 'Just now • ' + nowStr(), read: false, type,
    });
    const st = S.get();
    if (st.orderAlerts) {
      S.playBeep(type === 'PENALTY' ? 'error' : 'success');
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

  // Register Service Worker & Capture Install Prompt
  if ('serviceWorker' in navigator) {
    navigator.serviceWorker.register('./sw.js').catch(() => {});
  }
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
        <button class="pill-btn soft" style="align-self:center;" data-act="open-ai">✨ Ask Gemini AI for Picks</button>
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

        <button class="pill-btn soft" data-act="ai-pair-cart">✨ AI Pair Sides, Dips &amp; Drinks for Cart</button>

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
          <div class="upi-grid">
            ${PAYMENT_METHODS.map((pm) => `<button type="button" class="upi-tile ${ui.paymentMethod === pm.id ? 'active' : ''}" data-act="pick-payment" data-pay="${esc(pm.id)}"><span>${pm.icon}</span><span>${esc(pm.label)}</span></button>`).join('')}
          </div>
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
      `Owner: ${OWNER_EMAIL}`, 'PhonePe • GPay • Paytm • COD', '50% Quality Penalty Protection',
    ];
    const marqueeHtml = marqueeItems.map((t) => `<span><span class="progy-marquee-dot">●</span>${esc(t)}</span>`).join('');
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
            <div class="role-pills">
              ${['OWNER', 'CUSTOMER', 'KITCHEN', 'DELIVERY'].map((r) => `
                <button class="role-pill ${ui.role === r ? 'active' : ''}" data-act="set-role" data-role="${r}">
                  ${r === 'OWNER' ? '👑 Owner' : r === 'CUSTOMER' ? 'Customer' : r === 'KITCHEN' ? 'Cloud Kitchen' : 'Delivery'}
                </button>
              `).join('')}
            </div>
            <div class="header-actions">
              <button class="pill-btn soft btn-gear-icon" data-act="open-drawer" aria-label="Open Settings Drawer" title="Settings">⚙ ${esc(L().settings)}</button>
              <button class="pill-btn" data-act="toggle-theme" title="Toggle Dark/Light Theme" aria-label="Toggle Theme">${st.theme === 'dark' ? '☀️' : '🌙'}</button>
              <button class="pill-btn" data-act="open-login-gate">🌐 ${esc(activeLangMeta.short)}</button>
              <a class="pill-btn emerald" href="${APK_FILE}" download="${APK_FILENAME}">⬇ APK</a>
              ${ui.role === 'CUSTOMER' ? `<button class="pill-btn" data-act="open-address">📍 ${addr ? esc(addr.label + ' • ' + addr.pinCode) : 'Address'}</button>` : ''}
              <button class="pill-btn" data-act="open-notifs" aria-label="Notifications">🔔 ${unread ? `<span class="badge-count">${unread}</span>` : ''}</button>
            </div>
          </div>
        </div>
      </header>
      <div class="progy-marquee" aria-label="Supported Odisha languages and guarantees">
        <div class="progy-marquee-track">${marqueeHtml}${marqueeHtml}</div>
      </div>
    `;
  }

  function renderTabs() {
    const lb = L();
    const tabs = ui.role === 'OWNER'
      ? [['OVERVIEW', '👑 Overview'], ['BRANCHES', '🏢 Branches'], ['FSSAI', 'FSSAI Audit'], ['DISPUTES', 'Disputes (50%)'], ['SETTINGS', '⚙ ' + lb.settings], ['DOWNLOAD', '⬇ App']]
      : ui.role === 'CUSTOMER'
        ? [['BROWSE', lb.browse], ['DAILY_MEALS', lb.dailyMeals], ['TRACK_TRACE', lb.trackTrace], ['ORDERS', lb.orders], ['SETTINGS', '⚙ ' + lb.settings], ['DOWNLOAD', '⬇ ' + lb.downloadApp]]
        : ui.role === 'KITCHEN'
          ? [['CONTRACT', 'Contract'], ['ACTIVE_ORDERS', 'Active Orders'], ['MENU_MGMT', 'Menu & Stock'], ['DAILY_MEALS', lb.dailyMeals], ['PAYOUT_LEDGER', 'Payout Ledger'], ['SETTINGS', '⚙ ' + lb.settings]]
          : [['CONTRACT', 'Contract'], ['PICKUPS', 'Pickups'], ['ACTIVE_DELIVERY', 'Active Delivery'], ['RETURNS_EARNINGS', 'Returns & Earnings'], ['SETTINGS', '⚙ ' + lb.settings]];
    const current = ui.role === 'OWNER' ? ui.ownerTab : ui.role === 'CUSTOMER' ? ui.customerTab : ui.role === 'KITCHEN' ? ui.kitchenTab : ui.deliveryTab;
    return `<div class="tabs-bar">${tabs.map(([k, lbl]) => `<button class="tab-btn ${current === k ? 'active' : ''}" data-act="set-tab" data-tab="${k}">${lbl}</button>`).join('')}</div>`;
  }

  function renderMobileBottomNav() {
    const lb = L();
    const current = ui.role === 'OWNER' ? ui.ownerTab : ui.role === 'CUSTOMER' ? ui.customerTab : ui.role === 'KITCHEN' ? ui.kitchenTab : ui.deliveryTab;
    const items = ui.role === 'CUSTOMER'
      ? [['BROWSE', '🍽️', lb.browse], ['DAILY_MEALS', '🗓', 'Daily'], ['TRACK_TRACE', '📍', 'Track'], ['ORDERS', '📦', lb.orders]]
      : ui.role === 'KITCHEN'
        ? [['ACTIVE_ORDERS', '🔥', 'Orders'], ['MENU_MGMT', '📋', 'Menu'], ['PAYOUT_LEDGER', '💰', 'Ledger'], ['CONTRACT', '📜', 'Contract']]
        : ui.role === 'DELIVERY'
          ? [['PICKUPS', '🛵', 'Pickups'], ['ACTIVE_DELIVERY', '📍', 'Active'], ['RETURNS_EARNINGS', '💰', 'Earn'], ['CONTRACT', '📜', 'Contract']]
          : [['OVERVIEW', '👑', 'Home'], ['BRANCHES', '🏢', 'Branch'], ['FSSAI', '🛡', 'FSSAI'], ['DISPUTES', '⚖️', 'Dispute']];
    return `
      <nav class="mobile-bottom-nav" aria-label="Primary mobile navigation">
        ${items.map(([tab, ico, lbl]) => `<button type="button" class="mobile-nav-btn ${current === tab ? 'active' : ''}" data-act="set-tab" data-tab="${tab}"><span class="ico">${ico}</span><span>${esc(lbl)}</span></button>`).join('')}
        <button type="button" class="mobile-nav-btn ${ui.drawerOpen ? 'active' : ''}" data-act="open-drawer" aria-label="Open Settings Drawer"><span class="ico">⚙</span><span>${esc(lb.settings)}</span></button>
      </nav>
    `;
  }

  function renderCustomerBrowse() {
    const st = S.get();
    const q = ui.search.trim().toLowerCase();
    const activeBrId = st.multiBranchEnabled ? st.activeBranchId : null;
    const list = data.kitchens.filter((k) => {
      const mBranch = !activeBrId || k.branchId === activeBrId || !k.branchId;
      const mQ = !q || k.name.toLowerCase().includes(q) || k.specialty.toLowerCase().includes(q) || k.menuItems.some((m) => m.name.toLowerCase().includes(q));
      const mF = ui.filter === 'All' || ui.filter === 'Fresh Vegetables'
        || (ui.filter === 'Favorites' && k.menuItems.some((m) => isFav(m.id)))
        || (ui.filter === 'Veg' && k.menuItems.some((m) => m.isVeg))
        || (ui.filter === 'Non-Veg' && k.menuItems.some((m) => !m.isVeg))
        || (ui.filter === 'Vegan' && k.menuItems.some((m) => m.isVegan))
        || (ui.filter === 'Jain / No Onion-Garlic' && k.menuItems.some((m) => m.isJain))
        || (ui.filter === 'Under 25 min' && (k.eta + (k.prepDelayMin || 0)) <= 25)
        || (ui.filter === 'Top Rated' && k.rating >= 4.7)
        || k.tags.includes(ui.filter) || k.specialty.toLowerCase().includes(ui.filter.toLowerCase());
      return mBranch && mQ && mF;
    });

    const filteredSides = SIDES_ADDONS.filter((sd) => {
      if (ui.filter === 'Vegan') return sd.isVegan;
      if (ui.filter === 'Jain / No Onion-Garlic') return sd.isJain;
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
                <img src="./assets/veggies.jpg" alt="${esc(b.name)}" style="width:100%;height:100%;object-fit:cover;" />
                <span class="chip-badge badge-emerald" style="position:absolute;top:8px;left:8px;">Phase 2 Preview</span>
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
            <img src="./assets/hero.jpg" alt="Progy meals" />
            <div class="hero-overlay">
              <div class="hero-animated-wrap">
                ${progyEmblemHtml(false)}
                <div class="stack" style="gap:6px;flex:1;min-width:220px;">
                  <span class="chip-badge badge-emerald" style="align-self:flex-start;">50% BREACH PENALTY • 8 ODISHA LANGUAGES</span>
                  <h1>Contract-Verified Kitchens. Full Meal Traceability. Fair Refunds.</h1>
                </div>
              </div>
              <p>Order via PhonePe, GPay, Paytm, Card or COD with live map tracking, combo deals &amp; AI pairings.</p>
              <div class="row">
                <button class="btn" data-act="open-ai">✨ ${esc(L().aiConcierge)}</button>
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
                      <img src="${esc(k.img)}" alt="${esc(k.name)}" />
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
    const steps = ['Order Placed', 'Accepted', 'Preparing', 'Ready for Pickup', 'Out for Delivery', 'Delivered'];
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
              <circle cx="48" cy="102" r="9" fill="#EA580C" />
              <text x="48" y="125" text-anchor="middle" font-size="10" font-weight="700" fill="#EA580C">Kitchen</text>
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
        <h3>Progy Cloud Kitchen Quality Assurance Contract</h3>
        ${existing ? '' : `
          <div class="grid-3">
            <div><label class="field-label">Kitchen Name *</label><input class="input" name="name" required /></div>
            <div><label class="field-label">Owner Name *</label><input class="input" name="owner" required /></div>
            <div><label class="field-label">Sample Phone</label><input class="input" name="phone" value="98000-00001" /></div>
          </div>
          <div><label class="field-label">Specialty</label><input class="input" name="specialty" value="North Indian • Daily Tiffin" /></div>
        `}
        <div class="grid-3">
          <div><label class="field-label">FSSAI / Hygiene ID</label><input class="input" name="hygiene" value="${existing ? esc(existing.hygieneId) : 'FSSAI-OD-2026-'}" /></div>
          <div style="grid-column:span 2;"><label class="field-label">Pickup Address</label><input class="input" name="address" value="${existing ? esc(existing.pickupAddress) : ''}" /></div>
        </div>
        ${renderMultilingualContractBox('kitchen', 'crimson')}
        <label class="row" style="cursor:pointer;"><input type="checkbox" name="agreed" required /> <span class="small lang-${esc(ui.contractLang)}" dir="${ui.contractLang === 'ur' ? 'rtl' : 'ltr'}">${esc((MULTILINGUAL_CONTRACTS.kitchen[ui.contractLang] || MULTILINGUAL_CONTRACTS.kitchen.en).agree)}</span></label>
        <div><label class="field-label lang-${esc(ui.contractLang)}">${esc((MULTILINGUAL_CONTRACTS.kitchen[ui.contractLang] || MULTILINGUAL_CONTRACTS.kitchen.en).sig)}</label><input class="input" name="signature" placeholder="Type full name to sign" required /></div>
        <button class="btn emerald full" type="submit">Sign Contract & Activate Kitchen</button>
      </form>
    `;
  }

  function renderKitchenView() {
    const k = activeKitchen();
    const kOrders = data.orders.filter((o) => o.kitchenId === k.id);
    const kDisputes = data.disputes.filter((d) => d.kitchenId === k.id && d.status === 'VERIFIED_BREACH');
    const gross = kOrders.reduce((s, o) => s + o.total, 0);
    const penalties = kDisputes.reduce((s, d) => s + d.penaltyAmount, 0);
    const net = Math.max(0, gross - penalties);

    const switcher = `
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
        <div class="chips-scroll">
          ${data.kitchens.map((it) => `<button class="filter-chip ${it.id === k.id && !ui.newKitchenMode ? 'active' : ''}" data-act="select-kitchen" data-id="${esc(it.id)}">${esc(it.name)}${it.contractSigned ? '' : ' (Unsigned)'}</button>`).join('')}
          <button class="filter-chip ${ui.newKitchenMode ? 'active' : ''}" data-act="toggle-new-kitchen">+ New Kitchen Onboarding</button>
        </div>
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
      return `<div class="stack">${switcher}
        <div class="grid-3">
          <div class="card"><div class="metric-lbl">Gross Sales</div><div class="metric-val">₹${gross}</div></div>
          <div class="card"><div class="metric-lbl">50% Quality Penalties</div><div class="metric-val" style="color:var(--crimson);">-₹${penalties}</div></div>
          <div class="card"><div class="metric-lbl">Net Payout</div><div class="metric-val" style="color:var(--emerald);">₹${net}</div></div>
        </div>
        <div class="card table-wrap">
          <h3>Order Breakdown</h3>
          <table><thead><tr><th>Order</th><th>Status</th><th>Seal</th><th>Amount</th><th>Penalty</th></tr></thead><tbody>
            ${kOrders.map((o) => {
              const b = kDisputes.find((d) => d.orderId === o.id);
              return `<tr><td class="mono">${esc(o.id)}</td><td>${esc(o.status)}</td><td class="mono">${esc(o.tamperSealCode)}</td><td>₹${o.total}</td><td style="color:${b ? 'var(--crimson)' : 'var(--emerald)'};">${b ? `-₹${b.penaltyAmount} (50%)` : 'Clean'}</td></tr>`;
            }).join('') || '<tr><td colspan="5" class="muted">No orders yet.</td></tr>'}
          </tbody></table>
        </div>
      </div>`;
    }
    return `<div class="stack">${switcher}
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
    return `
      <form class="card stack" id="delivery-contract-form" data-existing="${existing ? esc(existing.id) : ''}">
        <h3>Progy Delivery Partner Handling & Seal Contract</h3>
        <div class="grid-3">
          <div><label class="field-label">Full Name *</label><input class="input" name="fullName" value="${existing ? esc(existing.fullName) : ''}" required /></div>
          <div><label class="field-label">Sample Phone</label><input class="input" name="phone" value="${existing ? esc(existing.phoneOrId) : '97000-00009'}" /></div>
          <div><label class="field-label">Vehicle</label><select name="vehicle">${['Bike', 'Scooter', 'EV Cycle'].map((v) => `<option ${existing?.vehicleType === v ? 'selected' : ''}>${v}</option>`).join('')}</select></div>
        </div>
        <div class="grid-3">
          <div><label class="field-label">ID / License Ref</label><input class="input" name="license" value="${existing ? esc(existing.licenseOrId) : 'DL-OD-2026-'}" /></div>
          <div style="grid-column:span 2;"><label class="field-label">Service Area</label><input class="input" name="area" value="${existing ? esc(existing.serviceArea) : 'Saheed Nagar & Central'}" /></div>
        </div>
        ${renderMultilingualContractBox('delivery', 'emerald')}
        <label class="row" style="cursor:pointer;"><input type="checkbox" name="agreed" required /> <span class="small lang-${esc(ui.contractLang)}" dir="${ui.contractLang === 'ur' ? 'rtl' : 'ltr'}">${esc((MULTILINGUAL_CONTRACTS.delivery[ui.contractLang] || MULTILINGUAL_CONTRACTS.delivery.en).agree)}</span></label>
        <div><label class="field-label lang-${esc(ui.contractLang)}">${esc((MULTILINGUAL_CONTRACTS.delivery[ui.contractLang] || MULTILINGUAL_CONTRACTS.delivery.en).sig)}</label><input class="input" name="signature" placeholder="Type full name to sign" required /></div>
        <button class="btn emerald full" type="submit">Sign Handling Contract & Join</button>
      </form>
    `;
  }

  function renderDeliveryView() {
    const p = activePartner();
    const switcher = `
      <div class="card stack">
        <div class="row-between">
          <div><h2>${esc(p.fullName)}</h2><div class="muted">${esc(p.vehicleType)} • ${esc(p.licenseOrId)}</div></div>
          ${p.contractSigned ? `<span class="chip-badge badge-emerald">✓ Contract Verified</span>` : `<span class="chip-badge badge-amber">Pending Contract</span>`}
        </div>
        <div class="chips-scroll">
          ${data.deliveryPartners.map((it) => `<button class="filter-chip ${it.id === p.id && !ui.newPartnerMode ? 'active' : ''}" data-act="select-partner" data-id="${esc(it.id)}">${esc(it.fullName)}</button>`).join('')}
          <button class="filter-chip ${ui.newPartnerMode ? 'active' : ''}" data-act="toggle-new-partner">+ New Partner</button>
        </div>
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
            <div class="small"><strong>Tamper Seal:</strong> <span class="mono">${esc(o.tamperSealCode)}</span> • Masked: <span class="mono">${esc(o.maskedPhone || '+91-80-6192-XXXX')}</span> • ${esc(o.paymentMethod)}</div>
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
              : `<button class="btn full" data-act="mark-delivered" data-id="${esc(o.id)}">Mark Delivered (+₹45)</button>`}
          </div>
        `).join('') : `<div class="card muted">No active deliveries. Accept a pickup from the Pickups tab.</div>`}
      </div>`;
    }
    if (ui.deliveryTab === 'RETURNS_EARNINGS') {
      return `<div class="stack">${switcher}
        <div class="grid-3">
          <div class="card"><div class="metric-lbl">Completed Deliveries</div><div class="metric-val">${p.completedDeliveries}</div></div>
          <div class="card"><div class="metric-lbl">Today's Earnings</div><div class="metric-val" style="color:var(--emerald);">₹${p.earnings}</div></div>
          <div class="card"><div class="metric-lbl">On-Time Streak</div><div class="metric-val" style="color:var(--saffron-dark);">${p.onTimeStreak}</div></div>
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
      ${pickups.length ? pickups.map((o) => `
        <div class="card stack">
          <div class="row-between"><strong>${esc(o.id)} • ${esc(o.kitchenName)}</strong><span class="chip-badge badge-emerald mono">Seal ${esc(o.tamperSealCode)}</span></div>
          <div class="small" style="color:var(--saffron-dark);">${esc(o.customerPhone)} • ${esc(o.paymentMethod)}</div>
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
            <p>No surprise app fees, unlock charges, or automatic billing. All checkout flows inside this prototype are clearly labeled demo.</p>
          </div>
          <div class="trust-card">
            <div class="trust-icon">∞</div>
            <h4>No Subscriptions Required</h4>
            <p>Never locks you into a paid app subscription. Daily meal schedules inside the app are optional demo features only.</p>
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

  function renderLoginGate() {
    ensureOwnerProfile();
    const langMeta = ODISHA_LANGS.find((l) => l.code === ui.contractLang) || ODISHA_LANGS[0];
    const selKitchen = data.kitchens.find((k) => k.id === ui.selectedDemoKitchenId) || data.kitchens[0];
    const selPartner = data.deliveryPartners.find((p) => p.id === ui.selectedDemoPartnerId) || data.deliveryPartners[0];
    return `
      <div class="login-gate">
        <div class="login-card">
          <div class="progy-thermal-ribbon"></div>
          <div class="row" style="gap:14px;align-items:center;">
            ${progyEmblemHtml(false)}
            <div style="flex:1;min-width:200px;">
              <h1 style="font-size:26px;">Progy • ପ୍ରୋଗି</h1>
              <div class="muted">Select your language &amp; Demo ID every time you sign in.</div>
              <div class="row" style="margin-top:6px;">
                <span class="chip-badge badge-emerald">Owner: ${esc(OWNER_EMAIL)}</span>
                <span class="chip-badge badge-saffron">${ODISHA_LANGS.length} Odisha Languages</span>
              </div>
            </div>
          </div>

          <div class="stack" style="gap:6px;">
            <strong class="small" style="color:var(--saffron-dark);">1. Choose Language / ଭାଷା ବାଛନ୍ତୁ</strong>
            <div class="contract-lang-bar">
              ${ODISHA_LANGS.map((l) => `<button type="button" class="contract-lang-chip ${l.code === langMeta.code ? 'active' : ''} lang-${l.code}" data-act="set-contract-lang" data-lang="${l.code}">${esc(l.label)}</button>`).join('')}
            </div>
          </div>

          <div class="stack" style="gap:8px;">
            <strong class="small" style="color:var(--slate-800);">2. Select Your Demo ID / Account</strong>
            <div class="demo-id-grid">
              <button type="button" class="demo-id-card ${ui.selectedDemoId === 'OWNER' ? 'selected' : ''}" data-act="pick-demo-id" data-id="OWNER">
                <div class="row-between"><strong>👑 Company Owner</strong><span class="chip-badge badge-saffron">Admin</span></div>
                <div class="small mono muted">${esc(data.ownerProfile.email)}</div>
                <div class="small muted">Full audit, FSSAI verification, 50% disputes &amp; settings</div>
              </button>
              <button type="button" class="demo-id-card ${ui.selectedDemoId === 'CUSTOMER' ? 'selected' : ''}" data-act="pick-demo-id" data-id="CUSTOMER">
                <div class="row-between"><strong>🍽️ Customer</strong><span class="chip-badge badge-emerald">Order</span></div>
                <div class="small mono muted">${esc(data.customerProfile.email)}</div>
                <div class="small muted">${esc(data.customerProfile.name)} • Track &amp; 50% cashback</div>
              </button>
              <button type="button" class="demo-id-card ${ui.selectedDemoId === 'KITCHEN' ? 'selected' : ''}" data-act="pick-demo-id" data-id="KITCHEN">
                <div class="row-between"><strong>🍳 Cloud Kitchen</strong><span class="chip-badge badge-amber">Partner</span></div>
                <div class="small muted">${esc(selKitchen?.name || 'Kitchen')}</div>
                <div class="small muted">FSSAI contract, daily menu &amp; foil/thermal dispatch</div>
              </button>
              <button type="button" class="demo-id-card ${ui.selectedDemoId === 'DELIVERY' ? 'selected' : ''}" data-act="pick-demo-id" data-id="DELIVERY">
                <div class="row-between"><strong>🛵 Delivery Partner</strong><span class="chip-badge badge-sky">Rider</span></div>
                <div class="small muted">${esc(selPartner?.fullName || 'Rider')}</div>
                <div class="small muted">Handling protocol, upright transit &amp; pickups</div>
              </button>
            </div>
            ${ui.selectedDemoId === 'KITCHEN' ? `
              <select id="gate-kitchen-select" class="input">
                ${data.kitchens.map((k) => `<option value="${esc(k.id)}" ${k.id === selKitchen?.id ? 'selected' : ''}>Kitchen ID: ${esc(k.name)} (${esc(k.ownerName)})</option>`).join('')}
              </select>
            ` : ''}
            ${ui.selectedDemoId === 'DELIVERY' ? `
              <select id="gate-partner-select" class="input">
                ${data.deliveryPartners.map((p) => `<option value="${esc(p.id)}" ${p.id === selPartner?.id ? 'selected' : ''}>Rider ID: ${esc(p.fullName)} (${esc(p.vehicleType)})</option>`).join('')}
              </select>
            ` : ''}
          </div>

          <button type="button" class="btn emerald full" style="min-height:48px;font-size:15px;" data-act="enter-selected-demo">
            Continue in ${esc(langMeta.short)} as ${ui.selectedDemoId === 'OWNER' ? 'Owner (' + esc(data.ownerProfile.email) + ')' : ui.selectedDemoId}
          </button>

          <form class="card stack" id="gate-custom-login-form" style="background:var(--bg);margin-top:0;">
            <strong class="small">Or Sign In with Custom Email &amp; Password (Demo)</strong>
            <div class="grid-3">
              <input class="input" name="email" type="email" placeholder="Email (e.g. ${esc(OWNER_EMAIL)})" style="grid-column:span 2;" required />
              <input class="input" name="password" type="password" placeholder="Password" />
            </div>
            <button class="btn slate full" type="submit">Sign In with This ID</button>
          </form>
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
        <div class="row-between"><div><h2>FSSAI Compliance Audit</h2><div class="muted">Owner: ${esc(data.ownerProfile.email)}</div></div></div>
        ${data.kitchens.map((k) => `
          <div class="card row-between">
            <div>
              <strong>${esc(k.name)}</strong>
              <div class="small muted">${esc(k.ownerName)} • ${esc(k.hygieneId)} • ${esc(k.pickupAddress)}</div>
            </div>
            <span class="chip-badge ${k.contractSigned ? 'badge-emerald' : 'badge-amber'}">${k.contractSigned ? '✓ Contract & FSSAI Signed' : 'Pending'}</span>
          </div>
        `).join('')}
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
        <h3>🛠 Global Editable Platform Settings (Owner Only)</h3>
        <div class="grid-3">
          <div><label class="field-label">Brand Name</label><input class="input" name="brandName" value="${esc(cfg().brandName || 'Progy')}" required /></div>
          <div><label class="field-label">Delivery Fee (₹)</label><input class="input" type="number" name="deliveryFee" value="${cfg().deliveryFee}" min="0" /></div>
          <div><label class="field-label">Packaging Fee (₹)</label><input class="input" type="number" name="packagingFee" value="${cfg().packagingFee ?? 10}" min="0" /></div>
        </div>
        <div class="grid-3">
          <div><label class="field-label">Free Delivery Above (₹)</label><input class="input" type="number" name="freeDeliveryThreshold" value="${cfg().freeDeliveryThreshold}" min="0" /></div>
          <div><label class="field-label">GST %</label><input class="input" type="number" name="gstPercent" value="${cfg().gstPercent}" min="0" max="40" /></div>
          <div><label class="field-label">On-Demand Zone (km)</label><input class="input" type="number" step="0.5" name="onDemandMaxKm" value="${cfg().onDemandMaxKm}" min="0.5" /></div>
        </div>
        <div><label class="field-label">Live Announcement Banner</label><input class="input" name="announcementBanner" value="${esc(cfg().announcementBanner || '')}" /></div>
        <div><label class="field-label">Refund Policy Copy</label><textarea class="input" name="refundPolicyText" rows="2">${esc(cfg().refundPolicyText || REFUND_RULE)}</textarea></div>
        <button class="btn emerald full" type="submit">Save Global Configuration</button>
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

  function renderSettingsBoard() {
    ensureOwnerProfile();
    const isOwnerRole = ui.role === 'OWNER';
    const profile = isOwnerRole ? data.ownerProfile : data.customerProfile;
    const addr = selectedAddress() || { label: 'Home', street: '', landmark: '', area: '', pinCode: '' };
    const langMeta = ODISHA_LANGS.find((l) => l.code === ui.contractLang) || ODISHA_LANGS[0];
    return `
      <div class="stack anim-rise">
        <div class="card stack">
          <div class="progy-thermal-ribbon"></div>
          <div class="row-between">
            <div>
              <h2>⚙ ${esc(L().settings)} Board</h2>
              <div class="muted">Change name, brand/fashion name, email, phone number, address, language, multi-branch &amp; password.</div>
            </div>
            <div class="row">
              <button type="button" class="pill-btn soft" data-act="open-drawer">Open Quick Drawer</button>
              <button type="button" class="pill-btn primary" data-act="open-login-gate">🌐 Switch Language / ID</button>
            </div>
          </div>
        </div>

        <div class="settings-grid">
          <form class="card stack" id="settings-profile-form">
            <h3>Identity, Email &amp; Phone</h3>
            <div><label class="field-label">Person's / Full Name *</label><input class="input" name="name" value="${esc(profile.name)}" required /></div>
            <div><label class="field-label">Business / Fashion / Kitchen Brand Name</label><input class="input" name="brandName" value="${esc(profile.brandName || '')}" placeholder="e.g. Progy Odisha Kitchen" /></div>
            <div><label class="field-label">Email Address *</label><input class="input" name="email" type="email" value="${esc(profile.email || '')}" required /></div>
            <div><label class="field-label">Phone Number *</label><input class="input" name="phone" value="${esc(profile.phone || '')}" required /></div>
            <button class="btn full" type="submit">${esc(L().saveSettings)}</button>
          </form>

          <form class="card stack" id="settings-address-form">
            <h3>Default Delivery / Pickup Address</h3>
            <div class="grid-3">
              <div><label class="field-label">Label</label><input class="input" name="label" value="${esc(addr.label)}" /></div>
              <div style="grid-column:span 2;"><label class="field-label">PIN Code *</label><input class="input" name="pinCode" value="${esc(addr.pinCode)}" required /></div>
            </div>
            <div><label class="field-label">Street / Plot *</label><input class="input" name="street" value="${esc(addr.street)}" required /></div>
            <div><label class="field-label">Landmark</label><input class="input" name="landmark" value="${esc(addr.landmark || '')}" /></div>
            <div><label class="field-label">Area / City</label><input class="input" name="area" value="${esc(addr.area || '')}" /></div>
            <button class="btn emerald full" type="submit">Save Default Address</button>
          </form>

          <div class="card stack">
            <div class="row-between"><h3>Language Selection</h3><span class="chip-badge badge-emerald">${esc(langMeta.short)}</span></div>
            <div class="segmented-3">
              <button type="button" class="seg-btn ${ui.contractLang === 'en' ? 'active' : ''}" data-act="set-contract-lang" data-lang="en">English</button>
              <button type="button" class="seg-btn ${ui.contractLang === 'or' ? 'active' : ''}" data-act="set-contract-lang" data-lang="or">ଓଡ଼ିଆ</button>
              <button type="button" class="seg-btn ${ui.contractLang === 'hi' ? 'active' : ''}" data-act="set-contract-lang" data-lang="hi">हिन्दी</button>
            </div>
            <div class="contract-lang-bar">
              ${ODISHA_LANGS.map((l) => `<button type="button" class="contract-lang-chip ${l.code === langMeta.code ? 'active' : ''} lang-${l.code}" data-act="set-contract-lang" data-lang="${l.code}">${esc(l.label)}</button>`).join('')}
            </div>
          </div>

          <form class="card stack" id="settings-password-form">
            <h3>Password &amp; Security</h3>
            <div class="muted">${data.demoPasswordHash ? '✓ Custom demo password is set.' : 'Set a password for this demo account (stored locally as SHA-256 hash).'}</div>
            <div><label class="field-label">New Password (min 6 chars) *</label><input class="input" name="newPass" type="password" minlength="6" required /></div>
            <div><label class="field-label">Confirm Password *</label><input class="input" name="confirmPass" type="password" minlength="6" required /></div>
            <button class="btn slate full" type="submit">Update Password</button>
          </form>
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
        <aside class="settings-drawer" role="dialog" aria-modal="true" aria-label="Settings Drawer">
          <div class="settings-drawer-head">
            <div>
              <h3 style="margin:0;">⚙ ${esc(L().settings)}</h3>
              <div class="small muted">Saved automatically on this device</div>
            </div>
            <button type="button" class="pill-btn btn-gear-icon" data-act="close-drawer" aria-label="Close Settings">✕</button>
          </div>
          <div class="settings-drawer-body">
            <form class="drawer-section" id="drawer-account-form" novalidate>
              <div class="drawer-section-title"><span>👤 Account &amp; Contact Details</span></div>
              <div>
                <label class="field-label">Full Name *</label>
                <input class="input" name="fullName" value="${esc(st.fullName)}" placeholder="Your full name" required />
                ${errs.fullName ? `<div class="field-err">${esc(errs.fullName)}</div>` : ''}
              </div>
              <div>
                <label class="field-label">Email Address *</label>
                <input class="input" name="email" type="email" inputmode="email" value="${esc(st.email)}" placeholder="name@example.com" required />
                ${errs.email ? `<div class="field-err">${esc(errs.email)}</div>` : ''}
              </div>
              <div>
                <label class="field-label">Phone Number (10 digits) *</label>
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
              <div class="drawer-section-title"><span>🌐 Language Selection</span><span class="chip-badge badge-saffron">${esc(st.language.toUpperCase())}</span></div>
              <div class="segmented-3">
                <button type="button" class="seg-btn ${st.language === 'en' ? 'active' : ''}" data-act="set-contract-lang" data-lang="en">English</button>
                <button type="button" class="seg-btn ${st.language === 'or' ? 'active' : ''}" data-act="set-contract-lang" data-lang="or">ଓଡ଼ିଆ</button>
                <button type="button" class="seg-btn ${st.language === 'hi' ? 'active' : ''}" data-act="set-contract-lang" data-lang="hi">हिन्दी</button>
              </div>
              <button type="button" class="pill-btn" data-act="toggle-drawer-langs">${ui.drawerShowAllLangs ? 'Hide extra languages ▲' : 'More Odisha languages (8 total) ▼'}</button>
              ${ui.drawerShowAllLangs ? `
                <div class="contract-lang-bar">
                  ${ODISHA_LANGS.map((l) => `<button type="button" class="contract-lang-chip ${st.language === l.code ? 'active' : ''}" data-act="set-contract-lang" data-lang="${l.code}">${esc(l.label)}</button>`).join('')}
                </div>
              ` : ''}
            </div>

            <div class="drawer-section">
              <div class="drawer-section-title"><span>🔔 App &amp; Notification Preferences</span></div>
              <label class="toggle-row">
                <span class="small"><strong>Order / Status Alerts</strong><br/><span class="muted">Notify on kitchen &amp; rider updates</span></span>
                <span class="switch"><input type="checkbox" data-act="toggle-pref" data-key="orderAlerts" ${st.orderAlerts ? 'checked' : ''} /><span class="switch-slider"></span></span>
              </label>
              <label class="toggle-row">
                <span class="small"><strong>Sound Effects</strong><br/><span class="muted">Chime on order events &amp; saves</span></span>
                <span class="switch"><input type="checkbox" data-act="toggle-pref" data-key="soundEffects" ${st.soundEffects ? 'checked' : ''} /><span class="switch-slider"></span></span>
              </label>
              <label class="toggle-row">
                <span class="small"><strong>Dark Theme Mode</strong><br/><span class="muted">Switch between Dark / Light UI</span></span>
                <span class="switch"><input type="checkbox" data-act="toggle-theme-switch" ${st.theme === 'dark' ? 'checked' : ''} /><span class="switch-slider"></span></span>
              </label>
              <label class="toggle-row">
                <span class="small"><strong>Multi-Branch System</strong><br/><span class="muted">Filter kitchens &amp; AI by branch</span></span>
                <span class="switch"><input type="checkbox" data-act="toggle-multibranch" ${st.multiBranchEnabled ? 'checked' : ''} /><span class="switch-slider"></span></span>
              </label>
              ${st.multiBranchEnabled ? `
                <select id="drawer-branch-select" aria-label="Active Branch">
                  ${data.branches.filter((b) => b.active).map((b) => `<option value="${esc(b.id)}" ${b.id === st.activeBranchId ? 'selected' : ''}>${esc(b.name)} (${esc(b.code)})</option>`).join('')}
                </select>
              ` : ''}
            </div>

            <div class="drawer-section">
              <div class="drawer-section-title"><span>🥗 Dietary &amp; Customization Preferences</span></div>
              <label class="field-label">Default Filter</label>
              <div class="segmented-3">
                ${['All', 'Veg', 'Non-Veg'].map((df) => `<button type="button" class="seg-btn ${st.defaultDietaryFilter === df ? 'active' : ''}" data-act="set-default-diet" data-diet="${df}">${df}</button>`).join('')}
              </div>
              <label class="field-label">Allergy / Ingredient Exclusions</label>
              <div class="contract-lang-bar">
                ${S.ALLERGY_OPTIONS.map((al) => `<button type="button" class="contract-lang-chip ${st.allergyExclusions.includes(al) ? 'active' : ''}" data-act="toggle-allergy" data-val="${esc(al)}">${esc(al)}</button>`).join('')}
              </div>
              <input class="input" id="drawer-custom-allergy" value="${esc(st.customAllergy || '')}" placeholder="Other exclusion (e.g. No Peanuts, Less Salt)" />
            </div>

            <div class="drawer-section">
              <div class="drawer-section-title"><span>🛡 Support &amp; Legal</span></div>
              <button type="button" class="btn outline full" data-act="open-help">❓ ${esc(L().helpSupport)}</button>
              <button type="button" class="btn outline full" data-act="open-privacy">📄 ${esc(L().privacyPolicy)}</button>
              <button type="button" class="btn outline-crimson full" data-act="clear-local-logout">🚪 ${esc(L().clearData)}</button>
            </div>
          </div>
        </aside>
      </div>
    `;
  }

  function renderAiWidget() {
    if (!ui.aiOpen) {
      return `<button type="button" class="ai-fab" data-act="open-ai" aria-label="Open Gemini AI Concierge"><span>✨</span><span>${esc(L().aiConcierge)}${ui.cart.length ? ' • Pair Cart' : ''}</span></button>`;
    }
    return `
      <div class="ai-widget-panel" role="dialog" aria-label="Progy Gemini AI Concierge">
        <div class="ai-widget-head">
          <div>
            <strong>✨ Progy AI Concierge</strong>
            <div style="font-size:11px;opacity:0.8;">${ui.cart.length ? `Cart-aware (${cartCount()} item) • ` : ''}${esc(activeBranch()?.code || 'All')} • /api/chat proxy</div>
          </div>
          <button type="button" class="pill-btn" data-act="close-ai" aria-label="Close AI">✕</button>
        </div>
        <div class="ai-widget-body" id="ai-msg-list">
          <div class="chips-scroll" style="padding:0;">
            <button type="button" class="filter-chip" data-act="ai-pair-cart">🥗 Pair Cart Sides/Dips</button>
            <button type="button" class="filter-chip" data-act="ai-quick" data-prompt="Suggest a healthy lunch under ₹200 honoring my diet and allergies">Under ₹200</button>
            <button type="button" class="filter-chip" data-act="ai-quick" data-prompt="Suggest spice-level tweaks and ingredient swaps for my current cart">Spice / Swaps</button>
          </div>
          ${ui.aiMessages.map((m) => `<div class="ai-bubble ${m.role === 'user' ? 'user' : 'bot'}">${esc(m.text)}</div>`).join('')}
          ${ui.aiLoading ? `
            <div class="ai-bubble bot stack" style="gap:6px;width:82%;">
              <div class="row small"><span class="spinner"></span><span>Thinking via /api/chat...</span></div>
              <div class="skeleton"></div>
              <div class="skeleton" style="width:72%;"></div>
            </div>
          ` : ''}
          ${ui.aiError ? `
            <div class="error-banner">
              <span>⚠️ ${esc(ui.aiError)}</span>
              <button type="button" class="pill-btn" data-act="ai-retry">↻ Retry</button>
            </div>
          ` : ''}
        </div>
        <form class="ai-widget-foot" id="ai-chat-form">
          <input class="input" name="prompt" placeholder="Ask for dishes, sides, drinks or swaps..." ${ui.aiLoading ? 'disabled' : ''} required />
          <button class="btn" type="submit" ${ui.aiLoading ? 'disabled' : ''}>Send</button>
        </form>
      </div>
    `;
  }

  async function sendAiMessage(promptText, mode = 'concierge') {
    const clean = String(promptText || '').trim();
    if (!clean && mode !== 'pairing') return;
    const st = S.get();
    ui.aiOpen = true;
    ui.aiError = null;
    ui.aiLastPrompt = { promptText: clean, mode };
    ui.aiMessages.push({ role: 'user', text: clean || 'Suggest sides, dips or drinks to pair with my cart!' });
    ui.aiLoading = true;
    render();
    const listEl = document.getElementById('ai-msg-list');
    if (listEl) listEl.scrollTop = listEl.scrollHeight;

    const menuHighlights = data.kitchens.flatMap((k) =>
      k.menuItems.slice(0, 3).map((m) => `${m.name} ₹${m.price} (${m.isVeg ? 'Veg' : 'Non-Veg'}${m.isVegan ? ', Vegan' : ''}${m.isJain ? ', Jain' : ''})`)
    ).concat(SIDES_ADDONS.map((sd) => `Side: ${sd.name} ₹${sd.price}`));

    try {
      const resp = await fetch('/api/chat', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          message: clean,
          mode,
          language: st.language || ui.contractLang || 'en',
          branch: st.multiBranchEnabled ? (activeBranch()?.name || 'Central') : 'All Branches',
          diet: st.defaultDietaryFilter || 'All',
          budget: 350,
          allergies: [...st.allergyExclusions, ...(st.customAllergy ? [st.customAllergy] : [])],
          cart: ui.cart.map((c) => ({ name: c.name, qty: c.qty, price: c.price, opt: c.opt })),
          menu: menuHighlights,
        }),
      });
      const json = await resp.json().catch(() => ({}));
      ui.aiLoading = false;
      if (!resp.ok && !json.reply) {
        ui.aiError = json.error || `Server error (${resp.status}).`;
      } else {
        ui.aiMessages.push({ role: 'bot', text: json.reply || 'Try pairing with Boondi Raita & Mint Chutney!' });
        if (json.fallback && json.error) {
          ui.aiError = json.retryable ? json.error : 'Using smart offline suggestion (set GEMINI_API_KEY on Vercel for live AI).';
        }
      }
    } catch {
      ui.aiLoading = false;
      ui.aiError = 'Offline or /api/chat unreachable. Tap Retry when back online.';
      ui.aiMessages.push({
        role: 'bot',
        text: ui.cart.length
          ? `Offline tip for ${ui.cart[0].name}: pair with Boondi & Mint Raita (₹45), Mint Chutney (₹30), or Masala Chaas (₹40).`
          : 'Offline tip: Try Everyday Home Veg Thali (₹150) or Subz Saffron Paneer Biryani (₹240).',
      });
    }
    render();
    const listAfter = document.getElementById('ai-msg-list');
    if (listAfter) listAfter.scrollTop = listAfter.scrollHeight;
  }

  function render() {
    if (ui.showLoginGate) {
      document.getElementById('app').innerHTML = renderLoginGate();
      const drawerRoot = document.getElementById('drawer-root');
      if (drawerRoot) drawerRoot.innerHTML = '';
      const gk = document.getElementById('gate-kitchen-select');
      if (gk) gk.addEventListener('change', (e) => { ui.selectedDemoKitchenId = e.target.value; });
      const gp = document.getElementById('gate-partner-select');
      if (gp) gp.addEventListener('change', (e) => { ui.selectedDemoPartnerId = e.target.value; });
      return;
    }

    const activeTab = ui.role === 'OWNER' ? ui.ownerTab : ui.role === 'CUSTOMER' ? ui.customerTab : ui.role === 'KITCHEN' ? ui.kitchenTab : ui.deliveryTab;
    const body = activeTab === 'DOWNLOAD'
      ? renderDownloadPage()
      : activeTab === 'SETTINGS'
        ? renderSettingsBoard()
        : ui.role === 'OWNER'
          ? renderOwnerView()
          : ui.role === 'CUSTOMER'
            ? (ui.customerTab === 'BROWSE' ? renderCustomerBrowse() : ui.customerTab === 'DAILY_MEALS' ? renderDailyMeals() : ui.customerTab === 'TRACK_TRACE' ? renderTrackTrace() : renderOrders())
            : ui.role === 'KITCHEN' ? renderKitchenView() : renderDeliveryView();

    document.getElementById('app').innerHTML = `
      ${renderHeader()}
      ${renderTabs()}
      <main class="container">${body}</main>
      ${renderMobileBottomNav()}
      ${ui.role === 'CUSTOMER' && cartCount() > 0 && activeTab !== 'DOWNLOAD' && activeTab !== 'SETTINGS' ? `<button class="btn mobile-cart-fab" data-act="open-cart">🛍️ ${cartCount()} • ₹${cartTotal()}</button>` : ''}
      ${renderAiWidget()}
    `;

    drawQr(document.getElementById('passport-qr'), (ui.trackedOrderId || 'PROGY') + '-PASSPORT');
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
          <div class="callout emerald"><strong>Owner Desk:</strong> ${esc(cfg().supportEmail || OWNER_EMAIL)}<br/><strong>Helpline:</strong> ${esc(cfg().supportPhone || '+91-674-555-0192')}</div>
          <div class="callout slate small"><strong>Strict Refund Policy:</strong> ${esc(cfg().refundPolicyText || REFUND_RULE)}</div>
          <button class="btn full" data-act="close-modal">Got It</button>
        </div>`;
    } else if (m.type === 'PRIVACY') {
      inner = `
        <div class="stack">
          <div class="row-between"><h3>📄 Privacy Policy</h3><button class="pill-btn" data-act="close-modal">✕</button></div>
          <div class="callout slate small stack">
            <div><strong>Masked Calling:</strong> Customer and rider phone numbers are routed via proxy numbers so personal numbers remain private.</div>
            <div><strong>Local Preferences:</strong> Contact details, language, theme, and allergy exclusions are stored locally in your browser (localStorage).</div>
            <div><strong>Zero Client API Keys:</strong> AI Concierge calls route through the secure server endpoint <code>/api/chat</code>.</div>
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
            ${(o.chatLog || []).length ? (o.chatLog || []).map((c) => `<div class="ai-bubble ${c.sender === ui.role ? 'user' : 'bot'}"><strong class="small">${esc(c.sender)}</strong> • ${esc(c.time)}<div>${esc(c.text)}</div></div>`).join('') : '<div class="muted small">No messages yet. Say hello without sharing your personal number.</div>'}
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
    if (act === 'open-help') { ui.drawerOpen = false; ui.modal = { type: 'HELP' }; renderSettingsDrawer(); renderModal(); return; }
    if (act === 'open-privacy') { ui.drawerOpen = false; ui.modal = { type: 'PRIVACY' }; renderSettingsDrawer(); renderModal(); return; }
    if (act === 'clear-local-logout') {
      localStorage.removeItem(STORAGE_KEY);
      S.reset();
      data = createInitialState();
      ui.cart = []; ui.appliedPromo = null; ui.useCredits = false; ui.drawerOpen = false; ui.modal = null; ui.showLoginGate = true;
      showToast('Local data cleared & signed out', 'info');
      render(); return;
    }
    if (act === 'open-ai') { ui.aiOpen = true; render(); return; }
    if (act === 'close-ai') { ui.aiOpen = false; render(); return; }
    if (act === 'ai-quick') { sendAiMessage(el.dataset.prompt, 'concierge'); return; }
    if (act === 'ai-pair-cart') { sendAiMessage(ui.cart.length ? `Pair sides, dips, or drinks with my cart: ${ui.cart.map((c) => c.name).join(', ')}` : 'Suggest your best main dish + side + drink combo under ₹250', 'pairing'); return; }
    if (act === 'ai-retry' && ui.aiLastPrompt) { sendAiMessage(ui.aiLastPrompt.promptText, ui.aiLastPrompt.mode); return; }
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
    if (act === 'open-login-gate') { ui.modal = null; ui.drawerOpen = false; ui.showLoginGate = true; window.scrollTo({ top: 0, behavior: 'smooth' }); render(); return; }
    if (act === 'pick-demo-id') { ui.selectedDemoId = el.dataset.id; render(); return; }
    if (act === 'enter-selected-demo') {
      ui.role = ui.selectedDemoId;
      if (ui.role === 'KITCHEN' && ui.selectedDemoKitchenId) data.activeKitchenId = ui.selectedDemoKitchenId;
      if (ui.role === 'DELIVERY' && ui.selectedDemoPartnerId) data.activePartnerId = ui.selectedDemoPartnerId;
      ui.showLoginGate = false;
      save();
      showToast(ui.role === 'OWNER' ? `Welcome Owner (${data.ownerProfile.email})` : `Signed in as ${ui.role}`, 'success');
      render(); return;
    }
    if (act === 'set-role') {
      ui.role = el.dataset.role;
      ui.newKitchenMode = false; ui.newPartnerMode = false;
      if (ui.role === 'KITCHEN' && !activeKitchen().contractSigned) ui.kitchenTab = 'CONTRACT';
      if (ui.role === 'DELIVERY' && !activePartner().contractSigned) ui.deliveryTab = 'CONTRACT';
      render(); return;
    }
    if (act === 'set-tab') {
      if (ui.role === 'OWNER') ui.ownerTab = el.dataset.tab;
      if (ui.role === 'CUSTOMER') ui.customerTab = el.dataset.tab;
      if (ui.role === 'KITCHEN') ui.kitchenTab = el.dataset.tab;
      if (ui.role === 'DELIVERY') ui.deliveryTab = el.dataset.tab;
      window.scrollTo({ top: 0, behavior: 'smooth' });
      render(); return;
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
    if (act === 'select-kitchen') { data.activeKitchenId = el.dataset.id; ui.newKitchenMode = false; save(); render(); return; }
    if (act === 'toggle-new-kitchen') { ui.newKitchenMode = !ui.newKitchenMode; render(); return; }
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
    if (act === 'select-partner') { data.activePartnerId = el.dataset.id; ui.newPartnerMode = false; save(); render(); return; }
    if (act === 'toggle-new-partner') { ui.newPartnerMode = !ui.newPartnerMode; render(); return; }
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
    } else if (f.id === 'ai-chat-form') {
      const msg = String(fd.get('prompt') || '').trim();
      f.reset();
      sendAiMessage(msg, ui.cart.length ? 'pairing' : 'concierge');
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
      data.appConfig = {
        ...data.appConfig,
        brandName: String(fd.get('brandName') || 'Progy').trim(),
        deliveryFee: Number(fd.get('deliveryFee') || 29),
        packagingFee: Number(fd.get('packagingFee') || 10),
        freeDeliveryThreshold: Number(fd.get('freeDeliveryThreshold') || 499),
        gstPercent: Number(fd.get('gstPercent') || 5),
        onDemandMaxKm: Number(fd.get('onDemandMaxKm') || 3.5),
        announcementBanner: String(fd.get('announcementBanner') || '').trim(),
        refundPolicyText: String(fd.get('refundPolicyText') || REFUND_RULE).trim(),
      };
      save(); showToast('Global configuration saved!', 'success'); render();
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
      if (exId) {
        const k = data.kitchens.find((x) => x.id === exId);
        if (k) { k.contractSigned = true; k.onboarded = true; k.signedAt = dateStr(); k.signature = fd.get('signature'); k.hygieneId = fd.get('hygiene') || k.hygieneId; k.pickupAddress = fd.get('address') || k.pickupAddress; }
      } else {
        const nk = { id: 'kit_' + Date.now(), branchId: activeBranch()?.id, name: fd.get('name'), ownerName: fd.get('owner'), phoneOrId: fd.get('phone'), hygieneId: fd.get('hygiene'), pickupAddress: fd.get('address'), specialty: fd.get('specialty'), rating: 4.7, ratingCount: 1, eta: 26, busyMode: false, prepDelayMin: 0, onboarded: true, contractSigned: true, signedAt: dateStr(), signature: fd.get('signature'), img: './assets/tiffin.jpg', tags: ['Daily Tiffin'], menuItems: [{ id: 'm_' + Date.now(), name: fd.get('name') + ' Signature Thali', desc: 'Batch-traced fresh meal.', price: 160, isVeg: true, isVegan: false, isJain: true, available: true, prepMin: 20, stockCount: 20, category: 'Daily Tiffin', options: ['Standard'], batchTrace: { kitchenPrepTime: nowStr(), chefName: fd.get('owner'), sourcedFrom: 'Local Mandi Lot', tempCheck: '70°C (Passed)', fssaiBatchId: 'NV-NEW-01', sealLog: 'Contract verified' } }] };
        data.kitchens.unshift(nk); data.activeKitchenId = nk.id;
      }
      ui.newKitchenMode = false; ui.kitchenTab = 'ACTIVE_ORDERS'; save(); showToast('Kitchen Contract Verified!', 'success'); render();
    } else if (f.id === 'delivery-contract-form') {
      const np = { id: 'dp_' + Date.now(), fullName: fd.get('fullName'), phoneOrId: fd.get('phone'), vehicleType: fd.get('vehicle'), licenseOrId: fd.get('license'), serviceArea: fd.get('area'), onboarded: true, contractSigned: true, signedAt: dateStr(), signature: fd.get('signature'), completedDeliveries: 0, earnings: 0, onTimeStreak: 0 };
      data.deliveryPartners.unshift(np); data.activePartnerId = np.id;
      ui.newPartnerMode = false; ui.deliveryTab = 'PICKUPS'; save(); showToast('Partner Contract Verified!', 'success'); render();
    } else if (f.id === 'gate-custom-login-form') {
      const em = String(fd.get('email') || '').trim().toLowerCase();
      if (em === OWNER_EMAIL) { data.ownerProfile.email = em; ui.role = 'OWNER'; }
      else { data.customerProfile.email = em; ui.role = 'CUSTOMER'; S.update({ email: em }); }
      ui.showLoginGate = false;
      save(); showToast(`Signed in as ${em}`, 'success'); render();
    } else if (f.id === 'settings-profile-form') {
      const target = ui.role === 'OWNER' ? data.ownerProfile : data.customerProfile;
      target.name = String(fd.get('name') || '').trim() || target.name;
      target.brandName = String(fd.get('brandName') || '').trim();
      target.email = String(fd.get('email') || '').trim().toLowerCase() || target.email;
      target.phone = String(fd.get('phone') || '').trim() || target.phone;
      save(); showToast('Profile settings saved!', 'success'); render();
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
    } else if (f.id === 'settings-password-form') {
      const np = String(fd.get('newPass') || '');
      const cp = String(fd.get('confirmPass') || '');
      if (np.length < 6) { showToast('Password must be at least 6 characters.', 'error'); return; }
      if (np !== cp) { showToast('Passwords do not match.', 'error'); return; }
      hashDemoPassword(np).then((digest) => {
        data.demoPasswordHash = digest;
        save(); showToast('Demo password updated securely!', 'success'); render();
      });
    }
  });

  render();
})();

