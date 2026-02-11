package com.shavit.course_registration_system.exception;

public class ResourceNotFoundException extends RuntimeException {

    // Example usage: throw new ResourceNotFoundException("Course", "id", "CS101");
    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s not found with %s : '%s'", resourceName, fieldName, fieldValue));
    }
}