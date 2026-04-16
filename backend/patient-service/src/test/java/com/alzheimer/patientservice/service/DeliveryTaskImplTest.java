package com.alzheimer.patientservice.service;

import com.alzheimer.patientservice.dto.DeliveryTaskRequestDTO;
import com.alzheimer.patientservice.dto.DeliveryTaskResponseDTO;
import com.alzheimer.patientservice.entity.DeliveryStatus;
import com.alzheimer.patientservice.entity.DeliveryTask;
import com.alzheimer.patientservice.entity.Patient;
import com.alzheimer.patientservice.entity.StaffProfile;
import com.alzheimer.patientservice.repository.DeliveryTaskRepo;
import com.alzheimer.patientservice.repository.PatientRepository;
import com.alzheimer.patientservice.repository.StaffProfileRepo;
import com.alzheimer.patientservice.service.impl.DeliveryTaskImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.persistence.EntityNotFoundException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeliveryTaskImplTest {

    @Mock
    private DeliveryTaskRepo deliveryTaskRepo;

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private StaffProfileRepo staffProfileRepo;

    @InjectMocks
    private DeliveryTaskImpl deliveryTaskService;

    private Patient testPatient;
    private StaffProfile testStaff;
    private DeliveryTask testTask;
    private DeliveryTaskRequestDTO testRequestDTO;

    @BeforeEach
    void setUp() {
        // Setup test patient
        testPatient = new Patient();
        testPatient.setId(1L);
        testPatient.setPatientCode("PAT001");
        testPatient.setFirstName("John");
        testPatient.setLastName("Doe");

        // Setup test staff
        testStaff = new StaffProfile();
        testStaff.setId(1L);
        testStaff.setUsername("staff001");
        testStaff.setFullName("Jane Smith");

        // Setup test delivery task
        testTask = new DeliveryTask();
        testTask.setId(1L);
        testTask.setPatientId(1L);
        testTask.setDeliveryDate(LocalDate.now());
        testTask.setPlannedTime(LocalTime.of(12, 0));
        testTask.setStatus(DeliveryStatus.PLANNED);
        testTask.setAssignedStaffId(1L);
        testTask.setNotes("Test delivery");

        // Setup test request DTO
        testRequestDTO = new DeliveryTaskRequestDTO();
        testRequestDTO.setPatientCode("PAT001");
        testRequestDTO.setDeliveryDate(LocalDate.now());
        testRequestDTO.setPlannedTime(LocalTime.of(12, 0));
        testRequestDTO.setAssignedStaffUsername("staff001");
        testRequestDTO.setNotes("Test delivery");
    }

    // ========== CREATE TESTS ==========

    @Test
    void testCreate_Success() {
        when(patientRepository.findByPatientCodeIgnoreCase("PAT001")).thenReturn(Optional.of(testPatient));
        when(staffProfileRepo.findByUsernameIgnoreCase("staff001")).thenReturn(Optional.of(testStaff));
        when(deliveryTaskRepo.save(any(DeliveryTask.class))).thenReturn(testTask);

        DeliveryTaskResponseDTO result = deliveryTaskService.create(testRequestDTO);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(deliveryTaskRepo, times(1)).save(any(DeliveryTask.class));
    }

    @Test
    void testCreate_WithoutStaff_Success() {
        testRequestDTO.setAssignedStaffUsername(null);
        
        when(patientRepository.findByPatientCodeIgnoreCase("PAT001")).thenReturn(Optional.of(testPatient));
        when(deliveryTaskRepo.save(any(DeliveryTask.class))).thenReturn(testTask);

        DeliveryTaskResponseDTO result = deliveryTaskService.create(testRequestDTO);

        assertNotNull(result);
        verify(staffProfileRepo, never()).findByUsernameIgnoreCase(anyString());
    }

    @Test
    void testCreate_PatientNotFound_ThrowsException() {
        when(patientRepository.findByPatientCodeIgnoreCase("PAT001")).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> deliveryTaskService.create(testRequestDTO));
        verify(deliveryTaskRepo, never()).save(any());
    }

    @Test
    void testCreate_StaffNotFound_ThrowsException() {
        when(patientRepository.findByPatientCodeIgnoreCase("PAT001")).thenReturn(Optional.of(testPatient));
        when(staffProfileRepo.findByUsernameIgnoreCase("staff001")).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> deliveryTaskService.create(testRequestDTO));
        verify(deliveryTaskRepo, never()).save(any());
    }

    @Test
    void testCreate_NullPatientCode_ThrowsException() {
        testRequestDTO.setPatientCode(null);

        assertThrows(IllegalArgumentException.class, () -> deliveryTaskService.create(testRequestDTO));
        verify(deliveryTaskRepo, never()).save(any());
    }

    @Test
    void testCreate_EmptyPatientCode_ThrowsException() {
        testRequestDTO.setPatientCode("   ");

        assertThrows(IllegalArgumentException.class, () -> deliveryTaskService.create(testRequestDTO));
        verify(deliveryTaskRepo, never()).save(any());
    }

    @Test
    void testCreate_NullDeliveryDate_ThrowsException() {
        testRequestDTO.setDeliveryDate(null);

        assertThrows(IllegalArgumentException.class, () -> deliveryTaskService.create(testRequestDTO));
        verify(deliveryTaskRepo, never()).save(any());
    }

    @Test
    void testCreate_NullPlannedTime_ThrowsException() {
        testRequestDTO.setPlannedTime(null);

        assertThrows(IllegalArgumentException.class, () -> deliveryTaskService.create(testRequestDTO));
        verify(deliveryTaskRepo, never()).save(any());
    }

    // ========== UPDATE TESTS ==========

    @Test
    void testUpdate_Success() {
        when(deliveryTaskRepo.findById(1L)).thenReturn(Optional.of(testTask));
        when(patientRepository.findByPatientCodeIgnoreCase("PAT001")).thenReturn(Optional.of(testPatient));
        when(staffProfileRepo.findByUsernameIgnoreCase("staff001")).thenReturn(Optional.of(testStaff));
        when(deliveryTaskRepo.save(any(DeliveryTask.class))).thenReturn(testTask);

        DeliveryTaskResponseDTO result = deliveryTaskService.update(1L, testRequestDTO);

        assertNotNull(result);
        verify(deliveryTaskRepo, times(1)).save(any(DeliveryTask.class));
    }

    @Test
    void testUpdate_RemoveStaff_Success() {
        testRequestDTO.setAssignedStaffUsername(null);
        
        when(deliveryTaskRepo.findById(1L)).thenReturn(Optional.of(testTask));
        when(patientRepository.findByPatientCodeIgnoreCase("PAT001")).thenReturn(Optional.of(testPatient));
        when(deliveryTaskRepo.save(any(DeliveryTask.class))).thenReturn(testTask);

        DeliveryTaskResponseDTO result = deliveryTaskService.update(1L, testRequestDTO);

        assertNotNull(result);
        verify(staffProfileRepo, never()).findByUsernameIgnoreCase(anyString());
    }

    @Test
    void testUpdate_TaskNotFound_ThrowsException() {
        when(deliveryTaskRepo.findById(1L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> deliveryTaskService.update(1L, testRequestDTO));
        verify(deliveryTaskRepo, never()).save(any());
    }

    // ========== GET BY ID TESTS ==========

    @Test
    void testGetById_Success() {
        when(deliveryTaskRepo.findById(1L)).thenReturn(Optional.of(testTask));
        when(patientRepository.findById(1L)).thenReturn(Optional.of(testPatient));
        when(staffProfileRepo.findById(1L)).thenReturn(Optional.of(testStaff));

        DeliveryTaskResponseDTO result = deliveryTaskService.getById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void testGetById_NotFound_ThrowsException() {
        when(deliveryTaskRepo.findById(1L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> deliveryTaskService.getById(1L));
    }

    // ========== GET ALL TESTS ==========

    @Test
    void testGetAll_Success() {
        DeliveryTask task2 = new DeliveryTask();
        task2.setId(2L);
        task2.setPatientId(1L);
        task2.setDeliveryDate(LocalDate.now());
        task2.setPlannedTime(LocalTime.of(14, 0));
        task2.setStatus(DeliveryStatus.CONFIRMED);

        when(deliveryTaskRepo.findAll()).thenReturn(Arrays.asList(testTask, task2));
        when(patientRepository.findById(1L)).thenReturn(Optional.of(testPatient));
        when(staffProfileRepo.findById(1L)).thenReturn(Optional.of(testStaff));

        List<DeliveryTaskResponseDTO> result = deliveryTaskService.getAll();

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    void testGetAll_EmptyList() {
        when(deliveryTaskRepo.findAll()).thenReturn(Arrays.asList());

        List<DeliveryTaskResponseDTO> result = deliveryTaskService.getAll();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ========== GET BY DATE TESTS ==========

    @Test
    void testGetByDate_Success() {
        LocalDate testDate = LocalDate.now();
        when(deliveryTaskRepo.findByDeliveryDate(testDate)).thenReturn(Arrays.asList(testTask));
        when(patientRepository.findById(1L)).thenReturn(Optional.of(testPatient));
        when(staffProfileRepo.findById(1L)).thenReturn(Optional.of(testStaff));

        List<DeliveryTaskResponseDTO> result = deliveryTaskService.getByDate(testDate);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    // ========== GET BY PATIENT TESTS ==========

    @Test
    void testGetByPatient_Success() {
        when(patientRepository.findByPatientCodeIgnoreCase("PAT001")).thenReturn(Optional.of(testPatient));
        when(deliveryTaskRepo.findByPatientId(1L)).thenReturn(Arrays.asList(testTask));
        when(patientRepository.findById(1L)).thenReturn(Optional.of(testPatient));
        when(staffProfileRepo.findById(1L)).thenReturn(Optional.of(testStaff));

        List<DeliveryTaskResponseDTO> result = deliveryTaskService.getByPatient("PAT001");

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetByPatient_PatientNotFound_ThrowsException() {
        when(patientRepository.findByPatientCodeIgnoreCase("PAT001")).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> deliveryTaskService.getByPatient("PAT001"));
    }

    // ========== GET BY STAFF TESTS ==========

    @Test
    void testGetByStaff_Success() {
        when(staffProfileRepo.findByUsernameIgnoreCase("staff001")).thenReturn(Optional.of(testStaff));
        when(deliveryTaskRepo.findByAssignedStaffId(1L)).thenReturn(Arrays.asList(testTask));
        when(patientRepository.findById(1L)).thenReturn(Optional.of(testPatient));
        when(staffProfileRepo.findById(1L)).thenReturn(Optional.of(testStaff));

        List<DeliveryTaskResponseDTO> result = deliveryTaskService.getByStaff("staff001");

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetByStaff_StaffNotFound_ThrowsException() {
        when(staffProfileRepo.findByUsernameIgnoreCase("staff001")).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> deliveryTaskService.getByStaff("staff001"));
    }

    // ========== GET BY DATE AND STATUS TESTS ==========

    @Test
    void testGetByDateAndStatus_Success() {
        LocalDate testDate = LocalDate.now();
        when(deliveryTaskRepo.findByDeliveryDateAndStatus(testDate, DeliveryStatus.PLANNED))
                .thenReturn(Arrays.asList(testTask));
        when(patientRepository.findById(1L)).thenReturn(Optional.of(testPatient));
        when(staffProfileRepo.findById(1L)).thenReturn(Optional.of(testStaff));

        List<DeliveryTaskResponseDTO> result = deliveryTaskService.getByDateAndStatus(testDate, DeliveryStatus.PLANNED);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    // ========== CONFIRM TESTS (Business Logic) ==========

    @Test
    void testConfirm_Success() {
        when(deliveryTaskRepo.findById(1L)).thenReturn(Optional.of(testTask));
        when(deliveryTaskRepo.save(any(DeliveryTask.class))).thenReturn(testTask);
        when(patientRepository.findById(1L)).thenReturn(Optional.of(testPatient));
        when(staffProfileRepo.findById(1L)).thenReturn(Optional.of(testStaff));

        DeliveryTaskResponseDTO result = deliveryTaskService.confirm(1L);

        assertNotNull(result);
        verify(deliveryTaskRepo, times(1)).save(argThat(task -> 
            task.getStatus() == DeliveryStatus.CONFIRMED && task.getConfirmedAt() != null
        ));
    }

    @Test
    void testConfirm_TaskNotFound_ThrowsException() {
        when(deliveryTaskRepo.findById(1L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> deliveryTaskService.confirm(1L));
        verify(deliveryTaskRepo, never()).save(any());
    }

    // ========== MARK DELIVERED TESTS (Business Logic) ==========

    @Test
    void testMarkDelivered_Success() {
        when(deliveryTaskRepo.findById(1L)).thenReturn(Optional.of(testTask));
        when(deliveryTaskRepo.save(any(DeliveryTask.class))).thenReturn(testTask);
        when(patientRepository.findById(1L)).thenReturn(Optional.of(testPatient));
        when(staffProfileRepo.findById(1L)).thenReturn(Optional.of(testStaff));

        DeliveryTaskResponseDTO result = deliveryTaskService.markDelivered(1L);

        assertNotNull(result);
        verify(deliveryTaskRepo, times(1)).save(argThat(task -> 
            task.getStatus() == DeliveryStatus.DELIVERED && task.getDeliveredAt() != null
        ));
    }

    @Test
    void testMarkDelivered_TaskNotFound_ThrowsException() {
        when(deliveryTaskRepo.findById(1L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> deliveryTaskService.markDelivered(1L));
        verify(deliveryTaskRepo, never()).save(any());
    }

    // ========== DELETE TESTS ==========

    @Test
    void testDelete_Success() {
        when(deliveryTaskRepo.existsById(1L)).thenReturn(true);

        deliveryTaskService.delete(1L);

        verify(deliveryTaskRepo, times(1)).deleteById(1L);
    }

    @Test
    void testDelete_NotFound_ThrowsException() {
        when(deliveryTaskRepo.existsById(1L)).thenReturn(false);

        assertThrows(EntityNotFoundException.class, () -> deliveryTaskService.delete(1L));
        verify(deliveryTaskRepo, never()).deleteById(anyLong());
    }

    // ========== CASE INSENSITIVE TESTS ==========

    @Test
    void testCreate_CaseInsensitivePatientCode() {
        testRequestDTO.setPatientCode("pat001");
        
        when(patientRepository.findByPatientCodeIgnoreCase("pat001")).thenReturn(Optional.of(testPatient));
        when(staffProfileRepo.findByUsernameIgnoreCase("staff001")).thenReturn(Optional.of(testStaff));
        when(deliveryTaskRepo.save(any(DeliveryTask.class))).thenReturn(testTask);

        DeliveryTaskResponseDTO result = deliveryTaskService.create(testRequestDTO);

        assertNotNull(result);
        verify(patientRepository).findByPatientCodeIgnoreCase("pat001");
    }

    @Test
    void testCreate_CaseInsensitiveStaffUsername() {
        testRequestDTO.setAssignedStaffUsername("STAFF001");
        
        when(patientRepository.findByPatientCodeIgnoreCase("PAT001")).thenReturn(Optional.of(testPatient));
        when(staffProfileRepo.findByUsernameIgnoreCase("STAFF001")).thenReturn(Optional.of(testStaff));
        when(deliveryTaskRepo.save(any(DeliveryTask.class))).thenReturn(testTask);

        DeliveryTaskResponseDTO result = deliveryTaskService.create(testRequestDTO);

        assertNotNull(result);
        verify(staffProfileRepo).findByUsernameIgnoreCase("STAFF001");
    }

    // ========== WHITESPACE TRIMMING TESTS ==========

    @Test
    void testCreate_TrimsPatientCode() {
        testRequestDTO.setPatientCode("  PAT001  ");
        
        when(patientRepository.findByPatientCodeIgnoreCase("PAT001")).thenReturn(Optional.of(testPatient));
        when(staffProfileRepo.findByUsernameIgnoreCase("staff001")).thenReturn(Optional.of(testStaff));
        when(deliveryTaskRepo.save(any(DeliveryTask.class))).thenReturn(testTask);

        DeliveryTaskResponseDTO result = deliveryTaskService.create(testRequestDTO);

        assertNotNull(result);
        verify(patientRepository).findByPatientCodeIgnoreCase("PAT001");
    }

    @Test
    void testCreate_TrimsStaffUsername() {
        testRequestDTO.setAssignedStaffUsername("  staff001  ");
        
        when(patientRepository.findByPatientCodeIgnoreCase("PAT001")).thenReturn(Optional.of(testPatient));
        when(staffProfileRepo.findByUsernameIgnoreCase("staff001")).thenReturn(Optional.of(testStaff));
        when(deliveryTaskRepo.save(any(DeliveryTask.class))).thenReturn(testTask);

        DeliveryTaskResponseDTO result = deliveryTaskService.create(testRequestDTO);

        assertNotNull(result);
        verify(staffProfileRepo).findByUsernameIgnoreCase("staff001");
    }
}
