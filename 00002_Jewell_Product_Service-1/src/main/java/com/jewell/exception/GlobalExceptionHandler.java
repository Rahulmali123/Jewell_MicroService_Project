package com.jewell.exception;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // =========================
    // ✅ 404 - NOT FOUND
    // =========================
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(
            ResourceNotFoundException ex,
            HttpServletRequest request) {

        return buildResponse(HttpStatus.NOT_FOUND, "Resource Not Found",
                ex.getMessage(), request.getRequestURI());
    }

    // =========================
    // ✅ 400 - BAD REQUEST
    // =========================
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ErrorResponse> handleBadRequest(
            BadRequestException ex,
            HttpServletRequest request) {

        return buildResponse(HttpStatus.BAD_REQUEST, "Bad Request",
                ex.getMessage(), request.getRequestURI());
    }

    // =========================
    // ✅ BUSINESS ERROR (422)
    // =========================
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusiness(
            BusinessException ex,
            HttpServletRequest request) {

        return buildResponse(HttpStatus.UNPROCESSABLE_ENTITY, "Business Error",
                ex.getMessage(), request.getRequestURI());
    }

    // =========================
    // ✅ VALIDATION ERROR (FIXED FORMAT)
    // =========================
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        Map<String, String> fieldErrors = new HashMap<>();

        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(error.getField(), error.getDefaultMessage());
        }

        return new ResponseEntity<>(
                new ErrorResponse(
                        LocalDateTime.now(),
                        HttpStatus.BAD_REQUEST.value(),
                        "Validation Failed",
                        fieldErrors.toString(), // ✅ consistent format
                        request.getRequestURI()
                ),
                HttpStatus.BAD_REQUEST
        );
    }

    // =========================
    // ✅ FEIGN EXCEPTION (SAFE)
    // =========================
//    @ExceptionHandler(FeignException.class)
//    public ResponseEntity<ErrorResponse> handleFeign(
//            FeignException ex,
//            HttpServletRequest request) {
//
//        HttpStatus status = HttpStatus.BAD_GATEWAY;
//
//        if (ex.status() >= 400 && ex.status() < 600) {
//            status = HttpStatus.valueOf(ex.status());
//        }
//
//        return buildResponse(status, "External Service Error",
//                "Inventory/Product service is unavailable ❌",
//                request.getRequestURI());
//    }

    // =========================
    // ✅ CUSTOM EXTERNAL ERROR
    // =========================
    @ExceptionHandler(ExternalServiceException.class)
    public ResponseEntity<ErrorResponse> handleExternal(
            ExternalServiceException ex,
            HttpServletRequest request) {

        return buildResponse(HttpStatus.BAD_GATEWAY, "External Service Error",
                ex.getMessage(), request.getRequestURI());
    }

    // =========================
    // ✅ GENERIC (LAST)
    // =========================
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(
            Exception ex,
            HttpServletRequest request) {

        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR,
                "Internal Server Error",
                "Something went wrong ❌",
                request.getRequestURI());
    }

    // =========================
    // 🔁 COMMON BUILDER METHOD
    // =========================
    private ResponseEntity<ErrorResponse> buildResponse(
            HttpStatus status,
            String error,
            String message,
            String path) {

        return new ResponseEntity<>(
                new ErrorResponse(
                        LocalDateTime.now(),
                        status.value(),
                        error,
                        message,
                        path
                ),
                status
        );
    }
}