package com.alzheimer.patientservice.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RouteRequestDTO {
    @javax.validation.constraints.NotNull(message = "Route date is required")
    private LocalDate routeDate;

    @javax.validation.constraints.NotNull(message = "Meal slot is required")
    private Long mealSlotId;

    @javax.validation.constraints.NotNull(message = "Staff member is required")
    private Long staffId;

    @javax.validation.constraints.NotBlank(message = "Label is required")
    private String label;
}
