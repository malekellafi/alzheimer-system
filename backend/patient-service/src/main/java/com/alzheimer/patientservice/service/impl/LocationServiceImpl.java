package com.alzheimer.patientservice.service.impl;

import com.alzheimer.patientservice.dto.LocationResponseDTO;
import com.alzheimer.patientservice.dto.LocationUpdateDTO;
import com.alzheimer.patientservice.entity.LocationUpdate;
import com.alzheimer.patientservice.repository.LocationUpdateRepository;
import com.alzheimer.patientservice.service.ILocationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LocationServiceImpl implements ILocationService {

    private final LocationUpdateRepository locationRepo;

    @Override
    public LocationResponseDTO saveLocation(LocationUpdateDTO dto) {
        LocationUpdate entity = LocationUpdate.builder()
                .staffId(dto.getStaffId())
                .routeId(dto.getRouteId())
                .latitude(dto.getLatitude())
                .longitude(dto.getLongitude())
                .timestamp(LocalDateTime.now())
                .build();
        return toDTO(locationRepo.save(entity));
    }

    @Override
    public Optional<LocationResponseDTO> getLatestByRoute(Long routeId) {
        return locationRepo.findTopByRouteIdOrderByTimestampDesc(routeId)
                .map(this::toDTO);
    }

    @Override
    public List<LocationResponseDTO> getTrailByRoute(Long routeId) {
        return locationRepo.findByRouteIdOrderByTimestampAsc(routeId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    private LocationResponseDTO toDTO(LocationUpdate e) {
        return LocationResponseDTO.builder()
                .id(e.getId())
                .staffId(e.getStaffId())
                .routeId(e.getRouteId())
                .latitude(e.getLatitude())
                .longitude(e.getLongitude())
                .timestamp(e.getTimestamp())
                .build();
    }
}
