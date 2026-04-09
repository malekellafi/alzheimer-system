package com.alzheimer.patientservice.controller;

import com.alzheimer.patientservice.dto.LocationResponseDTO;
import com.alzheimer.patientservice.dto.LocationUpdateDTO;
import com.alzheimer.patientservice.service.ILocationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/locations")
@RequiredArgsConstructor
public class LocationController {

    private final ILocationService locationService;


    @PostMapping
    public ResponseEntity<LocationResponseDTO> pushLocation(@Valid @RequestBody LocationUpdateDTO dto) {
        return ResponseEntity.ok(locationService.saveLocation(dto));
    }


    @GetMapping("/route/{routeId}/latest")
    public ResponseEntity<LocationResponseDTO> getLatest(@PathVariable Long routeId) {
        return locationService.getLatestByRoute(routeId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }


    @GetMapping("/route/{routeId}/trail")
    public ResponseEntity<List<LocationResponseDTO>> getTrail(@PathVariable Long routeId) {
        return ResponseEntity.ok(locationService.getTrailByRoute(routeId));
    }
}
