package com.alzheimer.patientservice.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryTaskRequestDTO {
    @javax.validation.constraints.NotBlank(message = "Patient code is required")
    private String patientCode;

    @javax.validation.constraints.NotNull(message = "Delivery date is required")
    private LocalDate deliveryDate;

    @javax.validation.constraints.NotNull(message = "Planned time is required")
    private LocalTime plannedTime;

    private String assignedStaffUsername;
    private String notes;
}
