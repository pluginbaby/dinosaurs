package org.froneus.dinosaurs.infrastructure.adapter.in.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.froneus.dinosaurs.domain.port.in.DinosaurSchedulerUseCase;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DinosaurStatusScheduler {

    private final DinosaurSchedulerUseCase schedulerUseCase;

    @Scheduled(fixedRate = 600000) // every 10 minutes
    public void updateDinosaurStatuses() {
        log.info("Running scheduled dinosaur status update...");
        schedulerUseCase.updateDinosaurStatuses();
        log.info("Scheduled dinosaur status update completed.");
    }
}

