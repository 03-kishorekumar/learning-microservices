// This class is event payload object

//With This Event class:employee-service builds EmployeeDeletedEvent object
//Kafka serializes it to JSON automatically
//notification-service deserializes it back to Java object


package com.learning.employee_service.Event;


import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeDeletedEvent
{
    private Long employeeId;
    private String email;
    private String eventType;  // "EMPLOYEE_DELETED"

}
