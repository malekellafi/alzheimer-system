package com.alzheimer.patientservice.service;

import com.alzheimer.patientservice.dto.LocationResponseDTO;
import com.alzheimer.patientservice.dto.LocationUpdateDTO;

import java.util.List;
import java.util.Optional;

public interface ILocationService {

    LocationResponseDTO saveLocation(LocationUpdateDTO dto);

    Optional<LocationResponseDTO> getLatestByRoute(Long routeId);

    List<LocationResponseDTO> getTrailByRoute(Long routeId);
}
