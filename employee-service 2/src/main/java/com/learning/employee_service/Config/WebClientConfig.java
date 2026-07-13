package com.learning.employee_service.Config;


import org.springframework.beans.factory.annotation.Value;  // Used to inject values from application.yml and assigns it to Java variable.
import org.springframework.context.annotation.Bean;     // Used to tell Spring to Create and manage this object as Bean.
import org.springframework.context.annotation.Configuration;    // Spring scans this class during startup.
import org.springframework.web.reactive.function.client.WebClient;  // Used to call APIs of other microservices.

@Configuration  // This class contains Bean definitions.
public class WebClientConfig
{

    @Value("${department.service.url}")     // Read value from configuration.
    private String departmentServiceUrl;

    // baseUrl is read from config-server properties
    @Bean
    public WebClient webClient()
    {   // Method returns WebClient object.
        return WebClient.builder()  // Creates WebClient builder.(Builder pattern allows configuration before creating object)
                .baseUrl(departmentServiceUrl)      // Sets base URL and Now every request starts from: (http://localhost:8081)
                .build();       // Creates final WebClient object.
    }
}
