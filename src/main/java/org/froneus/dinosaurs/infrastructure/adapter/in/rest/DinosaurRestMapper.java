package org.froneus.dinosaurs.infrastructure.adapter.in.rest;

import org.froneus.dinosaurs.domain.model.Dinosaur;
import org.froneus.dinosaurs.infrastructure.adapter.in.rest.dto.DinosaurRequest;
import org.froneus.dinosaurs.infrastructure.adapter.in.rest.dto.DinosaurResponse;
import org.springframework.stereotype.Component;

@Component
public class DinosaurRestMapper {

    public Dinosaur toDomain(DinosaurRequest request) {
        return Dinosaur.builder()
                .name(request.getName())
                .species(request.getSpecies())
                .discoveryDate(request.getDiscoveryDate())
                .extinctionDate(request.getExtinctionDate())
                .build();
    }

    public DinosaurResponse toResponse(Dinosaur dinosaur) {
        return DinosaurResponse.builder()
                .id(dinosaur.getId())
                .name(dinosaur.getName())
                .species(dinosaur.getSpecies())
                .discoveryDate(dinosaur.getDiscoveryDate())
                .extinctionDate(dinosaur.getExtinctionDate())
                .status(dinosaur.getStatus())
                .build();
    }
}

