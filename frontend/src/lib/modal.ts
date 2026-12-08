export function abrirModal(id: string): void {
  const modal = document.getElementById(id);
  if (!modal) return;
  modal.classList.add('open');
  modal.setAttribute('aria-hidden', 'false');
  document.body.classList.add('modal-open');
}

export function cerrarModal(id: string): void {
  const modal = document.getElementById(id);
  if (!modal) return;
  modal.classList.remove('open');
  modal.setAttribute('aria-hidden', 'true');
  if (!document.querySelector('.modal.open')) {
    document.body.classList.remove('modal-open');
  }
}

export function inicializarModales(): void {
  document.addEventListener('click', (event) => {
    const target = event.target as HTMLElement;
    const cerrar = target.closest('[data-close-modal]');
    if (cerrar) {
      const modal = cerrar.closest('.modal');
      if (modal) cerrarModal(modal.id);
      return;
    }
    if (target.classList.contains('modal')) {
      cerrarModal(target.id);
    }
  });

  document.addEventListener('keydown', (event) => {
    if (event.key === 'Escape') {
      document.querySelectorAll<HTMLElement>('.modal.open').forEach((modal) => {
        cerrarModal(modal.id);
      });
    }
  });
}
