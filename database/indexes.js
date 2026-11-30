const target = db.getSiblingDB("bgstock");

target.usuarios.createIndex(
  { correo: 1 },
  { unique: true, name: "correo_1" }
);

target.categorias.createIndex(
  { nombreNormalizado: 1 },
  { unique: true, name: "nombreNormalizado_1" }
);
target.categorias.createIndex(
  { activo: 1, nombre: 1 },
  { name: "idx_categoria_activo_nombre" }
);

target.proveedores.createIndex(
  { activo: 1, nombre: 1 },
  { name: "idx_proveedor_activo_nombre" }
);

target.productos.createIndex(
  { sku: 1 },
  { unique: true, name: "sku_1" }
);
target.productos.createIndex(
  { categoriaId: 1, activo: 1 },
  { name: "idx_producto_categoria_activo" }
);
target.productos.createIndex(
  { proveedorId: 1, activo: 1 },
  { name: "idx_producto_proveedor_activo" }
);
target.productos.createIndex(
  { activo: 1, nombre: 1 },
  { name: "idx_producto_activo_nombre" }
);
target.productos.createIndex(
  { activo: 1, stockActual: 1 },
  { name: "idx_producto_activo_stock" }
);

target.movimientos.createIndex(
  { productoId: 1, fecha: -1 },
  { name: "idx_movimiento_producto_fecha" }
);
target.movimientos.createIndex(
  { tipo: 1, fecha: -1 },
  { name: "idx_movimiento_tipo_fecha" }
);
target.movimientos.createIndex(
  { usuarioId: 1, fecha: -1 },
  { name: "idx_movimiento_usuario_fecha" }
);
target.movimientos.createIndex(
  { proveedorId: 1, fecha: -1 },
  { name: "idx_movimiento_proveedor_fecha" }
);
target.movimientos.createIndex(
  { fecha: 1 },
  { name: "fecha_1" }
);

print("Índices creados o verificados en la base bgstock.");
