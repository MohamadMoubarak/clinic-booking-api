package com.mohamadspring.clinic.appointment;

public class SlotUnavailableException extends RuntimeException {
    public SlotUnavailableException() {
        super("This doctor already has an appointment at that time");
    }
}
