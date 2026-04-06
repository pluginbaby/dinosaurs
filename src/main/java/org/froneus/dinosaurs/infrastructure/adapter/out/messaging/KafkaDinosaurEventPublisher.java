package org.froneus.dinosaurs.infrastructure.adapter.out.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.froneus.dinosaurs.domain.model.DinosaurStatusEvent;
import org.froneus.dinosaurs.domain.port.out.DinosaurEventPublisher;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaDinosaurEventPublisher implements DinosaurEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${dinosaur.kafka.topic}")
    private String topic;

    @Override
    public void publishStatusChange(DinosaurStatusEvent event) {
        log.info("Publishing status change event: dinosaurId={}, newStatus={}",
                event.getDinosaurId(), event.getNewStatus());
        kafkaTemplate.send(topic, String.valueOf(event.getDinosaurId()), event);
    }
}

