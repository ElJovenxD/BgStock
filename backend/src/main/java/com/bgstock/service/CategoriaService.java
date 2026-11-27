package com.bgstock.service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;

import com.bgstock.model.Categoria;
import com.bgstock.repository.CategoriaRepository;
import com.bgstock.service.dto.CategoriaRequest;
import com.bgstock.service.exception.OperacionInvalidaException;
import com.bgstock.service.exception.RecursoDuplicadoException;
import com.bgstock.service.exception.RecursoNoEncontradoException;
import com.bgstock.service.validation.ValidadorDatos;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    public Categoria registrar(CategoriaRequest request) {
        ValidadorDatos.requerido(request, "solicitud");
        String nombre = ValidadorDatos.textoRequerido(request.nombre(), "nombre", 100);
        String nombreNormalizado = ValidadorDatos.normalizarNombre(nombre);
        validarNombreDisponible(nombreNormalizado, null);

        Categoria categoria = new Categoria();
        categoria.setNombre(nombre);
        categoria.setNombreNormalizado(nombreNormalizado);
        categoria.setDescripcion(ValidadorDatos.textoOpcional(request.descripcion(), "descripcion", 500));
        categoria.setActivo(true);
        return categoriaRepository.save(categoria);
    }

    public List<Categoria> listar() {
        return categoriaRepository.findAll();
    }

    public Categoria obtenerPorId(ObjectId id) {
        return buscar(id);
    }

    public Categoria actualizar(ObjectId id, CategoriaRequest request) {
        ValidadorDatos.requerido(request, "solicitud");
        Categoria categoria = buscar(id);
        String nombre = ValidadorDatos.textoRequerido(request.nombre(), "nombre", 100);
        String nombreNormalizado = ValidadorDatos.normalizarNombre(nombre);
        validarNombreDisponible(nombreNormalizado, id);

        categoria.setNombre(nombre);
        categoria.setNombreNormalizado(nombreNormalizado);
        categoria.setDescripcion(ValidadorDatos.textoOpcional(request.descripcion(), "descripcion", 500));
        return categoriaRepository.save(categoria);
    }

    public void desactivar(ObjectId id) {
        Categoria categoria = buscar(id);
        categoria.setActivo(false);
        categoriaRepository.save(categoria);
    }

    private Categoria buscar(ObjectId id) {
        if (id == null) {
            throw new OperacionInvalidaException("El id de la categoria es obligatorio");
        }
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoria no encontrada"));
    }

    private void validarNombreDisponible(String nombreNormalizado, ObjectId idActual) {
        Optional<Categoria> existente = categoriaRepository.findByNombreNormalizado(nombreNormalizado);
        if (existente.isPresent() && !Objects.equals(existente.get().getId(), idActual)) {
            throw new RecursoDuplicadoException("Ya existe una categoria con ese nombre");
        }
    }
}
