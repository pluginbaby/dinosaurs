package org.froneus.dinosaurs.infrastructure.adapter.in.rest;

import org.froneus.dinosaurs.domain.model.Dinosaur;
import org.froneus.dinosaurs.domain.model.DinosaurStatus;
import org.froneus.dinosaurs.infrastructure.adapter.in.rest.dto.DinosaurRequest;
import org.froneus.dinosaurs.infrastructure.adapter.in.rest.dto.DinosaurResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class DinosaurRestMapperTest {

    private DinosaurRestMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new DinosaurRestMapper();
    }

    @Test
    void toDomain_shouldMapAllFields() {
        DinosaurRequest request = DinosaurRequest.builder()
                .name("Tyrannosaurus Rex")
                .species("Theropod")
                .discoveryDate(LocalDateTime.of(1902, 1, 1, 0, 0))
                .extinctionDate(LocalDateTime.of(2030, 12, 31, 23, 59, 59))
                .build();

        Dinosaur result = mapper.toDomain(request);

        assertThat(result.getName()).isEqualTo("Tyrannosaurus Rex");
        assertThat(result.getSpecies()).isEqualTo("Theropod");
        assertThat(result.getDiscoveryDate()).isEqualTo(LocalDateTime.of(1902, 1, 1, 0, 0));
        assertThat(result.getExtinctionDate()).isEqualTo(LocalDateTime.of(2030, 12, 31, 23, 59, 59));
        assertThat(result.getId()).isNull();
        assertThat(result.getStatus()).isNull();
    }

    @Test
    void toResponse_shouldMapAllFields() {
        Dinosaur dinosaur = Dinosaur.builder()
                .id(1L)
                .name("Triceratops")
                .species("Ceratopsian")
                .discoveryDate(LocalDateTime.of(1889, 1, 1, 0, 0))
                .extinctionDate(LocalDateTime.of(2025, 6, 15, 12, 0))
                .status(DinosaurStatus.ALIVE)
                .build();

        DinosaurResponse result = mapper.toResponse(dinosaur);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Triceratops");
        assertThat(result.getSpecies()).isEqualTo("Ceratopsian");
        assertThat(result.getDiscoveryDate()).isEqualTo(LocalDateTime.of(1889, 1, 1, 0, 0));
        assertThat(result.getExtinctionDate()).isEqualTo(LocalDateTime.of(2025, 6, 15, 12, 0));
        assertThat(result.getStatus()).isEqualTo(DinosaurStatus.ALIVE);
    }

    @Test
    void toResponse_shouldMapExtinctStatus() {
        Dinosaur dinosaur = Dinosaur.builder()
                .id(2L)
                .name("Velociraptor")
                .species("Theropod")
                .discoveryDate(LocalDateTime.of(1924, 1, 1, 0, 0))
                .extinctionDate(LocalDateTime.of(2020, 1, 1, 0, 0))
                .status(DinosaurStatus.EXTINCT)
                .build();

        DinosaurResponse result = mapper.toResponse(dinosaur);

        assertThat(result.getStatus()).isEqualTo(DinosaurStatus.EXTINCT);
    }

    @Test
    void toResponse_shouldMapEndangeredStatus() {
        Dinosaur dinosaur = Dinosaur.builder()
                .id(3L)
                .name("Stegosaurus")
                .species("Thyreophoran")
                .discoveryDate(LocalDateTime.of(1877, 1, 1, 0, 0))
                .extinctionDate(LocalDateTime.of(2026, 4, 5, 0, 0))
                .status(DinosaurStatus.ENDANGERED)
                .build();

        DinosaurResponse result = mapper.toResponse(dinosaur);

        assertThat(result.getStatus()).isEqualTo(DinosaurStatus.ENDANGERED);
    }
}

