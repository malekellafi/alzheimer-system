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
public class AssignmentRequestDTO {
    @javax.validation.constraints.NotBlank(message = "Username is required")
    private String username;

    @javax.validation.constraints.NotBlank(message = "Patient code is required")
    private String patientCode;

    @javax.validation.constraints.NotNull(message = "Start date is required")
    private LocalDate startDate;

    private LocalDate endDate;
}
