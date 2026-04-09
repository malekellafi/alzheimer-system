package com.alzheimer.patientservice.service.impl;

import com.alzheimer.patientservice.dto.ShiftRequestDTO;
import com.alzheimer.patientservice.dto.ShiftResponseDTO;
import com.alzheimer.patientservice.entity.Shift;
import com.alzheimer.patientservice.entity.StaffProfile;
import com.alzheimer.patientservice.repository.ShiftRepo;
import com.alzheimer.patientservice.repository.StaffProfileRepo;
import com.alzheimer.patientservice.service.IShiftService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import javax.persistence.EntityNotFoundException;
import javax.transaction.Transactional;
import java.time.DayOfWeek;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
@Transactional
public class ShiftImpl implements IShiftService {
    private final ShiftRepo shiftRepo;
    private final StaffProfileRepo staffRepo;

    @Override
    public ShiftResponseDTO create(ShiftRequestDTO dto) {
        validate(dto);

        StaffProfile staff = staffRepo.findById(dto.getStaffId())
                .orElseThrow(() -> new EntityNotFoundException("Staff not found: " + dto.getStaffId()));

        Shift s = new Shift();
        s.setStaff(staff);
        s.setDayOfWeek(dto.getDayOfWeek());
        s.setStartTime(dto.getStartTime());
        s.setEndTime(dto.getEndTime());
        s.setActive(dto.getActive() != null ? dto.getActive() : true);

        return toDTO(shiftRepo.save(s));
    }

    @Override
    public ShiftResponseDTO update(Long id, ShiftRequestDTO dto) {
        validate(dto);

        Shift s = shiftRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Shift not found: " + id));

        StaffProfile staff = staffRepo.findById(dto.getStaffId())
                .orElseThrow(() -> new EntityNotFoundException("Staff not found: " + dto.getStaffId()));

        s.setStaff(staff);
        s.setDayOfWeek(dto.getDayOfWeek());
        s.setStartTime(dto.getStartTime());
        s.setEndTime(dto.getEndTime());
        if (dto.getActive() != null)
            s.setActive(dto.getActive());

        return toDTO(s);
    }

    @Override
    public ShiftResponseDTO getById(Long id) {
        Shift s = shiftRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Shift not found: " + id));
        return toDTO(s);
    }

    @Override
    public List<ShiftResponseDTO> getAll() {
        return shiftRepo.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public List<ShiftResponseDTO> getByStaff(Long staffId, boolean activeOnly) {
        List<Shift> list = activeOnly
                ? shiftRepo.findByStaffIdAndActiveTrue(staffId)
                : shiftRepo.findByStaffId(staffId);
        return list.stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public List<ShiftResponseDTO> getByDay(DayOfWeek day) {
        return shiftRepo.findByDayOfWeek(day).stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public ShiftResponseDTO deactivate(Long id) {
        Shift s = shiftRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Shift not found: " + id));
        s.setActive(false);
        return toDTO(s);
    }

    @Override
    public void delete(Long id) {
        if (!shiftRepo.existsById(id)) {
            throw new EntityNotFoundException("Shift not found: " + id);
        }
        shiftRepo.deleteById(id);
    }

    private void validate(ShiftRequestDTO dto) {
        if (dto.getStaffId() == null)
            throw new IllegalArgumentException("staffId is required.");
        if (dto.getDayOfWeek() == null)
            throw new IllegalArgumentException("dayOfWeek is required.");
        if (dto.getStartTime() == null)
            throw new IllegalArgumentException("startTime is required.");
        if (dto.getEndTime() == null)
            throw new IllegalArgumentException("endTime is required.");
    }

    private ShiftResponseDTO toDTO(Shift s) {
        return ShiftResponseDTO.builder()
                .id(s.getId())
                .staffId(s.getStaff() != null ? s.getStaff().getId() : null)
                .dayOfWeek(s.getDayOfWeek())
                .startTime(s.getStartTime())
                .endTime(s.getEndTime())
                .active(s.getActive())
                .build();
    }
}
