/**
 * Serverless API: Private Owner Authentication
 * Endpoint: POST /api/owner-auth
 *
 * Actions:
 *   - { action: 'login', email, password } -> verifies server-side OWNER_EMAIL & OWNER_PASSWORD
 *                                             (or OWNER_PASSWORD_HASH in "salt:scryptHex" format)
 *                                             and returns a signed HMAC session token held in memory.
 *   - { action: 'verify' }                 -> verifies Authorization: Bearer <token>
 *
 * Security Rules:
 *   - ZERO hardcoded emails or passwords in source code.
 *   - Set OWNER_EMAIL and OWNER_PASSWORD (or OWNER_PASSWORD_HASH) ONLY in your server Secrets / Env Vars.
 *   - Passwords are never logged, stored, or echoed back in responses.
 */
const crypto = require('node:crypto');

const RATE_LIMIT_WINDOW_MS = 15 * 60_000; // 15 minutes
const RATE_LIMIT_MAX_ATTEMPTS = 5; // strict brute-force limit per IP
const TOKEN_TTL_MS = 8 * 60 * 60_000; // 8 hours
const EPHEMERAL_SECRET = crypto.randomBytes(32).toString('hex');
const ipAttempts = new Map();

function isRateLimited(ip) {
  const now = Date.now();
  const fresh = (ipAttempts.get(ip) || []).filter((ts) => now - ts < RATE_LIMIT_WINDOW_MS);
  if (fresh.length >= RATE_LIMIT_MAX_ATTEMPTS) {
    ipAttempts.set(ip, fresh);
    return true;
  }
  fresh.push(now);
  ipAttempts.set(ip, fresh);
  return false;
}

function getSigningSecret() {
  return process.env.OTP_SECRET || EPHEMERAL_SECRET;
}

function timingSafeEqualStr(a, b) {
  const ba = Buffer.from(String(a));
  const bb = Buffer.from(String(b));
  if (ba.length !== bb.length) {
    // Compare against itself to keep timing flat before returning false.
    crypto.timingSafeEqual(ba, ba);
    return false;
  }
  return crypto.timingSafeEqual(ba, bb);
}

function verifyOwnerPassword(inputPassword) {
  const candidate = String(inputPassword || '');
  if (!candidate) return false;

  const storedHash = String(process.env.OWNER_PASSWORD_HASH || '').trim();
  if (storedHash && storedHash.includes(':')) {
    const [salt, expectedHex] = storedHash.split(':');
    if (!salt || !expectedHex) return false;
    const derivedHex = crypto.scryptSync(candidate, salt, 64).toString('hex');
    return timingSafeEqualStr(derivedHex, expectedHex);
  }

  const envPassword = String(process.env.OWNER_PASSWORD || '');
  if (!envPassword) return false;
  const salt = 'progy-owner-env-verify';
  const candDigest = crypto.scryptSync(candidate, salt, 32).toString('hex');
  const envDigest = crypto.scryptSync(envPassword, salt, 32).toString('hex');
  return timingSafeEqualStr(candDigest, envDigest);
}

function signSessionToken(email) {
  const exp = Date.now() + TOKEN_TTL_MS;
  const payload = Buffer.from(JSON.stringify({ role: 'OWNER', email, exp })).toString('base64url');
  const sig = crypto.createHmac('sha256', getSigningSecret()).update(payload).digest('base64url');
  return { token: `${payload}.${sig}`, expiresAt: exp };
}

function verifySessionToken(token) {
  const parts = String(token || '').split('.');
  if (parts.length !== 2) return null;
  const [payloadB64, sig] = parts;
  const expectedSig = crypto.createHmac('sha256', getSigningSecret()).update(payloadB64).digest('base64url');
  if (!timingSafeEqualStr(sig, expectedSig)) return null;
  try {
    const data = JSON.parse(Buffer.from(payloadB64, 'base64url').toString('utf8'));
    if (data.role !== 'OWNER' || !Number.isFinite(data.exp) || Date.now() > data.exp) return null;
    return data;
  } catch {
    return null;
  }
}

module.exports = async function handler(req, res) {
  const allowedOrigin = process.env.ALLOWED_ORIGIN || '';
  if (allowedOrigin) {
    res.setHeader('Access-Control-Allow-Origin', allowedOrigin);
    res.setHeader('Vary', 'Origin');
  } else if (req.headers.origin) {
    res.setHeader('Access-Control-Allow-Origin', req.headers.origin);
    res.setHeader('Vary', 'Origin');
  }
  res.setHeader('Access-Control-Allow-Methods', 'POST, OPTIONS');
  res.setHeader('Access-Control-Allow-Headers', 'Content-Type, Authorization');
  res.setHeader('Cache-Control', 'no-store');
  if (req.method === 'OPTIONS') return res.status(204).end();
  if (req.method !== 'POST') return res.status(405).json({ ok: false, error: 'Method not allowed' });

  const ip = String(req.headers['x-forwarded-for'] || req.socket?.remoteAddress || 'unknown').split(',')[0].trim();

  try {
    const body = typeof req.body === 'string' ? JSON.parse(req.body || '{}') : (req.body || {});
    const action = String(body.action || 'login');

    if (action === 'verify') {
      const authHeader = String(req.headers.authorization || '');
      const bearer = authHeader.startsWith('Bearer ') ? authHeader.slice(7).trim() : '';
      const verified = verifySessionToken(bearer);
      if (!verified) return res.status(401).json({ ok: false, error: 'Unauthorized' });
      return res.status(200).json({ ok: true, role: 'OWNER', email: verified.email, expiresAt: verified.exp });
    }

    if (isRateLimited(ip)) {
      return res.status(429).json({ ok: false, error: 'Too many sign-in attempts. Please wait 15 minutes.' });
    }

    const ownerEmail = String(process.env.OWNER_EMAIL || '').trim().toLowerCase();
    const hasPasswordConfigured = Boolean(process.env.OWNER_PASSWORD_HASH || process.env.OWNER_PASSWORD);
    if (!ownerEmail || !hasPasswordConfigured) {
      return res.status(503).json({ ok: false, code: 'OWNER_AUTH_NOT_CONFIGURED' });
    }

    const email = String(body.email || '').trim().toLowerCase();
    const password = String(body.password || '');

    const emailOk = timingSafeEqualStr(email, ownerEmail);
    const passwordOk = verifyOwnerPassword(password);

    if (!emailOk || !passwordOk) {
      return res.status(401).json({ ok: false, error: 'Invalid credentials.' });
    }

    // Clear failed attempt bucket on successful sign-in.
    ipAttempts.delete(ip);
    const { token, expiresAt } = signSessionToken(ownerEmail);
    return res.status(200).json({
      ok: true,
      role: 'OWNER',
      name: 'Owner',
      email: ownerEmail,
      token,
      expiresAt,
      verificationStatus: 'Verified',
    });
  } catch {
    return res.status(500).json({ ok: false, error: 'Authentication service error' });
  }
};
