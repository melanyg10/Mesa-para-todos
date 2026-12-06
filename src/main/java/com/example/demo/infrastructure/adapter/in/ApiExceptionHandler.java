package com.example.demo.infrastructure.adapter.in;

import com.example.demo.application.exception.AccesoDenegadoException;
import com.example.demo.application.exception.CredencialesInvalidasException;
import com.example.demo.application.exception.GeocodificacionNoDisponibleException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(CredencialesInvalidasException.class)
    public ResponseEntity<Map<String, String>> credencialesInvalidas(
            CredencialesInvalidasException excepcion) {
        return respuesta(HttpStatus.UNAUTHORIZED, excepcion.getMessage());
    }

    @ExceptionHandler(AccesoDenegadoException.class)
    public ResponseEntity<Map<String, String>> accesoDenegado(
            AccesoDenegadoException excepcion) {
        return respuesta(HttpStatus.FORBIDDEN, excepcion.getMessage());
    }

    @ExceptionHandler(GeocodificacionNoDisponibleException.class)
    public ResponseEntity<Map<String, String>> geocodificacionNoDisponible(
            GeocodificacionNoDisponibleException excepcion) {
        return respuesta(HttpStatus.SERVICE_UNAVAILABLE, excepcion.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> datosInvalidos(
            MethodArgumentNotValidException excepcion) {
        List<String> detalles = excepcion.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.toList());

        return ResponseEntity.badRequest()
                .body(Map.of(
                        "error", "La solicitud tiene datos inválidos",
                        "detalles", detalles));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> jsonInvalido() {
        return respuesta(
                HttpStatus.BAD_REQUEST,
                "El cuerpo JSON está incompleto o tiene un valor no válido");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> argumentoInvalido(
            IllegalArgumentException excepcion) {
        return respuesta(HttpStatus.BAD_REQUEST, excepcion.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> estadoInvalido(
            IllegalStateException excepcion) {
        return respuesta(HttpStatus.CONFLICT, excepcion.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> conflictoDeDatos() {
        return respuesta(
                HttpStatus.CONFLICT,
                "Ya existe un registro con esos datos o una relación no es válida");
    }

    private ResponseEntity<Map<String, String>> respuesta(
            HttpStatus estado,
            String mensaje) {
        return ResponseEntity.status(estado)
                .body(Map.of("error", mensaje));
    }
}
