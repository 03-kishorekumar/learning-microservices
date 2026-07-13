package com.learning.employee_service.Config;

import org.apache.kafka.clients.admin.NewTopic;     // Its class provided by Kafka Client library.
import org.springframework.context.annotation.Bean; // object returned by this method should be managed by Spring Container
import org.springframework.context.annotation.Configuration;    // Creates Object for this class and calls every @Bean method in this class.
import org.springframework.kafka.config.TopicBuilder;   // Its class provided by Spring Kafka library.

@Configuration  // Spring creates one object of this class.
public class KafkaProducerConfig
{

    @Bean
    public NewTopic employeeCreatedTopic() {
        return TopicBuilder.name("employee-created")
                .partitions(1)  // Kafka stores data inside partitions.   // 1 partition for learning (production uses more)
                .replicas(1)    // how many copies of partition Kafka should maintain.  // 1 replica for learning (production uses 3)
                .build();
    }

    @Bean
    public NewTopic employeeDeletedTopic() {
        return TopicBuilder.name("employee-deleted")
                .partitions(1)
                .replicas(1)
                .build();
    }

}

//Spring Boot Starts
//        │
//Finds @Configuration
//        │
//Creates KafkaProducerConfig
//        │
//Calls employeeCreatedTopic()
//        │
//Returns NewTopic
//        │
//Spring Kafka Admin
//        │
//Checks Kafka Broker
//        │
//Topic Exists?
//        / \
//      Yes  No
//      │     │
//      │     ▼
//      │  Create Topic
//      │
//Continue Startup

