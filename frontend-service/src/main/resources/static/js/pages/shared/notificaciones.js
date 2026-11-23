const URL_REGEX = /(https?:\/\/[^\s<>"']+)/g;
const TRAILING_PUNCTUATION = /[.,;:!?)]+$/;

function linkificarMensajes(root = document) {
  const mensajes = root.querySelectorAll('.notification-details p');
  mensajes.forEach(p => {
    if (p.dataset.linksProcessed === 'true') return;
    const texto = p.textContent || '';
    if (!URL_REGEX.test(texto)) {
      p.dataset.linksProcessed = 'true';
      return;
    }

    URL_REGEX.lastIndex = 0;
    const fragment = document.createDocumentFragment();
    let ultimoIndice = 0;
    let match;

    while ((match = URL_REGEX.exec(texto)) !== null) {
      const inicio = match.index;
      if (inicio > ultimoIndice) {
        fragment.appendChild(document.createTextNode(texto.slice(ultimoIndice, inicio)));
      }

      const rawUrl = match[0];
      const puntuacionFinal = rawUrl.match(TRAILING_PUNCTUATION)?.[0] || '';
      const urlLimpia = puntuacionFinal ? rawUrl.slice(0, -puntuacionFinal.length) : rawUrl;

      const enlace = document.createElement('a');
      enlace.href = urlLimpia;
      enlace.textContent = urlLimpia;
      enlace.className = 'notification-link';
      try {
        const parsed = new URL(urlLimpia);
        if (parsed.origin !== window.location.origin) {
          enlace.target = '_blank';
          enlace.rel = 'noopener noreferrer';
        }
      } catch (_) {
        enlace.target = '_blank';
        enlace.rel = 'noopener noreferrer';
      }

      fragment.appendChild(enlace);
      if (puntuacionFinal) {
        fragment.appendChild(document.createTextNode(puntuacionFinal));
      }

      ultimoIndice = inicio + rawUrl.length;
    }

    if (ultimoIndice < texto.length) {
      fragment.appendChild(document.createTextNode(texto.slice(ultimoIndice)));
    }

    p.replaceChildren(fragment);
    p.dataset.linksProcessed = 'true';
  });
}

document.addEventListener('htmx:configRequest', function (evt) {
  const token = document.querySelector('meta[name="_csrf"]')?.getAttribute('content');
  const header = document.querySelector('meta[name="_csrf_header"]')?.getAttribute('content');
  if (token && header) {
    evt.detail.headers[header] = token;
  }
});

document.addEventListener('htmx:afterSwap', function () {
  linkificarMensajes(document);
});

document.addEventListener('htmx:afterSettle', function () {
  linkificarMensajes(document);
});

linkificarMensajes(document);
