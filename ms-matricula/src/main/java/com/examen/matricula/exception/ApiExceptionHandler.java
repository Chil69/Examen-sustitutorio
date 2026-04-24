package com.examen.matricula.exception;

import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<Map<String, Object>> nf(NotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(build(404, "Not Found", e.getMessage()));
    }

    @ExceptionHandler(ConflictoException.class)
    public ResponseEntity<Map<String, Object>> conflict(ConflictoException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(build(409, "Conflict", e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> validation(MethodArgumentNotValidException e) {
        Map<String, Object> b = build(400, "Bad Request", "Error de validacion");
        Map<String, String> errs = new HashMap<>();
        e.getBindingResult().getFieldErrors().forEach(fe -> errs.put(fe.getField(), fe.getDefaultMessage()));
        b.put("errores", errs);
        return ResponseEntity.badRequest().body(b);
    }

    @ExceptionHandler(FeignException.NotFound.class)
    public ResponseEntity<Map<String, Object>> feignNotFound(FeignException.NotFound e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(build(400, "Bad Request", "Alumno o curso no existe en ms-curso-alumno"));
    }

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<Map<String, Object>> feign(FeignException e) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(build(502, "Bad Gateway", "Error llamando a ms-curso-alumno: " + e.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> generic(Exception e) {
        return ResponseEntity.internalServerError().body(build(500, "Internal Server Error", e.getMessage()));
    }

    private Map<String, Object> build(int status, String error, String msg) {
        Map<String, Object> m = new HashMap<>();
        m.put("timestamp", LocalDateTime.now());
        m.put("status", status);
        m.put("error", error);
        m.put("mensaje", msg);
        return m;
    }
}
