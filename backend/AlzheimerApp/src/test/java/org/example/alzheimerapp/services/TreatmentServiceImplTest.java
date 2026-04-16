package org.example.alzheimerapp.services;

import org.example.alzheimerapp.entities.Patient;
import org.example.alzheimerapp.entities.Treatment;
import org.example.alzheimerapp.repositories.TreatmentRepository;
import org.example.alzheimerapp.services.implementing.TreatmentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Treatment Service Unit Tests")
class TreatmentServiceImplTest {

    @Mock
    private TreatmentRepository treatmentRepository;

    @InjectMocks
    private TreatmentServiceImpl treatmentService;

    private Treatment testTreatment;
    private Patient testPatient;

    @BeforeEach
    void setUp() {
        // Créer un patient de test
        testPatient = new Patient();
        testPatient.setIdPatient(1);
        testPatient.setFirstName("John");
        testPatient.setLastName("Doe");
        testPatient.setTreatments(new ArrayList<>());

        // Créer un traitement de test
        testTreatment = new Treatment();
        testTreatment.setIdTreatment(1);
        testTreatment.setTreatmentName("Donepezil");
        testTreatment.setDosage("10mg");
        testTreatment.setFrequency("Once daily");
        testTreatment.setStartDate(new Date());
        testTreatment.setStatus("Active");
        testTreatment.setPatient(testPatient);
        
        testPatient.getTreatments().add(testTreatment);
    }

    // ==================== TESTS CRUD ====================

    @Test
    @DisplayName("Should get all treatments successfully")
    void testGetAllTreatments() {
        // Arrange
        List<Treatment> treatments = Arrays.asList(testTreatment);
        when(treatmentRepository.findAll()).thenReturn(treatments);

        // Act
        List<Treatment> result = treatmentService.getAllTreatments();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Donepezil", result.get(0).getTreatmentName());
        verify(treatmentRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should return empty list when no treatments exist")
    void testGetAllTreatmentsEmpty() {
        // Arrange
        when(treatmentRepository.findAll()).thenReturn(new ArrayList<>());

        // Act
        List<Treatment> result = treatmentService.getAllTreatments();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(treatmentRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should add treatment successfully")
    void testAddTreatment() {
        // Arrange
        when(treatmentRepository.save(any(Treatment.class))).thenReturn(testTreatment);

        // Act
        Treatment result = treatmentService.addTreatment(testTreatment);

        // Assert
        assertNotNull(result);
        assertEquals("Donepezil", result.getTreatmentName());
        assertEquals("10mg", result.getDosage());
        assertEquals("Once daily", result.getFrequency());
        verify(treatmentRepository, times(1)).save(testTreatment);
    }

    @Test
    @DisplayName("Should update treatment successfully")
    void testUpdateTreatment() {
        // Arrange
        testTreatment.setDosage("20mg");
        when(treatmentRepository.save(any(Treatment.class))).thenReturn(testTreatment);

        // Act
        Treatment result = treatmentService.updateTreatment(testTreatment);

        // Assert
        assertNotNull(result);
        assertEquals("20mg", result.getDosage());
        verify(treatmentRepository, times(1)).save(testTreatment);
    }

    @Test
    @DisplayName("Should get treatment by ID successfully")
    void testGetTreatmentById() {
        // Arrange
        when(treatmentRepository.findById(1)).thenReturn(Optional.of(testTreatment));

        // Act
        Treatment result = treatmentService.getTreatmentById(1);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getIdTreatment());
        assertEquals("Donepezil", result.getTreatmentName());
        verify(treatmentRepository, times(1)).findById(1);
    }

    @Test
    @DisplayName("Should throw exception when treatment not found")
    void testGetTreatmentByIdNotFound() {
        // Arrange
        when(treatmentRepository.findById(999)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(Exception.class, () -> {
            treatmentService.getTreatmentById(999);
        });
        verify(treatmentRepository, times(1)).findById(999);
    }

    // ==================== TESTS LOGIQUE MÉTIER COMPLEXE ====================
    // Test de la suppression avec gestion de la relation bidirectionnelle

    @Test
    @DisplayName("Should delete treatment and remove from patient's list")
    void testDeleteTreatmentWithPatientRelation() {
        // Arrange
        when(treatmentRepository.findById(1)).thenReturn(Optional.of(testTreatment));
        doNothing().when(treatmentRepository).delete(any(Treatment.class));

        // Vérifier que le patient a bien le traitement avant suppression
        assertEquals(1, testPatient.getTreatments().size());

        // Act
        treatmentService.deleteTreatment(1);

        // Assert
        verify(treatmentRepository, times(1)).findById(1);
        verify(treatmentRepository, times(1)).delete(testTreatment);
        
        // Vérifier que le traitement a été retiré de la liste du patient
        assertEquals(0, testPatient.getTreatments().size());
    }

    @Test
    @DisplayName("Should delete treatment when patient is null")
    void testDeleteTreatmentWithoutPatient() {
        // Arrange
        testTreatment.setPatient(null);
        when(treatmentRepository.findById(1)).thenReturn(Optional.of(testTreatment));
        doNothing().when(treatmentRepository).delete(any(Treatment.class));

        // Act
        treatmentService.deleteTreatment(1);

        // Assert
        verify(treatmentRepository, times(1)).findById(1);
        verify(treatmentRepository, times(1)).delete(testTreatment);
    }

    @Test
    @DisplayName("Should delete treatment when patient has null treatments list")
    void testDeleteTreatmentWithNullPatientList() {
        // Arrange
        testPatient.setTreatments(null);
        when(treatmentRepository.findById(1)).thenReturn(Optional.of(testTreatment));
        doNothing().when(treatmentRepository).delete(any(Treatment.class));

        // Act
        treatmentService.deleteTreatment(1);

        // Assert
        verify(treatmentRepository, times(1)).findById(1);
        verify(treatmentRepository, times(1)).delete(testTreatment);
    }

    @Test
    @DisplayName("Should handle deletion of treatment from patient with multiple treatments")
    void testDeleteTreatmentFromMultipleTreatments() {
        // Arrange
        Treatment treatment2 = new Treatment();
        treatment2.setIdTreatment(2);
        treatment2.setTreatmentName("Memantine");
        treatment2.setDosage("5mg");
        treatment2.setPatient(testPatient);
        
        testPatient.getTreatments().add(treatment2);
        
        when(treatmentRepository.findById(1)).thenReturn(Optional.of(testTreatment));
        doNothing().when(treatmentRepository).delete(any(Treatment.class));

        // Vérifier qu'il y a 2 traitements avant suppression
        assertEquals(2, testPatient.getTreatments().size());

        // Act
        treatmentService.deleteTreatment(1);

        // Assert
        verify(treatmentRepository, times(1)).findById(1);
        verify(treatmentRepository, times(1)).delete(testTreatment);
        
        // Vérifier qu'il reste 1 traitement après suppression
        assertEquals(1, testPatient.getTreatments().size());
        assertEquals(2, testPatient.getTreatments().get(0).getIdTreatment());
    }

    @Test
    @DisplayName("Should throw exception when trying to delete non-existent treatment")
    void testDeleteTreatmentNotFound() {
        // Arrange
        when(treatmentRepository.findById(999)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(Exception.class, () -> {
            treatmentService.deleteTreatment(999);
        });
        verify(treatmentRepository, times(1)).findById(999);
        verify(treatmentRepository, never()).delete(any(Treatment.class));
    }

    // ==================== TESTS DE VALIDATION MÉTIER ====================

    @Test
    @DisplayName("Should handle treatment with all fields populated")
    void testTreatmentWithAllFields() {
        // Arrange
        testTreatment.setTreatmentName("Rivastigmine");
        testTreatment.setDosage("6mg");
        testTreatment.setFrequency("Twice daily");
        testTreatment.setStartDate(new Date());
        testTreatment.setEndDate(new Date());
        testTreatment.setStatus("Active");
        testTreatment.setPatient(testPatient);
        
        when(treatmentRepository.save(any(Treatment.class))).thenReturn(testTreatment);

        // Act
        Treatment result = treatmentService.addTreatment(testTreatment);

        // Assert
        assertNotNull(result);
        assertEquals("Rivastigmine", result.getTreatmentName());
        assertEquals("6mg", result.getDosage());
        assertEquals("Twice daily", result.getFrequency());
        assertNotNull(result.getStartDate());
        assertNotNull(result.getEndDate());
        assertEquals("Active", result.getStatus());
        assertNotNull(result.getPatient());
        verify(treatmentRepository, times(1)).save(testTreatment);
    }

    @Test
    @DisplayName("Should handle treatment with minimal fields")
    void testTreatmentWithMinimalFields() {
        // Arrange
        Treatment minimalTreatment = new Treatment();
        minimalTreatment.setIdTreatment(2);
        minimalTreatment.setTreatmentName("Galantamine");
        
        when(treatmentRepository.save(any(Treatment.class))).thenReturn(minimalTreatment);

        // Act
        Treatment result = treatmentService.addTreatment(minimalTreatment);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.getIdTreatment());
        assertEquals("Galantamine", result.getTreatmentName());
        verify(treatmentRepository, times(1)).save(minimalTreatment);
    }

    @Test
    @DisplayName("Should update treatment dosage progression")
    void testUpdateTreatmentDosageProgression() {
        // Arrange
        testTreatment.setDosage("5mg");
        when(treatmentRepository.save(any(Treatment.class))).thenReturn(testTreatment);
        
        // Act - Dosage initial
        testTreatment.setDosage("5mg");
        Treatment result1 = treatmentService.updateTreatment(testTreatment);
        String dosage1 = result1.getDosage(); // Capturer immédiatement
        
        // Augmentation du dosage
        testTreatment.setDosage("10mg");
        Treatment result2 = treatmentService.updateTreatment(testTreatment);
        String dosage2 = result2.getDosage(); // Capturer immédiatement
        
        testTreatment.setDosage("15mg");
        Treatment result3 = treatmentService.updateTreatment(testTreatment);
        String dosage3 = result3.getDosage(); // Capturer immédiatement

        // Assert
        assertEquals("5mg", dosage1);
        assertEquals("10mg", dosage2);
        assertEquals("15mg", dosage3);
        verify(treatmentRepository, times(3)).save(testTreatment);
    }

    @Test
    @DisplayName("Should handle treatment frequency changes")
    void testUpdateTreatmentFrequency() {
        // Arrange
        when(treatmentRepository.save(any(Treatment.class))).thenReturn(testTreatment);
        
        // Act
        testTreatment.setFrequency("Once daily");
        testTreatment.setFrequency("Once daily");
        Treatment result1 = treatmentService.updateTreatment(testTreatment);
        String freq1 = result1.getFrequency(); // Capturer immédiatement
        
        testTreatment.setFrequency("Twice daily");
        Treatment result2 = treatmentService.updateTreatment(testTreatment);
        String freq2 = result2.getFrequency(); // Capturer immédiatement
        
        testTreatment.setFrequency("Three times daily");
        Treatment result3 = treatmentService.updateTreatment(testTreatment);
        String freq3 = result3.getFrequency(); // Capturer immédiatement

        // Assert
        assertEquals("Once daily", freq1);
        assertEquals("Twice daily", freq2);
        assertEquals("Three times daily", freq3);
        verify(treatmentRepository, times(3)).save(testTreatment);
    }

    @Test
    @DisplayName("Should handle multiple treatments for same patient")
    void testMultipleTreatmentsForSamePatient() {
        // Arrange
        Treatment treatment1 = new Treatment();
        treatment1.setIdTreatment(1);
        treatment1.setTreatmentName("Donepezil");
        treatment1.setPatient(testPatient);
        
        Treatment treatment2 = new Treatment();
        treatment2.setIdTreatment(2);
        treatment2.setTreatmentName("Memantine");
        treatment2.setPatient(testPatient);
        
        Treatment treatment3 = new Treatment();
        treatment3.setIdTreatment(3);
        treatment3.setTreatmentName("Rivastigmine");
        treatment3.setPatient(testPatient);
        
        List<Treatment> treatments = Arrays.asList(treatment1, treatment2, treatment3);
        when(treatmentRepository.findAll()).thenReturn(treatments);

        // Act
        List<Treatment> result = treatmentService.getAllTreatments();

        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals("Donepezil", result.get(0).getTreatmentName());
        assertEquals("Memantine", result.get(1).getTreatmentName());
        assertEquals("Rivastigmine", result.get(2).getTreatmentName());
        verify(treatmentRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should handle treatment with end date")
    void testTreatmentWithEndDate() {
        // Arrange
        Date startDate = new Date();
        Date endDate = new Date(startDate.getTime() + (30L * 24 * 60 * 60 * 1000)); // 30 jours plus tard
        
        testTreatment.setStartDate(startDate);
        testTreatment.setEndDate(endDate);
        
        when(treatmentRepository.save(any(Treatment.class))).thenReturn(testTreatment);

        // Act
        Treatment result = treatmentService.addTreatment(testTreatment);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getStartDate());
        assertNotNull(result.getEndDate());
        assertTrue(result.getEndDate().after(result.getStartDate()));
        verify(treatmentRepository, times(1)).save(testTreatment);
    }

    @Test
    @DisplayName("Should handle treatment status changes")
    void testTreatmentStatusChanges() {
        // Arrange
        when(treatmentRepository.save(any(Treatment.class))).thenReturn(testTreatment);
        
        // Act
        testTreatment.setStatus("Active");
        Treatment result1 = treatmentService.updateTreatment(testTreatment);
        String status1 = result1.getStatus(); // Capturer le statut immédiatement
        
        testTreatment.setStatus("Completed");
        Treatment result2 = treatmentService.updateTreatment(testTreatment);
        String status2 = result2.getStatus(); // Capturer le statut immédiatement
        
        testTreatment.setStatus("Discontinued");
        Treatment result3 = treatmentService.updateTreatment(testTreatment);
        String status3 = result3.getStatus(); // Capturer le statut immédiatement

        // Assert
        assertEquals("Active", status1);
        assertEquals("Completed", status2);
        assertEquals("Discontinued", status3);
        verify(treatmentRepository, times(3)).save(testTreatment);
    }
}
