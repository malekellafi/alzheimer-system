package com.alzheimer.patientservice.service.impl;

import com.alzheimer.patientservice.dto.DeliveryTaskRequestDTO;
import com.alzheimer.patientservice.dto.DeliveryTaskResponseDTO;
import com.alzheimer.patientservice.entity.DeliveryStatus;
import com.alzheimer.patientservice.entity.DeliveryTask;
import com.alzheimer.patientservice.entity.Patient;
import com.alzheimer.patientservice.entity.StaffProfile;
import com.alzheimer.patientservice.repository.DeliveryTaskRepo;
import com.alzheimer.patientservice.repository.PatientRepository;
import com.alzheimer.patientservice.repository.StaffProfileRepo;
import com.alzheimer.patientservice.service.IDeliveryTaskService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import javax.persistence.EntityNotFoundException;
import javax.transaction.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
@Transactional
public class DeliveryTaskImpl implements IDeliveryTaskService {
    private final DeliveryTaskRepo deliveryTaskRepo;
    private final PatientRepository patientRepository;
    private final StaffProfileRepo staffProfileRepo;

    @Override
    public DeliveryTaskResponseDTO create(DeliveryTaskRequestDTO dto) {
        validate(dto);

        Patient patient = patientRepository.findByPatientCodeIgnoreCase(dto.getPatientCode().trim())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Patient not found with code: " + dto.getPatientCode()));

        DeliveryTask t = new DeliveryTask();
        t.setPatientId(patient.getId());
        t.setDeliveryDate(dto.getDeliveryDate());
        t.setPlannedTime(dto.getPlannedTime());
        t.setNotes(dto.getNotes());

        if (dto.getAssignedStaffUsername() != null && !dto.getAssignedStaffUsername().trim().isEmpty()) {
            StaffProfile staff = staffProfileRepo.findByUsernameIgnoreCase(dto.getAssignedStaffUsername().trim())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Staff not found with username: " + dto.getAssignedStaffUsername()));
            t.setAssignedStaffId(staff.getId());
        }

        t.setStatus(DeliveryStatus.PLANNED);

        return toDTO(deliveryTaskRepo.save(t));
    }

    @Override
    public DeliveryTaskResponseDTO update(Long id, DeliveryTaskRequestDTO dto) {
        validate(dto);

        DeliveryTask t = deliveryTaskRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("DeliveryTask not found: " + id));

        Patient patient = patientRepository.findByPatientCodeIgnoreCase(dto.getPatientCode().trim())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Patient not found with code: " + dto.getPatientCode()));

        t.setPatientId(patient.getId());
        t.setDeliveryDate(dto.getDeliveryDate());
        t.setPlannedTime(dto.getPlannedTime());
        t.setNotes(dto.getNotes());

        if (dto.getAssignedStaffUsername() != null && !dto.getAssignedStaffUsername().trim().isEmpty()) {
            StaffProfile staff = staffProfileRepo.findByUsernameIgnoreCase(dto.getAssignedStaffUsername().trim())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Staff not found with username: " + dto.getAssignedStaffUsername()));
            t.setAssignedStaffId(staff.getId());
        } else {
            t.setAssignedStaffId(null);
        }

        return toDTO(deliveryTaskRepo.save(t));
    }

    @Override
    public DeliveryTaskResponseDTO getById(Long id) {
        DeliveryTask t = deliveryTaskRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("DeliveryTask not found: " + id));
        return toDTO(t);
    }

    @Override
    public List<DeliveryTaskResponseDTO> getAll() {
        return deliveryTaskRepo.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public List<DeliveryTaskResponseDTO> getByDate(LocalDate date) {
        return deliveryTaskRepo.findByDeliveryDate(date).stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public List<DeliveryTaskResponseDTO> getByPatient(String patientCode) {
        Patient patient = patientRepository.findByPatientCodeIgnoreCase(patientCode.trim())
                .orElseThrow(() -> new EntityNotFoundException("Patient not found with code: " + patientCode));

        return deliveryTaskRepo.findByPatientId(patient.getId()).stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public List<DeliveryTaskResponseDTO> getByStaff(String assignedStaffUsername) {
        StaffProfile staff = staffProfileRepo.findByUsernameIgnoreCase(assignedStaffUsername.trim())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Staff not found with username: " + assignedStaffUsername));

        return deliveryTaskRepo.findByAssignedStaffId(staff.getId()).stream().map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<DeliveryTaskResponseDTO> getByDateAndStatus(LocalDate date, DeliveryStatus status) {
        return deliveryTaskRepo.findByDeliveryDateAndStatus(date, status).stream().map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public DeliveryTaskResponseDTO confirm(Long id) {
        DeliveryTask t = deliveryTaskRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("DeliveryTask not found: " + id));

        t.setStatus(DeliveryStatus.CONFIRMED);
        t.setConfirmedAt(LocalDateTime.now());

        return toDTO(deliveryTaskRepo.save(t));
    }

    @Override
    public DeliveryTaskResponseDTO markDelivered(Long id) {
        DeliveryTask t = deliveryTaskRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("DeliveryTask not found: " + id));

        t.setStatus(DeliveryStatus.DELIVERED);
        t.setDeliveredAt(LocalDateTime.now());

        return toDTO(deliveryTaskRepo.save(t));
    }

    @Override
    public void delete(Long id) {
        if (!deliveryTaskRepo.existsById(id)) {
            throw new EntityNotFoundException("DeliveryTask not found: " + id);
        }
        deliveryTaskRepo.deleteById(id);
    }

    private void validate(DeliveryTaskRequestDTO dto) {
        if (dto.getPatientCode() == null || dto.getPatientCode().trim().isEmpty())
            throw new IllegalArgumentException("patientCode is required.");
        if (dto.getDeliveryDate() == null)
            throw new IllegalArgumentException("deliveryDate is required.");
        if (dto.getPlannedTime() == null)
            throw new IllegalArgumentException("plannedTime is required.");
    }

    private DeliveryTaskResponseDTO toDTO(DeliveryTask t) {
        DeliveryTaskResponseDTO dto = DeliveryTaskResponseDTO.builder()
                .id(t.getId())
                .deliveryDate(t.getDeliveryDate())
                .plannedTime(t.getPlannedTime())
                .status(t.getStatus() != null ? t.getStatus().name() : null)
                .confirmedAt(t.getConfirmedAt())
                .deliveredAt(t.getDeliveredAt())
                .notes(t.getNotes())
                .build();

        if (t.getPatientId() != null) {
            patientRepository.findById(t.getPatientId()).ifPresent(p -> {
                dto.setPatientCode(p.getPatientCode());
                dto.setPatientFullName(p.getFirstName() + " " + p.getLastName());
            });
        }

        if (t.getAssignedStaffId() != null) {
            staffProfileRepo.findById(t.getAssignedStaffId()).ifPresent(s -> {
                dto.setAssignedStaffUsername(s.getUsername());
                dto.setAssignedStaffFullName(s.getFullName());
            });
        }

        return dto;
    }
}