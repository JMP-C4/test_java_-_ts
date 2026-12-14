export type Rol = 'ADMIN' | 'CAJERO';

export interface UsuarioSesion {
  id: number;
  username: string;
  nombre: string;
  rol: Rol;
}

export interface LoginResponse {
  token: string;
  usuario: UsuarioSesion;
}

export interface Usuario extends UsuarioSesion {
  activo: boolean;
  createdAt: string;
}

export interface Categoria {
  id: number;
  nombre: string;
  descripcion: string | null;
  activo: boolean;
}

export interface Producto {
  id: number;
  codigoBarras: string;
  nombre: string;
  descripcion: string | null;
  precioCompra: number;
  precioVenta: number;
  stock: number;
  stockMinimo: number;
  activo: boolean;
  stockBajo: boolean;
  categoriaId: number | null;
  categoriaNombre: string | null;
  createdAt: string;
  updatedAt: string;
}

export type TipoMovimiento = 'ENTRADA' | 'SALIDA' | 'AJUSTE';

export interface Movimiento {
  id: number;
  productoId: number;
  productoNombre: string;
  tipo: TipoMovimiento;
  cantidad: number;
  stockAnterior: number;
  stockNuevo: number;
  motivo: string | null;
  usuario: string;
  fecha: string;
}

export type MetodoPago = 'EFECTIVO' | 'TARJETA' | 'TRANSFERENCIA' | 'MIXTO';
export type EstadoVenta = 'COMPLETADA' | 'ANULADA';

export interface Caja {
  id: number;
  estado: 'ABIERTA' | 'CERRADA';
  usuario: string;
  fechaApertura: string;
  fechaCierre: string | null;
  montoInicial: number;
  ventasEfectivo: number;
  ventasOtros: number;
  totalVentas: number;
  numeroVentas: number;
  montoEsperado: number;
  montoDeclarado: number | null;
  diferencia: number | null;
}

export interface DetalleVenta {
  productoId: number;
  codigoProducto: string;
  nombreProducto: string;
  cantidad: number;
  precioUnitario: number;
  subtotal: number;
}

export interface VentaResumen {
  id: number;
  numero: string;
  fecha: string;
  cajero: string;
  estado: EstadoVenta;
  metodoPago: MetodoPago;
  total: number;
  cantidadItems: number;
}

export interface Venta extends VentaResumen {
  cajaId: number | null;
  subtotal: number;
  descuento: number;
  montoRecibido: number;
  montoEfectivo?: number;
  montoDigital?: number;
  cambio: number;
  detalles: DetalleVenta[];
  fechaAnulacion: string | null;
  usuarioAnulacion: string | null;
  motivoAnulacion: string | null;
  nota?: string | null;
}

export interface VentaDia {
  fecha: string;
  cantidad: number;
  total: number;
}

export interface TopProducto {
  nombre: string;
  cantidad: number;
  total: number;
}

export interface StockBajo {
  id: number;
  nombre: string;
  stock: number;
  stockMinimo: number;
}

export interface Dashboard {
  ventasHoy: number;
  totalHoy: number;
  ventasMes: number;
  totalMes: number;
  productosActivos: number;
  productosBajoStock: number;
  ultimos7Dias: VentaDia[];
  topProductos: TopProducto[];
  stockBajo: StockBajo[];
}

export interface ApiErrorBody {
  status: number;
  error: string;
  message: string;
  detalles?: Record<string, string> | null;
}
