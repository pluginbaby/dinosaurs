package org.froneus.dinosaurs.infrastructure.adapter.in.rest;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.froneus.dinosaurs.domain.model.Dinosaur;
import org.froneus.dinosaurs.domain.port.in.DinosaurUseCase;
import org.froneus.dinosaurs.infrastructure.adapter.in.rest.dto.DinosaurRequest;
import org.froneus.dinosaurs.infrastructure.adapter.in.rest.dto.DinosaurResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/dinosaurs")
@RequiredArgsConstructor
public class DinosaurController {

    private final DinosaurUseCase dinosaurUseCase;
    private final DinosaurRestMapper mapper;

    @PostMapping
    public ResponseEntity<DinosaurResponse> create(@Valid @RequestBody DinosaurRequest request) {
        Dinosaur dinosaur = mapper.toDomain(request);
        Dinosaur created = dinosaurUseCase.createDinosaur(dinosaur);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(created));
    }

    @GetMapping
    public ResponseEntity<List<DinosaurResponse>> getAll() {
        List<DinosaurResponse> responses = dinosaurUseCase.getAllDinosaurs().stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DinosaurResponse> getById(@PathVariable Long id) {
        Dinosaur dinosaur = dinosaurUseCase.getDinosaurById(id);
        return ResponseEntity.ok(mapper.toResponse(dinosaur));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DinosaurResponse> update(@PathVariable Long id,
                                                    @Valid @RequestBody DinosaurRequest request) {
        Dinosaur dinosaur = mapper.toDomain(request);
        Dinosaur updated = dinosaurUseCase.updateDinosaur(id, dinosaur);
        return ResponseEntity.ok(mapper.toResponse(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        dinosaurUseCase.deleteDinosaur(id);
        return ResponseEntity.noContent().build();
    }
}
