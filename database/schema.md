# Esquema de MongoDB — BGStock

Base de datos: `bgstock`.

Las fechas `LocalDateTime` del backend se almacenan como `Date` de BSON. Los precios y cantidades se almacenan como `Decimal128`. Las referencias se almacenan como `ObjectId`; no se utilizan DBRef.

El campo técnico `_class` es añadido por Spring Data MongoDB para identificar el tipo Java del documento.

## 1. usuarios

| Campo | Tipo BSON | Obligatorio | Descripción |
|---|---|---|---|
| `_id` | ObjectId | Sí | Identificador del usuario. |
| `_class` | String | Técnico | Nombre de la clase Java. |
| `nombre` | String | Sí | Nombre del usuario. Máximo 100 caracteres. |
| `correo` | String | Sí | Correo único. Máximo 150 caracteres. |
| `contrasenaHash` | String | Sí | Hash BCrypt; nunca se expone en respuestas. |
| `rol` | String | Sí | Enum `ADMIN` u `OPERATOR`. |
| `activo` | Boolean | Sí | Baja lógica. |
| `fechaCreacion` | Date | Auditoría | Fecha de creación. |
| `fechaActualizacion` | Date | Auditoría | Última modificación. |
| `ultimoAcceso` | Date | No | Último inicio de sesión. |

Índice declarado:

- `correo` único.

## 2. categorias

| Campo | Tipo BSON | Obligatorio | Descripción |
|---|---|---|---|
| `_id` | ObjectId | Sí | Identificador de categoría. |
| `_class` | String | Técnico | Nombre de la clase Java. |
| `nombre` | String | Sí | Nombre visible. Máximo 100 caracteres. |
| `nombreNormalizado` | String | Sí | Nombre normalizado único. Máximo 100 caracteres. |
| `descripcion` | String | No | Descripción. Máximo 500 caracteres. |
| `activo` | Boolean | Sí | Baja lógica. |
| `fechaCreacion` | Date | Auditoría | Fecha de creación. |
| `fechaActualizacion` | Date | Auditoría | Última modificación. |

Índices declarados:

- `nombreNormalizado` único.
- Compuesto `{ activo: 1, nombre: 1 }`.

## 3. proveedores

| Campo | Tipo BSON | Obligatorio | Descripción |
|---|---|---|---|
| `_id` | ObjectId | Sí | Identificador del proveedor. |
| `_class` | String | Técnico | Nombre de la clase Java. |
| `nombre` | String | Sí | Nombre del proveedor. Máximo 150 caracteres. |
| `identificacionFiscal` | String | No | Identificación fiscal. Máximo 50 caracteres. |
| `contacto` | String | No | Persona o área de contacto. Máximo 150 caracteres. |
| `correo` | String | No | Correo de contacto. Máximo 150 caracteres. |
| `telefono` | String | No | Teléfono. Máximo 30 caracteres. |
| `direccion` | String | No | Dirección. Máximo 250 caracteres. |
| `activo` | Boolean | Sí | Baja lógica. |
| `fechaCreacion` | Date | Auditoría | Fecha de creación. |
| `fechaActualizacion` | Date | Auditoría | Última modificación. |

Índice declarado:

- Compuesto `{ activo: 1, nombre: 1 }`.

## 4. productos

| Campo | Tipo BSON | Obligatorio | Descripción |
|---|---|---|---|
| `_id` | ObjectId | Sí | Identificador del producto. |
| `_class` | String | Técnico | Nombre de la clase Java. |
| `sku` | String | Sí | SKU único. Máximo 64 caracteres. |
| `nombre` | String | Sí | Nombre del producto. Máximo 150 caracteres. |
| `descripcion` | String | No | Descripción. Máximo 1000 caracteres. |
| `categoriaId` | ObjectId | Sí | Referencia a `categorias._id`. |
| `proveedorId` | ObjectId | Sí | Referencia a `proveedores._id`. |
| `precioCompra` | Decimal128 | Sí | Precio de compra, mayor o igual a cero. |
| `precioVenta` | Decimal128 | Sí | Precio de venta, mayor o igual a cero. |
| `stockActual` | Decimal128 | Sí | Existencias actuales, no negativas. |
| `stockMinimo` | Decimal128 | Sí | Umbral mínimo, no negativo. |
| `unidadMedida` | String | Sí | Unidad. Máximo 30 caracteres. |
| `activo` | Boolean | Sí | Baja lógica. |
| `fechaCreacion` | Date | Auditoría | Fecha de creación. |
| `fechaActualizacion` | Date | Auditoría | Última modificación. |

Índices declarados:

- `sku` único.
- Compuesto `{ categoriaId: 1, activo: 1 }`.
- Compuesto `{ proveedorId: 1, activo: 1 }`.
- Compuesto `{ activo: 1, nombre: 1 }`.
- Compuesto `{ activo: 1, stockActual: 1 }`.

## 5. movimientos

| Campo | Tipo BSON | Obligatorio | Descripción |
|---|---|---|---|
| `_id` | ObjectId | Sí | Identificador del movimiento. |
| `_class` | String | Técnico | Nombre de la clase Java. |
| `productoId` | ObjectId | Sí | Referencia a `productos._id`. |
| `usuarioId` | ObjectId | Sí | Referencia a `usuarios._id`. |
| `proveedorId` | ObjectId | No | Referencia opcional a `proveedores._id`. |
| `tipo` | String | Sí | Enum `ENTRADA`, `SALIDA` o `AJUSTE`. |
| `cantidad` | Decimal128 | Sí | Cantidad positiva registrada. |
| `stockAnterior` | Decimal128 | Sí | Stock antes del movimiento, no negativo. |
| `stockNuevo` | Decimal128 | Sí | Stock después del movimiento, no negativo. |
| `motivo` | String | No | Motivo. Máximo 250 caracteres. |
| `referencia` | String | No | Referencia documental. Máximo 100 caracteres. |
| `fecha` | Date | Sí | Fecha del movimiento. |

Índices declarados:

- Compuesto `{ productoId: 1, fecha: -1 }`.
- Compuesto `{ tipo: 1, fecha: -1 }`.
- Compuesto `{ usuarioId: 1, fecha: -1 }`.
- Compuesto `{ proveedorId: 1, fecha: -1 }`.
- `{ fecha: 1 }`.

## Relaciones

- `productos.categoriaId` → `categorias._id`.
- `productos.proveedorId` → `proveedores._id`.
- `movimientos.productoId` → `productos._id`.
- `movimientos.usuarioId` → `usuarios._id`.
- `movimientos.proveedorId` → `proveedores._id` (opcional).

MongoDB no impone estas relaciones como claves foráneas. La aplicación valida la existencia y el estado activo al crear productos y movimientos.

## Reglas de inventario representadas

- `ENTRADA`: incrementa el stock.
- `SALIDA`: disminuye el stock y no permite resultados negativos.
- `AJUSTE`: establece el stock destino y rechaza el caso en que el destino sea igual al stock actual.
- `cantidad` se guarda como valor positivo. En un ajuste representa la diferencia absoluta.
- El stock se modifica mediante `InventarioService`, no desde el formulario normal de productos.
