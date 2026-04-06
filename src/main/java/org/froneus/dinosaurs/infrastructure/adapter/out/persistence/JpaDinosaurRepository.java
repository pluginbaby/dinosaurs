package org.froneus.dinosaurs.infrastructure.adapter.out.persistence;

import org.froneus.dinosaurs.domain.model.DinosaurStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface JpaDinosaurRepository extends JpaRepository<DinosaurEntity, Long> {

    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, Long id);

    List<DinosaurEntity> findByStatusAndExtinctionDateBefore(DinosaurStatus status, LocalDateTime dateTime);

    List<DinosaurEntity> findByStatusNotAndExtinctionDateBefore(DinosaurStatus status, LocalDateTime dateTime);
}

