package com.alzheimer.patientservice.controller;

import com.alzheimer.patientservice.dto.MealSlotRequestDTO;
import com.alzheimer.patientservice.dto.MealSlotResponseDTO;
import com.alzheimer.patientservice.entity.MealType;
import com.alzheimer.patientservice.service.IMealSlotService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/meal-slots")
@AllArgsConstructor
public class MealSlotController {
    private final IMealSlotService mealSlotService;

    // ✅ CREATE
    @PostMapping
    public MealSlotResponseDTO create(@javax.validation.Valid @RequestBody MealSlotRequestDTO dto) {
        return mealSlotService.create(dto);
    }

    @PutMapping("/{id}")
    public MealSlotResponseDTO update(@PathVariable Long id,
            @javax.validation.Valid @RequestBody MealSlotRequestDTO dto) {
        return mealSlotService.update(id, dto);
    }

    @GetMapping("/{id}")
    public MealSlotResponseDTO getById(@PathVariable Long id) {
        return mealSlotService.getById(id);
    }

    @GetMapping
    public List<MealSlotResponseDTO> getAll() {
        return mealSlotService.getAll();
    }

    @GetMapping("/type")
    public List<MealSlotResponseDTO> getByMealType(@RequestParam MealType mealType) {
        return mealSlotService.getByMealType(mealType);
    }

    // ✅ DELETE
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        mealSlotService.delete(id);
    }
}
