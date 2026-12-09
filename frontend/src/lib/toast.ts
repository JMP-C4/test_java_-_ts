type TipoToast = 'ok' | 'error' | 'info';

export function toast(mensaje: string, tipo: TipoToast = 'info'): void {
  const host = document.getElementById('toasts');
  if (!host) return;

  const el = document.createElement('div');
  el.className = `toast toast-${tipo}`;
  el.setAttribute('role', 'status');

  const punto = document.createElement('span');
  punto.className = 'toast-dot';

  const texto = document.createElement('span');
  texto.textContent = mensaje;

  el.append(punto, texto);
  host.appendChild(el);

  window.setTimeout(() => {
    el.classList.add('toast-out');
    window.setTimeout(() => el.remove(), 220);
  }, 3600);
}
