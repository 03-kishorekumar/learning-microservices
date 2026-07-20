package com.learning.api_gateways.Config;


import com.learning.api_gateways.Filter.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.gateway.route.RouteLocator;    // interface that stores all routes of API Gateway
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;     //
import org.springframework.context.annotation.Bean;     // // Create an object of this method and store it inside Spring Container.
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor    // Lombok automatically creates constructor for all final fields.
public class GatewayConfig
{

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean   // Spring create one RouteLocator object .This object contains all API Gateway routes
    public RouteLocator routes(RouteLocatorBuilder builder)     // RouteLocatorBuilder helps to build routes.
    {
        return builder.routes()     // Starts routing configuration

                .route("department-service", r -> r     // lambda expression Take one parameter named r and return modified r
                        .path("/api/departments/**")
                        // Before forwarding this request, execute JwtAuthenticationFilter.
                        .filters(f -> f.filter(jwtAuthenticationFilter))
                        // This tells Gateway Don't use localhost:8081, Gateway asks eureka to use service name department-service
                        .uri("lb://department-service"))    // lb - Load Balancer   // Ask eureka where is department-service running it replies localhost:8081 Gateway forwards request.

                .route("employee-service", r -> r
                        .path("/api/employees/**")
                        // Before forwarding this request, execute JwtAuthenticationFilter.
                        .filters(f -> f.filter(jwtAuthenticationFilter))
                        // This tells Gateway Don't use localhost:8081, Gateway asks eureka to use service name employee-service
                        .uri("lb://employee-service"))      // lb - Load Balancer

                .route("auth", r -> r
                        .path("/auth/**")
                        .uri("lb://api-gateway"))

                .build();   // This finalizes all routes.Spring stores them inside RouteLocator.
    }

}


//lb   = load balanced
//        = Spring Cloud LoadBalancer asks Eureka
//       "give me address of department-service"
//               = Eureka returns http://localhost:8081
//        = request forwarded there
//
// never hardcode localhost:8081 in gateway . Eureka resolves address dynamically
