import type { ApiErrorBody, UsuarioSesion } from './types';

const API_URL = (import.meta.env.PUBLIC_API_URL ?? 'http://localhost:8080/api').replace(/\/$/, '');
const TOKEN_KEY = 'mostrador_token';
const USER_KEY = 'mostrador_usuario';

export class ApiError extends Error {
  status: number;
  detalles: Record<string, string>;

  constructor(message: string, status: number, detalles: Record<string, string> = {}) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.detalles = detalles;
  }
}

export function getToken(): string | null {
  return localStorage.getItem(TOKEN_KEY);
}

export function getUsuario(): UsuarioSesion | null {
  const raw = localStorage.getItem(USER_KEY);
  if (!raw) return null;
  try {
    return JSON.parse(raw) as UsuarioSesion;
  } catch {
    return null;
  }
}

export function guardarSesion(token: string, usuario: UsuarioSesion): void {
  localStorage.setItem(TOKEN_KEY, token);
  localStorage.setItem(USER_KEY, JSON.stringify(usuario));
}

export function actualizarUsuario(usuario: UsuarioSesion): void {
  localStorage.setItem(USER_KEY, JSON.stringify(usuario));
}

export function cerrarSesion(): void {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(USER_KEY);
}

export function requerirSesion(): UsuarioSesion {
  const usuario = getUsuario();
  if (!getToken() || !usuario) {
    window.location.replace('/login');
    throw new Error('Sin sesión');
  }
  return usuario;
}

export async function api<T>(path: string, options: RequestInit = {}): Promise<T> {
  const headers = new Headers(options.headers);
  const token = getToken();

  if (options.body && !headers.has('Content-Type')) {
    headers.set('Content-Type', 'application/json');
  }
  if (token) {
    headers.set('Authorization', `Bearer ${token}`);
  }

  const response = await fetch(`${API_URL}${path}`, { ...options, headers });

  if (response.status === 401 && !path.startsWith('/auth/login')) {
    cerrarSesion();
    window.location.replace('/login');
    throw new ApiError('Tu sesión expiró. Inicia sesión de nuevo.', 401);
  }

  if (!response.ok) {
    let mensaje = `Error ${response.status}`;
    let detalles: Record<string, string> = {};
    try {
      const body = (await response.json()) as ApiErrorBody;
      mensaje = body.message || body.error || mensaje;
      detalles = body.detalles ?? {};
    } catch {
      // La respuesta no era JSON.
    }
    throw new ApiError(mensaje, response.status, detalles);
  }

  if (response.status === 204) {
    return undefined as T;
  }

  return (await response.json()) as T;
}

export function mensajeError(error: unknown): string {
  if (error instanceof ApiError) {
    const detalle = Object.values(error.detalles)[0];
    return detalle ? `${error.message}: ${detalle}` : error.message;
  }
  if (error instanceof Error) {
    return error.message;
  }
  return 'Ocurrió un error inesperado';
}
