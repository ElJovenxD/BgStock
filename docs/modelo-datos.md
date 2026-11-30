# Modelo de datos — BGStock

BGStock utiliza MongoDB Atlas con la base `bgstock` y cinco colecciones relacionadas. Las referencias se realizan mediante `ObjectId`, no mediante DBRef. Los precios y cantidades se almacenan como `Decimal128`.

## Diagrama de relaciones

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

## Colecciones

### usuarios

Representa a las personas que pueden acceder al sistema.

- `rol`: `ADMIN` u `OPERATOR`.
- `activo`: baja lógica.
- `contrasenaHash`: hash BCrypt.
- `correo`: único.
- `ultimoAcceso`: se actualiza al iniciar sesión.

### categorias

Agrupa productos.

- `nombreNormalizado`: generado por el backend, único.
- `activo`: baja lógica.
- Un producto referencia una categoría mediante `categoriaId`.

### proveedores

Contiene los datos de abasto y contacto.

- `activo`: baja lógica.
- Un producto referencia un proveedor mediante `proveedorId`.
- Un movimiento puede guardar un proveedor opcional.

### productos

Representa los artículos del inventario.

- `sku`: único.
- `precioCompra`, `precioVenta`, `stockActual` y `stockMinimo`: `Decimal128`.
- `categoriaId` y `proveedorId`: referencias obligatorias.
- `activo`: baja lógica.
- El stock no se modifica desde el formulario normal de productos; se modifica mediante movimientos.

### movimientos

Registra la trazabilidad del inventario.

- `tipo`: `ENTRADA`, `SALIDA` o `AJUSTE`.
- `cantidad`: `Decimal128` positiva.
- `stockAnterior` y `stockNuevo`: `Decimal128` no negativos.
- `productoId`: obligatorio.
- `usuarioId`: usuario autenticado que registra el movimiento.
- `proveedorId`: opcional.
- `fecha`: fecha del movimiento.

## Reglas de inventario

- `ENTRADA`: `stockNuevo = stockAnterior + cantidad`.
- `SALIDA`: `stockNuevo = stockAnterior - cantidad`; se rechaza si el resultado sería negativo.
- `AJUSTE`: `stockNuevo` es el destino; se rechaza si es igual al stock anterior; `cantidad = |stockNuevo - stockAnterior|`.
- El stock nunca puede quedar negativo.
- La actualización del producto y el registro del movimiento se realizan en una transacción MongoDB.

## Índices declarados

- `usuarios.correo` único.
- `categorias.nombreNormalizado` único.
- `productos.sku` único.
- Compuestos de categorías, proveedores, productos y movimientos.
- `movimientos.fecha`.

La creación de estos índices está preparada en `database/indexes.js`. Los índices declarados en las entidades no se crean automáticamente en Atlas mientras `spring.data.mongodb.auto-index-creation` permanezca deshabilitado.

## Tipos de datos

| Tipo Java | Representación MongoDB |
|---|---|
| `ObjectId` | ObjectId |
| `String` | String |
| `Boolean` | Boolean |
| `BigDecimal` | Decimal128 |
| `LocalDateTime` | Date |
| `Rol` | String enumerado |
| `TipoMovimiento` | String enumerado |

Los documentos incluyen el campo técnico `_class` generado por Spring Data MongoDB.

## Referencias

- `productos.categoriaId` → `categorias._id`
- `productos.proveedorId` → `proveedores._id`
- `movimientos.productoId` → `productos._id`
- `movimientos.usuarioId` → `usuarios._id`
- `movimientos.proveedorId` → `proveedores._id` (opcional)

MongoDB no aplica integridad referencial automática. El backend valida la existencia y el estado activo de las referencias utilizadas en productos y movimientos.
