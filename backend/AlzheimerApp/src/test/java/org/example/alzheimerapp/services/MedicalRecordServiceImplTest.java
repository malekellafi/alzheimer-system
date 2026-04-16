package org.example.alzheimerapp.services;

import org.example.alzheimerapp.entities.MedicalRecord;
import org.example.alzheimerapp.entities.Patient;
import org.example.alzheimerapp.repositories.MedicalRecordRepository;
import org.example.alzheimerapp.services.implementing.MedicalRecordServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Medical Record Service Unit Tests")
class MedicalRecordServiceImplTest {

    @Mock
    private MedicalRecordRepository medicalRecordRepository;

    @InjectMocks
    private MedicalRecordServiceImpl medicalRecordService;

    private MedicalRecord testMedicalRecord;
    private Patient testPatient;

    @BeforeEach
    void setUp() {
        // Créer un patient de test
        testPatient = new Patient();
        testPatient.setIdPatient(1);
        testPatient.setFirstName("John");
        testPatient.setLastName("Doe");
        testPatient.setMedicalRecords(new ArrayList<>());

        // Créer un dossier médical de test
        testMedicalRecord = new MedicalRecord();
        testMedicalRecord.setIdRecord(1);
        testMedicalRecord.setDiseaseStage("Mild");
        testMedicalRecord.setDiagnosis("Alzheimer's Disease");
        testMedicalRecord.setPatient(testPatient);
        
        testPatient.getMedicalRecords().add(testMedicalRecord);
    }

    // ==================== TESTS CRUD ====================

    @Test
    @DisplayName("Should get all medical records successfully")
    void testGetAllMedicalRecords() {
        // Arrange
        List<MedicalRecord> records = Arrays.asList(testMedicalRecord);
        when(medicalRecordRepository.findAll()).thenReturn(records);

        // Act
        List<MedicalRecord> result = medicalRecordService.getAllMedicalRecords();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Mild", result.get(0).getDiseaseStage());
        verify(medicalRecordRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should return empty list when no medical records exist")
    void testGetAllMedicalRecordsEmpty() {
        // Arrange
        when(medicalRecordRepository.findAll()).thenReturn(new ArrayList<>());

        // Act
        List<MedicalRecord> result = medicalRecordService.getAllMedicalRecords();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(medicalRecordRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should add medical record successfully")
    void testAddMedicalRecord() {
        // Arrange
        when(medicalRecordRepository.save(any(MedicalRecord.class))).thenReturn(testMedicalRecord);

        // Act
        MedicalRecord result = medicalRecordService.addMedicalRecord(testMedicalRecord);

        // Assert
        assertNotNull(result);
        assertEquals("Mild", result.getDiseaseStage());
        assertEquals("Alzheimer's Disease", result.getDiagnosis());
        verify(medicalRecordRepository, times(1)).save(testMedicalRecord);
    }

    @Test
    @DisplayName("Should update medical record successfully")
    void testUpdateMedicalRecord() {
        // Arrange
        testMedicalRecord.setDiseaseStage("Moderate");
        when(medicalRecordRepository.save(any(MedicalRecord.class))).thenReturn(testMedicalRecord);

        // Act
        MedicalRecord result = medicalRecordService.updateMedicalRecord(testMedicalRecord);

        // Assert
        assertNotNull(result);
        assertEquals("Moderate", result.getDiseaseStage());
        verify(medicalRecordRepository, times(1)).save(testMedicalRecord);
    }

    @Test
    @DisplayName("Should get medical record by ID successfully")
    void testGetMedicalRecordById() {
        // Arrange
        when(medicalRecordRepository.findById(1)).thenReturn(Optional.of(testMedicalRecord));

        // Act
        MedicalRecord result = medicalRecordService.getMedicalRecordById(1);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getIdRecord());
        assertEquals("Mild", result.getDiseaseStage());
        verify(medicalRecordRepository, times(1)).findById(1);
    }

    @Test
    @DisplayName("Should throw exception when medical record not found")
    void testGetMedicalRecordByIdNotFound() {
        // Arrange
        when(medicalRecordRepository.findById(999)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(Exception.class, () -> {
            medicalRecordService.getMedicalRecordById(999);
        });
        verify(medicalRecordRepository, times(1)).findById(999);
    }

    // ==================== TESTS LOGIQUE MÉTIER COMPLEXE ====================
    // Test de la suppression avec gestion de la relation bidirectionnelle

    @Test
    @DisplayName("Should delete medical record and remove from patient's list")
    void testDeleteMedicalRecordWithPatientRelation() {
        // Arrange
        when(medicalRecordRepository.findById(1)).thenReturn(Optional.of(testMedicalRecord));
        doNothing().when(medicalRecordRepository).delete(any(MedicalRecord.class));

        // Vérifier que le patient a bien le dossier médical avant suppression
        assertEquals(1, testPatient.getMedicalRecords().size());

        // Act
        medicalRecordService.deleteMedicalRecord(1);

        // Assert
        verify(medicalRecordRepository, times(1)).findById(1);
        verify(medicalRecordRepository, times(1)).delete(testMedicalRecord);
        
        // Vérifier que le dossier a été retiré de la liste du patient
        assertEquals(0, testPatient.getMedicalRecords().size());
    }

    @Test
    @DisplayName("Should delete medical record when patient is null")
    void testDeleteMedicalRecordWithoutPatient() {
        // Arrange
        testMedicalRecord.setPatient(null);
        when(medicalRecordRepository.findById(1)).thenReturn(Optional.of(testMedicalRecord));
        doNothing().when(medicalRecordRepository).delete(any(MedicalRecord.class));

        // Act
        medicalRecordService.deleteMedicalRecord(1);

        // Assert
        verify(medicalRecordRepository, times(1)).findById(1);
        verify(medicalRecordRepository, times(1)).delete(testMedicalRecord);
    }

    @Test
    @DisplayName("Should delete medical record when patient has null medical records list")
    void testDeleteMedicalRecordWithNullPatientList() {
        // Arrange
        testPatient.setMedicalRecords(null);
        when(medicalRecordRepository.findById(1)).thenReturn(Optional.of(testMedicalRecord));
        doNothing().when(medicalRecordRepository).delete(any(MedicalRecord.class));

        // Act
        medicalRecordService.deleteMedicalRecord(1);

        // Assert
        verify(medicalRecordRepository, times(1)).findById(1);
        verify(medicalRecordRepository, times(1)).delete(testMedicalRecord);
    }

    @Test
    @DisplayName("Should handle deletion of medical record from patient with multiple records")
    void testDeleteMedicalRecordFromMultipleRecords() {
        // Arrange
        MedicalRecord record2 = new MedicalRecord();
        record2.setIdRecord(2);
        record2.setDiseaseStage("Moderate");
        record2.setPatient(testPatient);
        
        testPatient.getMedicalRecords().add(record2);
        
        when(medicalRecordRepository.findById(1)).thenReturn(Optional.of(testMedicalRecord));
        doNothing().when(medicalRecordRepository).delete(any(MedicalRecord.class));

        // Vérifier qu'il y a 2 dossiers avant suppression
        assertEquals(2, testPatient.getMedicalRecords().size());

        // Act
        medicalRecordService.deleteMedicalRecord(1);

        // Assert
        verify(medicalRecordRepository, times(1)).findById(1);
        verify(medicalRecordRepository, times(1)).delete(testMedicalRecord);
        
        // Vérifier qu'il reste 1 dossier après suppression
        assertEquals(1, testPatient.getMedicalRecords().size());
        assertEquals(2, testPatient.getMedicalRecords().get(0).getIdRecord());
    }

    @Test
    @DisplayName("Should throw exception when trying to delete non-existent medical record")
    void testDeleteMedicalRecordNotFound() {
        // Arrange
        when(medicalRecordRepository.findById(999)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(Exception.class, () -> {
            medicalRecordService.deleteMedicalRecord(999);
        });
        verify(medicalRecordRepository, times(1)).findById(999);
        verify(medicalRecordRepository, never()).delete(any(MedicalRecord.class));
    }

    // ==================== TESTS DE VALIDATION ====================

    @Test
    @DisplayName("Should handle medical record with all fields populated")
    void testMedicalRecordWithAllFields() {
        // Arrange
        testMedicalRecord.setDiseaseStage("Advanced");
        testMedicalRecord.setDiagnosis("Severe Alzheimer's");
        testMedicalRecord.setPatient(testPatient);
        
        when(medicalRecordRepository.save(any(MedicalRecord.class))).thenReturn(testMedicalRecord);

        // Act
        MedicalRecord result = medicalRecordService.addMedicalRecord(testMedicalRecord);

        // Assert
        assertNotNull(result);
        assertEquals("Advanced", result.getDiseaseStage());
        assertEquals("Severe Alzheimer's", result.getDiagnosis());
        assertNotNull(result.getPatient());
        verify(medicalRecordRepository, times(1)).save(testMedicalRecord);
    }

    @Test
    @DisplayName("Should handle medical record with minimal fields")
    void testMedicalRecordWithMinimalFields() {
        // Arrange
        MedicalRecord minimalRecord = new MedicalRecord();
        minimalRecord.setIdRecord(2);
        
        when(medicalRecordRepository.save(any(MedicalRecord.class))).thenReturn(minimalRecord);

        // Act
        MedicalRecord result = medicalRecordService.addMedicalRecord(minimalRecord);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.getIdRecord());
        verify(medicalRecordRepository, times(1)).save(minimalRecord);
    }

    @Test
    @DisplayName("Should update disease stage progression")
    void testUpdateDiseaseStageProgression() {
        // Arrange
        testMedicalRecord.setDiseaseStage("Mild");
        when(medicalRecordRepository.save(any(MedicalRecord.class))).thenReturn(testMedicalRecord);
        
        // Act - Premier enregistrement
        MedicalRecord result1 = medicalRecordService.updateMedicalRecord(testMedicalRecord);
        String stage1 = result1.getDiseaseStage(); // Capturer immédiatement
        
        // Progression de la maladie
        testMedicalRecord.setDiseaseStage("Moderate");
        MedicalRecord result2 = medicalRecordService.updateMedicalRecord(testMedicalRecord);
        String stage2 = result2.getDiseaseStage(); // Capturer immédiatement
        
        testMedicalRecord.setDiseaseStage("Advanced");
        MedicalRecord result3 = medicalRecordService.updateMedicalRecord(testMedicalRecord);
        String stage3 = result3.getDiseaseStage(); // Capturer immédiatement

        // Assert
        assertEquals("Mild", stage1);
        assertEquals("Moderate", stage2);
        assertEquals("Advanced", stage3);
        verify(medicalRecordRepository, times(3)).save(testMedicalRecord);
    }
}
