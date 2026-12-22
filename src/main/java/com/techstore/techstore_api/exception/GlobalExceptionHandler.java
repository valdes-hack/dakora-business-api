package com.techstore.techstore_api.exception;

import com.techstore.techstore_api.dto.response.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.dao.DataIntegrityViolationException;
import java.time.LocalDateTime;

@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<String>> handleConflict(DataIntegrityViolationException e) {
        log.error("❌ [EXCEPTION DB] DataIntegrityViolationException: ", e);
        String realError = e.getMostSpecificCause() != null ? e.getMostSpecificCause().getMessage() : e.getMessage();
        
        return ResponseEntity.status(409).body(
            ApiResponse.<String>builder()
                .status("error")
                .code(409)
                .message("Erreur de base de données : " + realError)
                .timestamp(LocalDateTime.now())
                .build()
        );
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<String>> handleNotFound(ResourceNotFoundException e) {
        return ResponseEntity.status(404).body(
            ApiResponse.<String>builder()
                .status("error")
                .code(404)
                .message(e.getMessage())
                .timestamp(LocalDateTime.now())
                .build()
        );
    }

    @ExceptionHandler(org.springframework.web.bind.MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<String>> handleValidation(org.springframework.web.bind.MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(fe -> fe.getDefaultMessage())
                .orElse("Données invalides");
        return ResponseEntity.status(400).body(
            ApiResponse.<String>builder()
                .status("error")
                .code(400)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build()
        );
    }

    @ExceptionHandler(org.springframework.web.servlet.resource.NoResourceFoundException.class)
    public ResponseEntity<ApiResponse<String>> handleNoResource(org.springframework.web.servlet.resource.NoResourceFoundException e) {
        return ResponseEntity.status(404).body(
            ApiResponse.<String>builder()
                .status("error")
                .code(404)
                .message("Ressource introuvable : " + e.getResourcePath())
                .timestamp(LocalDateTime.now())
                .build()
        );
    }

    @ExceptionHandler(org.springframework.web.multipart.MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiResponse<String>> handleMaxUpload(org.springframework.web.multipart.MaxUploadSizeExceededException e) {
        return ResponseEntity.status(413).body(
            ApiResponse.<String>builder()
                .status("error")
                .code(413)
                .message("Le fichier dépasse la taille maximale autorisée (20 Mo).")
                .timestamp(LocalDateTime.now())
                .build()
        );
    }

    @ExceptionHandler(org.springframework.web.server.ResponseStatusException.class)
    public ResponseEntity<ApiResponse<String>> handleResponseStatus(org.springframework.web.server.ResponseStatusException e) {
        int code = e.getStatusCode().value();
        String message = e.getReason() != null ? e.getReason() : e.getMessage();
        return ResponseEntity.status(code).body(
            ApiResponse.<String>builder()
                .status("error")
                .code(code)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build()
        );
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiResponse<String>> handleRuntime(RuntimeException e) {
        log.error("❌ [EXCEPTION RUNTIME]: ", e);
        return ResponseEntity.status(500).body(
            ApiResponse.<String>builder()
                .status("error")
                .code(500)
                .message("Erreur interne du serveur : " + e.getMessage())
                .timestamp(LocalDateTime.now())
                .build()
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<String>> handleGeneral(Exception e) {
        log.error("❌ [EXCEPTION GENERAL]: ", e);
        return ResponseEntity.status(500).body(
            ApiResponse.<String>builder()
                .status("error")
                .code(500)
                .message("Erreur serveur : " + e.getMessage())
                .timestamp(LocalDateTime.now())
                .build()
        );
    }
}