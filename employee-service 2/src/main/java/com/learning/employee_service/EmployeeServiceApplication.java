package com.learning.employee_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.scheduling.annotation.EnableScheduling;

//convenience annotation that combines @Configuration, @EnableAutoConfiguration, and @ComponentScan.
@SpringBootApplication

// enables microservice to register itself with service discovery server (such as Eureka)
// and discover other registered services.
@EnableDiscoveryClient

// These are global switches — without them, @Cacheable and @Scheduled annotations
// on methods are silently ignored with no error.
@EnableCaching		// Enable caching mechanism for this application.
@EnableScheduling	// Enable scheduling mechanism for this application.

public class EmployeeServiceApplication
{
	public static void main(String[] args)
	{
		SpringApplication.run(EmployeeServiceApplication.class, args);
	}

}

// @EnableCaching - whenever user requests data, every request goes to DB, so this
// increases DB load and response time. with caching, the data is stored in memory and
// subsequent requests are served from memory. This makes the application faster and reduces DB load.

//		@EnableCaching
//       	   │
//			   ▼
//		Spring enables Cache Manager
//       	   │
//			   ▼
//		Looks for @Cacheable methods
//       	   │
//			   ▼
//		Stores method result
//       	│
//			   ▼
//		Future calls return cached value



// @EnableScheduling - Enable Scheduled jobs like fixed rate, fixed delay, cron expressions

//		@EnableScheduling
//       	   │
//			   ▼
//		Spring creates Scheduler Thread
//       	   │
//			   ▼
//		Looks for @Scheduled methods
//       	   │
//			   ▼
//		Runs automatically