package com.alzheimer.patientservice.service;

import com.alzheimer.patientservice.dto.RouteStopRequestDTO;
import com.alzheimer.patientservice.dto.RouteStopResponseDTO;

import java.util.List;

public interface IRouteStopService {
    RouteStopResponseDTO addStop(Long routeId, RouteStopRequestDTO dto);
    List<RouteStopResponseDTO> getStops(Long routeId);
    void deleteStop(Long stopId);

    RouteStopResponseDTO markDelivered(Long stopId);
    RouteStopResponseDTO markMissed(Long stopId);

}
