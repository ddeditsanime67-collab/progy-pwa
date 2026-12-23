/**
 * Vercel Serverless API: Error & Failed-Payment Alert Hook
 * Endpoint: POST /api/alerts
 *
 * Logs structured telemetry to Vercel logs and forwards critical failures
 * (failed payments, API errors, policy breaches) to process.env.ALERT_WEBHOOK_URL
 * if configured (Slack / Discord / PagerDuty / custom webhook).
 */
const RATE_LIMIT_WINDOW_MS = 60_000;
const RATE_LIMIT_MAX_REQUESTS = 20;
const ipBuckets = new Map();

function isRateLimited(ip) {
  const now = Date.now();
  const fresh = (ipBuckets.get(ip) || []).filter((ts) => now - ts < RATE_LIMIT_WINDOW_MS);
  if (fresh.length >= RATE_LIMIT_MAX_REQUESTS) {
    ipBuckets.set(ip, fresh);
    return true;
  }
  fresh.push(now);
  ipBuckets.set(ip, fresh);
  return false;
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
    return res.status(429).json({ error: 'Alert rate limit exceeded' });
  }

  try {
    const body = typeof req.body === 'string' ? JSON.parse(req.body || '{}') : (req.body || {});
    const event = {
      type: String(body.type || 'CLIENT_ERROR').slice(0, 64),
      message: String(body.message || 'Unspecified event').slice(0, 400),
      orderId: body.orderId ? String(body.orderId).slice(0, 64) : undefined,
      role: body.role ? String(body.role).slice(0, 32) : undefined,
      at: new Date().toISOString(),
    };
    console.error('[PROGY_ALERT]', JSON.stringify(event));

    // Set ALERT_WEBHOOK_URL in Vercel Environment Variables to receive real-time alerts.
    const webhookUrl = process.env.ALERT_WEBHOOK_URL;
    if (webhookUrl) {
      await fetch(webhookUrl, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          text: `[Progy ${event.type}] ${event.message}${event.orderId ? ` (${event.orderId})` : ''}`,
          event,
        }),
      }).catch((e) => console.error('[ALERT_WEBHOOK_FORWARD_ERROR]', e?.message));
    }

    return res.status(200).json({ ok: true, logged: true });
  } catch (err) {
    console.error('[PROGY_ALERT_HANDLER_ERROR]', err);
    return res.status(500).json({ error: 'Failed to log alert' });
  }
};
