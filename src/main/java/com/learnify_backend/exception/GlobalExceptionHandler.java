package com.learnify_backend.exception;

import jakarta.servlet.http.HttpServletRequest;

import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.validation.FieldError;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.security.authentication.BadCredentialsException;

import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import org.springframework.http.converter.HttpMessageNotReadableException;

import org.springframework.dao.DataIntegrityViolationException;

import org.springframework.web.multipart.MaxUploadSizeExceededException;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.ErrorResponseException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

        // Common method to generate error responses
        private ResponseEntity<ErrorResponse> buildResponse(
                        HttpStatus status,
                        String message,
                        Map<String, String> errors,
                        HttpServletRequest request) {

                ErrorResponse response = new ErrorResponse(
                                false,
                                status.value(),
                                message,
                                errors,
                                request.getRequestURI(),
                                LocalDateTime.now());

                return ResponseEntity
                                .status(status)
                                .body(response);
        }

        // 1. DTO validation and form binding errors
        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ErrorResponse> handleValidation(
                        MethodArgumentNotValidException ex,
                        HttpServletRequest request) {

                Map<String, String> errors = new LinkedHashMap<>();

                for (FieldError error : ex.getBindingResult().getFieldErrors()) {

                        String message = error.getDefaultMessage();

                        if ("typeMismatch".equals(error.getCode())) {

                                message = getTypeErrorMessage(
                                                error.getField());
                        }

                        errors.putIfAbsent(
                                        error.getField(),
                                        message);
                }

                return buildResponse(
                                HttpStatus.BAD_REQUEST,
                                "Validation failed",
                                errors,
                                request);
        }

        // 2. Incorrect path variable or request parameter type
        @ExceptionHandler(MethodArgumentTypeMismatchException.class)
        public ResponseEntity<ErrorResponse> handleTypeMismatch(
                        MethodArgumentTypeMismatchException ex,
                        HttpServletRequest request) {

                String field = ex.getName();

                String message;

                if (ex.getRequiredType() != null &&
                                Number.class.isAssignableFrom(
                                                ex.getRequiredType())) {

                        message = field + " must be a valid number";

                } else {

                        message = "Invalid value for " + field;
                }

                return buildResponse(
                                HttpStatus.BAD_REQUEST,
                                "Invalid request parameter",
                                Map.of(field, message),
                                request);
        }

        // 3. Invalid JSON request body
        @ExceptionHandler(HttpMessageNotReadableException.class)
        public ResponseEntity<ErrorResponse> handleInvalidJson(
                        HttpMessageNotReadableException ex,
                        HttpServletRequest request) {

                return buildResponse(
                                HttpStatus.BAD_REQUEST,
                                "Invalid request body. Check the field types and JSON format.",
                                Map.of(),
                                request);
        }

        // 4. Resource not found
        @ExceptionHandler(ResourceNotFoundException.class)
        public ResponseEntity<ErrorResponse> handleNotFound(
                        ResourceNotFoundException ex,
                        HttpServletRequest request) {

                return buildResponse(
                                HttpStatus.NOT_FOUND,
                                ex.getMessage(),
                                Map.of(),
                                request);
        }

        // 5. Database constraint violation
        @ExceptionHandler(DataIntegrityViolationException.class)
        public ResponseEntity<ErrorResponse> handleDataIntegrity(
                        DataIntegrityViolationException ex,
                        HttpServletRequest request) {

                log.warn("Database constraint violation at {}",
                                request.getRequestURI());

                return buildResponse(
                                HttpStatus.CONFLICT,
                                "Operation conflicts with existing data",
                                Map.of(),
                                request);
        }

        // 6. File size exceeds allowed limit
        @ExceptionHandler(MaxUploadSizeExceededException.class)
        public ResponseEntity<ErrorResponse> handleFileSize(
                        MaxUploadSizeExceededException ex,
                        HttpServletRequest request) {

                return buildResponse(
                                HttpStatus.PAYLOAD_TOO_LARGE,
                                "Uploaded file exceeds the maximum allowed size",
                                Map.of(),
                                request);
        }

        // 7. Authentication errors raised inside MVC
        @ExceptionHandler(AuthenticationException.class)
        public ResponseEntity<ErrorResponse> handleAuthentication(
                        AuthenticationException ex,
                        HttpServletRequest request) {

                return buildResponse(
                                HttpStatus.UNAUTHORIZED,
                                "Authentication failed",
                                Map.of(),
                                request);
        }

        @ExceptionHandler({
                        BadCredentialsException.class,
                        UsernameNotFoundException.class
        })
        public ResponseEntity<ErrorResponse> handleBadCredentials(
                        AuthenticationException ex,
                        HttpServletRequest request) {

                return buildResponse(
                                HttpStatus.UNAUTHORIZED,
                                "Invalid email or password",
                                Map.of(),
                                request);
        }

        // 8. Authorization errors raised inside MVC
        @ExceptionHandler(AccessDeniedException.class)
        public ResponseEntity<ErrorResponse> handleAccessDenied(
                        AccessDeniedException ex,
                        HttpServletRequest request) {

                return buildResponse(
                                HttpStatus.FORBIDDEN,
                                "You do not have permission to perform this action",
                                Map.of(),
                                request);
        }

        // 9. Preserve status of Spring ErrorResponseException
        @ExceptionHandler(ErrorResponseException.class)
        public ResponseEntity<ErrorResponse> handleSpringError(
                        ErrorResponseException ex,
                        HttpServletRequest request) {

                int status = ex.getStatusCode().value();

                ErrorResponse response = new ErrorResponse(
                                false,
                                status,
                                status >= 500
                                                ? "Internal server error"
                                                : "Request could not be processed",
                                Map.of(),
                                request.getRequestURI(),
                                LocalDateTime.now());

                return ResponseEntity
                                .status(ex.getStatusCode())
                                .headers(ex.getHeaders())
                                .body(response);
        }

        @ExceptionHandler(BadRequestException.class)
        public ResponseEntity<ErrorResponse> handleBadRequest(
                        BadRequestException ex,
                        HttpServletRequest request) {

                return buildResponse(
                                HttpStatus.BAD_REQUEST,
                                ex.getMessage(),
                                Map.of(),
                                request);
        }

        // 10. Handle unexpected exceptions
        @ExceptionHandler(Exception.class)
        public ResponseEntity<ErrorResponse> handleGeneralException(
                        Exception ex,
                        HttpServletRequest request) {

                // Preserve status codes for other Spring MVC exceptions
                if (ex instanceof org.springframework.web.ErrorResponse springError) {

                        int status = springError.getStatusCode().value();

                        ErrorResponse response = new ErrorResponse(
                                        false,
                                        status,
                                        status >= 500
                                                        ? "Internal server error"
                                                        : "Request could not be processed",
                                        Map.of(),
                                        request.getRequestURI(),
                                        LocalDateTime.now());

                        return ResponseEntity
                                        .status(springError.getStatusCode())
                                        .headers(springError.getHeaders())
                                        .body(response);
                }

                log.error(
                                "Unexpected error at {}",
                                request.getRequestURI(),
                                ex);

                return buildResponse(
                                HttpStatus.INTERNAL_SERVER_ERROR,
                                "Something went wrong. Please try again later.",
                                Map.of(),
                                request);
        }

        // Generate field-specific type mismatch messages
        private String getTypeErrorMessage(String field) {

                return switch (field) {

                        case "price" ->
                                "Course price must be a valid number";

                        case "categoryId" ->
                                "Category ID must be a valid number";

                        case "courseId" ->
                                "Course ID must be a valid number";

                        case "instructorId" ->
                                "Instructor ID must be a valid number";

                        case "id" ->
                                "ID must be a valid number";

                        default ->
                                "Invalid value for " + field;
                };
        }

        @ExceptionHandler(ConflictException.class)
        public ResponseEntity<ErrorResponse> handleConflict(
                        ConflictException ex,
                        HttpServletRequest request) {

                return buildResponse(
                                HttpStatus.CONFLICT,
                                ex.getMessage(),
                                Map.of(),
                                request);
        }
}