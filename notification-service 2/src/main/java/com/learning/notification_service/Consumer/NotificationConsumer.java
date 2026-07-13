// This is consumer class for notification service

// Listen to Kafka topics → Receive events → Perform
// notification-related actions (email, SMS, push notification, audit logging, etc.)


package com.learning.notification_service.Consumer;


import com.learning.notification_service.Event.EmployeeCreatedEvent;
import com.learning.notification_service.Event.EmployeeDeletedEvent;
import lombok.extern.slf4j.Slf4j;   // Lombok automatically creates logger.
import org.springframework.kafka.annotation.KafkaListener;      // continuously listens to Kafka topics
import org.springframework.stereotype.Component;    // Spring automatically creates one object of this class

@Component
@Slf4j
public class NotificationConsumer
{

    @KafkaListener(     // Marks following method as Kafka Consumer.
            topics = "employee-created",
            groupId = "notification-group",
            containerFactory = "employeeCreatedKafkaListenerContainerFactory"
    )
    public void handleEmployeeCreated(EmployeeCreatedEvent event)
    {
        log.info("=== KAFKA EVENT RECEIVED ===");
        log.info("Event Type    : {}", event.getEventType());
        log.info("Employee ID   : {}", event.getEmployeeId());
        log.info("Employee Name : {} {}", event.getFirstName(), event.getLastName());
        log.info("Email         : {}", event.getEmail());
        log.info("Department    : {}", event.getDepartmentCode());

        // In real project this is where you would:
        // 1. Send welcome email to employee
        // 2. Send SMS notification
        // 3. Push notification to mobile app
        // 4. Log to audit service

        // For learning just log the event

        log.info("Notification sent: Welcome email triggered for {}",
                event.getEmail());
    }


    @KafkaListener(      // Marks following method as Kafka Consumer.
            topics = "employee-deleted",
            groupId = "notification-group",
            containerFactory = "employeeDeletedKafkaListenerContainerFactory"
    )
    public void handleEmployeeDeleted(EmployeeDeletedEvent event)
    {
        log.info("=== KAFKA EVENT RECEIVED ===");
        log.info("Event Type  : {}", event.getEventType());
        log.info("Employee ID : {}", event.getEmployeeId());
        log.info("Email       : {}", event.getEmail());

        // In real project:
        // 1. Send account deactivation email
        // 2. Revoke system access
        // 3. Archive employee data

        log.info("Notification sent: Account deactivation email triggered for {}",
                event.getEmail());
    }
}
