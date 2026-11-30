# Evidencias de BGStock

Esta carpeta almacena las capturas reales utilizadas en el Manual Técnico.

## Reglas

- Usar capturas del sistema real, no imágenes de referencia.
- No incluir contraseñas, hashes, URI de MongoDB, JWT_SECRET ni datos personales sensibles.
- Si una captura contiene correos o datos de usuarios, ocultarlos o recortarlos.
- Mantener los nombres de archivo indicados en `docs/manual-tecnico.md`.
- No afirmar que una captura fue tomada si el archivo no existe.

## Checklist

| N.º | Archivo esperado | Contenido |
|---|---|---|
| 01 | `01-login.png` | Pantalla de inicio de sesión. |
| 02 | `02-dashboard.png` | Dashboard con indicadores y movimientos reales. |
| 03 | `03-productos.png` | Listado o formulario de productos. |
| 04 | `04-categorias.png` | Listado o alta de categorías. |
| 05 | `05-proveedores.png` | Listado o alta de proveedores. |
| 06 | `06-inventario.png` | Registro de entrada, salida o ajuste. |
| 07 | `07-movimientos.png` | Historial de movimientos. |
| 08 | `08-usuarios.png` | Administración de usuarios operadores. |
| 09 | `09-atlas-colecciones.png` | Colecciones de la base `bgstock` en Atlas. |
| 10 | `10-render.png` | Backend desplegado o health check en Render. |
| 11 | `11-vercel.png` | Frontend desplegado en Vercel. |
| 12 | `12-android.png` | Aplicación Android instalada y funcionando. |

## Estado

- [ ] 01-login.png
- [ ] 02-dashboard.png
- [ ] 03-productos.png
- [ ] 04-categorias.png
- [ ] 05-proveedores.png
- [ ] 06-inventario.png
- [ ] 07-movimientos.png
- [ ] 08-usuarios.png
- [ ] 09-atlas-colecciones.png
- [ ] 10-render.png
- [ ] 11-vercel.png
- [ ] 12-android.png

Todas las capturas están pendientes en esta versión del repositorio.

## Cómo incorporarlas al manual

1. Guardar la imagen con el nombre indicado.
2. Abrir `docs/manual-tecnico.md`.
3. Reemplazar el bloque de captura pendiente por una imagen Markdown, por ejemplo:

```markdown
![Inicio de sesión](evidencias/01-login.png)
```

4. Verificar que la imagen no contenga datos sensibles.
