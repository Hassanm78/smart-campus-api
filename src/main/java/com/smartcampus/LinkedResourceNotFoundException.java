package com.smartcampus;

public class LinkedResourceNotFoundException extends RuntimeException {

    private String resourceId;

    public LinkedResourceNotFoundException(String resourceId) {
        super("Linked resource with ID " + resourceId + " was not found");
        this.resourceId = resourceId;
    }

    public String getResourceId() {
        return resourceId;
    }
}