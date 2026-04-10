package com.alzheimer.patientservice.controller;

import com.alzheimer.patientservice.dto.RouteStopRequestDTO;
import com.alzheimer.patientservice.dto.RouteStopResponseDTO;
import com.alzheimer.patientservice.service.IRouteStopService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/route-stops")
@AllArgsConstructor
public class RouteStopController {

    private final IRouteStopService routeStopService;

    @PostMapping({"/{routeId}", "/route/{routeId}"})
    public RouteStopResponseDTO addStop(@PathVariable Long routeId,
                                        @Valid @RequestBody RouteStopRequestDTO dto) {
        return routeStopService.addStop(routeId, dto);
    }

    @GetMapping({"/{routeId}", "/route/{routeId}"})
    public List<RouteStopResponseDTO> getStops(@PathVariable Long routeId) {
        return routeStopService.getStops(routeId);
    }

    @PutMapping("/{id}/delivered")
    public RouteStopResponseDTO markDelivered(@PathVariable Long id) {
        return routeStopService.markDelivered(id);
    }

    @PutMapping("/{id}/missed")
    public RouteStopResponseDTO markMissed(@PathVariable Long id) {
        return routeStopService.markMissed(id);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        routeStopService.deleteStop(id);
    }
}