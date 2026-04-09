package com.alzheimer.patientservice.service;

import com.alzheimer.patientservice.dto.AssignmentRequestDTO;
import com.alzheimer.patientservice.dto.AssignmentResponseDTO;

import java.util.List;

public interface IAssignmentService {
    AssignmentResponseDTO create(AssignmentRequestDTO dto);

    AssignmentResponseDTO update(Long id, AssignmentRequestDTO dto);

    AssignmentResponseDTO getById(Long id);

    List<AssignmentResponseDTO> getAll();

    List<AssignmentResponseDTO> getByStaff(String username, boolean activeOnly);

    List<AssignmentResponseDTO> getByPatient(String patientCode, boolean activeOnly);

    AssignmentResponseDTO deactivate(Long id); // soft delete

    void delete(Long id);
}
