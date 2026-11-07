document.addEventListener('htmx:configRequest', function (evt) {
  const token = document.querySelector('meta[name="_csrf"]')?.getAttribute('content');
  const header = document.querySelector('meta[name="_csrf_header"]')?.getAttribute('content');
  if (token && header) {
    evt.detail.headers[header] = token;
  }
});
