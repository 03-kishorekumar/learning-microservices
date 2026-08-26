package com.learning.project_service.Entity;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "projects")
@Getter     // Read-only getters for all fields
@Setter     // Write-only setters for all fields
@NoArgsConstructor      // Creates constructor with all fields.
@AllArgsConstructor      // Creates default no-argument constructor.
@Builder        // Enables fluent API for object creation.
public class Project
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String projectName;

    private String description;

    @Column(nullable = false)
    private String status;     // PLANNING, ACTIVE, COMPLETED

}
