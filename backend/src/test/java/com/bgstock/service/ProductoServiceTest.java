package com.bgstock.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bgstock.model.Categoria;
import com.bgstock.model.Producto;
import com.bgstock.model.Proveedor;
import com.bgstock.repository.CategoriaRepository;
import com.bgstock.repository.ProductoRepository;
import com.bgstock.repository.ProveedorRepository;
import com.bgstock.service.dto.ProductoRequest;
import com.bgstock.service.exception.RecursoDuplicadoException;
import com.bgstock.service.exception.RecursoInactivoException;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private ProveedorRepository proveedorRepository;

    @InjectMocks
    private ProductoService productoService;

    @Test
    void registrarProductoIniciaStockEnCeroYActiva() {
        ObjectId categoriaId = new ObjectId();
        ObjectId proveedorId = new ObjectId();
        when(categoriaRepository.findById(categoriaId)).thenReturn(Optional.of(categoriaActiva(categoriaId)));
        when(proveedorRepository.findById(proveedorId)).thenReturn(Optional.of(proveedorActivo(proveedorId)));
        when(productoRepository.existsBySku("SKU-001")).thenReturn(false);
        when(productoRepository.save(any(Producto.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Producto producto = productoService.registrar(request("SKU-001", "Producto", categoriaId, proveedorId, "10.00"));

        assertEquals("SKU-001", producto.getSku());
        assertEquals(new BigDecimal("10.00"), producto.getPrecioCompra());
        assertEquals(new BigDecimal("15.00"), producto.getPrecioVenta());
        assertEquals(BigDecimal.ZERO, producto.getStockActual());
        assertEquals(new BigDecimal("2.00"), producto.getStockMinimo());
        assertTrue(producto.getActivo());
    }

    @Test
    void registrarProductoConSkuDuplicadoRechazaOperacion() {
        ObjectId categoriaId = new ObjectId();
        ObjectId proveedorId = new ObjectId();
        when(categoriaRepository.findById(categoriaId)).thenReturn(Optional.of(categoriaActiva(categoriaId)));
        when(proveedorRepository.findById(proveedorId)).thenReturn(Optional.of(proveedorActivo(proveedorId)));
        when(productoRepository.existsBySku("SKU-001")).thenReturn(true);

        assertThrows(RecursoDuplicadoException.class,
                () -> productoService.registrar(request("SKU-001", "Producto", categoriaId, proveedorId, "10.00")));

        verify(productoRepository, never()).save(any(Producto.class));
    }

    @Test
    void registrarProductoConCategoriaInactivaRechazaOperacion() {
        ObjectId categoriaId = new ObjectId();
        ObjectId proveedorId = new ObjectId();
        Categoria categoria = categoriaActiva(categoriaId);
        categoria.setActivo(false);
        when(categoriaRepository.findById(categoriaId)).thenReturn(Optional.of(categoria));

        assertThrows(RecursoInactivoException.class,
                () -> productoService.registrar(request("SKU-001", "Producto", categoriaId, proveedorId, "10.00")));

        verify(productoRepository, never()).save(any(Producto.class));
    }

    @Test
    void actualizarProductoNoModificaStockActual() {
        ObjectId id = new ObjectId();
        ObjectId categoriaId = new ObjectId();
        ObjectId proveedorId = new ObjectId();
        Producto producto = productoExistente(id, categoriaId, proveedorId);
        producto.setStockActual(new BigDecimal("7.50"));

        when(productoRepository.findById(id)).thenReturn(Optional.of(producto));
        when(categoriaRepository.findById(categoriaId)).thenReturn(Optional.of(categoriaActiva(categoriaId)));
        when(proveedorRepository.findById(proveedorId)).thenReturn(Optional.of(proveedorActivo(proveedorId)));
        when(productoRepository.findBySku("SKU-001")).thenReturn(Optional.of(producto));
        when(productoRepository.save(any(Producto.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProductoRequest request = new ProductoRequest(
                "SKU-001",
                "Producto Actualizado",
                "Nueva descripcion",
                categoriaId,
                proveedorId,
                new BigDecimal("11.00"),
                new BigDecimal("16.00"),
                new BigDecimal("3.00"),
                "unidad");

        Producto actualizado = productoService.actualizar(id, request);

        assertEquals("Producto Actualizado", actualizado.getNombre());
        assertEquals(new BigDecimal("11.00"), actualizado.getPrecioCompra());
        assertEquals(new BigDecimal("7.50"), actualizado.getStockActual());
    }

    @Test
    void desactivarProductoAplicaBajaLogica() {
        ObjectId id = new ObjectId();
        ObjectId categoriaId = new ObjectId();
        ObjectId proveedorId = new ObjectId();
        Producto producto = productoExistente(id, categoriaId, proveedorId);
        producto.setActivo(true);
        when(productoRepository.findById(id)).thenReturn(Optional.of(producto));
        when(productoRepository.save(any(Producto.class))).thenAnswer(invocation -> invocation.getArgument(0));

        productoService.desactivar(id);

        assertEquals(false, producto.getActivo());
        verify(productoRepository).save(producto);
    }

    private Categoria categoriaActiva(ObjectId id) {
        Categoria categoria = new Categoria();
        categoria.setId(id);
        categoria.setActivo(true);
        return categoria;
    }

    private Proveedor proveedorActivo(ObjectId id) {
        Proveedor proveedor = new Proveedor();
        proveedor.setId(id);
        proveedor.setActivo(true);
        return proveedor;
    }

    private Producto productoExistente(ObjectId id, ObjectId categoriaId, ObjectId proveedorId) {
        Producto producto = new Producto();
        producto.setId(id);
        producto.setSku("SKU-001");
        producto.setNombre("Producto");
        producto.setCategoriaId(categoriaId);
        producto.setProveedorId(proveedorId);
        producto.setPrecioCompra(new BigDecimal("10.00"));
        producto.setPrecioVenta(new BigDecimal("15.00"));
        producto.setStockActual(BigDecimal.ZERO);
        producto.setStockMinimo(new BigDecimal("2.00"));
        producto.setUnidadMedida("unidad");
        producto.setActivo(true);
        return producto;
    }

    private ProductoRequest request(
            String sku,
            String nombre,
            ObjectId categoriaId,
            ObjectId proveedorId,
            String precioCompra) {
        return new ProductoRequest(
                sku,
                nombre,
                "Descripcion",
                categoriaId,
                proveedorId,
                new BigDecimal(precioCompra),
                new BigDecimal("15.00"),
                new BigDecimal("2.00"),
                "unidad");
    }
}
