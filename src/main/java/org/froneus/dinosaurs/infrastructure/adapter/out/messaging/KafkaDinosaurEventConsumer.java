package org.froneus.dinosaurs.infrastructure.adapter.out.messaging;

import lombok.extern.slf4j.Slf4j;
import org.froneus.dinosaurs.domain.model.DinosaurStatusEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class KafkaDinosaurEventConsumer {

    @KafkaListener(topics = "${dinosaur.kafka.topic}", groupId = "dinosaur-notifications")
    public void handleStatusChange(DinosaurStatusEvent event) {
        log.info("Received dinosaur status change notification: dinosaurId={}, newStatus={}, timestamp={}",
                event.getDinosaurId(), event.getNewStatus(), event.getTimestamp());
    }
}

