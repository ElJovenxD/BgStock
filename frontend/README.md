# BGStock Frontend

Frontend administrativo de BGStock construido con HTML5, CSS3, JavaScript moderno (ES Modules), Bootstrap 5, Bootstrap Icons y Vite.

## Requisitos

- Node.js 20.19+ o 22.12+
- Backend de BGStock en ejecución

## Configuración local

1. Instala dependencias:

```bash
npm install
```

2. Crea el archivo de entorno local:

```bash
cp .env.example .env
```

3. Ajusta la URL de la API si es necesario:

```dotenv
VITE_API_URL=http://localhost:8082/api
```

`VITE_API_URL` debe incluir el prefijo `/api` y no debe contener credenciales.

4. Inicia Vite:

```bash
npm run dev
```

La aplicación queda disponible normalmente en `http://localhost:5173`.

El backend debe permitir el origen de desarrollo en `CORS_ALLOWED_ORIGINS`. El valor por defecto del backend incluye `http://localhost:5173` y `http://localhost:3000`.

## Build de producción

```bash
npm run build
```

El sitio estático se genera en `dist/`. Vite usa rutas relativas (`base: './'`) para facilitar el despliegue estático y su reutilización con Capacitor.

Para previsualizar el build:

```bash
npm run preview
```

La URL de la API se incorpora al build según `VITE_API_URL`. Debe configurarse antes de compilar para el entorno de destino.

## Sesión y permisos

- En el navegador, el JWT se guarda en `sessionStorage`.
- En Android nativo, el JWT se guarda en `localStorage` para conservar la sesión.
- Al cerrar sesión o recibir un `401`, el token se elimina.
- `ADMIN` puede administrar catálogos y usuarios.
- `OPERATOR` puede consultar catálogos, dashboard e historial, además de registrar movimientos.
- La interfaz oculta controles no autorizados, pero la autorización real la aplica el backend.

## Pantallas

- Login
- Dashboard
- Productos
- Categorías
- Proveedores
- Inventario
- Historial de movimientos
- Usuarios, solo para ADMIN
