package com.alzheimer.patientservice.dto;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AssignmentResponseDTO {
    private Long id;
    private String username;
    private String staffFullName;
    private String patientCode;
    private String patientFullName;
    private LocalDate startDate;
    private LocalDate endDate;
    private Boolean active;
}
