const target = db.getSiblingDB("bgstock");

function normalizar(texto) {
  return texto
    .normalize("NFD")
    .replace(/[\u0300-\u036f]/g, "")
    .toLowerCase()
    .replace(/\s+/g, " ")
    .trim();
}

function dec(valor) {
  return NumberDecimal(String(valor));
}

const ahora = new Date();
const admin = target.usuarios.findOne(
  { rol: "ADMIN", activo: true },
  { _id: 1 }
);

if (!admin) {
  print("No existe un usuario ADMIN activo.");
  print("Crea el administrador inicial con el mecanismo de variables de entorno del backend y vuelve a ejecutar seed.js.");
  quit(1);
}

const categorias = [
  ["Fútbol", "Balones, protección y accesorios para fútbol."],
  ["Básquetbol", "Balones, aros y accesorios para básquetbol."],
  ["Voleibol", "Balones, redes y protección para voleibol."],
  ["Fitness y entrenamiento", "Equipo para fuerza, cardio y entrenamiento funcional."],
  ["Ciclismo", "Accesorios y equipo de seguridad para ciclismo."],
  ["Accesorios deportivos", "Complementos para la práctica deportiva."]
];

const proveedores = [
  {
    nombre: "Distribuidora Deportiva del Norte",
    identificacionFiscal: "DEMO-DDN-001",
    contacto: "Departamento de compras",
    correo: "compras@ddnorte.example",
    telefono: "8181234567",
    direccion: "Av. Constitución 1200, Monterrey, NL"
  },
  {
    nombre: "Comercial Athlon",
    identificacionFiscal: "DEMO-CAT-002",
    contacto: "Ventas corporativas",
    correo: "ventas@athlon.example",
    telefono: "5552345678",
    direccion: "Calzada de Tlalpan 850, CDMX"
  },
  {
    nombre: "Importadora FitPro",
    identificacionFiscal: "DEMO-IFP-003",
    contacto: "Compras y logística",
    correo: "compras@fitpro.example",
    telefono: "3339876543",
    direccion: "Av. López Mateos 450, Guadalajara, JAL"
  },
  {
    nombre: "Suministros Cancha Verde",
    identificacionFiscal: "DEMO-SCV-004",
    contacto: "Atención a clubes",
    correo: "contacto@canchaverde.example",
    telefono: "2224567890",
    direccion: "Blvd. Atlixco 220, Puebla, PUE"
  },
  {
    nombre: "Global Sports Supply",
    identificacionFiscal: "DEMO-GSS-005",
    contacto: "Exportaciones",
    correo: "sales@globalsports.example",
    telefono: "5511223344",
    direccion: "Insurgentes Sur 1602, CDMX"
  }
];

const productos = [
  ["FTB-001", "Balón fútbol profesional No. 5", "Balón cosido a máquina, tamaño 5, para entrenamiento y competencia.", "Fútbol", "Distribuidora Deportiva del Norte", 320, 549, 10, "pieza", 40],
  ["FTB-002", "Balón fútbol sala No. 4", "Balón de bajo rebote para canchas de fútbol sala.", "Fútbol", "Global Sports Supply", 250, 429, 8, "pieza", 26],
  ["FTB-003", "Guantes de portero profesionales", "Guantes con palma de látex y protección para dedos.", "Fútbol", "Comercial Athlon", 420, 749, 6, "par", 18],
  ["FTB-004", "Espinilleras con tobillera", "Protección ligera con tobillera ajustable.", "Fútbol", "Distribuidora Deportiva del Norte", 110, 199, 15, "par", 60],
  ["FTB-005", "Red de portería 7.32 x 2.44 m", "Red de polietileno para portería reglamentaria.", "Fútbol", "Suministros Cancha Verde", 850, 1499, 3, "juego", 2],
  ["FTB-006", "Juego de 10 conos 30 cm", "Conos de entrenamiento con base reforzada.", "Fútbol", "Suministros Cancha Verde", 280, 449, 10, "juego", 35],
  ["FTB-007", "Silbato árbitro profesional", "Silbato de alta potencia con cordón.", "Fútbol", "Global Sports Supply", 45, 89, 12, "pieza", 75],
  ["FTB-008", "Bomba manual para balones", "Bomba con aguja y boquilla para inflado.", "Fútbol", "Comercial Athlon", 85, 149, 10, "pieza", 42],
  ["BAS-001", "Balón básquetbol indoor No. 7", "Balón de cuero compuesto para cancha interior.", "Básquetbol", "Distribuidora Deportiva del Norte", 380, 649, 10, "pieza", 36],
  ["BAS-002", "Balón básquetbol exterior No. 7", "Balón resistente para canchas exteriores.", "Básquetbol", "Global Sports Supply", 340, 579, 10, "pieza", 30],
  ["BAS-003", "Aro básquetbol con red", "Aro de acero con red y soporte reforzado.", "Básquetbol", "Suministros Cancha Verde", 950, 1699, 3, "juego", 10],
  ["BAS-004", "Mini aro ajustable infantil", "Aro ajustable para entrenamiento infantil.", "Básquetbol", "Importadora FitPro", 520, 899, 4, "juego", 0],
  ["BAS-005", "Manga compresiva para brazo", "Manga elástica de compresión ligera.", "Básquetbol", "Comercial Athlon", 70, 129, 15, "pieza", 50],
  ["BAS-006", "Banda para muñeca", "Banda acolchada para soporte de muñeca.", "Básquetbol", "Distribuidora Deportiva del Norte", 40, 79, 20, "par", 80],
  ["VOL-001", "Balón voleibol indoor", "Balón tamaño oficial para cancha interior.", "Voleibol", "Distribuidora Deportiva del Norte", 290, 499, 10, "pieza", 32],
  ["VOL-002", "Balón voleibol playa", "Balón resistente al agua para voleibol de playa.", "Voleibol", "Global Sports Supply", 310, 529, 8, "pieza", 24],
  ["VOL-003", "Red de voleibol 9.5 x 1 m", "Red con banda superior y refuerzos laterales.", "Voleibol", "Suministros Cancha Verde", 780, 1299, 3, "juego", 9],
  ["VOL-004", "Rodilleras acolchadas", "Rodilleras de neopreno para entrenamiento.", "Voleibol", "Comercial Athlon", 95, 169, 15, "par", 55],
  ["VOL-005", "Antenas y cintas para red", "Kit de antenas y cintas reglamentarias.", "Voleibol", "Suministros Cancha Verde", 120, 219, 6, "juego", 20],
  ["FIT-001", "Mancuerna hexagonal 5 kg", "Mancuerna recubierta para entrenamiento de fuerza.", "Fitness y entrenamiento", "Importadora FitPro", 180, 299, 8, "pieza", 40],
  ["FIT-002", "Mancuerna hexagonal 10 kg", "Mancuerna recubierta para fuerza y acondicionamiento.", "Fitness y entrenamiento", "Importadora FitPro", 320, 529, 6, "pieza", 24],
  ["FIT-003", "Banda elástica de resistencia", "Banda de látex para entrenamiento funcional.", "Fitness y entrenamiento", "Importadora FitPro", 60, 119, 20, "pieza", 90],
  ["FIT-004", "Mat de yoga 6 mm", "Tapete antideslizante para yoga y pilates.", "Fitness y entrenamiento", "Comercial Athlon", 210, 359, 10, "pieza", 45],
  ["FIT-005", "Cuerda para saltar ajustable", "Cuerda de velocidad con longitud ajustable.", "Fitness y entrenamiento", "Global Sports Supply", 75, 139, 15, "pieza", 65],
  ["FIT-006", "Kettlebell 8 kg", "Pesa rusa recubierta para entrenamiento funcional.", "Fitness y entrenamiento", "Importadora FitPro", 350, 599, 5, "pieza", 4],
  ["CIC-001", "Casco ciclismo adulto", "Casco ventilado con sistema de ajuste trasero.", "Ciclismo", "Comercial Athlon", 480, 849, 6, "pieza", 22],
  ["CIC-002", "Guantes ciclismo con gel", "Guantes con palma acolchada y cierre ajustable.", "Ciclismo", "Global Sports Supply", 160, 289, 10, "par", 38],
  ["CIC-003", "Luz LED trasera recargable", "Luz trasera USB con modos de intensidad.", "Ciclismo", "Importadora FitPro", 90, 169, 15, "pieza", 50],
  ["CIC-004", "Candado de cable 1.2 m", "Candado de cable con combinación de cuatro dígitos.", "Ciclismo", "Distribuidora Deportiva del Norte", 140, 249, 10, "pieza", 34],
  ["CIC-005", "Bomba de piso con manómetro", "Bomba para bicicleta con medidor de presión.", "Ciclismo", "Suministros Cancha Verde", 260, 449, 6, "pieza", 5],
  ["CIC-006", "Botella deportiva 750 ml", "Botella libre de BPA con boquilla deportiva.", "Ciclismo", "Comercial Athlon", 55, 109, 20, "pieza", 80],
  ["ACC-001", "Bolsa deportiva 40 L", "Bolsa con compartimento para calzado y correa ajustable.", "Accesorios deportivos", "Comercial Athlon", 280, 489, 8, "pieza", 28],
  ["ACC-002", "Calcetines deportivos", "Calcetines de algodón con soporte en arco.", "Accesorios deportivos", "Global Sports Supply", 45, 89, 25, "par", 100],
  ["ACC-003", "Toalla microfibra", "Toalla de secado rápido para entrenamiento.", "Accesorios deportivos", "Importadora FitPro", 70, 129, 15, "pieza", 60],
  ["ACC-004", "Botella térmica 1 L", "Botella de acero inoxidable con tapa hermética.", "Accesorios deportivos", "Comercial Athlon", 150, 269, 12, "pieza", 42],
  ["ACC-005", "Silbato con cordón", "Silbato ligero para entrenadores y árbitros.", "Accesorios deportivos", "Suministros Cancha Verde", 25, 59, 25, "pieza", 120]
];

let insertedCategories = 0;
let insertedProviders = 0;
let insertedProducts = 0;
let skippedProducts = 0;
let insertedMovements = 0;

const categoryIds = {};
for (const [nombre, descripcion] of categorias) {
  const nombreNormalizado = normalizar(nombre);
  const existing = target.categorias.findOne(
    { nombreNormalizado: nombreNormalizado },
    { _id: 1 }
  );

  if (existing) {
    categoryIds[nombre] = existing._id;
  } else {
    const id = new ObjectId();
    target.categorias.insertOne({
      _id: id,
      _class: "com.bgstock.model.Categoria",
      nombre: nombre,
      nombreNormalizado: nombreNormalizado,
      descripcion: descripcion,
      activo: true,
      fechaCreacion: ahora,
      fechaActualizacion: ahora
    });
    categoryIds[nombre] = id;
    insertedCategories += 1;
  }
}

const providerIds = {};
for (const proveedor of proveedores) {
  const existing = target.proveedores.findOne(
    { nombre: proveedor.nombre },
    { _id: 1 }
  );

  if (existing) {
    providerIds[proveedor.nombre] = existing._id;
  } else {
    const id = new ObjectId();
    target.proveedores.insertOne({
      _id: id,
      _class: "com.bgstock.model.Proveedor",
      nombre: proveedor.nombre,
      identificacionFiscal: proveedor.identificacionFiscal,
      contacto: proveedor.contacto,
      correo: proveedor.correo,
      telefono: proveedor.telefono,
      direccion: proveedor.direccion,
      activo: true,
      fechaCreacion: ahora,
      fechaActualizacion: ahora
    });
    providerIds[proveedor.nombre] = id;
    insertedProviders += 1;
  }
}

for (const producto of productos) {
  const [
    sku,
    nombre,
    descripcion,
    categoria,
    proveedor,
    precioCompra,
    precioVenta,
    stockMinimo,
    unidadMedida,
    stockInicial
  ] = producto;

  const referencia = "CARGA-INICIAL-" + sku;
  const existing = target.productos.findOne({ sku: sku }, { _id: 1, stockActual: 1 });

  if (existing) {
    skippedProducts += 1;

    const stockActual = existing.stockActual
      ? Number(existing.stockActual.toString())
      : 0;
    const movimientoExistente = target.movimientos.findOne(
      { referencia: referencia },
      { _id: 1 }
    );

    if (stockInicial > 0 && stockActual === 0 && !movimientoExistente) {
      target.movimientos.insertOne({
        _id: new ObjectId(),
        _class: "com.bgstock.model.Movimiento",
        productoId: existing._id,
        usuarioId: admin._id,
        proveedorId: providerIds[proveedor],
        tipo: "ENTRADA",
        cantidad: dec(stockInicial),
        stockAnterior: dec(0),
        stockNuevo: dec(stockInicial),
        motivo: "Carga inicial de inventario",
        referencia: referencia,
        fecha: ahora
      });
      target.productos.updateOne(
        { _id: existing._id },
        { $set: { stockActual: dec(stockInicial), fechaActualizacion: ahora } }
      );
      insertedMovements += 1;
    }
    continue;
  }

  const productId = new ObjectId();
  const categoriaId = categoryIds[categoria];
  const proveedorId = providerIds[proveedor];

  target.productos.insertOne({
    _id: productId,
    _class: "com.bgstock.model.Producto",
    sku: sku,
    nombre: nombre,
    descripcion: descripcion,
    categoriaId: categoriaId,
    proveedorId: proveedorId,
    precioCompra: dec(precioCompra),
    precioVenta: dec(precioVenta),
    stockActual: dec(0),
    stockMinimo: dec(stockMinimo),
    unidadMedida: unidadMedida,
    activo: true,
    fechaCreacion: ahora,
    fechaActualizacion: ahora
  });
  insertedProducts += 1;

  if (stockInicial > 0) {
    target.movimientos.insertOne({
      _id: new ObjectId(),
      _class: "com.bgstock.model.Movimiento",
      productoId: productId,
      usuarioId: admin._id,
      proveedorId: proveedorId,
      tipo: "ENTRADA",
      cantidad: dec(stockInicial),
      stockAnterior: dec(0),
      stockNuevo: dec(stockInicial),
      motivo: "Carga inicial de inventario",
      referencia: referencia,
      fecha: ahora
    });
    target.productos.updateOne(
      { _id: productId },
      { $set: { stockActual: dec(stockInicial), fechaActualizacion: ahora } }
    );
    insertedMovements += 1;
  }
}

print("Categorías insertadas: " + insertedCategories);
print("Proveedores insertados: " + insertedProviders);
print("Productos insertados: " + insertedProducts);
print("Productos omitidos por existir: " + skippedProducts);
print("Movimientos insertados: " + insertedMovements);
print("Usuarios en la base: " + target.usuarios.countDocuments({}));
print("Carga inicial finalizada. No se crearon ni modificaron usuarios.");
