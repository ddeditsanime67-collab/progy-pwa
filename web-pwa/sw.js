const CACHE_NAME = 'progy-pwa-v4';
const ASSETS = [
  './',
  './index.html',
  './styles.css',
  './settings-store.js',
  './app.js',
  './manifest.webmanifest',
  './assets/logo.jpg',
  './assets/hero.jpg',
  './assets/biryani.jpg',
  './assets/tiffin.jpg',
  './assets/veggies.jpg',
  './assets/icon-192.png',
  './assets/icon-512.png',
];

self.addEventListener('install', (event) => {
  event.waitUntil(
    caches.open(CACHE_NAME).then((cache) => cache.addAll(ASSETS)).then(() => self.skipWaiting())
  );
});

self.addEventListener('activate', (event) => {
  event.waitUntil(
    caches.keys().then((keys) =>
      Promise.all(keys.filter((k) => k !== CACHE_NAME).map((k) => caches.delete(k)))
    ).then(() => self.clients.claim())
  );
});

// Stale-while-revalidate for static assets & menu shell; skip API calls & APK downloads.
self.addEventListener('fetch', (event) => {
  if (event.request.method !== 'GET') return;
  const url = event.request.url.toLowerCase();
  if (url.includes('/api/') || url.includes('firebase-config.js') || url.endsWith('.apk')) return;

  event.respondWith(
    caches.open(CACHE_NAME).then(async (cache) => {
      const cached = await cache.match(event.request);
      const networkFetch = fetch(event.request)
        .then((response) => {
          if (response && response.ok) {
            cache.put(event.request, response.clone());
          }
          return response;
        })
        .catch(() => null);

      if (cached) {
        event.waitUntil(networkFetch);
        return cached;
      }
      const live = await networkFetch;
      return live || caches.match('./index.html');
    })
  );
});
