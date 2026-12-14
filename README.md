# Mostrador · POS + Inventario

Punto de venta con control de inventario. La lógica de negocio vive en **Java / Spring Boot**; la interfaz es un frontend estático en **Astro + TypeScript**.

```
pos-inventario/
├── .githooks/                  Hooks locales (commit-msg, pre-commit, pre-push, verify.sh)
├── .github/                    Workflows, plantillas de PR/issues y check-branch.sh
├── backend/                    API REST (Spring Boot 4.1.2, Java 21, MySQL / H2)
│   └── src/
│       ├── main/java/com/pos/inventario/
│       │   ├── config/         Seguridad (SecurityConfig) y datos iniciales (DataSeeder)
│       │   ├── controller/     Endpoints REST (/auth, /caja, /categorias, /dashboard, /inventario, /productos, /usuarios, /ventas)
│       │   ├── dto/            Records de entrada/salida y validaciones Bean Validation
│       │   ├── entity/         Entidades JPA y enums (Venta, Producto, CajaSesion, MovimientoInventario, Usuario, Categoria)
│       │   ├── exception/      Manejo global de errores (ApiException, GlobalExceptionHandler)
│       │   ├── repository/     Repositorios Spring Data JPA
│       │   ├── security/       JWT (JwtService, JwtAuthenticationFilter) y UserDetailsService
│       │   └── service/        Lógica de negocio transaccional
│       ├── main/resources/     application.properties
│       └── test/               Tests de integración con H2 (PosInventarioApplicationTests, VentaYCajaServiceTests)
├── frontend/                   Interfaz estática (Astro 7 + TypeScript, tema "Mostrador")
│   └── src/
│       ├── components/         Brand.astro, Icon.astro
│       ├── layouts/            AppLayout.astro
│       ├── lib/                api.ts, csv.ts, dom.ts, format.ts, modal.ts, permissions.ts, toast.ts, types.ts
│       ├── pages/              index, pos, ventas, inventario, productos, categorias, caja, usuarios, login
│       └── styles/             global.css
├── docker-compose.yml          MySQL 8.4 en el puerto 3307
├── AGENTS.md                   Reglas de flujo Git para agentes
└── README.md
```

## Stack

| Capa | Tecnología |
| --- | --- |
| API | Spring Boot 4.1.2, Spring Security 7, Spring Data JPA, Bean Validation |
| Seguridad | JWT (JJWT 0.12.6), BCrypt, roles `ADMIN` / `CAJERO` |
| Base de datos | MySQL 8.4 (Docker), H2 en memoria para tests |
| Frontend | Astro 7.4, TypeScript, CSS propio (sin frameworks UI) |
| Moneda / zona | COP, `es-CO`, `America/Bogota` |

## Requisitos

- Java 21
- Node.js ≥ 22.23
- Docker + Docker Compose

## Arranque rápido

```bash
# 1. Base de datos
docker compose up -d

# 2. API (queda en http://localhost:8080/api)
cd backend
./mvnw spring-boot:run

# 3. Frontend (queda en http://localhost:4322)
cd frontend
npm install
npm run dev
```

La primera vez, el backend crea las tablas y siembra datos demo automáticamente.

### Cuentas demo

| Usuario | Contraseña | Rol |
| --- | --- | --- |
| `admin` | `admin123` | Administrador |
| `cajero` | `cajero123` | Cajero |

### Base de datos

| Dato | Valor |
| --- | --- |
| Host | `localhost:3307` |
| Base | `pos_inventario` |
| Usuario | `pos` / `pos123` |
| Root | `root123` |
| Contenedor | `pos-inventario-db` |

Para reiniciar la base desde cero: `docker compose down -v && docker compose up -d`.

## Variables de entorno

### Backend (`backend/src/main/resources/application.properties`)

Se pueden sobrescribir por entorno:

| Variable | Default |
| --- | --- |
| `DB_URL` | `jdbc:mysql://localhost:3307/pos_inventario?...` |
| `DB_USER` / `DB_PASSWORD` | `pos` / `pos123` |
| `JWT_SECRET` | secreto de desarrollo incluido (cámbialo en producción) |
| `JWT_EXPIRATION_MINUTES` | `480` |
| `CORS_ORIGINS` | `http://localhost:4321,http://localhost:4322,http://127.0.0.1:4321,http://127.0.0.1:4322` |
| `APP_TIMEZONE` | `America/Bogota` |
| `SERVER_PORT` | `8080` |

### Frontend (`frontend/.env`)

```env
PUBLIC_API_URL=http://localhost:8080/api
PUBLIC_CURRENCY=COP
PUBLIC_LOCALE=es-CO
```

## Funcionalidad

- **Login JWT** con roles. El cajero solo consulta catálogo/inventario y vende; el administrador gestiona todo.
- **Dashboard**: ventas e ingresos del día y del mes, gráfico de 7 días, más vendidos, stock bajo.
- **POS**: búsqueda por nombre o código de barras (F2), filtros por categoría, carrito persistente en la sesión, descuento, efectivo/tarjeta/transferencia, cambio y ticket imprimible.
- **Productos y categorías**: CRUD con activación/desactivación lógica. El stock no se edita aquí: todo cambio pasa por inventario.
- **Inventario**: entradas, salidas y ajustes con bloqueo pesimista del producto, stock anterior → nuevo, usuario y motivo.
- **Ventas**: historial, detalle con ticket reimprimible y anulación (solo ADMIN) que devuelve el stock.
- **Caja**: apertura con base inicial, cierre con efectivo esperado vs. declarado, diferencia e historial de turnos.
- **Usuarios**: alta y edición de cuentas, rol y estado (solo ADMIN). Un admin no puede desactivarse ni quitarse el rol a sí mismo.

## Endpoints principales

Todas las rutas cuelgan de `/api` y requieren `Authorization: Bearer <token>` salvo el login.

| Método | Ruta | Rol |
| --- | --- | --- |
| POST | `/auth/login` | público |
| GET | `/auth/me` | autenticado |
| GET | `/dashboard` | autenticado |
| GET | `/productos`, `/productos/{id}`, `/productos/stock-bajo` | autenticado |
| POST/PUT/DELETE | `/productos/**` | ADMIN |
| GET | `/categorias`, `/categorias/activas` | autenticado |
| POST/PUT/DELETE | `/categorias/**` | ADMIN |
| GET | `/inventario/movimientos` | autenticado |
| POST | `/inventario/movimientos` | ADMIN |
| GET | `/ventas`, `/ventas/{id}` | autenticado |
| POST | `/ventas` | autenticado (caja abierta) |
| POST | `/ventas/{id}/anular` | ADMIN |
| GET | `/caja/actual`, `/caja/historial` | autenticado |
| POST | `/caja/abrir`, `/caja/cerrar` | autenticado |
| GET/POST/PUT | `/usuarios/**` | ADMIN |

## Reglas de negocio

- No se puede vender sin una caja abierta; solo existe una caja abierta a la vez.
- El stock se descuenta al confirmar la venta y se devuelve al anularla. La anulación solo aplica si la caja de la venta sigue abierta.
- Las ventas usan bloqueo pesimista (`SELECT … FOR UPDATE`) para evitar sobreventa con cobros simultáneos.
- El efectivo esperado al cerrar = monto inicial + ventas en efectivo completadas del turno.
- Las ventas y los productos se desactivan/anulan lógicamente; no se borran registros históricos.

## Pruebas y verificación

```bash
# Backend (H2 en memoria)
cd backend && ./mvnw test

# Frontend
cd frontend && npm run check && npm run build
```

## Notas técnicas

- Spring Boot 4 usa **Jackson 3** (`tools.jackson`); los errores de seguridad se serializan manualmente para no depender de esa API.
- El frontend es 100 % estático: la sesión se guarda en `localStorage` y cada página redirige a `/login` si no hay token. La autorización real siempre la valida el backend.
- El ticket se imprime con `window.print()` y una hoja `@media print` que aísla el comprobante.
- Para producción: cambia `JWT_SECRET`, desactiva `spring.jpa.hibernate.ddl-auto=update` (usa migraciones) y sirve el frontend por HTTPS.
# test_java_-_ts
