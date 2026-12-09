/**
 * Escapa un valor para CSV estándar (RFC 4180).
 */
function escaparCelda(valor: string | number | null | undefined): string {
  const texto = valor === null || valor === undefined ? '' : String(valor);
  if (/[",\r\n]/.test(texto)) {
    return `"${texto.replaceAll('"', '""')}"`;
  }
  return texto;
}

/**
 * Genera y descarga un archivo CSV con BOM UTF-8 para compatibilidad con Excel.
 */
export function descargarCsv(
  nombreArchivo: string,
  encabezados: string[],
  filas: (string | number | null | undefined)[][],
): void {
  const lineas = [
    encabezados.map(escaparCelda).join(','),
    ...filas.map((fila) => fila.map(escaparCelda).join(',')),
  ];
  const contenido = `\uFEFF${lineas.join('\r\n')}`;
  const blob = new Blob([contenido], { type: 'text/csv;charset=utf-8;' });
  const url = URL.createObjectURL(blob);

  const enlace = document.createElement('a');
  enlace.href = url;
  enlace.download = nombreArchivo;
  enlace.style.display = 'none';
  document.body.appendChild(enlace);
  enlace.click();
  document.body.removeChild(enlace);
  URL.revokeObjectURL(url);
}
