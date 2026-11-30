# Arquitectura — BGStock

## Componentes

| Componente | Tecnología | Despliegue |
|---|---|---|
| Cliente web | HTML, CSS, JavaScript, Bootstrap, Vite | Vercel |
| Cliente Android | Capacitor + WebView | APK Android |
| Backend | Java 21, Spring Boot, Spring Security | Render |
| Base de datos | MongoDB Atlas | Cluster Atlas |
| Autenticación | JWT + BCrypt | Backend |

## URLs verificadas

- Frontend: `https://bg-stock.vercel.app`
- Backend health: `https://bgstock.onrender.com/api/health`
- API: `https://bgstock.onrender.com/api`

## Flujo general

```text
Usuario
  │
  ├── Navegador web ── HTTPS ──► Vercel (frontend estático)
  │                                  │
  │                                  │ fetch + JWT
  │                                  ▼
  └── APK Android ── HTTPS ──► Render (Spring Boot)
                                     │
                                     │ Driver MongoDB
                                     ▼
                              MongoDB Atlas / bgstock
```

## Frontend web

- Vite genera un sitio estático en `frontend/dist`.
- Vercel publica ese directorio.
- La URL de la API se configura con `VITE_API_URL`.
- El build de producción del repositorio usa `https://bgstock.onrender.com/api`.
- El JWT se envía en `Authorization: Bearer`.
- En navegador, el token se guarda en `sessionStorage`.

## Aplicación Android

- Capacitor envuelve el build de Vite dentro de un WebView.
- El paquete es `com.bgstock.app`.
- El nombre es `BGStock`.
- `CapacitorHttp` está habilitado para realizar peticiones nativas y evitar depender del CORS del WebView.
- En Android nativo, el token se guarda en `localStorage` para conservar la sesión.
- La app utiliza HTTPS y no permite tráfico HTTP en texto claro.

## Backend

- Spring Boot atiende la API bajo `/api/**`.
- Spring Security valida el JWT en cada petición.
- El filtro JWT consulta el usuario en MongoDB y verifica que esté activo.
- Los permisos se aplican con reglas de URL y `@PreAuthorize`.
- Los errores se normalizan con `@RestControllerAdvice`.
- La conexión a Atlas se configura con `MONGODB_URI_BGSTOCK`.
- La base utilizada es `bgstock`.

## Seguridad

- Contraseñas con BCrypt.
- JWT firmado con HMAC-SHA256.
- `JWT_SECRET` se obtiene exclusivamente del entorno.
- Sesiones HTTP stateless.
- CORS con orígenes explícitos; no se permite `*`.
- Endpoints públicos: login, health y preflight CORS.
- Las respuestas de usuario no incluyen `contrasenaHash`.

## Roles

### ADMIN

- Acceso completo.
- Modifica productos, categorías y proveedores.
- Gestiona usuarios.
- Registra y consulta movimientos.
- Consulta dashboard.

### OPERATOR

- Consulta dashboard, productos, categorías, proveedores e historial.
- Registra entradas, salidas y ajustes.
- No modifica catálogos ni administra usuarios.

## Inventario

`InventarioService`:

- Valida producto y usuario activos.
- Calcula el nuevo stock.
- Usa actualizaciones atómicas y condicionadas para evitar stock negativo y pérdidas por concurrencia.
- Registra el movimiento y actualiza el producto dentro de una transacción MongoDB.

## Servicios cloud

### MongoDB Atlas

- Base `bgstock`.
- Colecciones: `usuarios`, `categorias`, `proveedores`, `productos`, `movimientos`.
- La URI y credenciales se configuran en Render, no en el repositorio.

### Render

- Backend desplegado desde el repositorio.
- Dockerfile en `backend/Dockerfile`.
- Variables de entorno configuradas en el panel de Render.
- Health check recomendado: `/api/health`.

### Vercel

- Frontend desplegado desde `frontend`.
- Build command: `npm run build`.
- Output directory: `dist`.
- Variable `VITE_API_URL` configurada en Vercel.

## Consideraciones operativas

- Una instancia gratuita de Render puede suspenderse por inactividad; la primera petición posterior puede tardar más.
- Los assets estáticos de Vercel se sirven con compresión y caché del proveedor.
- Los scripts de base de datos no se ejecutan automáticamente.
