package com.bgstock.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;

import com.bgstock.model.Categoria;
import com.bgstock.model.Producto;
import com.bgstock.model.Proveedor;
import com.bgstock.repository.CategoriaRepository;
import com.bgstock.repository.ProductoRepository;
import com.bgstock.repository.ProveedorRepository;
import com.bgstock.service.dto.ProductoRequest;
import com.bgstock.service.exception.OperacionInvalidaException;
import com.bgstock.service.exception.RecursoDuplicadoException;
import com.bgstock.service.exception.RecursoInactivoException;
import com.bgstock.service.exception.RecursoNoEncontradoException;
import com.bgstock.service.validation.ValidadorDatos;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProveedorRepository proveedorRepository;

    public ProductoService(
            ProductoRepository productoRepository,
            CategoriaRepository categoriaRepository,
            ProveedorRepository proveedorRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
        this.proveedorRepository = proveedorRepository;
    }

    public Producto registrar(ProductoRequest request) {
        ProductoValidado datos = validar(request);
        validarCategoriaActiva(datos.categoriaId());
        validarProveedorActivo(datos.proveedorId());
        if (productoRepository.existsBySku(datos.sku())) {
            throw new RecursoDuplicadoException("Ya existe un producto con ese SKU");
        }

        Producto producto = new Producto();
        aplicarDatos(producto, datos);
        producto.setStockActual(BigDecimal.ZERO);
        producto.setActivo(true);
        return productoRepository.save(producto);
    }

    public List<Producto> listar() {
        return productoRepository.findAll();
    }

    public Producto obtenerPorId(ObjectId id) {
        return buscar(id);
    }

    public Producto buscarPorSku(String sku) {
        String skuLimpio = ValidadorDatos.textoRequerido(sku, "sku", 64);
        return productoRepository.findBySku(skuLimpio)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado"));
    }

    public List<Producto> buscarPorNombre(String nombre) {
        String nombreLimpio = ValidadorDatos.textoRequerido(nombre, "nombre", 150);
        return productoRepository.findByNombreContainingIgnoreCaseOrderByNombreAsc(nombreLimpio);
    }

    public Producto actualizar(ObjectId id, ProductoRequest request) {
        Producto producto = buscar(id);
        ProductoValidado datos = validar(request);
        validarCategoriaActiva(datos.categoriaId());
        validarProveedorActivo(datos.proveedorId());

        productoRepository.findBySku(datos.sku())
                .filter(existente -> !Objects.equals(existente.getId(), id))
                .ifPresent(existente -> {
                    throw new RecursoDuplicadoException("Ya existe un producto con ese SKU");
                });

        aplicarDatos(producto, datos);
        return productoRepository.save(producto);
    }

    public void desactivar(ObjectId id) {
        Producto producto = buscar(id);
        producto.setActivo(false);
        productoRepository.save(producto);
    }

    private void aplicarDatos(Producto producto, ProductoValidado datos) {
        producto.setSku(datos.sku());
        producto.setNombre(datos.nombre());
        producto.setDescripcion(datos.descripcion());
        producto.setCategoriaId(datos.categoriaId());
        producto.setProveedorId(datos.proveedorId());
        producto.setPrecioCompra(datos.precioCompra());
        producto.setPrecioVenta(datos.precioVenta());
        producto.setStockMinimo(datos.stockMinimo());
        producto.setUnidadMedida(datos.unidadMedida());
    }

    private ProductoValidado validar(ProductoRequest request) {
        ValidadorDatos.requerido(request, "solicitud");
        String sku = ValidadorDatos.textoRequerido(request.sku(), "sku", 64);
        String nombre = ValidadorDatos.textoRequerido(request.nombre(), "nombre", 150);
        String descripcion = ValidadorDatos.textoOpcional(request.descripcion(), "descripcion", 1000);
        ValidadorDatos.requerido(request.categoriaId(), "categoriaId");
        ValidadorDatos.requerido(request.proveedorId(), "proveedorId");

        BigDecimal precioCompra = ValidadorDatos.decimalNoNegativo(request.precioCompra(), "precioCompra");
        ValidadorDatos.decimalEscalaMaxima(precioCompra, "precioCompra", 2);
        BigDecimal precioVenta = ValidadorDatos.decimalNoNegativo(request.precioVenta(), "precioVenta");
        ValidadorDatos.decimalEscalaMaxima(precioVenta, "precioVenta", 2);
        BigDecimal stockMinimo = ValidadorDatos.decimalNoNegativo(request.stockMinimo(), "stockMinimo");
        String unidadMedida = ValidadorDatos.textoRequerido(request.unidadMedida(), "unidadMedida", 30);

        return new ProductoValidado(
                sku,
                nombre,
                descripcion,
                request.categoriaId(),
                request.proveedorId(),
                precioCompra,
                precioVenta,
                stockMinimo,
                unidadMedida);
    }

    private void validarCategoriaActiva(ObjectId categoriaId) {
        Categoria categoria = categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoria no encontrada"));
        if (!Boolean.TRUE.equals(categoria.getActivo())) {
            throw new RecursoInactivoException("La categoria no esta activa");
        }
    }

    private void validarProveedorActivo(ObjectId proveedorId) {
        Proveedor proveedor = proveedorRepository.findById(proveedorId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Proveedor no encontrado"));
        if (!Boolean.TRUE.equals(proveedor.getActivo())) {
            throw new RecursoInactivoException("El proveedor no esta activo");
        }
    }

    private Producto buscar(ObjectId id) {
        if (id == null) {
            throw new OperacionInvalidaException("El id del producto es obligatorio");
        }
        return productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado"));
    }

    private record ProductoValidado(
            String sku,
            String nombre,
            String descripcion,
            ObjectId categoriaId,
            ObjectId proveedorId,
            BigDecimal precioCompra,
            BigDecimal precioVenta,
            BigDecimal stockMinimo,
            String unidadMedida) {
    }
}
