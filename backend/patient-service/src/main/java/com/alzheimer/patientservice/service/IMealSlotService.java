package com.alzheimer.patientservice.service;

import com.alzheimer.patientservice.dto.MealSlotRequestDTO;
import com.alzheimer.patientservice.dto.MealSlotResponseDTO;
import com.alzheimer.patientservice.entity.MealType;

import java.util.List;

public interface IMealSlotService {
    MealSlotResponseDTO create(MealSlotRequestDTO dto);

    MealSlotResponseDTO update(Long id, MealSlotRequestDTO dto);

    MealSlotResponseDTO getById(Long id);

    List<MealSlotResponseDTO> getAll();

    List<MealSlotResponseDTO> getByMealType(MealType mealType);

    void delete(Long id);
}
