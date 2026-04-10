package com.alzheimer.patientservice.service.impl;

import com.alzheimer.patientservice.dto.RouteRequestDTO;
import com.alzheimer.patientservice.dto.RouteResponseDTO;
import com.alzheimer.patientservice.entity.MealSlot;
import com.alzheimer.patientservice.entity.Route;
import com.alzheimer.patientservice.entity.RouteStatus;
import com.alzheimer.patientservice.entity.StaffProfile;
import com.alzheimer.patientservice.repository.MealSlotRepo;
import com.alzheimer.patientservice.repository.RouteRepo;
import com.alzheimer.patientservice.repository.RouteStopRepo;
import com.alzheimer.patientservice.repository.StaffProfileRepo;
import com.alzheimer.patientservice.dto.RouteStopResponseDTO;
import com.alzheimer.patientservice.service.IRouteService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import javax.persistence.EntityNotFoundException;
import javax.transaction.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
@Transactional
public class RouteImpl implements IRouteService {
    private final RouteRepo routeRepo;
    private final MealSlotRepo mealSlotRepo;
    private final StaffProfileRepo staffRepo;
    private final RouteStopRepo routeStopRepo;

    @Override
    public RouteResponseDTO create(RouteRequestDTO dto) {
        validateCreate(dto);

        MealSlot slot = mealSlotRepo.findById(dto.getMealSlotId())
                .orElseThrow(() -> new EntityNotFoundException("MealSlot not found: " + dto.getMealSlotId()));

        StaffProfile staff = staffRepo.findById(dto.getStaffId())
                .orElseThrow(() -> new EntityNotFoundException("Staff not found: " + dto.getStaffId()));

        Route r = new Route();
        r.setRouteDate(dto.getRouteDate());
        r.setMealSlot(slot);
        r.setStaff(staff);
        r.setLabel(dto.getLabel());
        r.setStatus(RouteStatus.PLANNED);
        r.setActive(true);

        return toDTO(routeRepo.save(r));
    }

    @Override
    public RouteResponseDTO update(Long id, RouteRequestDTO dto) {
        Route r = routeRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Route not found: " + id));

        if (dto.getRouteDate() != null)
            r.setRouteDate(dto.getRouteDate());
        if (dto.getLabel() != null)
            r.setLabel(dto.getLabel());

        if (dto.getMealSlotId() != null) {
            MealSlot slot = mealSlotRepo.findById(dto.getMealSlotId())
                    .orElseThrow(() -> new EntityNotFoundException("MealSlot not found: " + dto.getMealSlotId()));
            r.setMealSlot(slot);
        }

        if (dto.getStaffId() != null) {
            StaffProfile staff = staffRepo.findById(dto.getStaffId())
                    .orElseThrow(() -> new EntityNotFoundException("Staff not found: " + dto.getStaffId()));
            r.setStaff(staff);
        }

        return toDTO(r);
    }

    @Override
    public RouteResponseDTO getById(Long id) {
        Route r = routeRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Route not found: " + id));
        return toDTO(r);
    }

    @Override
    public List<RouteResponseDTO> getAll() {
        return routeRepo.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public List<RouteResponseDTO> getByDate(LocalDate date) {
        return routeRepo.findByRouteDate(date).stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public List<RouteResponseDTO> getByStaff(Long staffId) {
        return routeRepo.findByStaffId(staffId).stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public List<RouteResponseDTO> getByDateAndStatus(LocalDate date, RouteStatus status) {
        return routeRepo.findByRouteDateAndStatus(date, status).stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public RouteResponseDTO changeStatus(Long id, RouteStatus status) {
        Route r = routeRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Route not found: " + id));

        r.setStatus(status);
        return toDTO(r);
    }

    @Override
    public void delete(Long id) {
        if (!routeRepo.existsById(id)) {
            throw new EntityNotFoundException("Route not found: " + id);
        }
        routeRepo.deleteById(id);
    }

    private void validateCreate(RouteRequestDTO dto) {
        if (dto.getRouteDate() == null)
            throw new IllegalArgumentException("routeDate is required");
        if (dto.getMealSlotId() == null)
            throw new IllegalArgumentException("mealSlotId is required");
        if (dto.getStaffId() == null)
            throw new IllegalArgumentException("staffId is required");
    }

    private RouteResponseDTO toDTO(Route r) {
        List<RouteStopResponseDTO> stops = routeStopRepo.findByRouteIdOrderByStopOrderAsc(r.getId())
                .stream()
                .map(this::mapStopToDTO)
                .collect(Collectors.toList());

        return RouteResponseDTO.builder()
                .id(r.getId())
                .routeDate(r.getRouteDate())
                .mealSlotId(r.getMealSlot() != null ? r.getMealSlot().getId() : null)
                .staffId(r.getStaff() != null ? r.getStaff().getId() : null)
                .status(r.getStatus() != null ? r.getStatus().name() : null)
                .active(r.getActive())
                .label(r.getLabel())
                .stops(stops)
                .build();
    }

    private RouteStopResponseDTO mapStopToDTO(com.alzheimer.patientservice.entity.RouteStop s) {
        // Always prefer the current patient profile coordinates.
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
