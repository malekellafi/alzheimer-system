package com.alzheimer.patientservice.controller;

import com.alzheimer.patientservice.dto.StaffProfileRequestDTO;
import com.alzheimer.patientservice.dto.StaffProfileResponseDTO;
import com.alzheimer.patientservice.service.IStaffProfileService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/staff-profiles")
@AllArgsConstructor
public class StaffProfileController {
    private final IStaffProfileService staffService;

    // ✅ CREATE
    @PostMapping("/addstaff")
    public StaffProfileResponseDTO create(@javax.validation.Valid @RequestBody StaffProfileRequestDTO dto) {
        return staffService.create(dto);
    }

    // ✅ UPDATE
    @PutMapping("/{id}")
    public StaffProfileResponseDTO update(@PathVariable Long id,
            @javax.validation.Valid @RequestBody StaffProfileRequestDTO dto) {
        return staffService.update(id, dto);
    }

    // ✅ READ ONE
    @GetMapping("/{id}")
    public StaffProfileResponseDTO getById(@PathVariable Long id) {
        return staffService.getById(id);
    }

    // ✅ READ ALL
    @GetMapping("/AllSttaf")
    public List<StaffProfileResponseDTO> getAll() {
        return staffService.getAll();
    }

    // ✅ READ ACTIVE ONLY
    // GET /api/staff/active
    @GetMapping("/active")
    public List<StaffProfileResponseDTO> getActive() {
        return staffService.getActive();
    }

    // ✅ SEARCH BY NAME
    // GET /api/staff/search?q=ahmed
    @GetMapping("/search")
    public List<StaffProfileResponseDTO> search(@RequestParam String q) {
        return staffService.searchByName(q);
    }

    // ✅ SOFT DELETE
    // PUT /api/staff/5/deactivate
    @PutMapping("/{id}/deactivate")
    public StaffProfileResponseDTO deactivate(@PathVariable Long id) {
        return staffService.deactivate(id);
    }

    // ✅ HARD DELETE
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        staffService.delete(id);
    }
}
