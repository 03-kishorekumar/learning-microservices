package com.learning.discovery_server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

@SpringBootApplication

// It activates autoconfiguration that starts registry, instance management, and the dashboard UI
@EnableEurekaServer		// turns this plain Spring Boot app into Eureka registry —
// this is single annotation that activates whole service discovery server.
public class DiscoveryServerApplication {

	public static void main(String[] args)
	{
		SpringApplication.run(DiscoveryServerApplication.class, args);
	}

}


//	http://localhost:8081/swagger-ui/index.html
//	http://localhost:8082/swagger-ui/index.html
//	http://localhost:8083/swagger-ui/index.html
//	http://localhost:8084/swagger-ui/index.html
//	http://localhost:8085/swagger-ui/index.html