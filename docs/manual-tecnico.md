# Manual Técnico — BGStock

## Portada

| Campo | Información |
|---|---|
| Universidad | Universidad Tecnológica de León |
| Carrera | Ingeniería en Desarrollo de Software Multiplataforma |
| Nombre del proyecto | BGStock |
| Tipo de documento | Manual Técnico |
| Asignatura | Bases de Datos en la nube |
| Docente | Erika del Rocio Silva Lopez |
| Integrante(s) | Christopher Mauricio Cardenaz Diaz, Victor Ezekiel Castillo Garcia, Jose de Jesus Martin Zúñiga, Noe Fernando Moralez Fuentes, Isaac Rodriguez Iñiguez |
| Fecha de entrega | 30/Noviembre/2026 |

---

## 1. Introducción

### 1.1 Contexto del proyecto

BGStock es una solución informática desarrollada para el control interno de inventarios de **Ballenas Galeanas**. El proyecto integra una aplicación web, una aplicación Android y un backend conectado a servicios cloud.

La solución fue construida con Java 21 y Spring Boot para la API, MongoDB Atlas como base de datos, un frontend con HTML, CSS, JavaScript, Bootstrap y Vite, y Capacitor para generar la aplicación Android.

### 1.2 Problemática

El control manual de existencias dificulta:

- Conocer con precisión el stock disponible.
- Identificar productos agotados o por debajo del mínimo.
- Mantener un historial confiable de entradas, salidas y ajustes.
- Evitar cambios accidentales del inventario.
- Restringir las operaciones según el rol del usuario.
- Consultar la información desde distintos dispositivos.

### 1.3 Necesidad que resuelve BGStock

BGStock centraliza el catálogo y los movimientos de inventario en MongoDB Atlas. El backend calcula las existencias y conserva la trazabilidad de cada operación. El frontend web y la aplicación Android consumen la misma API, lo que permite trabajar desde navegador o teléfono con autenticación JWT.

### 1.4 Descripción general

La solución está formada por:

- Una API REST protegida con JWT.
- Una base MongoDB Atlas con cinco colecciones relacionadas.
- Un cliente web desplegado en Vercel.
- Una aplicación Android generada con Capacitor.
- Un backend desplegado en Render.
- Scripts manuales y documentación técnica dentro del repositorio.

---

## 2. Objetivo

### 2.1 Objetivo general

Desarrollar una solución informática conectada a servicios cloud que permita administrar el inventario de Ballenas Galeanas de forma segura, trazable y accesible desde web y Android.

### 2.2 Objetivos específicos

- Implementar autenticación y autorización con JWT y BCrypt.
- Gestionar categorías, proveedores y productos con bajas lógicas.
- Registrar ENTRADA, SALIDA y AJUSTE de existencias.
- Mantener un historial de movimientos con usuario responsable.
- Exponer una API REST documentada.
- Desplegar el backend en Render y el frontend en Vercel.
- Generar un APK Android reutilizando el frontend.
- Documentar el modelo de datos, la arquitectura, la instalación y la operación.

### 2.3 Alcance funcional

Incluye:

- Login de usuarios.
- Roles `ADMIN` y `OPERATOR`.
- Dashboard con indicadores reales.
- Catálogos de categorías, proveedores y productos.
- Búsqueda de productos por nombre y SKU.
- Movimientos de inventario.
- Historial de movimientos.
- Gestión de operadores por parte de un administrador.
- Aplicación web y APK Android.

No incluye:

- Registro público de usuarios.
- Recuperación de contraseña.
- Refresh tokens.
- Ventas, compras formales, pérdidas o conciliación contable.
- Roles adicionales a `ADMIN` y `OPERATOR`.

---

## 3. Tecnologías utilizadas

| Tecnología | Versión o referencia | Uso real en BGStock |
|---|---|---|
| Java | 21 | Lenguaje del backend. |
| Spring Boot | 4.2.0 | Framework de la API REST. |
| Spring Security | Gestionado por Spring Boot | Autenticación y autorización. |
| Spring Data MongoDB | Gestionado por Spring Boot | Repositorios y acceso a MongoDB. |
| MongoDB Java Driver | 5.13.0 | Comunicación con Atlas. |
| JWT / Spring Security OAuth2 JOSE | Gestionado por Spring Boot | Firma, validación y expiración de tokens. |
| BCrypt | Spring Security Crypto | Hash de contraseñas. |
| MongoDB Atlas | Servicio cloud | Base de datos `bgstock`. |
| Jakarta Validation | Incluido en Spring Boot | Validación de DTOs. |
| Maven Wrapper | `./mvnw` | Compilación y pruebas del backend. |
| HTML5 | — | Estructura del frontend web. |
| CSS3 | — | Diseño visual y responsive. |
| JavaScript | ES Modules | Lógica del frontend. |
| Bootstrap | 5.3.8 | Componentes visuales. |
| Bootstrap Icons | 1.13.1 | Iconografía. |
| Vite | 7.x | Servidor de desarrollo y build estático. |
| Capacitor | 8.6.3 | Empaquetado Android. |
| CapacitorHttp | Incluido en Capacitor | Peticiones HTTP nativas. |
| Android Gradle | Incluido en el proyecto Android | Compilación del APK. |
| Render | Servicio cloud | Despliegue del backend. |
| Vercel | Servicio cloud | Despliegue del frontend. |
| Git / GitHub | — | Control de versiones. |
| Docker | Opcional | Imagen del backend en Render. |
| `mongosh` | Herramienta externa | Ejecución manual de scripts de base de datos. |

No se utilizan React, Vue ni Angular.

---

## 4. Arquitectura de la solución

### 4.1 Diagrama general

```mermaid
flowchart LR
    U[Usuario]
    W[Frontend web<br/>Vite en Vercel]
    A[Aplicación Android<br/>Capacitor]
    B[API REST<br/>Spring Boot en Render]
    DB[(MongoDB Atlas<br/>bgstock)]

    U --> W
    U --> A
    W -->|HTTPS + JWT| B
    A -->|CapacitorHttp + JWT| B
    B -->|Driver MongoDB| DB
```

### 4.2 Frontend web

El frontend es una aplicación estática generada con Vite. Se publica en Vercel y consume la API mediante `fetch`.

Responsabilidades:

- Mostrar login y restaurar la sesión.
- Enviar `Authorization: Bearer <JWT>`.
- Gestionar dashboard, productos, categorías, proveedores, inventario, movimientos y usuarios.
- Mostrar mensajes de éxito y error.
- Cerrar sesión ante respuestas `401`.

En navegador, el token se guarda en `sessionStorage`.

### 4.3 Aplicación Android

La aplicación Android reutiliza el build de Vite dentro de un WebView de Capacitor.

- Paquete: `com.bgstock.app`.
- Nombre: `BGStock`.
- Directorio web: `dist`.
- `CapacitorHttp` habilitado para peticiones nativas.
- Token persistido en `localStorage` en Android nativo.
- Tráfico HTTP en texto claro deshabilitado.

### 4.4 Comunicación con la API

El frontend llama a la API bajo `/api`. Las rutas principales son:

- `/api/auth/login`
- `/api/auth/me`
- `/api/dashboard`
- `/api/categorias`
- `/api/proveedores`
- `/api/productos`
- `/api/movimientos`
- `/api/usuarios`

La API responde en JSON y utiliza códigos HTTP coherentes con el resultado.

### 4.5 Procesamiento en Spring Boot

El backend sigue una separación por capas:

- `controller`: exposición HTTP y validación de entrada.
- `service`: reglas de negocio.
- `repository`: acceso a MongoDB.
- `model`: documentos y enums.
- `security`: JWT, principal autenticado y respuestas de seguridad.
- `config`: seguridad, CORS, JWT, auditoría y transacciones.

Las reglas de inventario viven en `InventarioService`. Los controladores no calculan stock por sí mismos.

### 4.6 Autenticación y autorización

1. El usuario envía correo y contraseña a `/api/auth/login`.
2. El backend busca el usuario y compara la contraseña con BCrypt.
3. Si es correcta, genera un JWT firmado.
4. El frontend envía el token en `Authorization`.
5. El filtro JWT valida firma y expiración.
6. El filtro consulta el usuario en MongoDB y verifica que esté activo.
7. Spring Security aplica las reglas de URL y `@PreAuthorize`.

Roles:

| Rol | Alcance |
|---|---|
| `ADMIN` | Acceso completo, catálogos, usuarios, movimientos y dashboard. |
| `OPERATOR` | Consulta catálogos, dashboard e historial; registra movimientos. |

### 4.7 Comunicación con MongoDB Atlas

La conexión se configura con la variable `MONGODB_URI_BGSTOCK`. La base utilizada es `bgstock`.

El backend utiliza:

- `MongoRepository` para consultas CRUD.
- `MongoTemplate` para actualizaciones condicionales y transacciones.
- `MongoTransactionManager` para la operación atómica de inventario.
- Objetos `ObjectId` para referencias.
- `Decimal128` para precios y cantidades.

### 4.8 Despliegue

- **Render:** ejecuta el backend. El repositorio incluye `backend/Dockerfile`. Las variables de entorno se configuran en el panel de Render.
- **Vercel:** publica el contenido de `frontend/dist`. La URL de API se configura con `VITE_API_URL`.
- **MongoDB Atlas:** aloja la base `bgstock`; las credenciales no forman parte del repositorio.

URLs de producción documentadas y verificadas en la configuración:

- Frontend: `https://bg-stock.vercel.app`
- API: `https://bgstock.onrender.com/api`
- Health: `https://bgstock.onrender.com/api/health`

---

## 5. Modelo de datos

### 5.1 Diagrama de relaciones

```mermaid
erDiagram
    USUARIO ||--o{ MOVIMIENTO : registra
    CATEGORIA ||--o{ PRODUCTO : clasifica
    PROVEEDOR ||--o{ PRODUCTO : suministra
    PRODUCTO ||--o{ MOVIMIENTO : afecta
    PROVEEDOR ||--o{ MOVIMIENTO : referencia

    USUARIO {
        ObjectId _id
        string nombre
        string correo
        string contrasenaHash
        string rol
        boolean activo
        date fechaCreacion
        date fechaActualizacion
        date ultimoAcceso
    }

    CATEGORIA {
        ObjectId _id
        string nombre
        string nombreNormalizado
        string descripcion
        boolean activo
        date fechaCreacion
        date fechaActualizacion
    }

    PROVEEDOR {
        ObjectId _id
        string nombre
        string identificacionFiscal
        string contacto
        string correo
        string telefono
        string direccion
        boolean activo
        date fechaCreacion
        date fechaActualizacion
    }

    PRODUCTO {
        ObjectId _id
        string sku
        string nombre
        string descripcion
        ObjectId categoriaId
        ObjectId proveedorId
        Decimal128 precioCompra
        Decimal128 precioVenta
        Decimal128 stockActual
        Decimal128 stockMinimo
        string unidadMedida
        boolean activo
        date fechaCreacion
        date fechaActualizacion
    }

    MOVIMIENTO {
        ObjectId _id
        ObjectId productoId
        ObjectId usuarioId
        ObjectId proveedorId
        string tipo
        Decimal128 cantidad
        Decimal128 stockAnterior
        Decimal128 stockNuevo
        string motivo
        string referencia
        date fecha
    }
```

### 5.2 Usuarios

**Propósito:** almacenar las cuentas que pueden acceder al sistema.

| Campo | Tipo | Descripción |
|---|---|---|
| `_id` | ObjectId | Identificador. |
| `nombre` | String | Nombre del usuario. |
| `correo` | String | Correo único. |
| `contrasenaHash` | String | Hash BCrypt. |
| `rol` | String | `ADMIN` u `OPERATOR`. |
| `activo` | Boolean | Baja lógica. |
| `fechaCreacion` | Date | Auditoría. |
| `fechaActualizacion` | Date | Auditoría. |
| `ultimoAcceso` | Date | Último login. |

### 5.3 Categorías

**Propósito:** clasificar productos.

| Campo | Tipo | Descripción |
|---|---|---|
| `_id` | ObjectId | Identificador. |
| `nombre` | String | Nombre visible. |
| `nombreNormalizado` | String | Nombre normalizado único. |
| `descripcion` | String | Descripción opcional. |
| `activo` | Boolean | Baja lógica. |
| `fechaCreacion` | Date | Auditoría. |
| `fechaActualizacion` | Date | Auditoría. |

### 5.4 Proveedores

**Propósito:** registrar las fuentes de abasto y sus datos de contacto.

| Campo | Tipo | Descripción |
|---|---|---|
| `_id` | ObjectId | Identificador. |
| `nombre` | String | Nombre del proveedor. |
| `identificacionFiscal` | String | Identificación fiscal opcional. |
| `contacto` | String | Contacto. |
| `correo` | String | Correo. |
| `telefono` | String | Teléfono. |
| `direccion` | String | Dirección. |
| `activo` | Boolean | Baja lógica. |
| `fechaCreacion` | Date | Auditoría. |
| `fechaActualizacion` | Date | Auditoría. |

### 5.5 Productos

**Propósito:** representar los artículos del inventario.

| Campo | Tipo | Descripción |
|---|---|---|
| `_id` | ObjectId | Identificador. |
| `sku` | String | SKU único. |
| `nombre` | String | Nombre. |
| `descripcion` | String | Descripción. |
| `categoriaId` | ObjectId | Referencia a `categorias._id`. |
| `proveedorId` | ObjectId | Referencia a `proveedores._id`. |
| `precioCompra` | Decimal128 | Precio de compra. |
| `precioVenta` | Decimal128 | Precio de venta. |
| `stockActual` | Decimal128 | Stock actual, no negativo. |
| `stockMinimo` | Decimal128 | Umbral mínimo. |
| `unidadMedida` | String | Unidad. |
| `activo` | Boolean | Baja lógica. |
| `fechaCreacion` | Date | Auditoría. |
| `fechaActualizacion` | Date | Auditoría. |

### 5.6 Movimientos

**Propósito:** conservar la trazabilidad de los cambios de existencias.

| Campo | Tipo | Descripción |
|---|---|---|
| `_id` | ObjectId | Identificador. |
| `productoId` | ObjectId | Referencia a `productos._id`. |
| `usuarioId` | ObjectId | Referencia a `usuarios._id`. |
| `proveedorId` | ObjectId | Referencia opcional a `proveedores._id`. |
| `tipo` | String | `ENTRADA`, `SALIDA` o `AJUSTE`. |
| `cantidad` | Decimal128 | Cantidad positiva. |
| `stockAnterior` | Decimal128 | Stock antes del movimiento. |
| `stockNuevo` | Decimal128 | Stock después del movimiento. |
| `motivo` | String | Motivo. |
| `referencia` | String | Referencia. |
| `fecha` | Date | Fecha del movimiento. |

### 5.7 Operaciones de inventario

| Operación | Cálculo | Regla |
|---|---|---|
| `ENTRADA` | `stockNuevo = stockAnterior + cantidad` | La cantidad debe ser mayor que cero. |
| `SALIDA` | `stockNuevo = stockAnterior - cantidad` | Se rechaza si el resultado sería negativo. |
| `AJUSTE` | `stockNuevo` es el destino | Se rechaza si es igual al stock anterior. `cantidad = |stockNuevo - stockAnterior|`. |

El backend actualiza el producto y registra el movimiento dentro de una transacción MongoDB. Si una parte falla, no se confirma la otra.

### 5.8 Índices

El modelo declara índices únicos para:

- `usuarios.correo`
- `categorias.nombreNormalizado`
- `productos.sku`

También declara índices compuestos para:

- Categorías activas y nombre.
- Proveedores activos y nombre.
- Productos por categoría, proveedor, nombre y stock.
- Movimientos por producto, tipo, usuario y proveedor, junto con la fecha.

Los índices están preparados en `database/indexes.js`. En la revisión documental no se ejecutaron contra Atlas.

---

## 6. Instalación

### 6.1 Requisitos previos

- Java 21.
- Node.js 20.19+ o 22.12+.
- Acceso a una base MongoDB compatible con Atlas.
- Android SDK y Gradle para generar el APK.
- Git.
- Opcional: Docker para construir la imagen del backend.

### 6.2 Backend

```bash
cd backend
./mvnw spring-boot:run
```

Antes de iniciar deben estar definidas `MONGODB_URI_BGSTOCK` y `JWT_SECRET`.

Para ejecutar pruebas:

```bash
cd backend
./mvnw clean verify
```

Build de la imagen:

```bash
cd backend
docker build -t bgstock-backend .
```

### 6.3 Frontend

```bash
cd frontend
npm install
cp .env.example .env
npm run dev
```

El servidor de desarrollo usa normalmente:

```text
http://localhost:5173
```

Build de producción:

```bash
cd frontend
npm run build
```

Previsualización:

```bash
cd frontend
npm run preview
```

### 6.4 Android

```bash
cd frontend
npm run build
npx cap sync android
cd android
./gradlew assembleDebug
```

APK generado:

```text
frontend/android/app/build/outputs/apk/debug/app-debug.apk
```

Instalación:

```bash
adb install -r frontend/android/app/build/outputs/apk/debug/app-debug.apk
```

---

## 7. Configuración

### 7.1 MongoDB Atlas

- Servicio: MongoDB Atlas.
- Base de datos: `bgstock`.
- Colecciones: `usuarios`, `categorias`, `proveedores`, `productos`, `movimientos`.
- La URI debe configurarse en `MONGODB_URI_BGSTOCK`.
- No debe escribirse en el repositorio.

Ejemplo ficticio:

```dotenv
MONGODB_URI_BGSTOCK=mongodb+srv://usuario_ficticio:<password_ficticio>@cluster-ejemplo.mongodb.net/bgstock?retryWrites=true&w=majority&authSource=admin
```

### 7.2 Variables del backend

| Variable | Ejemplo ficticio | Obligatoria |
|---|---|---|
| `MONGODB_URI_BGSTOCK` | `mongodb+srv://usuario_ficticio:<password_ficticio>@cluster-ejemplo.mongodb.net/bgstock?...` | Sí |
| `JWT_SECRET` | `<secreto-de-al-menos-32-bytes>` | Sí |
| `JWT_EXPIRATION_MINUTES` | `60` | No |
| `CORS_ALLOWED_ORIGINS` | `https://frontend-ejemplo.vercel.app` | No |
| `BGSTOCK_ADMIN_INIT_ENABLED` | `true` | No |
| `BGSTOCK_ADMIN_EMAIL` | `admin@example.com` | No |
| `BGSTOCK_ADMIN_PASSWORD` | `<definir-en-el-entorno>` | No |
| `BGSTOCK_ADMIN_NOMBRE` | `Administrador` | No |

### 7.3 Configuración de JWT

- El backend exige `JWT_SECRET`.
- El secreto debe tener al menos 32 bytes.
- La vigencia predeterminada es de 60 minutos.
- El token se firma con HMAC-SHA256.
- El token incluye el correo como `subject` y datos como `uid`, `rol` y `nombre`.
- No se debe reutilizar un secreto de prueba en producción.

### 7.4 Configuración de CORS

La aplicación permite orígenes explícitos mediante `CORS_ALLOWED_ORIGINS`. No se permite `*`.

Ejemplo:

```dotenv
CORS_ALLOWED_ORIGINS=https://frontend-ejemplo.vercel.app
```

La configuración permite los métodos `GET`, `POST`, `PUT`, `DELETE` y `OPTIONS`, y los encabezados `Authorization`, `Content-Type` y `Accept`.

### 7.5 Configuración del frontend

El frontend usa `VITE_API_URL`.

Desarrollo local:

```dotenv
VITE_API_URL=http://localhost:8082/api
```

Producción:

```dotenv
VITE_API_URL=https://bgstock.onrender.com/api
```

La URL se incorpora durante el build. Si cambia, hay que recompilar y redesplegar el frontend.

### 7.6 Configuración de Capacitor

Archivo `frontend/capacitor.config.json`:

```json
{
  "appId": "com.bgstock.app",
  "appName": "BGStock",
  "webDir": "dist",
  "plugins": {
    "CapacitorHttp": {
      "enabled": true
    }
  }
}
```

La app usa HTTPS y no permite tráfico en texto claro. `CapacitorHttp` evita depender del CORS del WebView para las peticiones nativas.

### 7.7 Scripts de base de datos

Los scripts están en `database/`:

```bash
mongosh "$MONGODB_URI_BGSTOCK" database/indexes.js
mongosh "$MONGODB_URI_BGSTOCK" database/seed.js
```

No se ejecutaron contra Atlas. `seed.js` requiere un usuario `ADMIN` activo y no crea usuarios ni contraseñas.

---

## 8. Capturas de funcionamiento

Esta sección debe completarse con capturas reales del sistema desplegado. No se incluyen imágenes generadas ni referencias ficticias.

Las capturas deben guardarse en `docs/evidencias/`.

### 8.1 Inicio de sesión

> **CAPTURA PENDIENTE:** `docs/evidencias/01-login.png`  
> Mostrar el formulario de inicio de sesión de BGStock.

### 8.2 Dashboard

> **CAPTURA PENDIENTE:** `docs/evidencias/02-dashboard.png`  
> Mostrar indicadores y movimientos recientes con datos reales.

### 8.3 Gestión de productos

> **CAPTURA PENDIENTE:** `docs/evidencias/03-productos.png`  
> Mostrar listado, búsqueda o formulario de productos.

### 8.4 Gestión de categorías

> **CAPTURA PENDIENTE:** `docs/evidencias/04-categorias.png`  
> Mostrar listado o alta de categorías.

### 8.5 Gestión de proveedores

> **CAPTURA PENDIENTE:** `docs/evidencias/05-proveedores.png`  
> Mostrar listado o alta de proveedores.

### 8.6 Registro de entradas y salidas

> **CAPTURA PENDIENTE:** `docs/evidencias/06-inventario.png`  
> Mostrar el formulario de Inventario con stock actual antes de confirmar.

### 8.7 Historial de movimientos

> **CAPTURA PENDIENTE:** `docs/evidencias/07-movimientos.png`  
> Mostrar movimientos con producto, tipo, cantidades, responsable y fecha.

### 8.8 Administración de usuarios

> **CAPTURA PENDIENTE:** `docs/evidencias/08-usuarios.png`  
> Mostrar la pantalla de administración de operadores.

### 8.9 Colecciones en MongoDB Atlas

> **CAPTURA PENDIENTE:** `docs/evidencias/09-atlas-colecciones.png`  
> Mostrar las cinco colecciones de la base `bgstock`.

### 8.10 Backend desplegado en Render

> **CAPTURA PENDIENTE:** `docs/evidencias/10-render.png`  
> Mostrar el servicio activo o el health check del backend.

### 8.11 Frontend desplegado en Vercel

> **CAPTURA PENDIENTE:** `docs/evidencias/11-vercel.png`  
> Mostrar el proyecto desplegado o la aplicación abierta en producción.

### 8.12 Aplicación Android funcionando

> **CAPTURA PENDIENTE:** `docs/evidencias/12-android.png`  
> Mostrar la aplicación instalada en el teléfono.

---

## 9. Conclusiones

### 9.1 Cumplimiento del objetivo

BGStock implementa una solución de inventario conectada a servicios cloud con backend, frontend web, aplicación Android y base MongoDB Atlas. El código cubre autenticación, catálogos, movimientos, dashboard y control de acceso por roles.

### 9.2 Integración de servicios cloud

La solución integra:

- MongoDB Atlas para persistencia.
- Render para el backend.
- Vercel para el frontend.
- Variables de entorno para evitar secretos en el repositorio.

### 9.3 Seguridad

El sistema utiliza JWT, BCrypt, sesiones stateless, autorización por roles y CORS configurable. Los endpoints públicos se limitan a login, health y preflight. Las respuestas no exponen hashes de contraseña.

### 9.4 Gestión de inventarios

Las operaciones de ENTRADA, SALIDA y AJUSTE se calculan en el backend. El stock no se modifica desde el formulario normal de productos. La actualización del producto y el registro del movimiento se realizan en una transacción.

### 9.5 Aprendizajes y mejoras

El proyecto permitió integrar una API REST, una base NoSQL, autenticación JWT, despliegue cloud y una aplicación Android reutilizando el frontend.

Mejoras posibles:

- Implementar registro público o gestión de roles adicionales si el alcance académico lo requiere.
- Crear y verificar los índices en Atlas.
- Añadir refresh tokens y revocación de sesiones.
- Incorporar recuperación de contraseña.
- Agregar pruebas E2E del frontend y de Android.
- Añadir filtros del historial en el backend.
- Documentar y automatizar el respaldo de la base de datos.
- Añadir un mecanismo de keep-alive o una instancia siempre activa para evitar cold start en Render.

### 9.6 Limitaciones actuales

- Solo existen los roles `ADMIN` y `OPERATOR`.
- No hay registro público de usuarios.
- No se ha implementado recuperación de contraseña.
- Los índices están declarados en el código y preparados en `database/indexes.js`, pero no se ejecutaron contra Atlas en esta revisión.
- No se incluyen capturas reales todavía.
- La sección de evidencias debe completarse antes de la entrega final.
- No se afirma que todos los flujos hayan sido probados en esta revisión documental.
