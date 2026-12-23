/**
 * ProgySettingsStore — Modular settings state helper persisted in localStorage.
 * Allows every UI view/component to read & react to language, theme, contact details,
 * notifications, sound effects, dietary defaults, allergy exclusions, and multi-branch state.
 */
(() => {
  'use strict';

  const SETTINGS_KEY = 'progy_settings_v2';

  const COUNTRY_CODES = [
    { code: '+91', label: 'India (+91)' },
    { code: '+1', label: 'USA (+1)' },
    { code: '+44', label: 'UK (+44)' },
    { code: '+971', label: 'UAE (+971)' },
    { code: '+65', label: 'Singapore (+65)' },
  ];

  const ALLERGY_OPTIONS = [
    'No Onion/Garlic',
    'Nut-Free',
    'Dairy-Free',
    'Gluten-Free',
    'Low Oil',
  ];

  const DEFAULT_DIET_FILTERS = ['All', 'Veg', 'Non-Veg', 'Vegan', 'No Onion-Garlic'];

  const UI_LABELS = {
    en: {
      browse: 'Browse',
      dailyMeals: 'Daily Meals',
      trackTrace: 'Track & Trace',
      orders: 'Orders',
      settings: 'Settings',
      downloadApp: 'Download App',
      job: 'Job',
      contract: 'Contract',
      activeOrders: 'Active Orders',
      menuStock: 'Menu & Stock',
      payoutLedger: 'Payout Ledger',
      pickups: 'Pickups',
      activeDelivery: 'Active Delivery',
      earnings: 'Earnings',
      overview: 'Overview',
      branches: 'Branches',
      fssaiAudit: 'FSSAI Audit',
      disputes: 'Disputes (50%)',
      roleCustomer: 'Customer',
      roleKitchen: 'Partner Kitchen',
      roleDelivery: 'Delivery Partner',
      roleOwner: 'Owner',
      searchPlaceholder: 'Search dishes, ingredients, spice levels (typo-tolerant)...',
      sidesHeading: 'Sides, Dips & Add-ons',
      cartTitle: 'Cart & Checkout',
      placeOrder: 'Place Sealed Order',
      saveSettings: 'Save & Update',
      favorites: 'Favorites',
      reorder: 'Reorder',
      busyMode: 'Busy Mode',
      helpSupport: 'Help & Support',
      privacyPolicy: 'Privacy Policy',
      clearData: 'Clear Local Data',
      logout: 'Log Out',
      savedDeviceNote: 'Saved automatically on this device',
      accountDetails: 'Account & Contact Details',
      fullName: 'Full Name',
      emailAddress: 'Email Address',
      phoneNumber: 'Phone Number (10 digits)',
      languageSection: 'Language',
      notificationsSection: 'App & Notifications',
      orderAlerts: 'Order / Status Alerts',
      soundEffects: 'Sound Effects',
      darkTheme: 'Dark Theme Mode',
      multiBranch: 'Multi-Branch System',
      dietaryDefaults: 'Dietary & Preferences',
      allergyExclusions: 'Allergy Exclusions',
      supportLegal: 'Support & Legal',
      signIn: 'Sign In',
      createAccount: 'Create Account',
      forgotPassword: 'Forgot Password',
      selectRole: 'Select Your Role',
      passwordLabel: 'Password',
      confirmPasswordLabel: 'Confirm Password',
      sendOtp: 'Send 6-digit OTP',
      verifyOtp: 'Verify OTP',
      emailVerified: 'Email Verified',
      verificationRequired: 'Verification Required',
      uploadFssai: 'FSSAI License Photo Proof (Required)',
      uploadId: 'ID / Driving License Photo Proof (Required)',
      jobTitle: 'Job & Work Guide',
      jobSub: 'Simple step-by-step work rules and mandatory FSSAI / ID photo proof.',
      jobOpenBtn: 'Open Job Guide & Upload Proof',
      jobKitchenHeading: 'Partner Kitchen Work Rules',
      jobDeliveryHeading: 'Delivery Partner Work Rules',
      jobCustomerHeading: 'Customer Safety & Help Guide',
      jobFssaiHeading: 'Mandatory FSSAI Photo Proof',
      jobIdHeading: 'Mandatory ID / License Photo Proof',
      jobProofAttached: 'Proof Photo Attached',
      jobProofMissing: 'Photo Proof Required — Upload Now',
      jobSaveProof: 'Save Proof Photo',
      jobKitchenSteps: [
        'Cook fresh food cleanly and keep the kitchen tidy.',
        'Check food temperature and pack tightly so nothing spills.',
        'Put the tamper-proof Progy seal code on every bag before pickup.',
        'Upload your clear FSSAI certificate photo here as proof for approval.',
      ],
      jobDeliverySteps: [
        'Check the tamper seal is intact before picking up the bag.',
        'Carry the bag upright inside the thermal bag at all times.',
        'Take a handoff photo and verify the 4-digit OTP at delivery.',
        'Upload your clear Driving License / ID photo here as proof.',
      ],
      jobCustomerSteps: [
        'Pick dishes, check Veg / Non-Veg badges, and pay via UPI / COD.',
        'Track your order live from Kitchen to your door.',
        'Check the intact tamper seal and share the 4-digit OTP at drop-off.',
        'If food spills or items are missing, upload photo proof for review.',
      ],
      kdsTitle: 'Kitchen Display System (KDS)',
      profileSettings: 'Profile & Settings',
      continueSendOtp: 'Continue & Send OTP',
      otpStepTitle: 'Verify Your Email',
      otpStepDesc: 'Enter the 6-digit OTP sent to',
      verifyContinue: 'Verify & Continue',
      backToLogin: 'Back',
      changePassword: 'Change Password',
      currentPassword: 'Current Password',
      newPassword: 'New Password',
      confirmPassword: 'Confirm Password',
      updatePassword: 'Update Password',
      forgotResetTitle: 'Forgot password? Reset via Email OTP',
      sendResetOtp: 'Send Reset OTP',
      resetPasswordBtn: 'Verify OTP & Reset Password',
      defaultAddress: 'Default Delivery / Pickup Address',
      offlineNotice: 'Offline mode — showing cached menu & last order.',
      statusPlaced: 'Order Placed',
      statusPreparing: 'Preparing',
      statusReady: 'Ready for Pickup',
      statusOut: 'Out for Delivery',
      statusDelivered: 'Delivered',
    },
    or: {
      browse: 'ଖାଦ୍ୟ ଦେଖନ୍ତୁ',
      dailyMeals: 'ଦୈନିକ ଭୋଜନ',
      trackTrace: 'ଟ୍ରାକ୍ କରନ୍ତୁ',
      orders: 'ଅର୍ଡରଗୁଡ଼ିକ',
      settings: 'ସେଟିଂସ୍',
      downloadApp: 'ଆପ୍ ଡାଉନଲୋଡ୍',
      job: 'କାମ (Job)',
      contract: 'ଚୁକ୍ତିନାମା',
      activeOrders: 'ଚାଲୁ ଅର୍ଡର',
      menuStock: 'ମେନୁ ଓ ଷ୍ଟକ୍',
      payoutLedger: 'ଟଙ୍କା ହିସାବ',
      pickups: 'ପିକଅପ୍',
      activeDelivery: 'ଚାଲୁ ଡେଲିଭରି',
      earnings: 'ରୋଜଗାର',
      overview: 'ମୋଟ ଦେଖଣା',
      branches: 'ଶାଖାଗୁଡ଼ିକ',
      fssaiAudit: 'FSSAI ଯାଞ୍ଚ',
      disputes: 'ଅଭିଯୋଗ (50%)',
      roleCustomer: 'ଗ୍ରାହକ',
      roleKitchen: 'କିଚେନ୍ ପାର୍ଟନର',
      roleDelivery: 'ଡେଲିଭରି ଭାଇ',
      roleOwner: 'ମାଲିକ',
      searchPlaceholder: 'ଖାଦ୍ୟ, ସାମଗ୍ରୀ, ମସଲା ଖୋଜନ୍ତୁ...',
      sidesHeading: 'ସାଇଡ୍ସ, ଡିପ୍ସ ଓ ଆଡ୍-ଅନ୍ସ',
      cartTitle: 'କାର୍ଟ ଓ ଚେକଆଉଟ୍',
      placeOrder: 'ଅର୍ଡର ପକ୍କା କରନ୍ତୁ',
      saveSettings: 'ସେଭ୍ କରନ୍ତୁ',
      favorites: 'ପସନ୍ଦିତା',
      reorder: 'ପୁଣି ଅର୍ଡର',
      busyMode: 'ବ୍ୟସ୍ତ ମୋଡ୍',
      helpSupport: 'ସହାୟତା ଓ ଫୋନ୍',
      privacyPolicy: 'ଗୋପନୀୟତା ନୀତି',
      clearData: 'ଲୋକାଲ୍ ଡାଟା ସଫା କରନ୍ତୁ',
      logout: 'ଲଗ୍ ଆଉଟ୍',
      savedDeviceNote: 'ଆପଣଙ୍କ ଫୋନ୍‌ରେ ନିଜେ ସେଭ୍ ହେଉଛି',
      accountDetails: 'ନାମ, ଇମେଲ୍ ଓ ଫୋନ୍ ନମ୍ବର',
      fullName: 'ପୂରା ନାମ',
      emailAddress: 'ଇମେଲ୍ ଠିକଣା',
      phoneNumber: 'ଫୋନ୍ ନମ୍ବର (10 ଅଙ୍କ)',
      languageSection: 'ଭାଷା ବାଛନ୍ତୁ',
      notificationsSection: 'ଆପ୍ ଓ ସୂଚନା',
      orderAlerts: 'ଅର୍ଡର ସୂଚନା',
      soundEffects: 'ଶବ୍ଦ ଆଲର୍ଟ',
      darkTheme: 'ଡାର୍କ ମୋଡ୍',
      multiBranch: 'ଅନେକ ଶାଖା (Branch)',
      dietaryDefaults: 'ଖାଦ୍ୟ ପସନ୍ଦ',
      allergyExclusions: 'ଏଲର୍ଜି / ବାରଣ',
      supportLegal: 'ସହାୟତା ଓ ନିୟମ',
      signIn: 'ଲଗ୍ ଇନ୍',
      createAccount: 'ନୂଆ ଆକାଉଣ୍ଟ',
      forgotPassword: 'ପାସୱାର୍ଡ ଭୁଲିଗଲେ?',
      selectRole: 'ଆପଣଙ୍କ କାମ ବାଛନ୍ତୁ',
      passwordLabel: 'ପାସୱାର୍ଡ',
      confirmPasswordLabel: 'ପାସୱାର୍ଡ ପୁଣି ଲେଖନ୍ତୁ',
      sendOtp: '6 ଅଙ୍କ OTP ପଠାନ୍ତୁ',
      verifyOtp: 'OTP ଯାଞ୍ଚ କରନ୍ତୁ',
      emailVerified: 'ଇମେଲ୍ ଯାଞ୍ଚ ହେଲା',
      verificationRequired: 'ଯାଞ୍ଚ ଦରକାର',
      uploadFssai: 'FSSAI ଲାଇସେନ୍ସ ଫଟୋ ପ୍ରମାଣ (ବାଧ୍ୟତାମୂଳକ)',
      uploadId: 'ID / ଡ୍ରାଇଭିଂ ଲାଇସେନ୍ସ ଫଟୋ (ବାଧ୍ୟତାମୂଳକ)',
      jobTitle: 'କାମ ଓ ନିୟମ (Job)',
      jobSub: 'ସହଜ ଭାଷାରେ କାମର ନିୟମ ଏବଂ FSSAI / ID ଫଟୋ ପ୍ରମାଣ ଅପଲୋଡ୍ କରନ୍ତୁ।',
      jobOpenBtn: 'କାମ (Job) ଓ FSSAI ଫଟୋ ଖୋଲନ୍ତୁ',
      jobKitchenHeading: 'କିଚେନ୍ କାମର ସହଜ ନିୟମ',
      jobDeliveryHeading: 'ଡେଲିଭରି କାମର ସହଜ ନିୟମ',
      jobCustomerHeading: 'ଗ୍ରାହକଙ୍କ ପାଇଁ ସୁରକ୍ଷା ସୂଚନା',
      jobFssaiHeading: 'FSSAI ଫଟୋ ପ୍ରମାଣ (ନିଶ୍ଚିତ ଦିଅନ୍ତୁ)',
      jobIdHeading: 'ID / ଡ୍ରାଇଭିଂ ଲାଇସେନ୍ସ ଫଟୋ ପ୍ରମାଣ',
      jobProofAttached: 'ଫଟୋ ପ୍ରମାଣ ଲାଗିଛି',
      jobProofMissing: 'ଫଟୋ ପ୍ରମାଣ ନାହିଁ — ଏବେ ଅପଲୋଡ୍ କରନ୍ତୁ',
      jobSaveProof: 'ଫଟୋ ପ୍ରମାଣ ସେଭ୍ କରନ୍ତୁ',
      jobKitchenSteps: [
        'ସଫା ସୁତୁରା ଭାବେ ତାଜା ଖାଦ୍ୟ ରାନ୍ଧନ୍ତୁ।',
        'ଖାଦ୍ୟ ଗରମ ଅଛି କି ନାହିଁ ଦେଖି ଭଲ ଭାବେ ପ୍ୟାକ୍ କରନ୍ତୁ, ଯେମିତି ଢଳି ନ ଯାଏ।',
        'ଡେଲିଭରି ଭାଇଙ୍କୁ ଦେବା ପୂର୍ବରୁ ବ୍ୟାଗ୍‌ରେ Progy ସିଲ୍ କୋଡ୍ ଲଗାନ୍ତୁ।',
        'ଆପଣଙ୍କ FSSAI ସାର୍ଟିଫିକେଟ୍‌ର ସଫା ଫଟୋ ଏଠାରେ ପ୍ରମାଣ ଭାବେ ଅପଲୋଡ୍ କରନ୍ତୁ।',
      ],
      jobDeliverySteps: [
        'ବ୍ୟାଗ୍ ନେବା ପୂର୍ବରୁ ସିଲ୍ ଠିକ୍ ଅଛି କି ନାହିଁ ଭଲ ଭାବେ ଦେଖନ୍ତୁ।',
        'ବ୍ୟାଗ୍‌କୁ ସବୁବେଳେ ସିଧା ରଖି ଥର୍ମାଲ୍ ବ୍ୟାଗ୍‌ରେ ନିଅନ୍ତୁ।',
        'ଗ୍ରାହକଙ୍କୁ ଦେବା ବେଳେ ଫଟୋ ଉଠାନ୍ତୁ ଓ 4 ଅଙ୍କ OTP ନିଅନ୍ତୁ।',
        'ଆପଣଙ୍କ ଡ୍ରାଇଭିଂ ଲାଇସେନ୍ସ / ID ର ସଫା ଫଟୋ ଏଠାରେ ପ୍ରମାଣ ଭାବେ ଅପଲୋଡ୍ କରନ୍ତୁ।',
      ],
      jobCustomerSteps: [
        'ପସନ୍ଦର ଖାଦ୍ୟ ବାଛନ୍ତୁ, Veg / Non-Veg ଦେଖନ୍ତୁ, UPI ବା COD ରେ ପେମେଣ୍ଟ କରନ୍ତୁ।',
        'ରାନ୍ଧିବା ଠାରୁ ଘରେ ପହଞ୍ଚିବା ପର୍ଯ୍ୟନ୍ତ ଅର୍ଡର ଟ୍ରାକ୍ କରନ୍ତୁ।',
        'ବ୍ୟାଗ୍‌ର ସିଲ୍ ଠିକ୍ ଅଛି ଦେଖି 4 ଅଙ୍କ OTP ଦିଅନ୍ତୁ।',
        'ଖାଦ୍ୟ ଢଳିଥିଲେ ବା କମ୍ ଥିଲେ ଫଟୋ ଉଠାଇ ସହାୟତା ମାଗନ୍ତୁ।',
      ],
      kdsTitle: 'କିଚେନ୍ ଡିସପ୍ଲେ ସିଷ୍ଟମ୍ (KDS)',
      profileSettings: 'ପ୍ରୋଫାଇଲ୍ ଓ ସେଟିଙ୍ଗ୍‌ସ୍',
      continueSendOtp: 'ଆଗକୁ ବଢ଼ନ୍ତୁ ଓ OTP ପଠାନ୍ତୁ',
      otpStepTitle: 'ଇମେଲ୍ OTP ଯାଞ୍ଚ କରନ୍ତୁ',
      otpStepDesc: '6 ଅଙ୍କ OTP ପଠାଯାଇଛି ଏହି ଇମେଲ୍‌କୁ:',
      verifyContinue: 'ଯାଞ୍ଚ କରନ୍ତୁ ଓ ଖୋଲନ୍ତୁ',
      backToLogin: 'ପଛକୁ',
      changePassword: 'ପାସ୍‌ୱାର୍ଡ ବଦଳାନ୍ତୁ',
      currentPassword: 'ବର୍ତ୍ତମାନର ପାସ୍‌ୱାର୍ଡ',
      newPassword: 'ନୂଆ ପାସ୍‌ୱାର୍ଡ',
      confirmPassword: 'ପାସ୍‌ୱାର୍ଡ ପୁଣି ଲେଖନ୍ତୁ',
      updatePassword: 'ପାସ୍‌ୱାର୍ଡ ଅପଡେଟ୍ କରନ୍ତୁ',
      forgotResetTitle: 'ପାସ୍‌ୱାର୍ଡ ଭୁଲିଗଲେ? ଇମେଲ୍ OTP ରେ ବଦଳାନ୍ତୁ',
      sendResetOtp: 'ରିସେଟ୍ OTP ପଠାନ୍ତୁ',
      resetPasswordBtn: 'OTP ଯାଞ୍ଚ କରି ପାସ୍‌ୱାର୍ଡ ବଦଳାନ୍ତୁ',
      defaultAddress: 'ଡିଫଲ୍ଟ ଠିକଣା',
      offlineNotice: 'ଅଫଲାଇନ୍ ମୋଡ୍ — କ୍ୟାଶ୍ ହୋଇଥିବା ମେନୁ ଓ ଶେଷ ଅର୍ଡର ଦେଖାଯାଉଛି।',
      statusPlaced: 'ଅର୍ଡର ଦିଆଗଲା',
      statusPreparing: 'ପ୍ରସ୍ତୁତି ଚାଲିଛି',
      statusReady: 'ପିକଅପ୍ ପାଇଁ ପ୍ରସ୍ତୁତ',
      statusOut: 'ଡେଲିଭରି ପାଇଁ ବାହାରିଛି',
      statusDelivered: 'ପହଞ୍ଚିଗଲା',
    },
    hi: {
      browse: 'ब्राउज़ करें',
      dailyMeals: 'दैनिक भोजन',
      trackTrace: 'ट्रैक करें',
      orders: 'ऑर्डर',
      settings: 'सेटिंग्स',
      downloadApp: 'ऐप डाउनलोड',
      job: 'काम (Job)',
      contract: 'समझौता',
      activeOrders: 'चालू ऑर्डर',
      menuStock: 'मेनू व स्टॉक',
      payoutLedger: 'भुगतान हिसाब',
      pickups: 'पिकअप',
      activeDelivery: 'चालू डिलीवरी',
      earnings: 'कमाई',
      overview: 'ओवरव्यू',
      branches: 'शाखाएं',
      fssaiAudit: 'FSSAI जांच',
      disputes: 'विवाद (50%)',
      roleCustomer: 'ग्राहक',
      roleKitchen: 'किचन पार्टनर',
      roleDelivery: 'डिलीवरी पार्टनर',
      roleOwner: 'मालिक',
      searchPlaceholder: 'व्यंजन, सामग्री, तीखापन खोजें...',
      sidesHeading: 'साइड्स, डिप्स और ऐड-ऑन',
      cartTitle: 'कार्ट और चेकआउट',
      placeOrder: 'सील्ड ऑर्डर दें',
      saveSettings: 'सेव और अपडेट',
      favorites: 'पसंदीदा',
      reorder: 'दोबारा ऑर्डर',
      busyMode: 'व्यस्त मोड',
      helpSupport: 'सहायता व समर्थन',
      privacyPolicy: 'गोपनीयता नीति',
      clearData: 'लोकल डेटा साफ करें',
      logout: 'लॉग आउट',
      savedDeviceNote: 'आपके फोन पर अपने आप सेव होता है',
      accountDetails: 'नाम, ईमेल व फोन नंबर',
      fullName: 'पूरा नाम',
      emailAddress: 'ईमेल पता',
      phoneNumber: 'फोन नंबर (10 अंक)',
      languageSection: 'भाषा चुनें',
      notificationsSection: 'ऐप व अलर्ट',
      orderAlerts: 'ऑर्डर अलर्ट',
      soundEffects: 'आवाज़ अलर्ट',
      darkTheme: 'डार्क मोड',
      multiBranch: 'मल्टी-ब्रांच सिस्टम',
      dietaryDefaults: 'खान-पान पसंद',
      allergyExclusions: 'एलर्जी / परहेज',
      supportLegal: 'सहायता व नियम',
      signIn: 'लॉग इन',
      createAccount: 'नया खाता',
      forgotPassword: 'पासवर्ड भूल गए?',
      selectRole: 'अपनी भूमिका चुनें',
      passwordLabel: 'पासवर्ड',
      confirmPasswordLabel: 'पासवर्ड दोबारा लिखें',
      sendOtp: '6 अंक OTP भेजें',
      verifyOtp: 'OTP जांचें',
      emailVerified: 'ईमेल सत्यापित',
      verificationRequired: 'जांच ज़रूरी है',
      uploadFssai: 'FSSAI लाइसेंस फोटो सबूत (ज़रूरी)',
      uploadId: 'ID / ड्राइविंग लाइसेंस फोटो (ज़रूरी)',
      jobTitle: 'काम व नियम (Job)',
      jobSub: 'आसान भाषा में काम के नियम और ज़रूरी FSSAI / ID फोटो सबूत।',
      jobOpenBtn: 'काम (Job) व FSSAI फोटो खोलें',
      jobKitchenHeading: 'किचन काम के आसान नियम',
      jobDeliveryHeading: 'डिलीवरी काम के आसान नियम',
      jobCustomerHeading: 'ग्राहक सुरक्षा जानकारी',
      jobFssaiHeading: 'FSSAI फोटो सबूत (ज़रूरी)',
      jobIdHeading: 'ID / ड्राइविंग लाइसेंस फोटो सबूत',
      jobProofAttached: 'फोटो सबूत लगा है',
      jobProofMissing: 'फोटो सबूत बाकी है — अभी अपलोड करें',
      jobSaveProof: 'फोटो सबूत सेव करें',
      jobKitchenSteps: [
        'साफ़-सुथरे तरीके से ताज़ा खाना बनाएं।',
        'तापमान जांचें और अच्छे से पैक करें ताकि खाना गिरे नहीं।',
        'पिकअप से पहले हर बैग पर Progy सील कोड लगाएं।',
        'स्वीकृति के लिए अपना साफ़ FSSAI सर्टिफिकेट फोटो यहां अपलोड करें।',
      ],
      jobDeliverySteps: [
        'बैग लेने से पहले जांचें कि सील सही है।',
        'बैग हमेशा सीधा थर्मल बैग में रखें।',
        'डिलीवरी पर फोटो लें और 4 अंक का OTP जांचें।',
        'अपना साफ़ ड्राइविंग लाइसेंस / ID फोटो यहां अपलोड करें।',
      ],
      jobCustomerSteps: [
        'पसंदीदा व्यंजन चुनें, Veg / Non-Veg देखें और UPI / COD से भुगतान करें।',
        'किचन से घर तक अपना ऑर्डर लाइव ट्रैक करें।',
        'सील जांचकर 4 अंक का OTP बताएं।',
        'खाना गिरने या कमी पर फोटो सबूत अपलोड करें।',
      ],
      kdsTitle: 'किचन डिस्प्ले सिस्टम (KDS)',
      profileSettings: 'प्रोफ़ाइल व सेटिंग्स',
      continueSendOtp: 'आगे बढ़ें और OTP भेजें',
      otpStepTitle: 'अपना ईमेल सत्यापित करें',
      otpStepDesc: '6 अंक का OTP भेजा गया है:',
      verifyContinue: 'जांचें और आगे बढ़ें',
      backToLogin: 'पीछे',
      changePassword: 'पासवर्ड बदलें',
      currentPassword: 'मौजूदा पासवर्ड',
      newPassword: 'नया पासवर्ड',
      confirmPassword: 'पासवर्ड दोबारा लिखें',
      updatePassword: 'पासवर्ड अपडेट करें',
      forgotResetTitle: 'पासवर्ड भूल गए? ईमेल OTP से बदलें',
      sendResetOtp: 'रीसेट OTP भेजें',
      resetPasswordBtn: 'OTP जांचें और पासवर्ड बदलें',
      defaultAddress: 'डिफ़ॉल्ट पता',
      offlineNotice: 'ऑफलाइन मोड — कैश किया हुआ मेनू व अंतिम ऑर्डर दिख रहा है।',
      statusPlaced: 'ऑर्डर प्लेस हुआ',
      statusPreparing: 'तैयार हो रहा है',
      statusReady: 'पिकअप के लिए तैयार',
      statusOut: 'डिलीवरी के लिए निकला',
      statusDelivered: 'डिलीवर हुआ',
    },
  };

  const DEFAULT_SETTINGS = {
    fullName: '',
    email: '',
    countryCode: '+91',
    phone: '',
    language: 'en',
    orderAlerts: true,
    soundEffects: true,
    theme: 'light',
    defaultDietaryFilter: 'All', // All | Veg | Non-Veg | Vegan | No Onion-Garlic
    allergyExclusions: [],
    customAllergy: '',
    multiBranchEnabled: true,
    activeBranchId: 'br_bbsr_central',
  };

  function load() {
    try {
      const raw = localStorage.getItem(SETTINGS_KEY);
      if (!raw) return { ...DEFAULT_SETTINGS };
      const parsed = JSON.parse(raw);
      return {
        ...DEFAULT_SETTINGS,
        ...parsed,
        allergyExclusions: Array.isArray(parsed.allergyExclusions) ? parsed.allergyExclusions : [],
      };
    } catch {
      return { ...DEFAULT_SETTINGS };
    }
  }

  let state = load();
  const listeners = new Set();

  function persist() {
    try {
      localStorage.setItem(SETTINGS_KEY, JSON.stringify(state));
    } catch {}
  }

  function applyTheme(theme = state.theme) {
    const t = theme === 'dark' ? 'dark' : 'light';
    if (document.documentElement) {
      document.documentElement.setAttribute('data-theme', t);
      document.documentElement.setAttribute('lang', state.language || 'en');
      document.documentElement.setAttribute('dir', state.language === 'ur' ? 'rtl' : 'ltr');
    }
    const metaTheme = document.querySelector('meta[name="theme-color"]');
    if (metaTheme) metaTheme.setAttribute('content', t === 'dark' ? '#0F172A' : '#EA580C');
  }

  function emit() {
    applyTheme(state.theme);
    listeners.forEach((fn) => {
      try { fn({ ...state }); } catch {}
    });
  }

  function playBeep(kind = 'info') {
    if (!state.soundEffects) return;
    try {
      const AudioCtx = window.AudioContext || window.webkitAudioContext;
      if (!AudioCtx) return;
      const ctx = new AudioCtx();
      const osc = ctx.createOscillator();
      const gain = ctx.createGain();
      osc.type = kind === 'error' ? 'sawtooth' : kind === 'kds' ? 'triangle' : 'sine';
      osc.frequency.value = kind === 'kds' ? 880 : kind === 'success' ? 660 : kind === 'error' ? 240 : 520;
      gain.gain.value = kind === 'kds' ? 0.08 : 0.045;
      osc.connect(gain);
      gain.connect(ctx.destination);
      osc.start();
      setTimeout(() => {
        osc.stop();
        ctx.close?.();
      }, kind === 'kds' ? 240 : 130);
    } catch {}
  }

  function validateEmail(email) {
    const clean = String(email || '').trim();
    return /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(clean);
  }

  function validatePhone10(phone) {
    const digits = String(phone || '').replace(/\D/g, '');
    return /^\d{10}$/.test(digits);
  }

  function getLabels(lang = state.language) {
    return UI_LABELS[lang] || UI_LABELS.en;
  }

  applyTheme(state.theme);

  window.ProgySettingsStore = {
    SETTINGS_KEY,
    COUNTRY_CODES,
    ALLERGY_OPTIONS,
    DEFAULT_DIET_FILTERS,
    get() {
      return { ...state, allergyExclusions: [...state.allergyExclusions] };
    },
    update(patch) {
      state = { ...state, ...patch };
      persist();
      emit();
      return this.get();
    },
    toggleAllergy(name) {
      const set = new Set(state.allergyExclusions);
      if (set.has(name)) set.delete(name);
      else set.add(name);
      return this.update({ allergyExclusions: Array.from(set) });
    },
    reset() {
      state = { ...DEFAULT_SETTINGS };
      try { localStorage.removeItem(SETTINGS_KEY); } catch {}
      emit();
      return this.get();
    },
    subscribe(fn) {
      listeners.add(fn);
      return () => listeners.delete(fn);
    },
    validateEmail,
    validatePhone10,
    applyTheme,
    playBeep,
    getLabels,
  };
})();
