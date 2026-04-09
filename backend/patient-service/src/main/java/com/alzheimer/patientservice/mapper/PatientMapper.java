package com.alzheimer.patientservice.mapper;

import com.alzheimer.patientservice.dto.PatientRequest;
import com.alzheimer.patientservice.dto.PatientResponse;
import com.alzheimer.patientservice.entity.Patient;

public class PatientMapper {

    public static Patient toEntity(PatientRequest request) {
        return Patient.builder()
                .patientCode(request.getPatientCode())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .age(request.getAge())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .build();
    }

    public static PatientResponse toResponse(Patient patient) {
        return PatientResponse.builder()
                .id(patient.getId())
                .patientCode(patient.getPatientCode())
                .firstName(patient.getFirstName())
                .lastName(patient.getLastName())
                .age(patient.getAge())
                .latitude(patient.getLatitude())
                .longitude(patient.getLongitude())
                .build();
    }
}