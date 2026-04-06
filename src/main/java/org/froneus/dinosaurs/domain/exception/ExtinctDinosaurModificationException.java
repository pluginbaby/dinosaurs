package org.froneus.dinosaurs.domain.exception;

public class ExtinctDinosaurModificationException extends RuntimeException {
    public ExtinctDinosaurModificationException() {
        super("Cannot modify an EXTINCT dinosaur");
    }
}

