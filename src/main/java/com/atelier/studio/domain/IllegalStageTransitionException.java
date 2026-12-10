package com.atelier.studio.domain;

public class IllegalStageTransitionException extends RuntimeException {
    public IllegalStageTransitionException(String message) {
        super(message);
    }
}
