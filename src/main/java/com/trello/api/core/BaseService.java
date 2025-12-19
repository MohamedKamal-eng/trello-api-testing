package com.trello.api.core;

/**
 * Base class for all service classes.
 * Holds a shared RequestFactory instance.
 */
public abstract class BaseService {

    protected final RequestFactory requestFactory;

    protected BaseService(RequestFactory requestFactory) {
        this.requestFactory = requestFactory;
    }
}