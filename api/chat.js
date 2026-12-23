/**
 * Vercel Serverless API Proxy for Progy Gemini AI Concierge & Cart Meal Pairing.
 * Endpoint: POST /api/chat
 * Environment variable required on Vercel: GEMINI_API_KEY (optional: GEMINI_MODEL)
 * Never exposes the API key to the browser and handles CORS + rate limits cleanly.
 */

const ALLOWED_METHODS = 'POST, OPTIONS';
const DEFAULT_MODEL = 'gemini-2.5-flash';

function setCorsHeaders(req, res) {
  const origin = req.headers?.origin || '*';
  res.setHeader('Access-Control-Allow-Origin', origin);
  res.setHeader('Vary', 'Origin');
  res.setHeader('Access-Control-Allow-Methods', ALLOWED_METHODS);
  res.setHeader('Access-Control-Allow-Headers', 'Content-Type, Authorization');
  res.setHeader('Access-Control-Max-Age', '86400');
}

function buildFallbackReply({ mode, diet, allergies, cart = [], language = 'en' }) {
  const hasCart = Array.isArray(cart) && cart.length > 0;
  const allergyText = Array.isArray(allergies) && allergies.length
    ? ` (honoring ${allergies.join(', ')})`
    : '';
  if (mode === 'pairing' && hasCart) {
    const mainItem = cart[0]?.name || 'your meal';
    const suggestion = diet === 'Vegan'
      ? 'Mint-Coriander Chutney + Fresh Kachumber Salad + Nimbu Pani'
      : 'Cooling Boondi Raita + Mint-Coriander Chutney + Masala Chaas';
    if (language === 'or') {
      return `${mainItem} ସହିତ ${suggestion} ଭଲ ଲାଗିବ${allergyText}। ଲାଇଭ୍ AI ପାଇଁ Vercel ରେ GEMINI_API_KEY ସେଟ୍ କରନ୍ତୁ।`;
    }
    if (language === 'hi') {
      return `${mainItem} के साथ ${suggestion} बढ़िया जोड़ी रहेगी${allergyText}। लाइव AI उत्तरों के लिए Vercel पर GEMINI_API_KEY सेट करें।`;
    }
    return `Great pairing for ${mainItem}: try ${suggestion}${allergyText}. You can also request mild spice or swap garlic naan for butter roti at checkout.`;
  }
  if (language === 'or') {
    return `ଆଜି ଆପଣଙ୍କ ବଜେଟ୍ ଓ ${diet || 'All'} ପସନ୍ଦ ଅନୁସାରେ ଘରୋଇ ଥାଳି କିମ୍ବା ପନିର ହାଣ୍ଡି ବିରିୟାନୀ ଚେଷ୍ଟା କରନ୍ତୁ${allergyText}।`;
  }
  if (language === 'hi') {
    return `आपके बजट और ${diet || 'All'} पसंद के अनुसार आज होम वेज थाली या पनीर हांडी बिरयानी सबसे बढ़िया विकल्प है${allergyText}।`;
  }
  return `Based on your ${diet || 'All'} preference${allergyText}, try Everyday Home Veg Thali (₹150) or Subz Saffron Paneer Handi Biryani (₹240), paired with cooling Boondi Raita & Mint Chutney.`;
}

function sanitizeList(val, maxLen = 12) {
  if (!Array.isArray(val)) return [];
  return val
    .slice(0, maxLen)
    .map((item) => (typeof item === 'string' ? item.trim().slice(0, 140) : JSON.stringify(item).slice(0, 180)))
    .filter(Boolean);
}

module.exports = async function handler(req, res) {
  setCorsHeaders(req, res);

  if (req.method === 'OPTIONS') {
    return res.status(204).end();
  }
  if (req.method !== 'POST') {
    return res.status(405).json({ error: 'Method not allowed. Use POST.' });
  }

  let body = req.body;
  if (typeof body === 'string') {
    try {
      body = JSON.parse(body);
    } catch {
      return res.status(400).json({ error: 'Invalid JSON payload.' });
    }
  }
  body = body || {};

  const message = String(body.message || '').trim().slice(0, 600);
  const mode = body.mode === 'pairing' ? 'pairing' : 'concierge';
  const language = String(body.language || 'en').slice(0, 8);
  const branch = String(body.branch || 'All Branches').slice(0, 100);
  const diet = String(body.diet || 'All').slice(0, 40);
  const budget = Number.isFinite(Number(body.budget)) && Number(body.budget) > 0 ? Number(body.budget) : 350;
  const allergies = sanitizeList(body.allergies, 8);
  const cart = Array.isArray(body.cart) ? body.cart.slice(0, 10) : [];
  const menu = sanitizeList(body.menu, 20);

  if (!message && mode !== 'pairing') {
    return res.status(400).json({ error: 'Please enter a message for the Progy AI Concierge.' });
  }

  const apiKey = process.env.GEMINI_API_KEY;
  if (!apiKey) {
    return res.status(503).json({
      source: 'fallback',
      fallback: true,
      retryable: false,
      error: 'GEMINI_API_KEY is not configured on the server.',
      reply: buildFallbackReply({ mode, diet, allergies, cart, language }),
    });
  }

  const langMap = {
    en: 'English',
    or: 'Odia (ଓଡ଼ିଆ)',
    hi: 'Hindi (हिन्दी)',
    te: 'Telugu (తెలుగు)',
    bn: 'Bengali (বাংলা)',
    sbp: 'Sambalpuri',
    ur: 'Urdu (اردو)',
    sat: 'Santali',
  };
  const targetLang = langMap[language] || 'English';

  const cartSummary = cart.length
    ? cart.map((c) => `${c.qty || 1}x ${c.name || 'Item'} (₹${c.price || 0}${c.opt ? ', ' + c.opt : ''})`).join('; ')
    : 'Empty cart';

  const systemInstruction = [
    'You are Progy AI Concierge, a friendly Odisha-focused food discovery and meal pairing assistant.',
    `Always respond concisely (max 4 short sentences or crisp bullets) in ${targetLang}.`,
    'Never bleed into order tracking, disputes, refunds, or account settings — keep focus strictly on food picks, sides/dips/drinks pairings, spice-level tweaks, and ingredient swaps.',
    `Active branch: ${branch}. Dietary filter: ${diet}. Budget target: ₹${budget}. Exclusions/Allergies: ${allergies.length ? allergies.join(', ') : 'None'}.`,
    `Current cart: ${cartSummary}.`,
    menu.length ? `Available menu highlights: ${menu.join(' | ')}` : '',
  ].filter(Boolean).join('\n');

  const userPrompt = mode === 'pairing'
    ? (message || `Suggest 2 ideal sides, dips, or drinks from the menu to pair with my cart (${cartSummary}), plus one spice-level tip or ingredient swap honoring my diet and exclusions.`)
    : message;

  const model = process.env.GEMINI_MODEL || DEFAULT_MODEL;
  const endpoint = `https://generativelanguage.googleapis.com/v1beta/models/${encodeURIComponent(model)}:generateContent?key=${encodeURIComponent(apiKey)}`;

  try {
    const controller = new AbortController();
    const timer = setTimeout(() => controller.abort(), 14000);
    const upstream = await fetch(endpoint, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      signal: controller.signal,
      body: JSON.stringify({
        system_instruction: { parts: [{ text: systemInstruction }] },
        contents: [{ role: 'user', parts: [{ text: userPrompt }] }],
        generationConfig: {
          temperature: 0.6,
          maxOutputTokens: 320,
        },
      }),
    });
    clearTimeout(timer);

    if (upstream.status === 429) {
      return res.status(429).json({
        source: 'fallback',
        fallback: true,
        retryable: true,
        error: 'AI concierge is temporarily rate-limited. Please retry in a few seconds.',
        reply: buildFallbackReply({ mode, diet, allergies, cart, language }),
      });
    }

    if (!upstream.ok) {
      return res.status(502).json({
        source: 'fallback',
        fallback: true,
        retryable: true,
        error: `Upstream AI error (HTTP ${upstream.status}).`,
        reply: buildFallbackReply({ mode, diet, allergies, cart, language }),
      });
    }

    const payload = await upstream.json();
    const reply = payload?.candidates?.[0]?.content?.parts
      ?.map((p) => p?.text || '')
      .join('')
      .trim();

    if (!reply) {
      return res.status(200).json({
        source: 'fallback',
        fallback: true,
        retryable: true,
        reply: buildFallbackReply({ mode, diet, allergies, cart, language }),
      });
    }

    return res.status(200).json({
      source: 'gemini',
      fallback: false,
      model,
      reply,
    });
  } catch (err) {
    const isAbort = err && err.name === 'AbortError';
    return res.status(504).json({
      source: 'fallback',
      fallback: true,
      retryable: true,
      error: isAbort ? 'AI request timed out. Please retry.' : 'Network error reaching AI service.',
      reply: buildFallbackReply({ mode, diet, allergies, cart, language }),
    });
  }
};
