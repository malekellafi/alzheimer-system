package com.alzheimer.patientservice.controller;

import com.alzheimer.patientservice.dto.AssignmentRequestDTO;
import com.alzheimer.patientservice.dto.AssignmentResponseDTO;
import com.alzheimer.patientservice.service.IAssignmentService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assignments")
@AllArgsConstructor
public class AssignmentController {
    private final IAssignmentService assignmentService;

    @PostMapping
    public AssignmentResponseDTO create(@javax.validation.Valid @RequestBody AssignmentRequestDTO dto) {
        return assignmentService.create(dto);
    }

    @PutMapping("/{id}")
    public AssignmentResponseDTO update(@PathVariable Long id,
            @javax.validation.Valid @RequestBody AssignmentRequestDTO dto) {
        return assignmentService.update(id, dto);
    }

    @GetMapping("/{id}")
    public AssignmentResponseDTO getById(@PathVariable Long id) {
        return assignmentService.getById(id);
    }

    @GetMapping
    public List<AssignmentResponseDTO> getAll() {
        return assignmentService.getAll();
    }

    @GetMapping("/staff/{username}")
    public List<AssignmentResponseDTO> getByStaff(@PathVariable String username,
            @RequestParam(defaultValue = "true") boolean activeOnly) {
        return assignmentService.getByStaff(username, activeOnly);
    }

    @GetMapping("/patient/{patientCode}")
    public List<AssignmentResponseDTO> getByPatient(@PathVariable String patientCode,
            @RequestParam(defaultValue = "true") boolean activeOnly) {
        return assignmentService.getByPatient(patientCode, activeOnly);
    }

    @PutMapping("/{id}/deactivate")
    public AssignmentResponseDTO deactivate(@PathVariable Long id) {
        return assignmentService.deactivate(id);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        assignmentService.delete(id);
    }
}
