package org.froneus.dinosaurs.application.service;

import org.froneus.dinosaurs.domain.exception.DinosaurNotFoundException;
import org.froneus.dinosaurs.domain.exception.DuplicateNameException;
import org.froneus.dinosaurs.domain.exception.ExtinctDinosaurModificationException;
import org.froneus.dinosaurs.domain.exception.InvalidDateRangeException;
import org.froneus.dinosaurs.domain.model.Dinosaur;
import org.froneus.dinosaurs.domain.model.DinosaurStatus;
import org.froneus.dinosaurs.domain.port.out.DinosaurEventPublisher;
import org.froneus.dinosaurs.domain.port.out.DinosaurRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DinosaurServiceTest {

    @Mock
    private DinosaurRepository dinosaurRepository;

    @Mock
    private DinosaurEventPublisher eventPublisher;

    @InjectMocks
    private DinosaurService dinosaurService;

    private Dinosaur sampleDinosaur;

    @BeforeEach
    void setUp() {
        sampleDinosaur = Dinosaur.builder()
                .id(1L)
                .name("Tyrannosaurus Rex")
                .species("Theropod")
                .discoveryDate(LocalDateTime.of(1902, 1, 1, 0, 0))
                .extinctionDate(LocalDateTime.of(2030, 12, 31, 23, 59, 59))
                .status(DinosaurStatus.ALIVE)
                .build();
    }

    @Test
    void createDinosaur_shouldCreateSuccessfully() {
        Dinosaur input = Dinosaur.builder()
                .name("Tyrannosaurus Rex")
                .species("Theropod")
                .discoveryDate(LocalDateTime.of(1902, 1, 1, 0, 0))
                .extinctionDate(LocalDateTime.of(2030, 12, 31, 23, 59, 59))
                .build();

        when(dinosaurRepository.existsByName("Tyrannosaurus Rex")).thenReturn(false);
        when(dinosaurRepository.save(any(Dinosaur.class))).thenReturn(sampleDinosaur);

        Dinosaur result = dinosaurService.createDinosaur(input);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getStatus()).isEqualTo(DinosaurStatus.ALIVE);
        verify(dinosaurRepository).save(any(Dinosaur.class));
    }

    @Test
    void createDinosaur_shouldForceStatusAlive() {
        Dinosaur input = Dinosaur.builder()
                .name("Tyrannosaurus Rex")
                .species("Theropod")
                .discoveryDate(LocalDateTime.of(1902, 1, 1, 0, 0))
                .extinctionDate(LocalDateTime.of(2030, 12, 31, 23, 59, 59))
                .status(DinosaurStatus.EXTINCT)
                .build();

        when(dinosaurRepository.existsByName("Tyrannosaurus Rex")).thenReturn(false);
        when(dinosaurRepository.save(any(Dinosaur.class))).thenReturn(
                Dinosaur.builder()
                        .id(1L)
                        .name("Tyrannosaurus Rex")
                        .species("Theropod")
                        .discoveryDate(LocalDateTime.of(1902, 1, 1, 0, 0))
                        .extinctionDate(LocalDateTime.of(2030, 12, 31, 23, 59, 59))
                        .status(DinosaurStatus.ALIVE)
                        .build()
        );

        Dinosaur result = dinosaurService.createDinosaur(input);

        assertThat(result.getStatus()).isEqualTo(DinosaurStatus.ALIVE);
    }

    @Test
    void createDinosaur_shouldThrowWhenDuplicateName() {
        Dinosaur input = Dinosaur.builder()
                .name("Tyrannosaurus Rex")
                .species("Theropod")
                .discoveryDate(LocalDateTime.of(1902, 1, 1, 0, 0))
                .extinctionDate(LocalDateTime.of(2030, 12, 31, 23, 59, 59))
                .build();

        when(dinosaurRepository.existsByName("Tyrannosaurus Rex")).thenReturn(true);

        assertThatThrownBy(() -> dinosaurService.createDinosaur(input))
                .isInstanceOf(DuplicateNameException.class);
    }

    @Test
    void createDinosaur_shouldThrowWhenDiscoveryDateAfterExtinctionDate() {
        Dinosaur input = Dinosaur.builder()
                .name("Tyrannosaurus Rex")
                .species("Theropod")
                .discoveryDate(LocalDateTime.of(2030, 1, 1, 0, 0))
                .extinctionDate(LocalDateTime.of(1902, 12, 31, 23, 59, 59))
                .build();

        assertThatThrownBy(() -> dinosaurService.createDinosaur(input))
                .isInstanceOf(InvalidDateRangeException.class);
    }

    @Test
    void createDinosaur_shouldThrowWhenDiscoveryDateEqualsExtinctionDate() {
        LocalDateTime sameDate = LocalDateTime.of(2020, 1, 1, 0, 0);
        Dinosaur input = Dinosaur.builder()
                .name("Tyrannosaurus Rex")
                .species("Theropod")
                .discoveryDate(sameDate)
                .extinctionDate(sameDate)
                .build();

        assertThatThrownBy(() -> dinosaurService.createDinosaur(input))
                .isInstanceOf(InvalidDateRangeException.class);
    }

    @Test
    void getDinosaurById_shouldReturnDinosaur() {
        when(dinosaurRepository.findById(1L)).thenReturn(Optional.of(sampleDinosaur));

        Dinosaur result = dinosaurService.getDinosaurById(1L);

        assertThat(result.getName()).isEqualTo("Tyrannosaurus Rex");
    }

    @Test
    void getDinosaurById_shouldThrowWhenNotFound() {
        when(dinosaurRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> dinosaurService.getDinosaurById(99L))
                .isInstanceOf(DinosaurNotFoundException.class);
    }

    @Test
    void getAllDinosaurs_shouldReturnList() {
        when(dinosaurRepository.findAll()).thenReturn(List.of(sampleDinosaur));

        List<Dinosaur> result = dinosaurService.getAllDinosaurs();

        assertThat(result).hasSize(1);
    }

    @Test
    void updateDinosaur_shouldUpdateSuccessfully() {
        Dinosaur update = Dinosaur.builder()
                .name("T-Rex Updated")
                .species("Theropod")
                .discoveryDate(LocalDateTime.of(1902, 1, 1, 0, 0))
                .extinctionDate(LocalDateTime.of(2030, 12, 31, 23, 59, 59))
                .build();

        when(dinosaurRepository.findById(1L)).thenReturn(Optional.of(sampleDinosaur));
        when(dinosaurRepository.existsByNameAndIdNot("T-Rex Updated", 1L)).thenReturn(false);
        when(dinosaurRepository.save(any(Dinosaur.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Dinosaur result = dinosaurService.updateDinosaur(1L, update);

        assertThat(result.getName()).isEqualTo("T-Rex Updated");
    }

    @Test
    void updateDinosaur_shouldThrowWhenExtinct() {
        sampleDinosaur.markAs(DinosaurStatus.EXTINCT);
        when(dinosaurRepository.findById(1L)).thenReturn(Optional.of(sampleDinosaur));

        Dinosaur update = Dinosaur.builder()
                .name("T-Rex Updated")
                .species("Theropod")
                .discoveryDate(LocalDateTime.of(1902, 1, 1, 0, 0))
                .extinctionDate(LocalDateTime.of(2030, 12, 31, 23, 59, 59))
                .build();

        assertThatThrownBy(() -> dinosaurService.updateDinosaur(1L, update))
                .isInstanceOf(ExtinctDinosaurModificationException.class);
    }

    @Test
    void updateDinosaur_shouldThrowWhenNotFound() {
        when(dinosaurRepository.findById(99L)).thenReturn(Optional.empty());

        Dinosaur update = Dinosaur.builder()
                .name("T-Rex")
                .species("Theropod")
                .discoveryDate(LocalDateTime.of(1902, 1, 1, 0, 0))
                .extinctionDate(LocalDateTime.of(2030, 12, 31, 23, 59, 59))
                .build();

        assertThatThrownBy(() -> dinosaurService.updateDinosaur(99L, update))
                .isInstanceOf(DinosaurNotFoundException.class);
    }

    @Test
    void updateDinosaur_shouldThrowWhenDuplicateName() {
        Dinosaur update = Dinosaur.builder()
                .name("Duplicate Name")
                .species("Theropod")
                .discoveryDate(LocalDateTime.of(1902, 1, 1, 0, 0))
                .extinctionDate(LocalDateTime.of(2030, 12, 31, 23, 59, 59))
                .build();

        when(dinosaurRepository.findById(1L)).thenReturn(Optional.of(sampleDinosaur));
        when(dinosaurRepository.existsByNameAndIdNot("Duplicate Name", 1L)).thenReturn(true);

        assertThatThrownBy(() -> dinosaurService.updateDinosaur(1L, update))
                .isInstanceOf(DuplicateNameException.class);
    }

    @Test
    void deleteDinosaur_shouldDeleteSuccessfully() {
        when(dinosaurRepository.findById(1L)).thenReturn(Optional.of(sampleDinosaur));

        dinosaurService.deleteDinosaur(1L);

        verify(dinosaurRepository).deleteById(1L);
    }

    @Test
    void deleteDinosaur_shouldThrowWhenNotFound() {
        when(dinosaurRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> dinosaurService.deleteDinosaur(99L))
                .isInstanceOf(DinosaurNotFoundException.class);
    }
}

