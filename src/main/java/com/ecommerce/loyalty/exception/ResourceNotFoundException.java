package com.ecommerce.loyalty.exception;

import java.util.UUID;

public class ResourceNotFoundException extends RuntimeException {
    private final String resource;
    private final UUID id;

    public ResourceNotFoundException(String resource, UUID id) {
        super(String.format("%s not found with id: %s", resource, id));
        this.resource = resource;
        this.id = id;
    }

    public String getResource() {
        return resource;
    }

    public UUID getId() {
        return id;
    }
}