package org.froneus.dinosaurs.infrastructure.adapter.out.persistence;

import lombok.RequiredArgsConstructor;
import org.froneus.dinosaurs.domain.model.Dinosaur;
import org.froneus.dinosaurs.domain.model.DinosaurStatus;
import org.froneus.dinosaurs.domain.port.out.DinosaurRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class DinosaurRepositoryAdapter implements DinosaurRepository {

    private final JpaDinosaurRepository jpaRepository;
    private final DinosaurEntityMapper mapper;

    @Override
    public Dinosaur save(Dinosaur dinosaur) {
        DinosaurEntity entity = mapper.toEntity(dinosaur);
        DinosaurEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Dinosaur> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Dinosaur> findAll() {
        return jpaRepository.findAll().stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public boolean existsByName(String name) {
        return jpaRepository.existsByName(name);
    }

    @Override
    public boolean existsByNameAndIdNot(String name, Long id) {
        return jpaRepository.existsByNameAndIdNot(name, id);
    }

    @Override
    public List<Dinosaur> findAliveWithExtinctionDateBefore(LocalDateTime dateTime) {
        return jpaRepository.findByStatusAndExtinctionDateBefore(DinosaurStatus.ALIVE, dateTime)
                .stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Dinosaur> findNotExtinctWithExtinctionDateBefore(LocalDateTime dateTime) {
        return jpaRepository.findByStatusNotAndExtinctionDateBefore(DinosaurStatus.EXTINCT, dateTime)
                .stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }
}
