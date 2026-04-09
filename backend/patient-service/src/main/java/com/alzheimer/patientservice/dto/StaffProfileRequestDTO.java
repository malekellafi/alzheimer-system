package com.alzheimer.patientservice.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class StaffProfileRequestDTO {
    @javax.validation.constraints.NotBlank(message = "Username is required")
    private String username;

    @javax.validation.constraints.NotBlank(message = "Full name is required")
    private String fullName;

    private String phone;
    private Boolean active;
}
