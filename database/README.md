# Scripts de base de datos — BGStock

Esta carpeta contiene los scripts de referencia para preparar una base MongoDB compatible con BGStock.

## Archivos

- `schema.md`: modelo de las cinco colecciones, campos, tipos y relaciones.
- `indexes.js`: crea los índices declarados en las entidades del backend.
- `seed.js`: carga categorías, proveedores, productos y movimientos de ejemplo.

## Requisitos

- `mongosh` instalado.
- Una URI de MongoDB Atlas o de una instancia de prueba disponible en la variable de entorno `MONGODB_URI_BGSTOCK`.
- La URI debe apuntar a la base `bgstock`.

No escribas la URI, contraseñas ni cadenas de conexión en este archivo ni en los scripts.

## Orden de ejecución

Los scripts deben ejecutarse manualmente y solo después de autorizar operaciones sobre la base de datos:

```bash
mongosh "$MONGODB_URI_BGSTOCK" database/indexes.js
mongosh "$MONGODB_URI_BGSTOCK" database/seed.js
```

No se ejecutaron contra Atlas durante la creación de esta documentación.

## Comportamiento de `indexes.js`

Crea, si no existen:

- Índice único de `usuarios.correo`.
- Índice único de `categorias.nombreNormalizado`.
- Índice único de `productos.sku`.
- Índices compuestos de categorías, proveedores, productos y movimientos.
- Índice de `movimientos.fecha`.

`createIndex` es idempotente: si el índice ya existe con la misma definición, no se duplica. Si existieran documentos duplicados en un campo único, la creación del índice fallará y será necesario revisar los datos antes de continuar.

## Comportamiento de `seed.js`

- Inserta 6 categorías, 5 proveedores, 36 productos y los movimientos de ENTRADA necesarios para el stock inicial.
- Es idempotente para categorías, proveedores, productos y referencias de carga inicial.
- No crea usuarios.
- No utiliza contraseñas ni hashes.
- Requiere que exista al menos un usuario `ADMIN` activo.
- Usa el administrador existente como responsable de los movimientos de carga inicial.
- Los productos con stock inicial mayor a cero generan un movimiento `ENTRADA` con referencia `CARGA-INICIAL-<SKU>`.
- El producto `BAS-004` se crea con stock cero y sin movimiento inicial.

Si no existe un administrador activo, el script se detiene. El administrador inicial debe crearse con el mecanismo seguro del backend, usando variables de entorno, o por el procedimiento autorizado del proyecto.

## Seguridad

- No ejecutar estos scripts contra la base del proyecto Football Tournament Manager.
- Verificar dos veces la variable `MONGODB_URI_BGSTOCK` antes de ejecutar.
- Para una demostración académica, usar una base de pruebas o una copia de seguridad.
- No guardar credenciales en Git, archivos `.env` versionados, capturas ni documentación.
