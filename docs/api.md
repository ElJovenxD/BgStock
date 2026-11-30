# API REST — BGStock

## URL base

Desarrollo local:

```text
http://localhost:8082/api
```

Producción:

```text
https://bgstock.onrender.com/api
```

## Autenticación

Los endpoints protegidos requieren:

```http
Authorization: Bearer <JWT>
```

El token se obtiene con `POST /api/auth/login`. Los identificadores se representan como cadenas hexadecimales de `ObjectId`.

## Roles

- `ADMIN`: acceso completo.
- `OPERATOR`: consulta catálogos, dashboard e historial; registra movimientos.

## Endpoints públicos

| Método | Ruta | Propósito |
|---|---|---|
| `POST` | `/api/auth/login` | Iniciar sesión y obtener JWT. |
| `GET` | `/api/health` | Comprobar que el backend responde. |
| `GET` | `/actuator/health` | Health check de Spring Boot. |
| `OPTIONS` | `/api/**` | Preflight CORS. |

## Autenticación

| Método | Ruta | Autenticación | Propósito |
|---|---|---|---|
| `POST` | `/api/auth/login` | Pública | Login por correo y contraseña. |
| `GET` | `/api/auth/me` | JWT | Datos del usuario autenticado, sin hash. |

### POST /api/auth/login

Solicitud:

```json
{
  "correo": "usuario@ejemplo.com",
  "contrasena": "<contraseña>"
}
```

Respuesta `200`:

```json
{
  "token": "<JWT>",
  "tipo": "Bearer",
  "expiraEnSegundos": 3600,
  "usuario": {
    "id": "<ObjectId>",
    "nombre": "Nombre",
    "correo": "usuario@ejemplo.com",
    "rol": "ADMIN",
    "activo": true,
    "fechaCreacion": "...",
    "fechaActualizacion": "...",
    "ultimoAcceso": "..."
  }
}
```

Credenciales inválidas: `401` con mensaje genérico.

## Categorías

| Método | Ruta | Autenticación | Propósito |
|---|---|---|---|
| `GET` | `/api/categorias` | JWT | Listar categorías. |
| `GET` | `/api/categorias/{id}` | JWT | Consultar una categoría. |
| `POST` | `/api/categorias` | ADMIN | Crear categoría. |
| `PUT` | `/api/categorias/{id}` | ADMIN | Actualizar categoría. |
| `DELETE` | `/api/categorias/{id}` | ADMIN | Baja lógica. |

Solicitud de creación/actualización:

```json
{
  "nombre": "Fútbol",
  "descripcion": "Balones y accesorios"
}
```

El backend genera `nombreNormalizado` y valida duplicados.

## Proveedores

| Método | Ruta | Autenticación | Propósito |
|---|---|---|---|
| `GET` | `/api/proveedores` | JWT | Listar proveedores. |
| `GET` | `/api/proveedores/{id}` | JWT | Consultar proveedor. |
| `POST` | `/api/proveedores` | ADMIN | Crear proveedor. |
| `PUT` | `/api/proveedores/{id}` | ADMIN | Actualizar proveedor. |
| `DELETE` | `/api/proveedores/{id}` | ADMIN | Baja lógica. |

Solicitud:

```json
{
  "nombre": "Proveedor Deportivo",
  "identificacionFiscal": "DEMO-001",
  "contacto": "Compras",
  "correo": "compras@example.com",
  "telefono": "5550000000",
  "direccion": "Calle 1"
}
```

## Productos

| Método | Ruta | Autenticación | Propósito |
|---|---|---|---|
| `GET` | `/api/productos` | JWT | Listar productos. |
| `GET` | `/api/productos/{id}` | JWT | Consultar producto. |
| `GET` | `/api/productos/buscar?nombre=` | JWT | Buscar por nombre. |
| `GET` | `/api/productos/sku/{sku}` | JWT | Buscar por SKU. |
| `POST` | `/api/productos` | ADMIN | Crear producto con stock 0. |
| `PUT` | `/api/productos/{id}` | ADMIN | Actualizar información sin modificar stock. |
| `DELETE` | `/api/productos/{id}` | ADMIN | Baja lógica. |

Solicitud de creación/actualización:

```json
{
  "sku": "FTB-001",
  "nombre": "Balón de fútbol",
  "descripcion": "Balón tamaño 5",
  "categoriaId": "<ObjectId>",
  "proveedorId": "<ObjectId>",
  "precioCompra": 320.00,
  "precioVenta": 549.00,
  "stockMinimo": 10,
  "unidadMedida": "pieza"
}
```

Reglas:

- `sku` único.
- La categoría y el proveedor deben existir y estar activos.
- Los precios no pueden ser negativos.
- El stock no se modifica desde este endpoint.
- Los productos nuevos se crean con `stockActual = 0`.

## Movimientos de inventario

| Método | Ruta | Autenticación | Propósito |
|---|---|---|---|
| `GET` | `/api/movimientos` | ADMIN u OPERATOR | Listar movimientos por fecha descendente. |
| `POST` | `/api/movimientos` | ADMIN u OPERATOR | Registrar entrada, salida o ajuste. |

Solicitud:

```json
{
  "productoId": "<ObjectId>",
  "proveedorId": "<ObjectId opcional>",
  "tipo": "ENTRADA",
  "cantidad": 10,
  "motivo": "Compra",
  "referencia": "FAC-001"
}
```

Reglas:

- El `usuarioId` no se recibe desde el frontend; se obtiene del JWT.
- `ENTRADA`: suma cantidad.
- `SALIDA`: resta cantidad; no permite stock negativo.
- `AJUSTE`: la cantidad representa el stock destino; no permite destino igual al actual y registra como `cantidad` la diferencia absoluta.
- El producto debe existir y estar activo.
- El usuario debe existir y estar activo.
- El movimiento y la actualización de stock se ejecutan en una transacción.
- El historial no admite filtros por query string en el backend; el frontend filtra localmente.

## Dashboard

| Método | Ruta | Autenticación | Propósito |
|---|---|---|---|
| `GET` | `/api/dashboard` | ADMIN u OPERATOR | Totales y movimientos recientes. |

Respuesta:

```json
{
  "totalProductosActivos": 0,
  "productosStockBajo": 0,
  "productosAgotados": 0,
  "totalCategoriasActivas": 0,
  "totalProveedoresActivos": 0,
  "movimientosRecientes": []
}
```

Los valores son consultados en MongoDB; no son estadísticas ficticias.

## Usuarios

| Método | Ruta | Autenticación | Propósito |
|---|---|---|---|
| `GET` | `/api/usuarios` | ADMIN | Listar usuarios. |
| `POST` | `/api/usuarios` | ADMIN | Crear usuario OPERATOR. |
| `DELETE` | `/api/usuarios/{id}` | ADMIN | Desactivar operador. |

Solicitud de creación:

```json
{
  "nombre": "Operador",
  "correo": "operador@example.com",
  "contrasena": "<contraseña>"
}
```

Observaciones:

- No existe registro público.
- El endpoint crea únicamente usuarios `OPERATOR`.
- No se permite desactivar administradores desde este endpoint.
- El administrador inicial se crea mediante variables de entorno del backend.

## Códigos HTTP

| Código | Uso |
|---|---|
| `200` | Consulta o actualización exitosa. |
| `201` | Recurso creado. |
| `204` | Baja lógica exitosa. |
| `400` | Datos inválidos u operación no permitida. |
| `401` | Credenciales inválidas o token ausente/expirado. |
| `403` | Rol insuficiente. |
| `404` | Recurso inexistente. |
| `409` | Duplicado o conflicto de concurrencia. |
| `500` | Error inesperado. |

## Formato de error

```json
{
  "timestamp": "2026-01-01T12:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Categoria no encontrada",
  "path": "/api/categorias/<ObjectId>"
}
```

No se devuelven contraseñas, hashes, URI de MongoDB ni trazas internas.
