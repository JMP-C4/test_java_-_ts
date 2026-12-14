import type { UsuarioSesion } from './types';

export function aplicarPermisos(usuario: UsuarioSesion): void {
  document.querySelectorAll<HTMLElement>('[data-admin]').forEach((el) => {
    el.hidden = usuario.rol !== 'ADMIN';
  });
  document.querySelectorAll<HTMLElement>('[data-cajero]').forEach((el) => {
    el.hidden = usuario.rol !== 'CAJERO';
  });
}

export function esAdmin(usuario: UsuarioSesion): boolean {
  return usuario.rol === 'ADMIN';
}
