package org.froneus.dinosaurs.domain.port.out;

import org.froneus.dinosaurs.domain.model.Dinosaur;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface DinosaurRepository {

    Dinosaur save(Dinosaur dinosaur);

    Optional<Dinosaur> findById(Long id);

    List<Dinosaur> findAll();

    void deleteById(Long id);

    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, Long id);

    List<Dinosaur> findAliveWithExtinctionDateBefore(LocalDateTime dateTime);

    List<Dinosaur> findNotExtinctWithExtinctionDateBefore(LocalDateTime dateTime);
}

