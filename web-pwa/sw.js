const CACHE_NAME = 'progy-pwa-v10';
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
    caches.open(CACHE_NAME).then((cache) => cache.addAll(ASSETS)).then(() => {
      if (!self.registration.active) return self.skipWaiting();
    })
  );
});

self.addEventListener('message', (event) => {
  if (event.data && event.data.type === 'SKIP_WAITING') {
    self.skipWaiting();
  }
});

self.addEventListener('activate', (event) => {
  event.waitUntil(
    caches.keys().then((keys) =>
      Promise.all(keys.filter((k) => k !== CACHE_NAME).map((k) => caches.delete(k)))
    ).then(() => self.clients.claim())
  );
});

// Network-first for HTML/JS/CSS so auth & UI updates appear immediately;
// stale-while-revalidate for images; skip API calls, version.json, firebase-config.js, & APK downloads.
self.addEventListener('fetch', (event) => {
  if (event.request.method !== 'GET') return;
  const url = event.request.url.toLowerCase();
  if (url.includes('/api/') || url.includes('version.json') || url.includes('firebase-config.js') || url.endsWith('.apk')) return;

  const isShell = event.request.mode === 'navigate'
    || url.endsWith('.html')
    || url.endsWith('.js')
    || url.endsWith('.css')
    || url.endsWith('/')
    || url.endsWith('.webmanifest');

  if (isShell) {
    event.respondWith(
      fetch(event.request)
        .then((response) => {
          if (response && response.ok) {
            const copy = response.clone();
            caches.open(CACHE_NAME).then((cache) => cache.put(event.request, copy));
          }
          return response;
        })
        .catch(() => caches.match(event.request).then((c) => c || caches.match('./index.html')))
    );
    return;
  }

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
