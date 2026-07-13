// This Configuration class tells Spring how to consume
// JSON messages from Kafka and convert them into Java objects



package com.learning.notification_service.Config;


import com.learning.notification_service.Event.EmployeeCreatedEvent;    // Java class that represents Kafka message
import com.learning.notification_service.Event.EmployeeDeletedEvent;
import org.apache.kafka.clients.consumer.ConsumerConfig;    // Contains Kafka consumer configuration constants.
import org.apache.kafka.common.serialization.StringDeserializer;    // Used to convert Kafka Key from byte[] to String
import org.springframework.beans.factory.annotation.Value;      // reads value from application.yml
import org.springframework.context.annotation.Bean;     // object returned by this method should be managed by Spring Container
import org.springframework.context.annotation.Configuration;    // Creates Object for this class and calls every @Bean method in this class
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;    // Creates background threads that continuously listen to Kafka
import org.springframework.kafka.core.ConsumerFactory;      // Factory responsible for creating Kafka Consumer objects.
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;  // Creates consumers using configuration provide.
import org.springframework.kafka.support.serializer.JsonDeserializer;       // used to convert JSON message from Kafka to Java object
import java.util.HashMap;
import java.util.Map;

@Configuration      // Spring creates one object of this class
public class KafkaConsumerConfig
{

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Value("${spring.kafka.consumer.group-id}")
    private String groupId;

    // ConsumerFactory for EmployeeCreatedEvent Tells Kafka how to deserialize incoming messages
    // into EmployeeCreatedEvent Java objects

    @Bean
    public ConsumerFactory<String, EmployeeCreatedEvent> employeeCreatedConsumerFactory() // key is String and value is EmployeeCreatedEvent
    // Creates a Kafka Consumer Factory
    {
        Map<String, Object> config = new HashMap<>();   // creates empty map to store configuration
        config.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);  // connect to kafka on localhost:9092
        config.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);    // consumer group - kafka tracks offsets of each consumer group
        config.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");    // if no offset is found, start from beginning
        config.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG,
                StringDeserializer.class);  //
        config.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG,
                JsonDeserializer.class);
        config.put(JsonDeserializer.TRUSTED_PACKAGES, "*"); // Allows Spring Kafka to deserialize Java classes from all packages.

        return new DefaultKafkaConsumerFactory<>(   // Creates Kafka Consumer Factory.
                config,
                new StringDeserializer(),
                new JsonDeserializer<>(EmployeeCreatedEvent.class));
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, EmployeeCreatedEvent>    // creates kafka listener container factory
    employeeCreatedKafkaListenerContainerFactory() {    // Spring starts background listener threads
        ConcurrentKafkaListenerContainerFactory<String, EmployeeCreatedEvent> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(employeeCreatedConsumerFactory());
        return factory;
    }


    // ConsumerFactory for EmployeeDeletedEvent Tells Kafka how to deserialize incoming messages
    // into EmployeeDeletedEvent Java objects
    @Bean
    public ConsumerFactory<String, EmployeeDeletedEvent> employeeDeletedConsumerFactory()   // key is String and value is EmployeeCreatedEvent
    {   // Creates Kafka Consumer Factory

        Map<String, Object> config = new HashMap<>();   // creates empty map to store configuration
        config.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);      // connect to kafka on localhost:9092
        config.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);    // consumer group - kafka tracks offsets of each consumer group
        config.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");    // if no offset is found, start from beginning
        config.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG,
                StringDeserializer.class);
        config.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG,
                JsonDeserializer.class);
        config.put(JsonDeserializer.TRUSTED_PACKAGES, "*");     // Allows Spring Kafka to deserialize Java classes from all packages.

        return new DefaultKafkaConsumerFactory<>(   // creates Kafka consumer Factory
                config,
                new StringDeserializer(),
                new JsonDeserializer<>(EmployeeDeletedEvent.class));
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, EmployeeDeletedEvent>    // creates kafka listener container factory
    employeeDeletedKafkaListenerContainerFactory() {     // Spring starts background listener threads
        ConcurrentKafkaListenerContainerFactory<String, EmployeeDeletedEvent> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(employeeDeletedConsumerFactory());
        return factory;
    }


//    ConsumerFactory
//      ↓
//    Creates Kafka Consumer
//
//    ConcurrentKafkaListenerContainerFactory
//      ↓
//    Uses ConsumerFactory
//      ↓
//    Creates Listener Threads
//      ↓
//    @KafkaListener starts receiving messages



}
