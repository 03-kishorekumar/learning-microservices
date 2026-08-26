package com.learning.task_service.Entity;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tasks")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Task
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String taskName;

    private String description;

    @Column(nullable = false)
    private String status;      // TODO, IN_PROGRESS, DONE

    @Column(nullable = false)
    private Long projectId;     // logical reference to project-service
}
