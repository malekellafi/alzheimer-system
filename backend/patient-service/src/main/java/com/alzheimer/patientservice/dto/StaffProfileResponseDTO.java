package com.alzheimer.patientservice.dto;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class StaffProfileResponseDTO {
    private Long id;
    private String username;
    private String fullName;
    private String phone;
    private Boolean active;
}
