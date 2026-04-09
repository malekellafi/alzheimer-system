package com.alzheimer.patientservice.controller;

import com.alzheimer.patientservice.dto.RouteRequestDTO;
import com.alzheimer.patientservice.dto.RouteResponseDTO;
import com.alzheimer.patientservice.entity.RouteStatus;
import com.alzheimer.patientservice.service.IRouteService;
import lombok.AllArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/routes")
@AllArgsConstructor
public class RouteController {
    private final IRouteService routeService;

    // ✅ CREATE
    @PostMapping
    public RouteResponseDTO create(@javax.validation.Valid @RequestBody RouteRequestDTO dto) {
        return routeService.create(dto);
    }

    @PutMapping("/{id}")
    public RouteResponseDTO update(@PathVariable Long id, @javax.validation.Valid @RequestBody RouteRequestDTO dto) {
        return routeService.update(id, dto);
    }

    // ✅ READ ONE
    @GetMapping("/{id}")
    public RouteResponseDTO getById(@PathVariable Long id) {
        return routeService.getById(id);
    }

    // ✅ READ ALL
    @GetMapping
    public List<RouteResponseDTO> getAll() {
        return routeService.getAll();
    }

    @GetMapping("/date")
    public List<RouteResponseDTO> getByDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return routeService.getByDate(date);
    }

    // ✅ FILTER BY STAFF
    @GetMapping("/staff/{staffId}")
    public List<RouteResponseDTO> getByStaff(@PathVariable Long staffId) {
        return routeService.getByStaff(staffId);
    }

    // ✅ FILTER BY DATE + STATUS
    // Example: /api/routes/status?date=2026-02-18&status=PLANNED
    @GetMapping("/status")
    public List<RouteResponseDTO> getByDateAndStatus(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam RouteStatus status) {
        return routeService.getByDateAndStatus(date, status);
    }

    // ✅ CHANGE STATUS
    // Example: PUT /api/routes/5/status?status=IN_PROGRESS
    @PutMapping("/{id}/status")
    public RouteResponseDTO changeStatus(@PathVariable Long id, @RequestParam RouteStatus status) {
        return routeService.changeStatus(id, status);
    }

    // ✅ DELETE
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        routeService.delete(id);
    }
}
