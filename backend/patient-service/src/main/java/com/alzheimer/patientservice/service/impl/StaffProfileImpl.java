package com.alzheimer.patientservice.service.impl;

import com.alzheimer.patientservice.dto.StaffProfileRequestDTO;
import com.alzheimer.patientservice.dto.StaffProfileResponseDTO;
import com.alzheimer.patientservice.entity.StaffProfile;
import com.alzheimer.patientservice.repository.StaffProfileRepo;
import com.alzheimer.patientservice.service.IStaffProfileService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import javax.persistence.EntityNotFoundException;
import javax.transaction.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
@Transactional
public class StaffProfileImpl implements IStaffProfileService {
    private final StaffProfileRepo staffRepo;

    @Override
    public StaffProfileResponseDTO create(StaffProfileRequestDTO dto) {
        validate(dto);

        String username = dto.getUsername().trim();

        // Check if staff already exists
        if (staffRepo.findByUsernameIgnoreCase(username).isPresent()) {
            throw new IllegalArgumentException(
                    "A staff member with this username already exists: " + username);
        }

        StaffProfile s = new StaffProfile();
        s.setUsername(username);
        s.setFullName(dto.getFullName().trim());
        s.setPhone(dto.getPhone());
        s.setActive(dto.getActive() != null ? dto.getActive() : true);

        return toDTO(staffRepo.save(s));
    }

    @Override
    public StaffProfileResponseDTO update(Long id, StaffProfileRequestDTO dto) {
        validate(dto);

        StaffProfile s = staffRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Staff not found: " + id));

        s.setUsername(dto.getUsername().trim());
        s.setFullName(dto.getFullName().trim());
        s.setPhone(dto.getPhone());
        if (dto.getActive() != null)
            s.setActive(dto.getActive());

        return toDTO(staffRepo.save(s));
    }

    @Override
    public StaffProfileResponseDTO getById(Long id) {
        StaffProfile s = staffRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Staff not found: " + id));
        return toDTO(s);
    }

    @Override
    public List<StaffProfileResponseDTO> getAll() {
        return staffRepo.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public List<StaffProfileResponseDTO> getActive() {
        return staffRepo.findByActiveTrue().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public List<StaffProfileResponseDTO> searchByName(String q) {
        if (q == null || q.trim().isEmpty())
            return getAll();
        return staffRepo.findByFullNameContainingIgnoreCase(q.trim()).stream().map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public StaffProfileResponseDTO deactivate(Long id) {
        StaffProfile s = staffRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Staff not found: " + id));
        s.setActive(false);
        return toDTO(staffRepo.save(s));
    }

    @Override
    public void delete(Long id) {
        if (!staffRepo.existsById(id)) {
            throw new EntityNotFoundException("Staff not found: " + id);
        }
        staffRepo.deleteById(id);
    }

    private void validate(StaffProfileRequestDTO dto) {
        if (dto.getFullName() == null || dto.getFullName().trim().isEmpty())
            throw new IllegalArgumentException("fullName is required.");
        if (dto.getUsername() == null || dto.getUsername().trim().isEmpty())
            throw new IllegalArgumentException("username is required.");
    }

    private StaffProfileResponseDTO toDTO(StaffProfile s) {
        return StaffProfileResponseDTO.builder()
                .id(s.getId())
                .username(s.getUsername())
                .fullName(s.getFullName())
                .phone(s.getPhone())
                .active(s.getActive())
                .build();
    }
}