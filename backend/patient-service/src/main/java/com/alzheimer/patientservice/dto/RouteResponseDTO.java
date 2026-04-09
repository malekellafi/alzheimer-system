package com.alzheimer.patientservice.dto;

import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RouteResponseDTO {
    private Long id;
    private LocalDate routeDate;
    private Long mealSlotId;
    private Long staffId;
    private String status;
    private Boolean active;
    private String label;
    private List<RouteStopResponseDTO> stops;
}
