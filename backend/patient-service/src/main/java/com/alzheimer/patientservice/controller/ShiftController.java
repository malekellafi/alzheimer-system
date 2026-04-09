package com.alzheimer.patientservice.controller;

import com.alzheimer.patientservice.dto.ShiftRequestDTO;
import com.alzheimer.patientservice.dto.ShiftResponseDTO;
import com.alzheimer.patientservice.service.IShiftService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.DayOfWeek;
import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/api/shifts")
public class ShiftController {
    private final IShiftService shiftService;

    @PostMapping
    public ShiftResponseDTO create(@javax.validation.Valid @RequestBody ShiftRequestDTO dto) {
        return shiftService.create(dto);
    }

    @PutMapping("/{id}")
    public ShiftResponseDTO update(@PathVariable Long id, @javax.validation.Valid @RequestBody ShiftRequestDTO dto) {
        return shiftService.update(id, dto);
    }

    @GetMapping("/{id}")
    public ShiftResponseDTO getById(@PathVariable Long id) {
        return shiftService.getById(id);
    }

    @GetMapping
    public List<ShiftResponseDTO> getAll() {
        return shiftService.getAll();
    }

    // Example: /api/shifts/staff/1?activeOnly=true
    @GetMapping("/staff/{staffId}")
    public List<ShiftResponseDTO> getByStaff(@PathVariable Long staffId,
            @RequestParam(defaultValue = "true") boolean activeOnly) {
        return shiftService.getByStaff(staffId, activeOnly);
    }

    // Example: /api/shifts/day?day=MONDAY
    @GetMapping("/day")
    public List<ShiftResponseDTO> getByDay(@RequestParam DayOfWeek day) {
        return shiftService.getByDay(day);
    }

    @PutMapping("/{id}/deactivate")
    public ShiftResponseDTO deactivate(@PathVariable Long id) {
        return shiftService.deactivate(id);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        shiftService.delete(id);
    }

}
