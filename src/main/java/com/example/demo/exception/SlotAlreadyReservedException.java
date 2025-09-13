package com.example.demo.exception;

public class SlotAlreadyReservedException extends RuntimeException {
    public SlotAlreadyReservedException() {
        super("Slot is already reserved");
    }

    public SlotAlreadyReservedException(String message) {
        super(message);
    }
}
