package com.learning.department_service.Exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;


@RestControllerAdvice   // combines @ControllerAdvice and @ResponseBody - handles exceptions globally and returns JSON responses (provides centralized exception handling across all controllers)
// @ControllerAdvice + @ResponseBody. It intercepts exceptions thrown from any @RestController in the same service and converts them into structured JSON error responses — never write try-catch in controllers.

public class GlobalExceptionHandler
{

    // Handles DepartmentNotFoundException — returns 404
    @ExceptionHandler(DepartmentNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleDepartmentNotFound   // ResponseEntity<ErrorResponse> -  Returns ErrorResponse JSON
            (DepartmentNotFoundException ex, HttpServletRequest request)
    {   // HttpServletRequest - contains request information
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.NOT_FOUND.value())
                .message(ex.getMessage())
                .path(request.getRequestURI())
                .timestamp(LocalDateTime.now())
                .build();   // Build Object (Completes creation of ErrorResponse object)

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }


    // Handles @Valid failures — returns 400 with field-level errors
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationErrors(  // ResponseEntity<ErrorResponse> -  Returns ErrorResponse JSON
            MethodArgumentNotValidException ex) {   //  MethodArgumentNotValidException - contains validation errors

        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {    // ex.getBindingResult() - Retrieves all validation failures from exception.
            String fieldName = ((FieldError) error).getField();     // converts object error to field error
            String message = error.getDefaultMessage();     // Reads message from annotation.
            errors.put(fieldName, message);     // Store in Map
        });

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);
    }


    // Fallback — handles any unexpected exception — returns 500
    @ExceptionHandler(Exception.class)      // Tells Spring to handle any unhandled exception
    public ResponseEntity<ErrorResponse> handleGenericException(    // handleGenericException - Handle all unexpected exceptions and Return custom error response.
            Exception ex,
            HttpServletRequest request) {   // HttpServletRequest - Contains information about API request

        ErrorResponse error = ErrorResponse.builder()
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .message("Something went wrong")
                .path(request.getRequestURI())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }


}
