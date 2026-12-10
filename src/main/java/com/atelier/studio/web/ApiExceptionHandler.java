package com.atelier.studio.web;

import com.atelier.studio.domain.CommissionNotFoundException;
import com.atelier.studio.domain.IllegalStageTransitionException;
import com.atelier.studio.domain.InvalidCommissionException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(InvalidCommissionException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalid(InvalidCommissionException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ApiErrorResponse("INVALID_COMMISSION_REQUEST", ex.getMessage()));
    }

    @ExceptionHandler(CommissionNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNotFound(CommissionNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiErrorResponse("COMMISSION_NOT_FOUND", ex.getMessage()));
    }

    @ExceptionHandler(IllegalStageTransitionException.class)
    public ResponseEntity<ApiErrorResponse> handleIllegalTransition(IllegalStageTransitionException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiErrorResponse("ILLEGAL_STAGE_TRANSITION", ex.getMessage()));
    }
}
