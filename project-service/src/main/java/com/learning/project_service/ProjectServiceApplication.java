package com.learning.project_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

//convenience annotation that combines @Configuration, @EnableAutoConfiguration, and @ComponentScan.
@SpringBootApplication

// enables microservice to register itself with service discovery server (such as Eureka)
// and discover other registered services.
@EnableDiscoveryClient

// scans and activates all @FeignClient interfaces
@EnableFeignClients
public class ProjectServiceApplication
{
	public static void main(String[] args)
	{
		SpringApplication.run(ProjectServiceApplication.class, args);
	}
}
