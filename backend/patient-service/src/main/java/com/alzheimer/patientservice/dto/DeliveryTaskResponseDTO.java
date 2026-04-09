package com.alzheimer.patientservice.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DeliveryTaskResponseDTO {
    private Long id;
    private String patientCode;
    private String patientFullName;
    private LocalDate deliveryDate;
    private LocalTime plannedTime;

    private String status;
    private String assignedStaffUsername;
    private String assignedStaffFullName;
    private LocalDateTime confirmedAt;
    private LocalDateTime deliveredAt;
    private String notes;
}
