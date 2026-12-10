package com.atelier.studio.domain;

public class CommissionNotFoundException extends RuntimeException {
    public CommissionNotFoundException(String message) {
        super(message);
    }
}
