package com.alzheimer.patientservice.service.impl;

import com.alzheimer.patientservice.dto.MealSlotRequestDTO;
import com.alzheimer.patientservice.dto.MealSlotResponseDTO;
import com.alzheimer.patientservice.entity.MealSlot;
import com.alzheimer.patientservice.entity.MealType;
import com.alzheimer.patientservice.repository.MealSlotRepo;
import com.alzheimer.patientservice.service.IMealSlotService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import javax.persistence.EntityNotFoundException;
import javax.transaction.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
@Transactional
public class MealSlotImpl implements IMealSlotService {
    private final MealSlotRepo mealSlotRepo;

    @Override
    public MealSlotResponseDTO create(MealSlotRequestDTO dto) {
        validate(dto);

        if (mealSlotRepo.existsByMealTypeAndTime(dto.getMealType(), dto.getTime())) {
            throw new IllegalStateException("MealSlot already exists for this type and time.");
        }

        MealSlot m = new MealSlot();
        m.setTime(dto.getTime());
        m.setMealType(dto.getMealType());

        return toDTO(mealSlotRepo.save(m));
    }

    @Override
    public MealSlotResponseDTO update(Long id, MealSlotRequestDTO dto) {
        validate(dto);

        MealSlot m = mealSlotRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("MealSlot not found: " + id));

        // (option) éviter doublon si tu changes time/type
        if (mealSlotRepo.existsByMealTypeAndTime(dto.getMealType(), dto.getTime())
                && !(m.getMealType() == dto.getMealType() && m.getTime().equals(dto.getTime()))) {
            throw new IllegalStateException("Another MealSlot already has this type and time.");
        }

        m.setTime(dto.getTime());
        m.setMealType(dto.getMealType());

        return toDTO(m);
    }

    @Override
    public MealSlotResponseDTO getById(Long id) {
        MealSlot m = mealSlotRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("MealSlot not found: " + id));
        return toDTO(m);
    }

    @Override
    public List<MealSlotResponseDTO> getAll() {
        return mealSlotRepo.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public List<MealSlotResponseDTO> getByMealType(MealType mealType) {
        return mealSlotRepo.findByMealType(mealType).stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public void delete(Long id) {
        if (!mealSlotRepo.existsById(id)) {
            throw new EntityNotFoundException("MealSlot not found: " + id);
        }
        mealSlotRepo.deleteById(id);
    }

    private void validate(MealSlotRequestDTO dto) {
        if (dto.getMealType() == null)
            throw new IllegalArgumentException("mealType is required.");
        if (dto.getTime() == null)
            throw new IllegalArgumentException("time is required.");
    }

    private MealSlotResponseDTO toDTO(MealSlot m) {
        return MealSlotResponseDTO.builder()
                .id(m.getId())
                .time(m.getTime())
                .mealType(m.getMealType())
                .enabled(m.getEnabled())
                .build();
    }
}
