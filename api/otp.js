/**
 * Serverless API: Rate-Limited OTP Service
 * Endpoint: POST /api/otp
 *
 * Actions:
 *   - { action: 'send-email', email }              -> sends a 6-digit email verification OTP & signed token
 *   - { action: 'verify-email', email, otp, token }-> verifies 6-digit email OTP against signed token
 *   - { action: 'send', orderId, phone }           -> sends a 4-digit delivery handoff OTP & signed token
 *   - { action: 'verify', orderId, otp, token }    -> verifies 4-digit delivery handoff OTP
 *
 * Required/Optional Server Environment Variables (set in Vercel / host Secrets panel):
 *   - OTP_SECRET                 : random 32+ byte secret used to sign OTP tokens (ephemeral key used if unset)
 *   - EMAIL_OTP_PROVIDER_API_KEY : API key for Resend / SendGrid / Postmark email OTP delivery
 *   - EMAIL_OTP_FROM             : verified sender address (e.g. no-reply@yourdomain.com)
 *   - SMS_WEBHOOK_URL            : Twilio / MSG91 / Fast2SMS webhook URL for delivery SMS OTP
 *   - ALERT_WEBHOOK_URL          : Slack / Discord / PagerDuty webhook for abuse/rate-limit alerts
 *   - ALLOWED_ORIGIN             : exact web origin allowed via CORS (recommended in production)
 */
const crypto = require('node:crypto');

const RATE_LIMIT_WINDOW_MS = 60_000;
const RATE_LIMIT_MAX_REQUESTS = 10;
const EMAIL_OTP_TTL_MS = 10 * 60_000; // 10 minutes
const EMAIL_RESEND_COOLDOWN_MS = 60_000; // 60 seconds
const DELIVERY_OTP_TTL_MS = 2 * 60 * 60_000; // 2 hours

// In-memory ephemeral fallback secret per process (never a hardcoded literal).
const EPHEMERAL_SECRET = crypto.randomBytes(32).toString('hex');

// Note: In multi-instance serverless deployments, replace Maps with Upstash Redis / Vercel KV.
const ipBuckets = new Map();
const emailCooldowns = new Map();

function isRateLimited(ip) {
  const now = Date.now();
  const bucket = ipBuckets.get(ip) || [];
  const fresh = bucket.filter((ts) => now - ts < RATE_LIMIT_WINDOW_MS);
  if (fresh.length >= RATE_LIMIT_MAX_REQUESTS) {
    ipBuckets.set(ip, fresh);
    return true;
  }
  fresh.push(now);
  ipBuckets.set(ip, fresh);
  return false;
}

function getSecret() {
  return process.env.OTP_SECRET || EPHEMERAL_SECRET;
}

function signOtp(scope, identifier, otp, exp) {
  return crypto
    .createHmac('sha256', getSecret())
    .update(`${scope}:${identifier}:${otp}:${exp}`)
    .digest('hex');
}

function isValidEmail(email) {
  return /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(String(email || '').trim());
}

async function emitAlert(event, meta) {
  console.warn('[PROGY_OTP_ALERT]', JSON.stringify({ event, ...meta, at: new Date().toISOString() }));
  const url = process.env.ALERT_WEBHOOK_URL;
  if (!url) return;
  try {
    await fetch(url, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ text: `Progy OTP Alert: ${event}`, meta }),
    });
  } catch (err) {
    console.error('[PROGY_ALERT_WEBHOOK_FAILED]', err?.message);
  }
}

async function sendEmailOtpHook(email, otp) {
  const apiKey = process.env.EMAIL_OTP_PROVIDER_API_KEY;
  const from = process.env.EMAIL_OTP_FROM;
  if (!apiKey || !from) {
    // TODO: Configure EMAIL_OTP_PROVIDER_API_KEY and EMAIL_OTP_FROM to deliver emails via Resend/SendGrid/SMTP.
    return { delivered: false, reason: 'provider_not_configured' };
  }
  // TODO: Swap endpoint/payload if using SendGrid, Postmark, or SES instead of Resend.
  const resp = await fetch('https://api.resend.com/emails', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Bearer ${apiKey}`,
    },
    body: JSON.stringify({
      from,
      to: [email],
      subject: 'Your Progy verification code',
      text: `Your 6-digit Progy verification code is ${otp}. It expires in 10 minutes. Do not share this code with anyone.`,
    }),
  });
  if (!resp.ok) {
    let providerMsg = `Email provider error (status ${resp.status})`;
    try {
      const errJson = await resp.json();
      if (errJson && typeof errJson.message === 'string') {
        providerMsg = errJson.message.slice(0, 200);
      }
    } catch { /* ignore parse error */ }
    const err = new Error(providerMsg);
    err.statusCode = resp.status >= 400 && resp.status < 500 ? 400 : 502;
    throw err;
  }
  return { delivered: true };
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
  res.setHeader('Access-Control-Allow-Headers', 'Content-Type');
  if (req.method === 'OPTIONS') return res.status(204).end();
  if (req.method !== 'POST') return res.status(405).json({ error: 'Method not allowed' });

  const ip = String(req.headers['x-forwarded-for'] || req.socket?.remoteAddress || 'unknown').split(',')[0].trim();
  if (isRateLimited(ip)) {
    await emitAlert('RATE_LIMIT_EXCEEDED', { ip, route: '/api/otp' });
    return res.status(429).json({ error: 'Too many OTP requests. Please wait 60 seconds and try again.' });
  }

  try {
    const body = typeof req.body === 'string' ? JSON.parse(req.body || '{}') : (req.body || {});
    const action = String(body.action || 'send');

    // --- 6-digit Email Verification OTP (Login / Sign-Up / Password Reset) ---
    if (action === 'send-email') {
      const email = String(body.email || '').trim().toLowerCase();
      if (!isValidEmail(email)) {
        return res.status(400).json({ ok: false, error: 'Enter a valid email address.' });
      }
      const lastSent = emailCooldowns.get(email) || 0;
      const remainingMs = EMAIL_RESEND_COOLDOWN_MS - (Date.now() - lastSent);
      if (remainingMs > 0) {
        const retryAfterSec = Math.ceil(remainingMs / 1000);
        return res.status(429).json({
          ok: false,
          error: `Please wait ${retryAfterSec}s before requesting another OTP.`,
          retryAfterSec,
        });
      }

      const otp = String(crypto.randomInt(100000, 1000000));
      const exp = Date.now() + EMAIL_OTP_TTL_MS;
      const sig = signOtp('email', email, otp, exp);
      const token = `${exp}.${sig}`;

      const delivery = await sendEmailOtpHook(email, otp);

      if (!delivery.delivered) {
        return res.status(503).json({
          ok: false,
          code: 'EMAIL_PROVIDER_NOT_CONFIGURED',
          error: 'Email OTP delivery is not configured yet. Set EMAIL_OTP_PROVIDER_API_KEY and EMAIL_OTP_FROM on the server.',
        });
      }

      emailCooldowns.set(email, Date.now());

      return res.status(200).json({
        ok: true,
        email,
        token,
        expiresAt: exp,
        resendAfterSec: Math.ceil(EMAIL_RESEND_COOLDOWN_MS / 1000),
      });
    }

    if (action === 'verify-email') {
      const email = String(body.email || '').trim().toLowerCase();
      const otp = String(body.otp || '').replace(/\D/g, '');
      const token = String(body.token || '');
      const [expStr, sig] = token.split('.');
      const exp = Number(expStr);
      if (!isValidEmail(email) || !/^\d{6}$/.test(otp) || !sig || !Number.isFinite(exp)) {
        return res.status(400).json({ ok: false, error: 'Enter a valid 6-digit email OTP.' });
      }
      if (Date.now() > exp) {
        return res.status(410).json({ ok: false, error: 'OTP expired. Please request a new code.' });
      }
      const expected = signOtp('email', email, otp, exp);
      const match = sig.length === expected.length && crypto.timingSafeEqual(Buffer.from(sig), Buffer.from(expected));
      if (!match) {
        await emitAlert('INVALID_EMAIL_OTP_ATTEMPT', { ip, emailDomain: email.split('@')[1] || 'unknown' });
        return res.status(403).json({ ok: false, error: 'Incorrect 6-digit OTP. Please check your email and try again.' });
      }
      return res.status(200).json({ ok: true, verified: true, email });
    }

    // --- 4-digit Delivery Handoff OTP ---
    const orderId = String(body.orderId || '').trim().slice(0, 64);
    if (!orderId) return res.status(400).json({ error: 'Missing orderId' });

    if (action === 'send') {
      const otp = String(crypto.randomInt(1000, 10000));
      const exp = Date.now() + DELIVERY_OTP_TTL_MS;
      const sig = signOtp('delivery', orderId, otp, exp);
      const token = `${exp}.${sig}`;

      if (process.env.SMS_WEBHOOK_URL && body.phone) {
        fetch(process.env.SMS_WEBHOOK_URL, {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ to: body.phone, message: `Your Progy delivery OTP for ${orderId} is ${otp}.` }),
        }).catch((e) => console.error('[SMS_HOOK_ERROR]', e?.message));
      }

      return res.status(200).json({
        ok: true,
        orderId,
        token,
        expiresAt: exp,
        smsQueued: Boolean(process.env.SMS_WEBHOOK_URL && body.phone),
      });
    }

    if (action === 'verify') {
      const otp = String(body.otp || '').replace(/\D/g, '');
      const token = String(body.token || '');
      const [expStr, sig] = token.split('.');
      const exp = Number(expStr);
      if (!/^\d{4}$/.test(otp) || !sig || !Number.isFinite(exp)) {
        return res.status(400).json({ ok: false, error: 'Enter a valid 4-digit OTP.' });
      }
      if (Date.now() > exp) {
        return res.status(410).json({ ok: false, error: 'OTP expired. Request a new code.' });
      }
      const expected = signOtp('delivery', orderId, otp, exp);
      const match = sig.length === expected.length && crypto.timingSafeEqual(Buffer.from(sig), Buffer.from(expected));
      if (!match) {
        await emitAlert('INVALID_OTP_ATTEMPT', { ip, orderId });
        return res.status(403).json({ ok: false, error: 'Incorrect 4-digit OTP. Ask customer for the code.' });
      }
      return res.status(200).json({ ok: true, verified: true, orderId });
    }

    return res.status(400).json({ error: 'Unknown action' });
  } catch (err) {
    console.error('[PROGY_OTP_ERROR]', err?.message || err);
    const status = err?.statusCode || 500;
    const message = err?.statusCode ? err.message : 'Internal OTP server error';
    return res.status(status).json({ ok: false, error: message });
  }
};
