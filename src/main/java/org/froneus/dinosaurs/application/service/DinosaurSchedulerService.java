package org.froneus.dinosaurs.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.froneus.dinosaurs.domain.model.Dinosaur;
import org.froneus.dinosaurs.domain.model.DinosaurStatus;
import org.froneus.dinosaurs.domain.model.DinosaurStatusEvent;
import org.froneus.dinosaurs.domain.port.in.DinosaurSchedulerUseCase;
import org.froneus.dinosaurs.domain.port.out.DinosaurEventPublisher;
import org.froneus.dinosaurs.domain.port.out.DinosaurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class DinosaurSchedulerService implements DinosaurSchedulerUseCase {

    private final DinosaurRepository dinosaurRepository;
    private final DinosaurEventPublisher eventPublisher;

    @Override
    public void updateDinosaurStatuses() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime twentyFourHoursFromNow = now.plusHours(24);

        // First: mark as EXTINCT any dinosaur whose extinctionDate has passed
        List<Dinosaur> toExtinct = dinosaurRepository.findNotExtinctWithExtinctionDateBefore(now);
        for (Dinosaur dino : toExtinct) {
            log.info("Marking dinosaur {}. id={} as EXTINCT", dino.getName(), dino.getId());
            dino.markAs(DinosaurStatus.EXTINCT);
            dinosaurRepository.save(dino);
            eventPublisher.publishStatusChange(DinosaurStatusEvent.builder()
                    .dinosaurId(dino.getId())
                    .newStatus(DinosaurStatus.EXTINCT)
                    .timestamp(now)
                    .build());
        }

        // Second: mark as ENDANGERED any ALIVE dinosaur whose extinctionDate is within 24 hours
        List<Dinosaur> toEndanger = dinosaurRepository.findAliveWithExtinctionDateBefore(twentyFourHoursFromNow);
        for (Dinosaur dino : toEndanger) {
            // Skip if already processed above (extinctionDate already passed)
            if (dino.getStatus() == DinosaurStatus.EXTINCT) {
                continue;
            }
            log.info("Marking dinosaur {}. id={} as ENDANGERED", dino.getName(), dino.getId());
            dino.markAs(DinosaurStatus.ENDANGERED);
            dinosaurRepository.save(dino);
            eventPublisher.publishStatusChange(DinosaurStatusEvent.builder()
                    .dinosaurId(dino.getId())
                    .newStatus(DinosaurStatus.ENDANGERED)
                    .timestamp(now)
                    .build());
        }
    }
}

