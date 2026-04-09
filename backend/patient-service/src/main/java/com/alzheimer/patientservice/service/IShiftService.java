package com.alzheimer.patientservice.service;

import com.alzheimer.patientservice.dto.ShiftRequestDTO;
import com.alzheimer.patientservice.dto.ShiftResponseDTO;

import java.time.DayOfWeek;
import java.util.List;

public interface IShiftService {
    ShiftResponseDTO create(ShiftRequestDTO dto);

    ShiftResponseDTO update(Long id, ShiftRequestDTO dto);

    ShiftResponseDTO getById(Long id);

    List<ShiftResponseDTO> getAll();

    List<ShiftResponseDTO> getByStaff(Long staffId, boolean activeOnly);

    List<ShiftResponseDTO> getByDay(DayOfWeek day);

    ShiftResponseDTO deactivate(Long id); // soft
    void delete(Long id);
}
