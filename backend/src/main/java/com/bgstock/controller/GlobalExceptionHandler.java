package com.bgstock.controller;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.bgstock.controller.dto.ApiErrorResponse;
import com.bgstock.service.exception.ConflictoConcurrenciaException;
import com.bgstock.service.exception.OperacionInvalidaException;
import com.bgstock.service.exception.RecursoDuplicadoException;
import com.bgstock.service.exception.RecursoInactivoException;
import com.bgstock.service.exception.RecursoNoEncontradoException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiErrorResponse> manejarAutenticacion(
            AuthenticationException excepcion,
            HttpServletRequest request) {
        return construirRespuesta(HttpStatus.UNAUTHORIZED, "Credenciales invalidas", request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiErrorResponse> manejarAccesoDenegado(
            AccessDeniedException excepcion,
            HttpServletRequest request) {
        return construirRespuesta(HttpStatus.FORBIDDEN,
                "No tiene permisos para realizar esta operacion", request);
    }

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ApiErrorResponse> manejarNoEncontrado(
            RecursoNoEncontradoException excepcion,
            HttpServletRequest request) {
        return construirRespuesta(HttpStatus.NOT_FOUND, excepcion.getMessage(), request);
    }

    @ExceptionHandler(RecursoDuplicadoException.class)
    public ResponseEntity<ApiErrorResponse> manejarDuplicado(
            RecursoDuplicadoException excepcion,
            HttpServletRequest request) {
        return construirRespuesta(HttpStatus.CONFLICT, excepcion.getMessage(), request);
    }

    @ExceptionHandler(ConflictoConcurrenciaException.class)
    public ResponseEntity<ApiErrorResponse> manejarConflictoConcurrencia(
            ConflictoConcurrenciaException excepcion,
            HttpServletRequest request) {
        return construirRespuesta(HttpStatus.CONFLICT, excepcion.getMessage(), request);
    }

    @ExceptionHandler(OperacionInvalidaException.class)
    public ResponseEntity<ApiErrorResponse> manejarOperacionInvalida(
            OperacionInvalidaException excepcion,
            HttpServletRequest request) {
        return construirRespuesta(HttpStatus.BAD_REQUEST, excepcion.getMessage(), request);
    }

    @ExceptionHandler(RecursoInactivoException.class)
    public ResponseEntity<ApiErrorResponse> manejarRecursoInactivo(
            RecursoInactivoException excepcion,
            HttpServletRequest request) {
        return construirRespuesta(HttpStatus.BAD_REQUEST, excepcion.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> manejarValidacion(
            MethodArgumentNotValidException excepcion,
            HttpServletRequest request) {
        String mensaje = excepcion.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .distinct()
                .collect(Collectors.joining(", "));
        if (mensaje.isBlank()) {
            mensaje = "Datos de entrada invalidos";
        }
        return construirRespuesta(HttpStatus.BAD_REQUEST, mensaje, request);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiErrorResponse> manejarRestriccion(
            ConstraintViolationException excepcion,
            HttpServletRequest request) {
        return construirRespuesta(HttpStatus.BAD_REQUEST, excepcion.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiErrorResponse> manejarTipoInvalido(
            MethodArgumentTypeMismatchException excepcion,
            HttpServletRequest request) {
        String mensaje = "El valor de '" + excepcion.getName() + "' no es valido";
        return construirRespuesta(HttpStatus.BAD_REQUEST, mensaje, request);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiErrorResponse> manejarParametroFaltante(
            MissingServletRequestParameterException excepcion,
            HttpServletRequest request) {
        String mensaje = "El parametro '" + excepcion.getParameterName() + "' es obligatorio";
        return construirRespuesta(HttpStatus.BAD_REQUEST, mensaje, request);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> manejarCuerpoInvalido(
            HttpMessageNotReadableException excepcion,
            HttpServletRequest request) {
        return construirRespuesta(HttpStatus.BAD_REQUEST, "El cuerpo de la solicitud no es valido", request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiErrorResponse> manejarConflictoDeDatos(
            DataIntegrityViolationException excepcion,
            HttpServletRequest request) {
        return construirRespuesta(HttpStatus.CONFLICT, "El recurso ya existe o viola una restriccion", request);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiErrorResponse> manejarRutaInexistente(
            NoResourceFoundException excepcion,
            HttpServletRequest request) {
        return construirRespuesta(HttpStatus.NOT_FOUND, "Recurso no encontrado", request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> manejarErrorInesperado(
            Exception excepcion,
            HttpServletRequest request) {
        log.error("Error no controlado en la API", excepcion);
        return construirRespuesta(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor", request);
    }

    private ResponseEntity<ApiErrorResponse> construirRespuesta(
            HttpStatus status,
            String mensaje,
            HttpServletRequest request) {
        ApiErrorResponse respuesta = new ApiErrorResponse(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                mensaje,
                request.getRequestURI());
        return ResponseEntity.status(status).body(respuesta);
    }
}
