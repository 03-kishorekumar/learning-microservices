package com.learning.config_server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.config.server.EnableConfigServer;

@SpringBootApplication
@EnableConfigServer		// activates config server Auto configuration
@EnableDiscoveryClient	//  registers this service with Eureka so other services can locate it by name
public class ConfigServerApplication
{

	public static void main(String[] args)
	{
		SpringApplication.run(ConfigServerApplication.class, args);
	}

}
