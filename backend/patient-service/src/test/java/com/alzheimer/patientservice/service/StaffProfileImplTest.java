package com.alzheimer.patientservice.service;

import com.alzheimer.patientservice.dto.StaffProfileRequestDTO;
import com.alzheimer.patientservice.dto.StaffProfileResponseDTO;
import com.alzheimer.patientservice.entity.StaffProfile;
import com.alzheimer.patientservice.repository.StaffProfileRepo;
import com.alzheimer.patientservice.service.impl.StaffProfileImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.persistence.EntityNotFoundException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Staff Profile Service Unit Tests")
class StaffProfileImplTest {

    @Mock
    private StaffProfileRepo staffProfileRepo;

    @InjectMocks
    private StaffProfileImpl staffProfileService;

    private StaffProfile testStaff;
    private StaffProfileRequestDTO testRequestDTO;

    @BeforeEach
    void setUp() {
        // Créer un staff de test
        testStaff = new StaffProfile();
        testStaff.setId(1L);
        testStaff.setUsername("john.doe");
        testStaff.setFullName("John Doe");
        testStaff.setPhone("0612345678");
        testStaff.setActive(true);

        // Créer un DTO de requête de test
        testRequestDTO = new StaffProfileRequestDTO();
        testRequestDTO.setUsername("john.doe");
        testRequestDTO.setFullName("John Doe");
        testRequestDTO.setPhone("0612345678");
        testRequestDTO.setActive(true);
    }

    // ==================== TESTS CRUD ====================

    @Test
    @DisplayName("Should create staff profile successfully")
    void testCreateStaffProfile() {
        // Arrange
        when(staffProfileRepo.findByUsernameIgnoreCase(anyString())).thenReturn(Optional.empty());
        when(staffProfileRepo.save(any(StaffProfile.class))).thenReturn(testStaff);

        // Act
        StaffProfileResponseDTO result = staffProfileService.create(testRequestDTO);

        // Assert
        assertNotNull(result);
        assertEquals("john.doe", result.getUsername());
        assertEquals("John Doe", result.getFullName());
        assertEquals("0612345678", result.getPhone());
        assertTrue(result.getActive());
        verify(staffProfileRepo, times(1)).findByUsernameIgnoreCase("john.doe");
        verify(staffProfileRepo, times(1)).save(any(StaffProfile.class));
    }

    @Test
    @DisplayName("Should throw exception when creating staff with existing username")
    void testCreateStaffWithExistingUsername() {
        // Arrange
        when(staffProfileRepo.findByUsernameIgnoreCase(anyString())).thenReturn(Optional.of(testStaff));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            staffProfileService.create(testRequestDTO);
        });

        assertTrue(exception.getMessage().contains("already exists"));
        verify(staffProfileRepo, times(1)).findByUsernameIgnoreCase("john.doe");
        verify(staffProfileRepo, never()).save(any(StaffProfile.class));
    }

    @Test
    @DisplayName("Should update staff profile successfully")
    void testUpdateStaffProfile() {
        // Arrange
        testRequestDTO.setFullName("Jane Doe Updated");
        when(staffProfileRepo.findById(1L)).thenReturn(Optional.of(testStaff));
        when(staffProfileRepo.save(any(StaffProfile.class))).thenReturn(testStaff);

        // Act
        StaffProfileResponseDTO result = staffProfileService.update(1L, testRequestDTO);

        // Assert
        assertNotNull(result);
        verify(staffProfileRepo, times(1)).findById(1L);
        verify(staffProfileRepo, times(1)).save(any(StaffProfile.class));
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent staff")
    void testUpdateNonExistentStaff() {
        // Arrange
        when(staffProfileRepo.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () -> {
            staffProfileService.update(999L, testRequestDTO);
        });

        assertTrue(exception.getMessage().contains("Staff not found"));
        verify(staffProfileRepo, times(1)).findById(999L);
        verify(staffProfileRepo, never()).save(any(StaffProfile.class));
    }

    @Test
    @DisplayName("Should get staff by ID successfully")
    void testGetStaffById() {
        // Arrange
        when(staffProfileRepo.findById(1L)).thenReturn(Optional.of(testStaff));

        // Act
        StaffProfileResponseDTO result = staffProfileService.getById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("john.doe", result.getUsername());
        assertEquals("John Doe", result.getFullName());
        verify(staffProfileRepo, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should throw exception when getting non-existent staff by ID")
    void testGetStaffByIdNotFound() {
        // Arrange
        when(staffProfileRepo.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () -> {
            staffProfileService.getById(999L);
        });

        assertTrue(exception.getMessage().contains("Staff not found"));
        verify(staffProfileRepo, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Should get all staff profiles successfully")
    void testGetAllStaffProfiles() {
        // Arrange
        StaffProfile staff2 = new StaffProfile();
        staff2.setId(2L);
        staff2.setUsername("jane.smith");
        staff2.setFullName("Jane Smith");
        staff2.setActive(true);

        List<StaffProfile> staffList = Arrays.asList(testStaff, staff2);
        when(staffProfileRepo.findAll()).thenReturn(staffList);

        // Act
        List<StaffProfileResponseDTO> result = staffProfileService.getAll();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("john.doe", result.get(0).getUsername());
        assertEquals("jane.smith", result.get(1).getUsername());
        verify(staffProfileRepo, times(1)).findAll();
    }

    @Test
    @DisplayName("Should get only active staff profiles")
    void testGetActiveStaffProfiles() {
        // Arrange
        List<StaffProfile> activeStaff = Arrays.asList(testStaff);
        when(staffProfileRepo.findByActiveTrue()).thenReturn(activeStaff);

        // Act
        List<StaffProfileResponseDTO> result = staffProfileService.getActive();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).getActive());
        verify(staffProfileRepo, times(1)).findByActiveTrue();
    }

    @Test
    @DisplayName("Should deactivate staff profile successfully")
    void testDeactivateStaffProfile() {
        // Arrange
        when(staffProfileRepo.findById(1L)).thenReturn(Optional.of(testStaff));
        when(staffProfileRepo.save(any(StaffProfile.class))).thenReturn(testStaff);

        // Act
        StaffProfileResponseDTO result = staffProfileService.deactivate(1L);

        // Assert
        assertNotNull(result);
        verify(staffProfileRepo, times(1)).findById(1L);
        verify(staffProfileRepo, times(1)).save(any(StaffProfile.class));
    }

    @Test
    @DisplayName("Should delete staff profile successfully")
    void testDeleteStaffProfile() {
        // Arrange
        when(staffProfileRepo.existsById(1L)).thenReturn(true);
        doNothing().when(staffProfileRepo).deleteById(1L);

        // Act
        staffProfileService.delete(1L);

        // Assert
        verify(staffProfileRepo, times(1)).existsById(1L);
        verify(staffProfileRepo, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent staff")
    void testDeleteNonExistentStaff() {
        // Arrange
        when(staffProfileRepo.existsById(999L)).thenReturn(false);

        // Act & Assert
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () -> {
            staffProfileService.delete(999L);
        });

        assertTrue(exception.getMessage().contains("Staff not found"));
        verify(staffProfileRepo, times(1)).existsById(999L);
        verify(staffProfileRepo, never()).deleteById(anyLong());
    }

    // ==================== TESTS DE VALIDATION ====================

    @Test
    @DisplayName("Should throw exception when fullName is null")
    void testCreateWithNullFullName() {
        // Arrange
        testRequestDTO.setFullName(null);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            staffProfileService.create(testRequestDTO);
        });

        assertTrue(exception.getMessage().contains("fullName is required"));
        verify(staffProfileRepo, never()).save(any(StaffProfile.class));
    }

    @Test
    @DisplayName("Should throw exception when fullName is empty")
    void testCreateWithEmptyFullName() {
        // Arrange
        testRequestDTO.setFullName("   ");

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            staffProfileService.create(testRequestDTO);
        });

        assertTrue(exception.getMessage().contains("fullName is required"));
        verify(staffProfileRepo, never()).save(any(StaffProfile.class));
    }

    @Test
    @DisplayName("Should throw exception when username is null")
    void testCreateWithNullUsername() {
        // Arrange
        testRequestDTO.setUsername(null);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            staffProfileService.create(testRequestDTO);
        });

        assertTrue(exception.getMessage().contains("username is required"));
        verify(staffProfileRepo, never()).save(any(StaffProfile.class));
    }

    @Test
    @DisplayName("Should throw exception when username is empty")
    void testCreateWithEmptyUsername() {
        // Arrange
        testRequestDTO.setUsername("   ");

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            staffProfileService.create(testRequestDTO);
        });

        assertTrue(exception.getMessage().contains("username is required"));
        verify(staffProfileRepo, never()).save(any(StaffProfile.class));
    }

    @Test
    @DisplayName("Should trim whitespace from username and fullName")
    void testCreateTrimsWhitespace() {
        // Arrange
        testRequestDTO.setUsername("  john.doe  ");
        testRequestDTO.setFullName("  John Doe  ");
        when(staffProfileRepo.findByUsernameIgnoreCase(anyString())).thenReturn(Optional.empty());
        when(staffProfileRepo.save(any(StaffProfile.class))).thenReturn(testStaff);

        // Act
        StaffProfileResponseDTO result = staffProfileService.create(testRequestDTO);

        // Assert
        assertNotNull(result);
        verify(staffProfileRepo, times(1)).findByUsernameIgnoreCase("john.doe");
        verify(staffProfileRepo, times(1)).save(any(StaffProfile.class));
    }

    @Test
    @DisplayName("Should set active to true by default when not provided")
    void testCreateWithDefaultActiveValue() {
        // Arrange
        testRequestDTO.setActive(null);
        when(staffProfileRepo.findByUsernameIgnoreCase(anyString())).thenReturn(Optional.empty());
        when(staffProfileRepo.save(any(StaffProfile.class))).thenReturn(testStaff);

        // Act
        StaffProfileResponseDTO result = staffProfileService.create(testRequestDTO);

        // Assert
        assertNotNull(result);
        verify(staffProfileRepo, times(1)).save(any(StaffProfile.class));
    }

    // ==================== TESTS DE RECHERCHE ====================

    @Test
    @DisplayName("Should search staff by name successfully")
    void testSearchStaffByName() {
        // Arrange
        List<StaffProfile> searchResults = Arrays.asList(testStaff);
        when(staffProfileRepo.findByFullNameContainingIgnoreCase("John")).thenReturn(searchResults);

        // Act
        List<StaffProfileResponseDTO> result = staffProfileService.searchByName("John");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("John Doe", result.get(0).getFullName());
        verify(staffProfileRepo, times(1)).findByFullNameContainingIgnoreCase("John");
    }

    @Test
    @DisplayName("Should return all staff when search query is null")
    void testSearchWithNullQuery() {
        // Arrange
        List<StaffProfile> allStaff = Arrays.asList(testStaff);
        when(staffProfileRepo.findAll()).thenReturn(allStaff);

        // Act
        List<StaffProfileResponseDTO> result = staffProfileService.searchByName(null);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(staffProfileRepo, times(1)).findAll();
        verify(staffProfileRepo, never()).findByFullNameContainingIgnoreCase(anyString());
    }

    @Test
    @DisplayName("Should return all staff when search query is empty")
    void testSearchWithEmptyQuery() {
        // Arrange
        List<StaffProfile> allStaff = Arrays.asList(testStaff);
        when(staffProfileRepo.findAll()).thenReturn(allStaff);

        // Act
        List<StaffProfileResponseDTO> result = staffProfileService.searchByName("   ");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(staffProfileRepo, times(1)).findAll();
        verify(staffProfileRepo, never()).findByFullNameContainingIgnoreCase(anyString());
    }

    @Test
    @DisplayName("Should handle case-insensitive username check")
    void testCaseInsensitiveUsernameCheck() {
        // Arrange
        testRequestDTO.setUsername("JOHN.DOE");
        when(staffProfileRepo.findByUsernameIgnoreCase("JOHN.DOE")).thenReturn(Optional.of(testStaff));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            staffProfileService.create(testRequestDTO);
        });

        assertTrue(exception.getMessage().contains("already exists"));
        verify(staffProfileRepo, times(1)).findByUsernameIgnoreCase("JOHN.DOE");
    }
}
