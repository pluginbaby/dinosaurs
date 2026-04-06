package org.froneus.dinosaurs.domain.model;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DinosaurStatusEvent {
    private Long dinosaurId;
    private DinosaurStatus newStatus;
    private LocalDateTime timestamp;
}

