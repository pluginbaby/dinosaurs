package org.froneus.dinosaurs.infrastructure.adapter.out.persistence;

import org.froneus.dinosaurs.domain.model.Dinosaur;
import org.springframework.stereotype.Component;

@Component
public class DinosaurEntityMapper {

    public Dinosaur toDomain(DinosaurEntity entity) {
        if (entity == null) return null;
        return Dinosaur.builder()
                .id(entity.getId())
                .name(entity.getName())
                .species(entity.getSpecies())
                .discoveryDate(entity.getDiscoveryDate())
                .extinctionDate(entity.getExtinctionDate())
                .status(entity.getStatus())
                .build();
    }

    public DinosaurEntity toEntity(Dinosaur domain) {
        if (domain == null) return null;
        return DinosaurEntity.builder()
                .id(domain.getId())
                .name(domain.getName())
                .species(domain.getSpecies())
                .discoveryDate(domain.getDiscoveryDate())
                .extinctionDate(domain.getExtinctionDate())
                .status(domain.getStatus())
                .build();
    }
}

