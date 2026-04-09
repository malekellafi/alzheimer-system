package com.alzheimer.patientservice.service;

import com.alzheimer.patientservice.dto.RouteRequestDTO;
import com.alzheimer.patientservice.dto.RouteResponseDTO;
import com.alzheimer.patientservice.entity.RouteStatus;

import java.time.LocalDate;
import java.util.List;

public interface IRouteService {
    RouteResponseDTO create(RouteRequestDTO dto);
    RouteResponseDTO update(Long id, RouteRequestDTO dto);
    RouteResponseDTO getById(Long id);
    List<RouteResponseDTO> getAll();
    List<RouteResponseDTO> getByDate(LocalDate date);
    List<RouteResponseDTO> getByStaff(Long staffId);
    List<RouteResponseDTO> getByDateAndStatus(LocalDate date, RouteStatus status);
    RouteResponseDTO changeStatus(Long id, RouteStatus status);
    void delete(Long id);
}
