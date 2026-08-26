package com.learning.project_service.Config;


import io.swagger.v3.oas.models.OpenAPI;    // Everything related to Swagger is stored inside this object.
import io.swagger.v3.oas.models.info.Info;  // Info class from OpenAPI library.
import org.springframework.context.annotation.Bean;     // Used to tell Spring to Create and manage this object as Bean.
import org.springframework.context.annotation.Configuration;    // Spring scans this class during startup.


@Configuration   // This class contains Bean definitions.
public class SwaggerConfig
{
    @Bean   // Execute this method and store its returned object as Spring Bean
    public OpenAPI taskServiceOpenAPI()
    {
        return new OpenAPI()    // Creates new OpenAPI object.
                .info(new Info()    // Creates new Info object.This object stores API metadata.
                        .title("Project Service API")
                        .description("REST API for Project Management")
                        .version("1.0.0"));
    }

}
