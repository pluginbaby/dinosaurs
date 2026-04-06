package org.froneus.dinosaurs.application.service;

import lombok.RequiredArgsConstructor;
import org.froneus.dinosaurs.domain.exception.DinosaurNotFoundException;
import org.froneus.dinosaurs.domain.exception.DuplicateNameException;
import org.froneus.dinosaurs.domain.model.Dinosaur;
import org.froneus.dinosaurs.domain.model.DinosaurStatusEvent;
import org.froneus.dinosaurs.domain.port.in.DinosaurUseCase;
import org.froneus.dinosaurs.domain.port.out.DinosaurEventPublisher;
import org.froneus.dinosaurs.domain.port.out.DinosaurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DinosaurService implements DinosaurUseCase {

    private final DinosaurRepository dinosaurRepository;
    private final DinosaurEventPublisher eventPublisher;

    @Override
    public Dinosaur createDinosaur(Dinosaur dinosaur) {
        dinosaur.validateDateRange();

        if (dinosaurRepository.existsByName(dinosaur.getName())) {
            throw new DuplicateNameException(dinosaur.getName());
        }

        dinosaur.initAsAlive();
        return dinosaurRepository.save(dinosaur);
    }

    @Override
    @Transactional(readOnly = true)
    public Dinosaur getDinosaurById(Long id) {
        return dinosaurRepository.findById(id)
                .orElseThrow(() -> new DinosaurNotFoundException(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Dinosaur> getAllDinosaurs() {
        return dinosaurRepository.findAll();
    }

    @Override
    public Dinosaur updateDinosaur(Long id, Dinosaur dinosaur) {
        Dinosaur existing = dinosaurRepository.findById(id)
                .orElseThrow(() -> new DinosaurNotFoundException(id));

        existing.updateDetails(
                dinosaur.getName(),
                dinosaur.getSpecies(),
                dinosaur.getDiscoveryDate(),
                dinosaur.getExtinctionDate()
        );

        if (dinosaurRepository.existsByNameAndIdNot(dinosaur.getName(), id)) {
            throw new DuplicateNameException(dinosaur.getName());
        }

        if (existing.changeStatus(dinosaur.getStatus())) {
            Dinosaur saved = dinosaurRepository.save(existing);
            eventPublisher.publishStatusChange(DinosaurStatusEvent.builder()
                    .dinosaurId(saved.getId())
                    .newStatus(saved.getStatus())
                    .timestamp(LocalDateTime.now())
                    .build());
            return saved;
        }

        return dinosaurRepository.save(existing);
    }

    @Override
    public void deleteDinosaur(Long id) {
        if (dinosaurRepository.findById(id).isEmpty()) {
            throw new DinosaurNotFoundException(id);
        }
        dinosaurRepository.deleteById(id);
    }
}
