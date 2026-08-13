package com.learning.api_gateways.Controller;


import com.learning.api_gateways.Dto.AuthRequestDto;
import com.learning.api_gateways.Dto.AuthResponseDto;
import com.learning.api_gateways.Util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j      // Logger is automatically created
public class AuthController
{
    private final JwtUtil jwtUtil;

    private final PasswordEncoder passwordEncoder;

    // Hardcoded users for learning — in real project fetch from DB
    // -----------------------------------------------
    // Login endpoint — generates JWT token
    // Client calls this first to get token
    // Then uses token in all subsequent requests
    // -----------------------------------------------
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> login(@RequestBody AuthRequestDto request) {
        log.info("Login attempt for username: {}", request.getUsername());

        // Validate credentials (hardcoded for learning)
        String role = validateCredentials(request.getUsername(), request.getPassword());

        if (role == null) {
            log.warn("Invalid credentials for username: {}", request.getUsername());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        // Generate JWT token with username and role
        String token = jwtUtil.generateToken(request.getUsername(), role);
        log.info("JWT token generated for user: {} with role: {}", request.getUsername(), role);

        AuthResponseDto response = new AuthResponseDto(token, request.getUsername(), role, "Bearer");

        return ResponseEntity.ok(response);
    }

    private String validateCredentials(String username, String password) {
        // Admin user
        if ("admin".equals(username) &&
                passwordEncoder.matches(password,
                        "$2a$10$slYQmyNdGzTn7ZLBXBChFOC9f6kFjAqPhccnP6DxlWXx2lPk1C3G6")) {
            return "ADMIN";
        }
        // Regular user
        if ("user".equals(username) &&
                passwordEncoder.matches(password,
                        "$2a$10$ByIUiNaRfBKSV6urZoBMcOdO9dBmtehrWkrawsLzZ03kyNsTpxoPu")) {
            return "USER";
        }
        return null;
    }

}
