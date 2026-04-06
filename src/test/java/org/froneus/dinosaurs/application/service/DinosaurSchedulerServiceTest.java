package org.froneus.dinosaurs.application.service;

import org.froneus.dinosaurs.domain.model.Dinosaur;
import org.froneus.dinosaurs.domain.model.DinosaurStatus;
import org.froneus.dinosaurs.domain.model.DinosaurStatusEvent;
import org.froneus.dinosaurs.domain.port.out.DinosaurEventPublisher;
import org.froneus.dinosaurs.domain.port.out.DinosaurRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DinosaurSchedulerServiceTest {

    @Mock
    private DinosaurRepository dinosaurRepository;

    @Mock
    private DinosaurEventPublisher eventPublisher;

    @InjectMocks
    private DinosaurSchedulerService schedulerService;

    @Test
    void shouldMarkDinosaurAsExtinctWhenExtinctionDatePassed() {
        Dinosaur alive = Dinosaur.builder()
                .id(1L)
                .name("T-Rex")
                .species("Theropod")
                .discoveryDate(LocalDateTime.of(1902, 1, 1, 0, 0))
                .extinctionDate(LocalDateTime.now().minusHours(1))
                .status(DinosaurStatus.ALIVE)
                .build();

        when(dinosaurRepository.findNotExtinctWithExtinctionDateBefore(any())).thenReturn(List.of(alive));
        when(dinosaurRepository.findAliveWithExtinctionDateBefore(any())).thenReturn(Collections.emptyList());
        when(dinosaurRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        schedulerService.updateDinosaurStatuses();

        ArgumentCaptor<Dinosaur> dinoCaptor = ArgumentCaptor.forClass(Dinosaur.class);
        verify(dinosaurRepository).save(dinoCaptor.capture());
        assertThat(dinoCaptor.getValue().getStatus()).isEqualTo(DinosaurStatus.EXTINCT);

        ArgumentCaptor<DinosaurStatusEvent> eventCaptor = ArgumentCaptor.forClass(DinosaurStatusEvent.class);
        verify(eventPublisher).publishStatusChange(eventCaptor.capture());
        assertThat(eventCaptor.getValue().getNewStatus()).isEqualTo(DinosaurStatus.EXTINCT);
    }

    @Test
    void shouldMarkDinosaurAsEndangeredWhenWithin24Hours() {
        Dinosaur alive = Dinosaur.builder()
                .id(2L)
                .name("Triceratops")
                .species("Ceratopsian")
                .discoveryDate(LocalDateTime.of(1889, 1, 1, 0, 0))
                .extinctionDate(LocalDateTime.now().plusHours(12))
                .status(DinosaurStatus.ALIVE)
                .build();

        when(dinosaurRepository.findNotExtinctWithExtinctionDateBefore(any())).thenReturn(Collections.emptyList());
        when(dinosaurRepository.findAliveWithExtinctionDateBefore(any())).thenReturn(List.of(alive));
        when(dinosaurRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        schedulerService.updateDinosaurStatuses();

        ArgumentCaptor<Dinosaur> dinoCaptor = ArgumentCaptor.forClass(Dinosaur.class);
        verify(dinosaurRepository).save(dinoCaptor.capture());
        assertThat(dinoCaptor.getValue().getStatus()).isEqualTo(DinosaurStatus.ENDANGERED);

        ArgumentCaptor<DinosaurStatusEvent> eventCaptor = ArgumentCaptor.forClass(DinosaurStatusEvent.class);
        verify(eventPublisher).publishStatusChange(eventCaptor.capture());
        assertThat(eventCaptor.getValue().getNewStatus()).isEqualTo(DinosaurStatus.ENDANGERED);
    }

    @Test
    void shouldNotUpdateWhenNoMatchingDinosaurs() {
        when(dinosaurRepository.findNotExtinctWithExtinctionDateBefore(any())).thenReturn(Collections.emptyList());
        when(dinosaurRepository.findAliveWithExtinctionDateBefore(any())).thenReturn(Collections.emptyList());

        schedulerService.updateDinosaurStatuses();

        verify(dinosaurRepository, never()).save(any());
        verify(eventPublisher, never()).publishStatusChange(any());
    }
}

