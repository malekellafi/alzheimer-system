package com.alzheimer.patientservice.service;

import com.alzheimer.patientservice.dto.ShiftRequestDTO;
import com.alzheimer.patientservice.dto.ShiftResponseDTO;
import com.alzheimer.patientservice.entity.Shift;
import com.alzheimer.patientservice.entity.StaffProfile;
import com.alzheimer.patientservice.repository.ShiftRepo;
import com.alzheimer.patientservice.repository.StaffProfileRepo;
import com.alzheimer.patientservice.service.impl.ShiftImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.persistence.EntityNotFoundException;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShiftImplTest {

    @Mock
    private ShiftRepo shiftRepo;

    @Mock
    private StaffProfileRepo staffRepo;

    @InjectMocks
    private ShiftImpl shiftService;

    private Shift testShift;
    private StaffProfile testStaff;
    private ShiftRequestDTO testRequestDTO;

    @BeforeEach
    void setUp() {
        // Setup test staff
        testStaff = new StaffProfile();
        testStaff.setId(1L);
        testStaff.setUsername("staff001");
        testStaff.setFullName("Jane Smith");

        // Setup test shift
        testShift = new Shift();
        testShift.setId(1L);
        testShift.setStaff(testStaff);
        testShift.setDayOfWeek(DayOfWeek.MONDAY);
        testShift.setStartTime(LocalTime.of(9, 0));
        testShift.setEndTime(LocalTime.of(17, 0));
        testShift.setActive(true);

        // Setup test request DTO
        testRequestDTO = new ShiftRequestDTO();
        testRequestDTO.setStaffId(1L);
        testRequestDTO.setDayOfWeek(DayOfWeek.MONDAY);
        testRequestDTO.setStartTime(LocalTime.of(9, 0));
        testRequestDTO.setEndTime(LocalTime.of(17, 0));
        testRequestDTO.setActive(true);
    }

    // ========== CREATE TESTS ==========

    @Test
    void testCreate_Success() {
        when(staffRepo.findById(1L)).thenReturn(Optional.of(testStaff));
        when(shiftRepo.save(any(Shift.class))).thenReturn(testShift);

        ShiftResponseDTO result = shiftService.create(testRequestDTO);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(DayOfWeek.MONDAY, result.getDayOfWeek());
        assertTrue(result.getActive());
        verify(shiftRepo, times(1)).save(any(Shift.class));
    }

    @Test
    void testCreate_WithoutActiveFlag_DefaultsToTrue() {
        testRequestDTO.setActive(null);
        
        when(staffRepo.findById(1L)).thenReturn(Optional.of(testStaff));
        when(shiftRepo.save(any(Shift.class))).thenReturn(testShift);

        ShiftResponseDTO result = shiftService.create(testRequestDTO);

        assertNotNull(result);
        verify(shiftRepo, times(1)).save(argThat(shift -> shift.getActive() == true));
    }

    @Test
    void testCreate_StaffNotFound_ThrowsException() {
        when(staffRepo.findById(1L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> shiftService.create(testRequestDTO));
        verify(shiftRepo, never()).save(any());
    }

    @Test
    void testCreate_NullStaffId_ThrowsException() {
        testRequestDTO.setStaffId(null);

        assertThrows(IllegalArgumentException.class, () -> shiftService.create(testRequestDTO));
        verify(shiftRepo, never()).save(any());
    }

    @Test
    void testCreate_NullDayOfWeek_ThrowsException() {
        testRequestDTO.setDayOfWeek(null);

        assertThrows(IllegalArgumentException.class, () -> shiftService.create(testRequestDTO));
        verify(shiftRepo, never()).save(any());
    }

    @Test
    void testCreate_NullStartTime_ThrowsException() {
        testRequestDTO.setStartTime(null);

        assertThrows(IllegalArgumentException.class, () -> shiftService.create(testRequestDTO));
        verify(shiftRepo, never()).save(any());
    }

    @Test
    void testCreate_NullEndTime_ThrowsException() {
        testRequestDTO.setEndTime(null);

        assertThrows(IllegalArgumentException.class, () -> shiftService.create(testRequestDTO));
        verify(shiftRepo, never()).save(any());
    }

    // ========== UPDATE TESTS ==========

    @Test
    void testUpdate_Success() {
        testRequestDTO.setDayOfWeek(DayOfWeek.TUESDAY);
        testRequestDTO.setStartTime(LocalTime.of(10, 0));
        
        when(shiftRepo.findById(1L)).thenReturn(Optional.of(testShift));
        when(staffRepo.findById(1L)).thenReturn(Optional.of(testStaff));

        ShiftResponseDTO result = shiftService.update(1L, testRequestDTO);

        assertNotNull(result);
        verify(shiftRepo, times(1)).findById(1L);
    }

    @Test
    void testUpdate_ChangeStaff_Success() {
        StaffProfile newStaff = new StaffProfile();
        newStaff.setId(2L);
        newStaff.setUsername("staff002");
        
        testRequestDTO.setStaffId(2L);
        
        when(shiftRepo.findById(1L)).thenReturn(Optional.of(testShift));
        when(staffRepo.findById(2L)).thenReturn(Optional.of(newStaff));

        ShiftResponseDTO result = shiftService.update(1L, testRequestDTO);

        assertNotNull(result);
    }

    @Test
    void testUpdate_ShiftNotFound_ThrowsException() {
        when(shiftRepo.findById(1L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> shiftService.update(1L, testRequestDTO));
    }

    @Test
    void testUpdate_NewStaffNotFound_ThrowsException() {
        testRequestDTO.setStaffId(999L);
        
        when(shiftRepo.findById(1L)).thenReturn(Optional.of(testShift));
        when(staffRepo.findById(999L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> shiftService.update(1L, testRequestDTO));
    }

    // ========== GET BY ID TESTS ==========

    @Test
    void testGetById_Success() {
        when(shiftRepo.findById(1L)).thenReturn(Optional.of(testShift));

        ShiftResponseDTO result = shiftService.getById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(DayOfWeek.MONDAY, result.getDayOfWeek());
    }

    @Test
    void testGetById_NotFound_ThrowsException() {
        when(shiftRepo.findById(1L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> shiftService.getById(1L));
    }

    // ========== GET ALL TESTS ==========

    @Test
    void testGetAll_Success() {
        Shift shift2 = new Shift();
        shift2.setId(2L);
        shift2.setStaff(testStaff);
        shift2.setDayOfWeek(DayOfWeek.TUESDAY);
        shift2.setStartTime(LocalTime.of(9, 0));
        shift2.setEndTime(LocalTime.of(17, 0));
        shift2.setActive(true);

        when(shiftRepo.findAll()).thenReturn(Arrays.asList(testShift, shift2));

        List<ShiftResponseDTO> result = shiftService.getAll();

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    void testGetAll_EmptyList() {
        when(shiftRepo.findAll()).thenReturn(Arrays.asList());

        List<ShiftResponseDTO> result = shiftService.getAll();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ========== GET BY STAFF TESTS ==========

    @Test
    void testGetByStaff_ActiveOnly_Success() {
        when(shiftRepo.findByStaffIdAndActiveTrue(1L)).thenReturn(Arrays.asList(testShift));

        List<ShiftResponseDTO> result = shiftService.getByStaff(1L, true);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(shiftRepo).findByStaffIdAndActiveTrue(1L);
        verify(shiftRepo, never()).findByStaffId(anyLong());
    }

    @Test
    void testGetByStaff_AllShifts_Success() {
        Shift inactiveShift = new Shift();
        inactiveShift.setId(2L);
        inactiveShift.setStaff(testStaff);
        inactiveShift.setDayOfWeek(DayOfWeek.WEDNESDAY);
        inactiveShift.setStartTime(LocalTime.of(9, 0));
        inactiveShift.setEndTime(LocalTime.of(17, 0));
        inactiveShift.setActive(false);

        when(shiftRepo.findByStaffId(1L)).thenReturn(Arrays.asList(testShift, inactiveShift));

        List<ShiftResponseDTO> result = shiftService.getByStaff(1L, false);

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(shiftRepo).findByStaffId(1L);
        verify(shiftRepo, never()).findByStaffIdAndActiveTrue(anyLong());
    }

    // ========== GET BY DAY TESTS ==========

    @Test
    void testGetByDay_Success() {
        when(shiftRepo.findByDayOfWeek(DayOfWeek.MONDAY)).thenReturn(Arrays.asList(testShift));

        List<ShiftResponseDTO> result = shiftService.getByDay(DayOfWeek.MONDAY);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(DayOfWeek.MONDAY, result.get(0).getDayOfWeek());
    }

    @Test
    void testGetByDay_MultipleShifts() {
        Shift shift2 = new Shift();
        shift2.setId(2L);
        shift2.setStaff(testStaff);
        shift2.setDayOfWeek(DayOfWeek.MONDAY);
        shift2.setStartTime(LocalTime.of(13, 0));
        shift2.setEndTime(LocalTime.of(21, 0));
        shift2.setActive(true);

        when(shiftRepo.findByDayOfWeek(DayOfWeek.MONDAY)).thenReturn(Arrays.asList(testShift, shift2));

        List<ShiftResponseDTO> result = shiftService.getByDay(DayOfWeek.MONDAY);

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    void testGetByDay_NoResults() {
        when(shiftRepo.findByDayOfWeek(DayOfWeek.SUNDAY)).thenReturn(Arrays.asList());

        List<ShiftResponseDTO> result = shiftService.getByDay(DayOfWeek.SUNDAY);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ========== DEACTIVATE TESTS (Business Logic) ==========

    @Test
    void testDeactivate_Success() {
        when(shiftRepo.findById(1L)).thenReturn(Optional.of(testShift));

        ShiftResponseDTO result = shiftService.deactivate(1L);

        assertNotNull(result);
        assertFalse(testShift.getActive());
    }

    @Test
    void testDeactivate_ShiftNotFound_ThrowsException() {
        when(shiftRepo.findById(1L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> shiftService.deactivate(1L));
    }

    @Test
    void testDeactivate_AlreadyInactive_Success() {
        testShift.setActive(false);
        
        when(shiftRepo.findById(1L)).thenReturn(Optional.of(testShift));

        ShiftResponseDTO result = shiftService.deactivate(1L);

        assertNotNull(result);
        assertFalse(testShift.getActive());
    }

    // ========== DELETE TESTS ==========

    @Test
    void testDelete_Success() {
        when(shiftRepo.existsById(1L)).thenReturn(true);

        shiftService.delete(1L);

        verify(shiftRepo, times(1)).deleteById(1L);
    }

    @Test
    void testDelete_NotFound_ThrowsException() {
        when(shiftRepo.existsById(1L)).thenReturn(false);

        assertThrows(EntityNotFoundException.class, () -> shiftService.delete(1L));
        verify(shiftRepo, never()).deleteById(anyLong());
    }

    // ========== BUSINESS LOGIC TESTS - SHIFT TIMES ==========

    @Test
    void testCreate_MorningShift() {
        testRequestDTO.setStartTime(LocalTime.of(6, 0));
        testRequestDTO.setEndTime(LocalTime.of(14, 0));
        
        when(staffRepo.findById(1L)).thenReturn(Optional.of(testStaff));
        when(shiftRepo.save(any(Shift.class))).thenReturn(testShift);

        ShiftResponseDTO result = shiftService.create(testRequestDTO);

        assertNotNull(result);
    }

    @Test
    void testCreate_EveningShift() {
        testRequestDTO.setStartTime(LocalTime.of(14, 0));
        testRequestDTO.setEndTime(LocalTime.of(22, 0));
        
        when(staffRepo.findById(1L)).thenReturn(Optional.of(testStaff));
        when(shiftRepo.save(any(Shift.class))).thenReturn(testShift);

        ShiftResponseDTO result = shiftService.create(testRequestDTO);

        assertNotNull(result);
    }

    @Test
    void testCreate_NightShift() {
        testRequestDTO.setStartTime(LocalTime.of(22, 0));
        testRequestDTO.setEndTime(LocalTime.of(6, 0));
        
        when(staffRepo.findById(1L)).thenReturn(Optional.of(testStaff));
        when(shiftRepo.save(any(Shift.class))).thenReturn(testShift);

        ShiftResponseDTO result = shiftService.create(testRequestDTO);

        assertNotNull(result);
    }

    // ========== BUSINESS LOGIC TESTS - WEEKLY SCHEDULE ==========

    @Test
    void testCreate_AllDaysOfWeek() {
        for (DayOfWeek day : DayOfWeek.values()) {
            testRequestDTO.setDayOfWeek(day);
            
            when(staffRepo.findById(1L)).thenReturn(Optional.of(testStaff));
            when(shiftRepo.save(any(Shift.class))).thenReturn(testShift);

            ShiftResponseDTO result = shiftService.create(testRequestDTO);

            assertNotNull(result);
        }
        
        verify(shiftRepo, times(7)).save(any(Shift.class));
    }

    @Test
    void testGetByDay_WeekendShifts() {
        Shift saturdayShift = new Shift();
        saturdayShift.setId(2L);
        saturdayShift.setStaff(testStaff);
        saturdayShift.setDayOfWeek(DayOfWeek.SATURDAY);
        saturdayShift.setStartTime(LocalTime.of(9, 0));
        saturdayShift.setEndTime(LocalTime.of(17, 0));
        saturdayShift.setActive(true);

        when(shiftRepo.findByDayOfWeek(DayOfWeek.SATURDAY)).thenReturn(Arrays.asList(saturdayShift));

        List<ShiftResponseDTO> result = shiftService.getByDay(DayOfWeek.SATURDAY);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(DayOfWeek.SATURDAY, result.get(0).getDayOfWeek());
    }

    // ========== EDGE CASE TESTS ==========

    @Test
    void testCreate_SameStartAndEndTime() {
        testRequestDTO.setStartTime(LocalTime.of(9, 0));
        testRequestDTO.setEndTime(LocalTime.of(9, 0));
        
        when(staffRepo.findById(1L)).thenReturn(Optional.of(testStaff));
        when(shiftRepo.save(any(Shift.class))).thenReturn(testShift);

        // Should not throw exception - validation is business logic concern
        ShiftResponseDTO result = shiftService.create(testRequestDTO);

        assertNotNull(result);
    }

    @Test
    void testCreate_MidnightShift() {
        testRequestDTO.setStartTime(LocalTime.MIDNIGHT);
        testRequestDTO.setEndTime(LocalTime.of(8, 0));
        
        when(staffRepo.findById(1L)).thenReturn(Optional.of(testStaff));
        when(shiftRepo.save(any(Shift.class))).thenReturn(testShift);

        ShiftResponseDTO result = shiftService.create(testRequestDTO);

        assertNotNull(result);
    }
}
