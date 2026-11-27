package com.bgstock.service;

import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;

import com.bgstock.model.Proveedor;
import com.bgstock.repository.ProveedorRepository;
import com.bgstock.service.dto.ProveedorRequest;
import com.bgstock.service.exception.OperacionInvalidaException;
import com.bgstock.service.exception.RecursoNoEncontradoException;
import com.bgstock.service.validation.ValidadorDatos;

@Service
public class ProveedorService {

    private final ProveedorRepository proveedorRepository;

    public ProveedorService(ProveedorRepository proveedorRepository) {
        this.proveedorRepository = proveedorRepository;
    }

    public Proveedor registrar(ProveedorRequest request) {
        ValidadorDatos.requerido(request, "solicitud");
        Proveedor proveedor = new Proveedor();
        aplicarDatos(proveedor, request);
        proveedor.setActivo(true);
        return proveedorRepository.save(proveedor);
    }

    public List<Proveedor> listar() {
        return proveedorRepository.findAll();
    }

    public Proveedor obtenerPorId(ObjectId id) {
        return buscar(id);
    }

    public Proveedor actualizar(ObjectId id, ProveedorRequest request) {
        ValidadorDatos.requerido(request, "solicitud");
        Proveedor proveedor = buscar(id);
        aplicarDatos(proveedor, request);
        return proveedorRepository.save(proveedor);
    }

    public void desactivar(ObjectId id) {
        Proveedor proveedor = buscar(id);
        proveedor.setActivo(false);
        proveedorRepository.save(proveedor);
    }

    private void aplicarDatos(Proveedor proveedor, ProveedorRequest request) {
        proveedor.setNombre(ValidadorDatos.textoRequerido(request.nombre(), "nombre", 150));
        proveedor.setIdentificacionFiscal(
                ValidadorDatos.textoOpcional(request.identificacionFiscal(), "identificacionFiscal", 50));
        proveedor.setContacto(ValidadorDatos.textoOpcional(request.contacto(), "contacto", 150));
        proveedor.setCorreo(ValidadorDatos.correoOpcional(request.correo()));
        proveedor.setTelefono(ValidadorDatos.textoOpcional(request.telefono(), "telefono", 30));
        proveedor.setDireccion(ValidadorDatos.textoOpcional(request.direccion(), "direccion", 250));
    }

    private Proveedor buscar(ObjectId id) {
        if (id == null) {
            throw new OperacionInvalidaException("El id del proveedor es obligatorio");
        }
        return proveedorRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Proveedor no encontrado"));
    }
}
