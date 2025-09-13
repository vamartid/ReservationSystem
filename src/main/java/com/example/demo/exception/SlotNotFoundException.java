package com.example.demo.exception;

public class SlotNotFoundException extends RuntimeException {
    public SlotNotFoundException() {
        super();
    }

    public SlotNotFoundException(String message) {
        super(message);
    }

    public SlotNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
