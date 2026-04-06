package org.froneus.dinosaurs.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.froneus.dinosaurs.domain.exception.ExtinctDinosaurModificationException;
import org.froneus.dinosaurs.domain.exception.InvalidDateRangeException;

import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Dinosaur {
    private Long id;
    private String name;
    private String species;
    private LocalDateTime discoveryDate;
    private LocalDateTime extinctionDate;
    private DinosaurStatus status;

    public void validateDateRange() {
        if (discoveryDate != null && extinctionDate != null
                && !discoveryDate.isBefore(extinctionDate)) {
            throw new InvalidDateRangeException();
        }
    }

    public void ensureModifiable() {
        if (status == DinosaurStatus.EXTINCT) {
            throw new ExtinctDinosaurModificationException();
        }
    }

    public void initAsAlive() {
        this.status = DinosaurStatus.ALIVE;
    }

    public void updateDetails(String name, String species, LocalDateTime discoveryDate, LocalDateTime extinctionDate) {
        ensureModifiable();
        this.name = name;
        this.species = species;
        this.discoveryDate = discoveryDate;
        this.extinctionDate = extinctionDate;
        validateDateRange();
    }

    public boolean changeStatus(DinosaurStatus newStatus) {
        if (newStatus != null && newStatus != this.status) {
            this.status = newStatus;
            return true;
        }
        return false;
    }

    public void markAs(DinosaurStatus newStatus) {
        this.status = newStatus;
    }
}

