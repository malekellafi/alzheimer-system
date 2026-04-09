package com.alzheimer.patientservice.dto;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PatientRequest {

    @NotBlank(message = "Patient code is required")
    private String patientCode;

    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    @Min(value = 0, message = "Age cannot be negative")
    private Integer age;

    private Double latitude;

    private Double longitude;
}
