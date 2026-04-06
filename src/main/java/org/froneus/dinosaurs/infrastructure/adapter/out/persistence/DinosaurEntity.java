package org.froneus.dinosaurs.infrastructure.adapter.out.persistence;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.froneus.dinosaurs.domain.model.DinosaurStatus;

import java.time.LocalDateTime;

@Entity
@Table(name = "dinosaurs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DinosaurEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(nullable = false)
    private String species;

    @Column(nullable = false)
    private LocalDateTime discoveryDate;

    @Column(nullable = false)
    private LocalDateTime extinctionDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DinosaurStatus status;
}

