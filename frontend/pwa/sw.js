// O service worker: um programa que o navegador deixa entre as telas e a internet.
// Ele guarda só as telas (HTML, CSS, JS, fontes e ícones). Os dados da ficha quem guarda é src/api/guardado.ts.
// ARQUIVOS e VERSAO são preenchidos pelo vite.config.ts a cada build.
const ARQUIVOS = __ARQUIVOS__
const GAVETA = 'flyrpg-telas-__VERSAO__'

self.addEventListener('install', (evento) => {
  evento.waitUntil(
    caches
      .open(GAVETA)
      .then((gaveta) => gaveta.addAll(ARQUIVOS.map((a) => new Request(a, { cache: 'reload' }))))
      .then(() => self.skipWaiting()),
  )
})

self.addEventListener('activate', (evento) => {
  // As telas de versões antigas saem; a ficha guardada fica
  evento.waitUntil(
    caches
      .keys()
      .then((nomes) => Promise.all(nomes.filter((n) => n.startsWith('flyrpg-telas-') && n !== GAVETA).map((n) => caches.delete(n))))
      .then(() => self.clients.claim()),
  )
})

self.addEventListener('fetch', (evento) => {
  const { request } = evento
  const { origin, pathname } = new URL(request.url)
  if (request.method !== 'GET' || origin !== self.location.origin || /^\/(api|ws|swagger-ui|v3)\b/.test(pathname)) return

  if (request.mode === 'navigate') {
    // Com internet, sempre a página nova; sem, a guardada. O React escolhe a tela pelo endereço
    evento.respondWith(fetch(request).catch(() => caches.match('/')))
  } else {
    // ignoreVary: o servidor pode dizer que a resposta muda com o cabeçalho Origin, e aí o arquivo guardado não seria achado
    evento.respondWith(caches.match(request, { ignoreVary: true }).then((guardado) => guardado ?? fetch(request)))
  }
})
