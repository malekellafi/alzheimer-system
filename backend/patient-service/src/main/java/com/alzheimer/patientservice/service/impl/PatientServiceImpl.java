package com.alzheimer.patientservice.service.impl;

import com.alzheimer.patientservice.dto.PatientRequest;
import com.alzheimer.patientservice.dto.PatientResponse;
import com.alzheimer.patientservice.entity.Patient;
import com.alzheimer.patientservice.exception.ResourceNotFoundException;
import com.alzheimer.patientservice.mapper.PatientMapper;
import com.alzheimer.patientservice.repository.AssignmentRepo;
import com.alzheimer.patientservice.repository.DeliveryTaskRepo;
import com.alzheimer.patientservice.repository.PatientRepository;
import com.alzheimer.patientservice.repository.RouteStopRepo;
import com.alzheimer.patientservice.service.PatientService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import java.util.Random;

@Service
@RequiredArgsConstructor
@org.springframework.transaction.annotation.Transactional
public class PatientServiceImpl implements PatientService {

    private final PatientRepository repository;
    private final RouteStopRepo routeStopRepo;
    private final AssignmentRepo assignmentRepo;
    private final DeliveryTaskRepo deliveryTaskRepo;

    @Override
    public PatientResponse create(PatientRequest request) {
        Patient patient = PatientMapper.toEntity(request);

        // Ensure every patient has a location for the GPS tracking simulation
        // Generate random coordinates within Tunis ONLY if none are provided
        if (patient.getLatitude() == null && patient.getLongitude() == null) {
            Random random = new Random();
            double minLat = 36.7800;
            double maxLat = 36.8500;
            double minLng = 10.1500;
            double maxLng = 10.2200;
            patient.setLatitude(minLat + (maxLat - minLat) * random.nextDouble());
            patient.setLongitude(minLng + (maxLng - minLng) * random.nextDouble());
        } else if (patient.getLatitude() == null) {
            patient.setLatitude(36.8065); // Default Tunis
        } else if (patient.getLongitude() == null) {
            patient.setLongitude(10.1815); // Default Tunis
        }

        Patient saved = repository.save(patient);
        repository.flush();
        return PatientMapper.toResponse(saved);
    }

    @Override
    public List<PatientResponse> findAll() {
        return repository.findAll()
                .stream()
                .map(PatientMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public PatientResponse findById(Long id) {
        Patient patient = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));
        return PatientMapper.toResponse(patient);
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public void delete(Long id) {
        // Handle dependencies before deleting the patient
        assignmentRepo.deleteByPatientId(id);
        routeStopRepo.deleteByPatientId(id);
        deliveryTaskRepo.deleteByPatientId(id);

        repository.deleteById(id);
        repository.flush();
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public PatientResponse update(Long id, PatientRequest request) {
        Patient patient = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));

        patient.setPatientCode(request.getPatientCode());
        patient.setFirstName(request.getFirstName());
        patient.setLastName(request.getLastName());
        patient.setAge(request.getAge());
        patient.setLatitude(request.getLatitude());
        patient.setLongitude(request.getLongitude());

        Patient saved = repository.save(patient);
        repository.flush();

        // SYNC: Update all PENDING route stops for this patient to use the new exact
        // destination
        if (saved.getLatitude() != null && saved.getLongitude() != null) {
            routeStopRepo.findByPatientId(id).stream()
                    .filter(s -> s.getStatus() != null && "PENDING".equalsIgnoreCase(s.getStatus().name()))
                    .forEach(s -> {
                        s.setLatitude(saved.getLatitude());
                        s.setLongitude(saved.getLongitude());
                        routeStopRepo.saveAndFlush(s);
                    });
        }

        return PatientMapper.toResponse(saved);
    }
}
