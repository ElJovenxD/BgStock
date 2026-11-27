package com.bgstock.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bgstock.model.Categoria;
import com.bgstock.repository.CategoriaRepository;
import com.bgstock.service.dto.CategoriaRequest;
import com.bgstock.service.exception.RecursoDuplicadoException;
import com.bgstock.service.exception.RecursoNoEncontradoException;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private CategoriaService categoriaService;

    @Test
    void registrarNormalizaNombreYActivaCategoria() {
        when(categoriaRepository.findByNombreNormalizado("bebidas frias")).thenReturn(Optional.empty());
        when(categoriaRepository.save(any(Categoria.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Categoria categoria = categoriaService.registrar(new CategoriaRequest(" Bebidas Frias ", "Bebidas"));

        assertEquals("Bebidas Frias", categoria.getNombre());
        assertEquals("bebidas frias", categoria.getNombreNormalizado());
        assertEquals("Bebidas", categoria.getDescripcion());
        assertTrue(categoria.getActivo());
    }

    @Test
    void registrarNombreDuplicadoRechazaOperacion() {
        Categoria existente = new Categoria();
        existente.setId(new ObjectId());
        when(categoriaRepository.findByNombreNormalizado("bebidas")).thenReturn(Optional.of(existente));

        assertThrows(RecursoDuplicadoException.class,
                () -> categoriaService.registrar(new CategoriaRequest("Bebidas", null)));

        verify(categoriaRepository, never()).save(any(Categoria.class));
    }

    @Test
    void obtenerCategoriaInexistenteRechazaOperacion() {
        ObjectId id = new ObjectId();
        when(categoriaRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> categoriaService.obtenerPorId(id));
    }

    @Test
    void actualizarCategoriaExistenteCambiaDatos() {
        ObjectId id = new ObjectId();
        Categoria categoria = new Categoria();
        categoria.setId(id);
        categoria.setActivo(true);
        when(categoriaRepository.findById(id)).thenReturn(Optional.of(categoria));
        when(categoriaRepository.findByNombreNormalizado("abarrotes")).thenReturn(Optional.empty());
        when(categoriaRepository.save(any(Categoria.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Categoria actualizada = categoriaService.actualizar(id, new CategoriaRequest("Abarrotes", "Nueva"));

        assertEquals("Abarrotes", actualizada.getNombre());
        assertEquals("abarrotes", actualizada.getNombreNormalizado());
        assertEquals("Nueva", actualizada.getDescripcion());
    }

    @Test
    void desactivarCategoriaAplicaBajaLogica() {
        ObjectId id = new ObjectId();
        Categoria categoria = new Categoria();
        categoria.setId(id);
        categoria.setActivo(true);
        when(categoriaRepository.findById(id)).thenReturn(Optional.of(categoria));
        when(categoriaRepository.save(any(Categoria.class))).thenAnswer(invocation -> invocation.getArgument(0));

        categoriaService.desactivar(id);

        assertEquals(false, categoria.getActivo());
        verify(categoriaRepository).save(categoria);
    }
}
