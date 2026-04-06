package org.froneus.dinosaurs.domain.port.out;

import org.froneus.dinosaurs.domain.model.DinosaurStatusEvent;

public interface DinosaurEventPublisher {
    void publishStatusChange(DinosaurStatusEvent event);
}

