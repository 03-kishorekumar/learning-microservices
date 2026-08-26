package com.learning.project_service.Exception;

public class ProjectNotFoundException extends RuntimeException
{
    public ProjectNotFoundException(String message)
    {
        super(message);
    }
}
