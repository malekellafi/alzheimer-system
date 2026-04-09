package com.alzheimer.patientservice.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RouteStopRequestDTO {
    @javax.validation.constraints.NotNull(message = "Patient ID is required")
    private Long patientId;

    @javax.validation.constraints.NotNull(message = "Stop order is required")
    @javax.validation.constraints.Min(value = 1, message = "Order must be at least 1")
    private Integer stopOrder;

    private String notes;
}