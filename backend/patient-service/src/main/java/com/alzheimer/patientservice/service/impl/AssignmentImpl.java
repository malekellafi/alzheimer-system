package com.alzheimer.patientservice.service.impl;

import com.alzheimer.patientservice.dto.AssignmentRequestDTO;
import com.alzheimer.patientservice.dto.AssignmentResponseDTO;
import com.alzheimer.patientservice.entity.Assignment;
import com.alzheimer.patientservice.entity.Patient;
import com.alzheimer.patientservice.entity.StaffProfile;
import com.alzheimer.patientservice.repository.AssignmentRepo;
import com.alzheimer.patientservice.repository.PatientRepository;
import com.alzheimer.patientservice.repository.StaffProfileRepo;
import com.alzheimer.patientservice.service.IAssignmentService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import javax.persistence.EntityNotFoundException;
import javax.transaction.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
@Transactional
public class AssignmentImpl implements IAssignmentService {
    private final AssignmentRepo asssignemntRepo;
    private final StaffProfileRepo staffProfileRepository;
    private final PatientRepository patientRepository;

    @Override
    public AssignmentResponseDTO create(AssignmentRequestDTO dto) {
        validate(dto);

        StaffProfile staff = staffProfileRepository.findByUsernameIgnoreCase(dto.getUsername().trim())
                .orElseThrow(
                        () -> new EntityNotFoundException("Staff not found with username: " + dto.getUsername()));

        Patient patient = patientRepository.findByPatientCodeIgnoreCase(dto.getPatientCode().trim())
                .orElseThrow(
                        () -> new EntityNotFoundException("Patient not found with code: " + dto.getPatientCode()));

        if (asssignemntRepo.existsByStaff_IdAndPatient_IdAndActiveTrue(staff.getId(), patient.getId())) {
            throw new IllegalArgumentException("An active assignment already exists for this staff and patient.");
        }

        Assignment a = new Assignment();
        a.setStaff(staff);
        a.setPatient(patient);
        a.setStartDate(dto.getStartDate());
        a.setEndDate(dto.getEndDate());
        a.setActive(true);

        return toDTO(asssignemntRepo.save(a));
    }

    @Override
    public AssignmentResponseDTO update(Long id, AssignmentRequestDTO dto) {
        validate(dto);

        Assignment a = asssignemntRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Assignment not found: " + id));

        StaffProfile staff = staffProfileRepository.findByUsernameIgnoreCase(dto.getUsername().trim())
                .orElseThrow(
                        () -> new EntityNotFoundException("Staff not found with username: " + dto.getUsername()));

        Patient patient = patientRepository.findByPatientCodeIgnoreCase(dto.getPatientCode().trim())
                .orElseThrow(
                        () -> new EntityNotFoundException("Patient not found with code: " + dto.getPatientCode()));

        a.setStaff(staff);
        a.setPatient(patient);
        a.setStartDate(dto.getStartDate());
        a.setEndDate(dto.getEndDate());

        return toDTO(a);
    }

    @Override
    public AssignmentResponseDTO getById(Long id) {
        Assignment a = asssignemntRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Assignment not found: " + id));
        return toDTO(a);
    }

    @Override
    public List<AssignmentResponseDTO> getAll() {
        return asssignemntRepo.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public List<AssignmentResponseDTO> getByStaff(String username, boolean activeOnly) {
        StaffProfile staff = staffProfileRepository.findByUsernameIgnoreCase(username.trim())
                .orElseThrow(() -> new EntityNotFoundException("Staff not found with username: " + username));
        List<Assignment> list = activeOnly
                ? asssignemntRepo.findByStaff_IdAndActiveTrue(staff.getId())
                : asssignemntRepo.findByStaff_Id(staff.getId());
        return list.stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public List<AssignmentResponseDTO> getByPatient(String patientCode, boolean activeOnly) {
        Patient patient = patientRepository.findByPatientCodeIgnoreCase(patientCode.trim())
                .orElseThrow(() -> new EntityNotFoundException("Patient not found with code: " + patientCode));
        List<Assignment> list = activeOnly
                ? asssignemntRepo.findByPatient_IdAndActiveTrue(patient.getId())
                : asssignemntRepo.findByPatient_Id(patient.getId());
        return list.stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public AssignmentResponseDTO deactivate(Long id) {
        Assignment a = asssignemntRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Assignment not found: " + id));
        a.setActive(false);
        return toDTO(a);
    }

    @Override
    public void delete(Long id) {
        if (!asssignemntRepo.existsById(id)) {
            throw new EntityNotFoundException("Assignment not found: " + id);
        }
        asssignemntRepo.deleteById(id);
    }

    private void validate(AssignmentRequestDTO dto) {
        if (dto.getUsername() == null || dto.getUsername().trim().isEmpty())
            throw new IllegalArgumentException("username is required.");
        if (dto.getPatientCode() == null || dto.getPatientCode().trim().isEmpty())
            throw new IllegalArgumentException("patientCode is required.");
        if (dto.getStartDate() == null)
            throw new IllegalArgumentException("startDate is required.");
    }

    private AssignmentResponseDTO toDTO(Assignment a) {
        AssignmentResponseDTO dto = AssignmentResponseDTO.builder()
                .id(a.getId())
                .startDate(a.getStartDate())
                .endDate(a.getEndDate())
                .active(a.getActive())
                .build();

        if (a.getStaff() != null) {
            dto.setUsername(a.getStaff().getUsername());
            dto.setStaffFullName(a.getStaff().getFullName());
        }

        if (a.getPatient() != null) {
            dto.setPatientCode(a.getPatient().getPatientCode());
            dto.setPatientFullName(a.getPatient().getFirstName() + " " + a.getPatient().getLastName());
        }

        return dto;
    }
}
