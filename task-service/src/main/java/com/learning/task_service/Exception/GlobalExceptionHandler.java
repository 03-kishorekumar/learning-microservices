package com.learning.task_service.Exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.time.LocalDateTime;


@RestControllerAdvice  // combines @ControllerAdvice and @ResponseBody - handles exceptions globally and returns JSON responses (provides centralized exception handling across all controllers)
// @ControllerAdvice + @ResponseBody. It intercepts exceptions thrown from any @RestController in the same service and converts them into structured JSON error responses — never write try-catch in controllers.

public class GlobalExceptionHandler
{

    // Handles TaskNotFoundException — returns 404
    @ExceptionHandler(TaskNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleTaskNotFound     // ResponseEntity<ErrorResponse> -  Returns ErrorResponse JSON
    (TaskNotFoundException ex, HttpServletRequest request)
    {   // HttpServletRequest - contains request information
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse.builder()
                        .status(HttpStatus.NOT_FOUND.value())
                        .message(ex.getMessage())
                        .path(request.getRequestURI())
                        .timestamp(LocalDateTime.now())
                        .build());      // Build Object (Completes creation of ErrorResponse object)
    }

    // Fallback — handles any unexpected exception — returns 500
    @ExceptionHandler(Exception.class)       // Tells Spring to handle any unhandled exception
    public ResponseEntity<ErrorResponse> handleGeneric(      // handleGenericException - Handle all unexpected exceptions and Return custom error response.
            Exception ex, HttpServletRequest request) {     // HttpServletRequest - Contains information about API request
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.builder()
                        .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                        .message("Something went wrong")
                        .path(request.getRequestURI())
                        .timestamp(LocalDateTime.now())
                        .build());
    }

}
