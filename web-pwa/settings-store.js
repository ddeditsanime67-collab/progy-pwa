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

  const UI_LABELS = {
    en: {
      browse: 'Browse',
      dailyMeals: 'Daily Meals',
      trackTrace: 'Track & Trace',
      orders: 'Orders',
      settings: 'Settings',
      downloadApp: 'Download App',
      searchPlaceholder: 'Search kitchens, biryani, home tiffin, healthy bowls...',
      sidesHeading: 'Sides, Dips & Add-ons',
      cartTitle: 'Cart & Checkout',
      placeOrder: 'Place Sealed Order',
      saveSettings: 'Save & Update',
      aiConcierge: 'AI Concierge',
      favorites: 'Favorites',
      reorder: 'Reorder',
      busyMode: 'Busy Mode',
      helpSupport: 'Help & Support',
      privacyPolicy: 'Privacy Policy',
      clearData: 'Clear Local Data / Logout',
    },
    or: {
      browse: 'ଖୋଜନ୍ତୁ',
      dailyMeals: 'ଦୈନିକ ଭୋଜନ',
      trackTrace: 'ଟ୍ରାକ୍ କରନ୍ତୁ',
      orders: 'ଅର୍ଡରଗୁଡ଼ିକ',
      settings: 'ସେଟିଂସ୍',
      downloadApp: 'ଆପ୍ ଡାଉନଲୋଡ୍',
      searchPlaceholder: 'କିଚେନ୍, ବିରିୟାନୀ, ଟିଫିନ୍ ଖୋଜନ୍ତୁ...',
      sidesHeading: 'ସାଇଡ୍ସ, ଡିପ୍ସ ଓ ଆଡ୍-ଅନ୍ସ',
      cartTitle: 'କାର୍ଟ ଓ ଚେକଆଉଟ୍',
      placeOrder: 'ଅର୍ଡର ପକ୍କା କରନ୍ତୁ',
      saveSettings: 'ସେଭ୍ ଓ ଅପଡେଟ୍',
      aiConcierge: 'AI ସହାୟକ',
      favorites: 'ପସନ୍ଦିତା',
      reorder: 'ପୁଣି ଅର୍ଡର',
      busyMode: 'ବ୍ୟସ୍ତ ମୋଡ୍',
      helpSupport: 'ସହାୟତା ଓ ସମର୍ଥନ',
      privacyPolicy: 'ଗୋପନୀୟତା ନୀତି',
      clearData: 'ଡାଟା ସଫା / ଲଗଆଉଟ୍',
    },
    hi: {
      browse: 'ब्राउज़ करें',
      dailyMeals: 'दैनिक भोजन',
      trackTrace: 'ट्रैक करें',
      orders: 'ऑर्डर',
      settings: 'सेटिंग्स',
      downloadApp: 'ऐप डाउनलोड',
      searchPlaceholder: 'किचन, बिरयानी, टिफिन खोजें...',
      sidesHeading: 'साइड्स, डिप्स और ऐड-ऑन',
      cartTitle: 'कार्ट और चेकआउट',
      placeOrder: 'सील्ड ऑर्डर दें',
      saveSettings: 'सेव और अपडेट',
      aiConcierge: 'AI सहायक',
      favorites: 'पसंदीदा',
      reorder: 'दोबारा ऑर्डर',
      busyMode: 'व्यस्त मोड',
      helpSupport: 'सहायता व समर्थन',
      privacyPolicy: 'गोपनीयता नीति',
      clearData: 'लोकल डेटा साफ / लॉगआउट',
    },
  };

  const DEFAULT_SETTINGS = {
    fullName: 'Ananya Das',
    email: 'ananya@progy.demo',
    countryCode: '+91',
    phone: '9000012345',
    language: 'en',
    orderAlerts: true,
    soundEffects: true,
    theme: 'light',
    defaultDietaryFilter: 'All', // All | Veg | Non-Veg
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
      osc.type = kind === 'error' ? 'sawtooth' : 'sine';
      osc.frequency.value = kind === 'success' ? 660 : kind === 'error' ? 240 : 520;
      gain.gain.value = 0.045;
      osc.connect(gain);
      gain.connect(ctx.destination);
      osc.start();
      setTimeout(() => {
        osc.stop();
        ctx.close?.();
      }, 130);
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

  // Apply theme immediately on script load
  applyTheme(state.theme);

  window.ProgySettingsStore = {
    SETTINGS_KEY,
    COUNTRY_CODES,
    ALLERGY_OPTIONS,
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
