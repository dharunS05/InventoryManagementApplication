package com.Ekart.EMart.exception;


@SuppressWarnings("serial")
public class EmptyOrderException extends OrderException {

    private static final String ERROR_CODE = "EMPTY_ORDER";
    private static final String DEFAULT_MESSAGE =
            "Cannot create an order: no order items were selected.";

    // No-arg constructor with a fixed, user-friendly default message
    public EmptyOrderException() {
        super(ERROR_CODE, DEFAULT_MESSAGE);
    }

    // Optional: allow a custom message while keeping the same error code
    public EmptyOrderException(String message) {
        super(ERROR_CODE, message);
    }
}
