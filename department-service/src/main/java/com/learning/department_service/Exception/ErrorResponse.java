package com.learning.department_service.Exception;


import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ErrorResponse {

    private int status;     // HTTP Status Code (e.g., 400, 404, 500)
    private String message;     // Stores the endpoint where the error occurred.
    private String path;    // Stores the endpoint where the error occurred.
    private LocalDateTime timestamp;    // Useful for debugging and logging.

}
