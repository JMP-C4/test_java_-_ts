const LOCALE = import.meta.env.PUBLIC_LOCALE ?? 'es-CO';
const CURRENCY = import.meta.env.PUBLIC_CURRENCY ?? 'COP';

const moneda = new Intl.NumberFormat(LOCALE, {
  style: 'currency',
  currency: CURRENCY,
  minimumFractionDigits: CURRENCY === 'COP' ? 0 : 2,
  maximumFractionDigits: CURRENCY === 'COP' ? 0 : 2,
});

const numero = new Intl.NumberFormat(LOCALE);

const compacto = new Intl.NumberFormat(LOCALE, {
  notation: 'compact',
  maximumFractionDigits: 1,
});

export function money(value: number | string | null | undefined): string {
  const n = Number(value ?? 0);
  return moneda.format(Number.isFinite(n) ? n : 0);
}

export function compact(value: number | string | null | undefined): string {
  return compacto.format(Number(value ?? 0));
}

export function num(value: number | string | null | undefined): string {
  return numero.format(Number(value ?? 0));
}

export function fechaHora(iso: string | null | undefined): string {
  if (!iso) return '—';
  return new Intl.DateTimeFormat(LOCALE, {
    dateStyle: 'medium',
    timeStyle: 'short',
  }).format(new Date(iso));
}

export function fechaCorta(iso: string | null | undefined): string {
  if (!iso) return '—';
  return new Intl.DateTimeFormat(LOCALE, { dateStyle: 'medium' }).format(new Date(iso));
}

export function diaSemana(iso: string): string {
  return new Intl.DateTimeFormat(LOCALE, { weekday: 'short' }).format(new Date(`${iso}T12:00:00`));
}

export function hoyLargo(): string {
  return new Intl.DateTimeFormat(LOCALE, {
    weekday: 'long',
    day: 'numeric',
    month: 'long',
  }).format(new Date());
}

export function iniciales(nombre: string): string {
  return nombre
    .split(/\s+/)
    .filter(Boolean)
    .slice(0, 2)
    .map((parte) => parte[0]?.toUpperCase() ?? '')
    .join('');
}

export const metodoPagoLabel: Record<string, string> = {
  EFECTIVO: 'Efectivo',
  TARJETA: 'Tarjeta',
  TRANSFERENCIA: 'Transferencia',
  MIXTO: 'Mixto',
};

export const tipoMovimientoLabel: Record<string, string> = {
  ENTRADA: 'Entrada',
  SALIDA: 'Salida',
  AJUSTE: 'Ajuste',
};
