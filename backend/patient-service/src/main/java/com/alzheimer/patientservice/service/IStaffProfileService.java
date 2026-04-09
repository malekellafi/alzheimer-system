package com.alzheimer.patientservice.service;

import com.alzheimer.patientservice.dto.StaffProfileRequestDTO;
import com.alzheimer.patientservice.dto.StaffProfileResponseDTO;

import java.util.List;

public interface IStaffProfileService {
    StaffProfileResponseDTO create(StaffProfileRequestDTO dto);

    StaffProfileResponseDTO update(Long id, StaffProfileRequestDTO dto);

    StaffProfileResponseDTO getById(Long id);

    List<StaffProfileResponseDTO> getAll();

    List<StaffProfileResponseDTO> getActive();

    List<StaffProfileResponseDTO> searchByName(String q);

    StaffProfileResponseDTO deactivate(Long id);

    void delete(Long id);
}
