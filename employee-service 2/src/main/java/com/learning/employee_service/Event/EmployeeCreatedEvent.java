// This class is event payload object

//With This Event class:employee-service builds EmployeeCreatedEvent object
//Kafka serializes it to JSON automatically
//notification-service deserializes it back to Java object

package com.learning.employee_service.Event;


import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeCreatedEvent
{

    // This is message payload sent to Kafka topic - only data notification-service needs this
    private Long employeeId;
    private String firstName;
    private String lastName;
    private String email;
    private String departmentCode;
    private String eventType;  // "EMPLOYEE_CREATED"

}
