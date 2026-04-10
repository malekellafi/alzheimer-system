package com.alzheimer.patientservice.service.impl;

import com.alzheimer.patientservice.dto.RouteStopRequestDTO;
import com.alzheimer.patientservice.dto.RouteStopResponseDTO;
import com.alzheimer.patientservice.entity.Patient;
import com.alzheimer.patientservice.entity.Route;
import com.alzheimer.patientservice.entity.RouteStop;
import com.alzheimer.patientservice.entity.StopStatus;
import com.alzheimer.patientservice.repository.PatientRepository;
import com.alzheimer.patientservice.repository.RouteRepo;
import com.alzheimer.patientservice.repository.RouteStopRepo;
import com.alzheimer.patientservice.service.IRouteStopService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import javax.persistence.EntityNotFoundException;
import javax.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
@Transactional
public class RouteStopImpl implements IRouteStopService {

    private final RouteRepo routeRepo;
    private final RouteStopRepo routeStopRepo;
    private final PatientRepository patientRepo;

    @Override
    public RouteStopResponseDTO addStop(Long routeId, RouteStopRequestDTO dto) {
        validate(dto);

        Route route = routeRepo.findById(routeId)
                .orElseThrow(() -> new EntityNotFoundException("Route not found: " + routeId));

        Patient patient = patientRepo.findById(dto.getPatientId())
                .orElseThrow(() -> new EntityNotFoundException("Patient not found: " + dto.getPatientId()));

        RouteStop s = new RouteStop();
        s.setRoute(route);
        s.setPatient(patient);
        s.setStopOrder(dto.getStopOrder());
        s.setNotes(dto.getNotes());
        s.setStatus(StopStatus.PENDING);
        s.setDeliveredAt(null);

        // Copy GPS coordinates from the patient profile
        s.setLatitude(patient.getLatitude());
        s.setLongitude(patient.getLongitude());

        return toDTO(routeStopRepo.save(s));
    }

    @Override
    public List<RouteStopResponseDTO> getStops(Long routeId) {
        return routeStopRepo.findByRouteIdOrderByStopOrderAsc(routeId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public RouteStopResponseDTO markDelivered(Long stopId) {
        RouteStop s = routeStopRepo.findById(stopId)
                .orElseThrow(() -> new EntityNotFoundException("Stop not found: " + stopId));

        s.setStatus(StopStatus.DELIVERED);
        s.setDeliveredAt(LocalDateTime.now());

        return toDTO(routeStopRepo.save(s));
    }

    @Override
    public RouteStopResponseDTO markMissed(Long stopId) {
        RouteStop s = routeStopRepo.findById(stopId)
                .orElseThrow(() -> new EntityNotFoundException("Stop not found: " + stopId));

        // si tu as un statut MISSED, utilise-le. Sinon CANCELLED ok.
        s.setStatus(StopStatus.CANCELLED);
        s.setDeliveredAt(null);

        return toDTO(routeStopRepo.save(s));
    }

    @Override
    public void deleteStop(Long stopId) {
        if (!routeStopRepo.existsById(stopId)) {
            throw new EntityNotFoundException("Stop not found: " + stopId);
        }
        routeStopRepo.deleteById(stopId);
    }

    private void validate(RouteStopRequestDTO dto) {
        if (dto.getPatientId() == null) {
            throw new IllegalArgumentException("patientId is required");
        }
        if (dto.getStopOrder() == null) {
            throw new IllegalArgumentException("stopOrder is required");
        }
    }

    private RouteStopResponseDTO toDTO(RouteStop s) {
        // Always prefer the current patient profile coordinates.
        // This guarantees tracking follows the latest patient position updates.
        Double stopLat = s.getPatient() != null && s.getPatient().getLatitude() != null
                ? s.getPatient().getLatitude()
                : s.getLatitude();
        Double stopLng = s.getPatient() != null && s.getPatient().getLongitude() != null
                ? s.getPatient().getLongitude()
                : s.getLongitude();

        return RouteStopResponseDTO.builder()
                .id(s.getId())
                .routeId(s.getRoute() != null ? s.getRoute().getId() : null)
                .patientId(s.getPatient() != null ? s.getPatient().getId() : null)
                .patientCode(s.getPatient() != null ? s.getPatient().getPatientCode() : null)
                .patientFullName(
                        s.getPatient() != null
                                ? s.getPatient().getFirstName() + " " + s.getPatient().getLastName()
                                : null)
                .stopOrder(s.getStopOrder())
                .status(s.getStatus() != null ? s.getStatus().name() : null)
                .deliveredAt(s.getDeliveredAt())
                .notes(s.getNotes())
                .latitude(stopLat)
                .longitude(stopLng)
                .build();
    }
}