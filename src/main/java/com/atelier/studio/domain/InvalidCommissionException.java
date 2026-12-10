package com.atelier.studio.domain;

public class InvalidCommissionException extends RuntimeException {
    public InvalidCommissionException(String message) {
        super(message);
    }
}
