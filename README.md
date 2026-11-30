# BGStock

BGStock es un sistema interno de inventarios para **Ballenas Galeanas**. Permite administrar productos deportivos, categorías, proveedores, usuarios y movimientos de inventario desde una interfaz web y una aplicación Android.

## Problemática que resuelve

El control manual de existencias dificulta conocer el stock disponible, detectar productos agotados o con stock bajo y mantener trazabilidad de entradas, salidas y ajustes. BGStock centraliza esa información en MongoDB Atlas y expone una API protegida para el personal autorizado.

## Funcionalidades principales

- Inicio de sesión con correo y contraseña.
- Autenticación JWT y contraseñas protegidas con BCrypt.
- Roles `ADMIN` y `OPERATOR`.
- Dashboard con indicadores reales de inventario.
- Alta, consulta, edición y baja lógica de categorías.
- Alta, consulta, edición y baja lógica de proveedores.
- Alta, consulta, edición y baja lógica de productos.
- Búsqueda de productos por nombre y SKU.
- Registro de movimientos de inventario:
  - `ENTRADA`
  - `SALIDA`
  - `AJUSTE`
- Historial de movimientos con producto, responsable, cantidades y fechas.
- Creación y desactivación de usuarios `OPERATOR` por parte de un `ADMIN`.
- Aplicación Android generada con Capacitor.

## Tecnologías

### Backend

- Java 21
- Spring Boot 4.2.0
- Spring Security
- Spring Data MongoDB
- JWT con Spring Security OAuth2 JOSE
- BCrypt
- Jakarta Validation
- Maven

### Frontend

- HTML5
- CSS3
- JavaScript moderno con ES Modules
- Bootstrap 5
- Bootstrap Icons
- Vite

### Aplicación Android

- Capacitor 8
- Android Gradle
- CapacitorHttp
- Almacenamiento local del token en la versión nativa

### Servicios cloud

- MongoDB Atlas
- Render para el backend
- Vercel para el frontend

## Estructura del repositorio

```text
BGStock/
├── backend/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/bgstock/
│       │   ├── config/
│       │   ├── controller/
│       │   ├── model/
│       │   ├── repository/
│       │   ├── security/
│       │   └── service/
│       ├── main/resources/application.properties
│       └── test/
├── frontend/
│   ├── android/
│   ├── public/
│   ├── src/
│   │   ├── css/
│   │   └── js/
│   │       ├── api/
│   │       ├── auth/
│   │       ├── components/
│   │       ├── pages/
│   │       └── utils/
│   ├── capacitor.config.json
│   ├── index.html
│   ├── package.json
│   └── vite.config.js
├── database/
│   ├── README.md
│   ├── indexes.js
│   ├── schema.md
│   └── seed.js
├── docs/
│   ├── api.md
│   ├── arquitectura.md
│   ├── manual-tecnico.md
│   └── modelo-datos.md
└── README.md
```

## Arquitectura general

```text
Navegador / Android Capacitor
            │
            │ HTTPS + JWT
            ▼
Frontend Vite
  Vercel: https://bg-stock.vercel.app
            │
            │ HTTPS + Authorization: Bearer
            ▼
Backend Spring Boot
  Render: https://bgstock.onrender.com
  API:    https://bgstock.onrender.com/api
            │
            │ Driver MongoDB
            ▼
MongoDB Atlas
  Base: bgstock
```

El frontend web se sirve como sitio estático. La app Android contiene el build de Vite dentro del WebView de Capacitor. El backend valida JWT, aplica autorización por rol y accede a Atlas mediante variables de entorno.

## Colecciones y relaciones

Colecciones:

- `usuarios`
- `categorias`
- `proveedores`
- `productos`
- `movimientos`

Relaciones principales:

- `productos.categoriaId` → `categorias._id`
- `productos.proveedorId` → `proveedores._id`
- `movimientos.productoId` → `productos._id`
- `movimientos.usuarioId` → `usuarios._id`
- `movimientos.proveedorId` → `proveedores._id` (opcional)

El modelo detallado está en [`database/schema.md`](database/schema.md) y [`docs/modelo-datos.md`](docs/modelo-datos.md).

## Requisitos para ejecutar el proyecto

- Java 21.
- Node.js 20.19+ o 22.12+.
- MongoDB Atlas o una instancia MongoDB compatible.
- Android SDK y Gradle para compilar el APK.
- Variables de entorno configuradas.

## Variables de entorno

### Backend

| Variable | Obligatoria | Descripción |
|---|---|---|
| `MONGODB_URI_BGSTOCK` | Sí | URI de conexión a MongoDB Atlas apuntando a `bgstock`. |
| `JWT_SECRET` | Sí | Secreto de firma JWT de al menos 32 bytes. |
| `JWT_EXPIRATION_MINUTES` | No | Vigencia del token. Valor predeterminado: `60`. |
| `CORS_ALLOWED_ORIGINS` | No | Orígenes permitidos, separados por comas. |
| `BGSTOCK_ADMIN_INIT_ENABLED` | No | Activa o desactiva el inicializador de administrador. |
| `BGSTOCK_ADMIN_EMAIL` | No | Correo del administrador inicial. |
| `BGSTOCK_ADMIN_PASSWORD` | No | Contraseña del administrador inicial; no tiene valor predeterminado. |
| `BGSTOCK_ADMIN_NOMBRE` | No | Nombre del administrador inicial. |

Nunca guardes los valores reales en el repositorio, en documentación ni en capturas.

### Frontend

| Variable | Obligatoria | Descripción |
|---|---|---|
| `VITE_API_URL` | Sí | URL base de la API, incluyendo `/api`. |

Desarrollo local:

```dotenv
VITE_API_URL=http://localhost:8082/api
```

El build de producción del repositorio usa el valor público configurado en `frontend/.env.production`:

```dotenv
VITE_API_URL=https://bgstock.onrender.com/api
```

## Instalación y ejecución del backend

```bash
cd backend
./mvnw spring-boot:run
```

Antes de iniciar, deben estar disponibles `MONGODB_URI_BGSTOCK` y `JWT_SECRET`. Para generar un valor local de prueba puedes usar:

```bash
openssl rand -hex 32
```

Después define `JWT_SECRET` en el entorno con el valor generado. No guardes ese valor en el repositorio.

El puerto predeterminado es `8082`, salvo que se defina `PORT`.

Pruebas:

```bash
cd backend
./mvnw clean verify
```

Si se utiliza Docker:

```bash
cd backend
docker build -t bgstock-backend .
```

## Instalación y ejecución del frontend

```bash
cd frontend
npm install
cp .env.example .env
npm run dev
```

La aplicación web queda disponible normalmente en `http://localhost:5173`.

Build de producción:

```bash
npm run build
```

Para previsualizar el build:

```bash
npm run preview
```

No se requiere React, Vue ni Angular.

## Generación de la aplicación Android

```bash
cd frontend
npm run build
npx cap sync android
cd android
./gradlew assembleDebug
```

APK debug:

```text
frontend/android/app/build/outputs/apk/debug/app-debug.apk
```

Instalación por ADB:

```bash
adb install -r frontend/android/app/build/outputs/apk/debug/app-debug.apk
```

La app usa el paquete `com.bgstock.app`, nombre `BGStock` y `CapacitorHttp` para las peticiones nativas.

## Scripts de base de datos

Los scripts manuales están en [`database/`](database/README.md):

- `indexes.js`: crea los índices declarados.
- `seed.js`: carga datos de ejemplo sin crear usuarios ni almacenar contraseñas.

No se ejecutaron automáticamente contra Atlas. Requieren autorización y una base de pruebas o respaldo previo.

## Documentación

- [`docs/arquitectura.md`](docs/arquitectura.md)
- [`docs/modelo-datos.md`](docs/modelo-datos.md)
- [`docs/api.md`](docs/api.md)
- [`docs/manual-tecnico.md`](docs/manual-tecnico.md)
- [`database/schema.md`](database/schema.md)
- [`frontend/README.md`](frontend/README.md)

## URLs de producción verificadas

- Backend health: `https://bgstock.onrender.com/api/health`
- API: `https://bgstock.onrender.com/api`
- Frontend: `https://bg-stock.vercel.app`

## Seguridad

- No se almacenan credenciales en el código.
- `JWT_SECRET` se obtiene del entorno.
- La URI de MongoDB se obtiene del entorno.
- Las contraseñas se almacenan con BCrypt.
- El hash de contraseña no se devuelve en las respuestas.
- Los endpoints protegidos requieren JWT válido.
- Los roles se validan en el backend; ocultar botones en el frontend no sustituye la autorización del servidor.
