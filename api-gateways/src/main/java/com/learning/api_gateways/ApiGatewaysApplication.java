package com.learning.api_gateways;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

//convenience annotation that combines @Configuration, @EnableAutoConfiguration, and @ComponentScan.
@SpringBootApplication

// enables microservice to register itself with service discovery server (such as Eureka)
// and discover other registered services.
@EnableDiscoveryClient
public class ApiGatewaysApplication {

	public static void main(String[] args)
	{
		SpringApplication.run(ApiGatewaysApplication.class, args);
	}

}




//		Startup Order
//1. discovery-server    (8761)
//2. config-server       (8888)
//3. Kafka + Zookeeper   (9092 + 2181)
//4. department-service  (8081)
//5. employee-service    (8082)
//6. notification-service(8083)
//7. task-service        (8084)
//8. project-service     (8085)
//9. api-gateway         (8080)   ← always starts last
