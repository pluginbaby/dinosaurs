package org.froneus.dinosaurs.domain.exception;

public class InvalidDateRangeException extends RuntimeException {
    public InvalidDateRangeException() {
        super("discoveryDate must be before extinctionDate");
    }
}

