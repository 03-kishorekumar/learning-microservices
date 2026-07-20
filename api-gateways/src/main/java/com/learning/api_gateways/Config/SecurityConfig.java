// This method central security configuration for API Gateway. It used to
// 1.Enable Spring Security for every incoming request 2. Protect all other endpoints using JWT authentication.
// 3.Enforce role-based authorization (ADMIN vs USER). 3. Disable security features don't need (CSRF, HTTP Basic, Form Login).

package com.learning.api_gateways.Config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;


@Configuration    // Spring creates object of this class during application startup

// This annotation enables Spring Security for Spring WebFlux applications
@EnableWebFluxSecurity      // Gateway uses WebFlux — NOT @EnableWebSecurity
public class SecurityConfig
{
    @Bean   // creates one Object and manage it
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http)
    {   // Spring automatically calls this method during startup
        return http
                // Disable CSRF protection because this application uses JWT instead of session-based authentication.
                .csrf(csrf -> csrf.disable())   // csrf - cross site request Forgery

                // This is authorization configuration.
                .authorizeExchange(exchange -> exchange     // It tells Which requests are allowed?

                        // Open endpoints — no auth needed
                        .pathMatchers("/auth/**").permitAll()
                        .pathMatchers("/actuator/**").permitAll()

                        // Role based access for department-service
                        // ADMIN can create, update, delete departments
                        .pathMatchers(HttpMethod.POST,
                                "/api/departments/**").hasRole("ADMIN")
                        .pathMatchers(HttpMethod.PUT,
                                "/api/departments/**").hasRole("ADMIN")
                        .pathMatchers(HttpMethod.DELETE,
                                "/api/departments/**").hasRole("ADMIN")
                        // Both ADMIN and USER can read departments
                        .pathMatchers(HttpMethod.GET,
                                "/api/departments/**").hasAnyRole("ADMIN", "USER")

                        // Role based access for employee-service
                        .pathMatchers(HttpMethod.POST,
                                "/api/employees/**").hasRole("ADMIN")
                        .pathMatchers(HttpMethod.PUT,
                                "/api/employees/**").hasRole("ADMIN")
                        .pathMatchers(HttpMethod.DELETE,
                                "/api/employees/**").hasRole("ADMIN")
                        .pathMatchers(HttpMethod.GET,
                                "/api/employees/**").hasAnyRole("ADMIN", "USER")

                        // Any other request must be authenticated
                        .anyExchange().authenticated()  // anyExchange() - Any HTTP request that has not matched any previous pathMatchers() rule.
                        // .authenticated - user must be logged in (authenticated).It does not check role
                )
                .httpBasic(httpBasic -> httpBasic.disable())   // disable HTTP Basic authentication because using JWT
                .formLogin(formLogin -> formLogin.disable())
                .build();
    }


}
