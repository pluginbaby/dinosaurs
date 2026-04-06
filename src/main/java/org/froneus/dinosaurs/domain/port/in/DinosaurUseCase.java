package org.froneus.dinosaurs.domain.port.in;

import org.froneus.dinosaurs.domain.model.Dinosaur;

import java.util.List;

public interface DinosaurUseCase {

    Dinosaur createDinosaur(Dinosaur dinosaur);

    Dinosaur getDinosaurById(Long id);

    List<Dinosaur> getAllDinosaurs();

    Dinosaur updateDinosaur(Long id, Dinosaur dinosaur);

    void deleteDinosaur(Long id);
}

