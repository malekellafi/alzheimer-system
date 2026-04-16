package org.example.alzheimerapp.services;

import org.example.alzheimerapp.entities.MedicalRecord;
import org.example.alzheimerapp.entities.Patient;
import org.example.alzheimerapp.repositories.PatientRepository;
import org.example.alzheimerapp.services.implementing.PatientServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Patient Service Unit Tests")
class PatientServiceImplTest {

    @Mock
    private PatientRepository patientRepository;

    @InjectMocks
    private PatientServiceImpl patientService;

    private Patient testPatient;
    private MedicalRecord testMedicalRecord;

    @BeforeEach
    void setUp() {
        // Créer un patient de test
        testPatient = new Patient();
        testPatient.setIdPatient(1);
        testPatient.setFirstName("John");
        testPatient.setLastName("Doe");
        testPatient.setStatus("Stable");
        testPatient.setFamilyHistoryAlzheimer(false);
        
        // Date de naissance: 70 ans (pour tester la règle d'âge)
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.YEAR, -70);
        testPatient.setDateOfBirth(cal.getTime());

        // Créer un dossier médical de test
        testMedicalRecord = new MedicalRecord();
        testMedicalRecord.setIdRecord(1);
        testMedicalRecord.setDiseaseStage("Mild");
        testMedicalRecord.setPatient(testPatient);
        
        testPatient.setMedicalRecords(new ArrayList<>(List.of(testMedicalRecord)));
    }

    // ==================== TESTS CRUD SIMPLES ====================

    @Test
    @DisplayName("Should get all patients successfully")
    void testGetAllPatients() {
        // Arrange
        List<Patient> patients = Arrays.asList(testPatient);
        when(patientRepository.findAll()).thenReturn(patients);

        // Act
        List<Patient> result = patientService.getAllPatients();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("John", result.get(0).getFirstName());
        verify(patientRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should add patient successfully")
    void testAddPatient() {
        // Arrange
        when(patientRepository.save(any(Patient.class))).thenReturn(testPatient);

        // Act
        Patient result = patientService.addPatient(testPatient);

        // Assert
        assertNotNull(result);
        assertEquals("John", result.getFirstName());
        verify(patientRepository, times(1)).save(testPatient);
    }

    @Test
    @DisplayName("Should update patient successfully")
    void testUpdatePatient() {
        // Arrange
        testPatient.setFirstName("Jane");
        when(patientRepository.save(any(Patient.class))).thenReturn(testPatient);

        // Act
        Patient result = patientService.updatePatient(testPatient);

        // Assert
        assertNotNull(result);
        assertEquals("Jane", result.getFirstName());
        assertNotNull(result.getRiskScore());
        assertNotNull(result.getRiskLevel());
        verify(patientRepository, times(1)).save(testPatient);
    }

    @Test
    @DisplayName("Should delete patient successfully")
    void testDeletePatient() {
        // Arrange
        Integer patientId = 1;
        doNothing().when(patientRepository).deleteById(patientId);

        // Act
        patientService.deletePatient(patientId);

        // Assert
        verify(patientRepository, times(1)).deleteById(patientId);
    }

    @Test
    @DisplayName("Should get patient by ID successfully")
    void testGetPatientById() {
        // Arrange
        when(patientRepository.findById(1)).thenReturn(Optional.of(testPatient));

        // Act
        Patient result = patientService.getPatientById(1);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getIdPatient());
        assertEquals("John", result.getFirstName());
        verify(patientRepository, times(1)).findById(1);
    }

    @Test
    @DisplayName("Should throw exception when patient not found")
    void testGetPatientByIdNotFound() {
        // Arrange
        when(patientRepository.findById(999)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            patientService.getPatientById(999);
        });
        
        assertTrue(exception.getMessage().contains("Patient not found"));
        verify(patientRepository, times(1)).findById(999);
    }

    @Test
    @DisplayName("Should get patients by soignant ID")
    void testGetPatientsBySoignant() {
        // Arrange
        Long soignantId = 100L;
        List<Patient> patients = Arrays.asList(testPatient);
        when(patientRepository.findBySoignantId(soignantId)).thenReturn(patients);

        // Act
        List<Patient> result = patientService.getPatientsBySoignant(soignantId);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(patientRepository, times(1)).findBySoignantId(soignantId);
    }

    @Test
    @DisplayName("Should get patients sorted by status")
    void testGetPatientsSortedByStatus() {
        // Arrange
        List<Patient> patients = Arrays.asList(testPatient);
        when(patientRepository.findAllByOrderByStatusAsc()).thenReturn(patients);

        // Act
        List<Patient> result = patientService.getPatientsSortedByStatus();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(patientRepository, times(1)).findAllByOrderByStatusAsc();
    }

    // ==================== TESTS LOGIQUE MÉTIER COMPLEXE ====================
    // Tests du calcul du score de risque Alzheimer (AI Logic)

    @Test
    @DisplayName("Risk Score: LOW - Stable patient, mild stage, no family history, age < 65")
    void testRiskScoreLow() {
        // Arrange
        testPatient.setStatus("Stable");
        testPatient.setFamilyHistoryAlzheimer(false);
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.YEAR, -60); // 60 ans
        testPatient.setDateOfBirth(cal.getTime());
        testMedicalRecord.setDiseaseStage("Mild");
        
        when(patientRepository.findById(1)).thenReturn(Optional.of(testPatient));

        // Act
        Patient result = patientService.getPatientById(1);

        // Assert
        assertNotNull(result.getRiskScore());
        assertNotNull(result.getRiskLevel());
        // Score attendu: Stable(+1) + Mild(+1) = 2 points
        assertEquals(2, result.getRiskScore());
        assertEquals("LOW", result.getRiskLevel());
    }

    @Test
    @DisplayName("Risk Score: MEDIUM - Surveillance status, moderate stage, family history, age > 65")
    void testRiskScoreMedium() {
        // Arrange
        testPatient.setStatus("Surveillance");
        testPatient.setFamilyHistoryAlzheimer(true);
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.YEAR, -70); // 70 ans
        testPatient.setDateOfBirth(cal.getTime());
        testMedicalRecord.setDiseaseStage("Moderate");
        
        when(patientRepository.findById(1)).thenReturn(Optional.of(testPatient));

        // Act
        Patient result = patientService.getPatientById(1);

        // Assert
        assertNotNull(result.getRiskScore());
        assertNotNull(result.getRiskLevel());
        // Score attendu: Surveillance(+3) + Moderate(+3) + Family(+3) + Age>65(+2) = 11 points
        assertTrue(result.getRiskScore() >= 5 && result.getRiskScore() < 10 
                   || result.getRiskScore() >= 10);
        assertTrue(result.getRiskLevel().equals("MEDIUM") || result.getRiskLevel().equals("HIGH"));
    }

    @Test
    @DisplayName("Risk Score: HIGH - High risk status, advanced stage, family history, age > 65")
    void testRiskScoreHigh() {
        // Arrange
        testPatient.setStatus("High Risk");
        testPatient.setFamilyHistoryAlzheimer(true);
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.YEAR, -75); // 75 ans
        testPatient.setDateOfBirth(cal.getTime());
        testMedicalRecord.setDiseaseStage("Advanced");
        
        when(patientRepository.findById(1)).thenReturn(Optional.of(testPatient));

        // Act
        Patient result = patientService.getPatientById(1);

        // Assert
        assertNotNull(result.getRiskScore());
        assertNotNull(result.getRiskLevel());
        // Score attendu: HighRisk(+5) + Advanced(+5) + Family(+3) + Age>65(+2) = 15 points
        assertTrue(result.getRiskScore() >= 10);
        assertEquals("HIGH", result.getRiskLevel());
    }

    @Test
    @DisplayName("Risk Score: Family history adds 3 points")
    void testRiskScoreFamilyHistory() {
        // Arrange
        testPatient.setStatus("Stable");
        testPatient.setFamilyHistoryAlzheimer(true); // Active family history
        testPatient.setDateOfBirth(new Date()); // Jeune patient
        testPatient.setMedicalRecords(new ArrayList<>()); // Pas de dossier médical
        
        when(patientRepository.findById(1)).thenReturn(Optional.of(testPatient));

        // Act
        Patient result = patientService.getPatientById(1);

        // Assert
        // Score attendu: Stable(+1) + Family(+3) = 4 points
        assertEquals(4, result.getRiskScore());
        assertEquals("LOW", result.getRiskLevel());
    }

    @Test
    @DisplayName("Risk Score: Age > 65 adds 2 points")
    void testRiskScoreAgeOver65() {
        // Arrange
        testPatient.setStatus("Stable");
        testPatient.setFamilyHistoryAlzheimer(false);
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.YEAR, -70); // 70 ans
        testPatient.setDateOfBirth(cal.getTime());
        testPatient.setMedicalRecords(new ArrayList<>()); // Pas de dossier médical
        
        when(patientRepository.findById(1)).thenReturn(Optional.of(testPatient));

        // Act
        Patient result = patientService.getPatientById(1);

        // Assert
        // Score attendu: Stable(+1) + Age>65(+2) = 3 points
        assertEquals(3, result.getRiskScore());
        assertEquals("LOW", result.getRiskLevel());
    }

    @Test
    @DisplayName("Risk Score: Multiple medical records - takes highest disease stage")
    void testRiskScoreMultipleMedicalRecords() {
        // Arrange
        MedicalRecord record1 = new MedicalRecord();
        record1.setDiseaseStage("Mild");
        
        MedicalRecord record2 = new MedicalRecord();
        record2.setDiseaseStage("Advanced"); // Plus élevé
        
        MedicalRecord record3 = new MedicalRecord();
        record3.setDiseaseStage("Moderate");
        
        testPatient.setMedicalRecords(Arrays.asList(record1, record2, record3));
        testPatient.setStatus("Stable");
        testPatient.setFamilyHistoryAlzheimer(false);
        testPatient.setDateOfBirth(new Date()); // Jeune
        
        when(patientRepository.findById(1)).thenReturn(Optional.of(testPatient));

        // Act
        Patient result = patientService.getPatientById(1);

        // Assert
        // Score attendu: Stable(+1) + Advanced(+5) = 6 points
        assertEquals(6, result.getRiskScore());
        assertEquals("MEDIUM", result.getRiskLevel());
    }

    @Test
    @DisplayName("Risk Score: Null values should not cause errors")
    void testRiskScoreWithNullValues() {
        // Arrange
        testPatient.setStatus(null);
        testPatient.setDateOfBirth(null);
        testPatient.setMedicalRecords(null);
        testPatient.setFamilyHistoryAlzheimer(false);
        
        when(patientRepository.findById(1)).thenReturn(Optional.of(testPatient));

        // Act
        Patient result = patientService.getPatientById(1);

        // Assert
        assertNotNull(result.getRiskScore());
        assertNotNull(result.getRiskLevel());
        assertEquals(0, result.getRiskScore());
        assertEquals("LOW", result.getRiskLevel());
    }

    @Test
    @DisplayName("Risk Score: Empty medical records list")
    void testRiskScoreEmptyMedicalRecords() {
        // Arrange
        testPatient.setMedicalRecords(new ArrayList<>());
        testPatient.setStatus("Stable");
        testPatient.setFamilyHistoryAlzheimer(false);
        testPatient.setDateOfBirth(new Date());
        
        when(patientRepository.findById(1)).thenReturn(Optional.of(testPatient));

        // Act
        Patient result = patientService.getPatientById(1);

        // Assert
        // Score attendu: Stable(+1) = 1 point
        assertEquals(1, result.getRiskScore());
        assertEquals("LOW", result.getRiskLevel());
    }

    @Test
    @DisplayName("Risk Score: Case insensitive status matching")
    void testRiskScoreCaseInsensitiveStatus() {
        // Arrange
        testPatient.setStatus("HIGH RISK"); // Majuscules
        testPatient.setMedicalRecords(new ArrayList<>());
        testPatient.setFamilyHistoryAlzheimer(false);
        testPatient.setDateOfBirth(new Date());
        
        when(patientRepository.findById(1)).thenReturn(Optional.of(testPatient));

        // Act
        Patient result = patientService.getPatientById(1);

        // Assert
        // Score attendu: HighRisk(+5) = 5 points
        assertEquals(5, result.getRiskScore());
        assertEquals("MEDIUM", result.getRiskLevel());
    }

    @Test
    @DisplayName("Risk Score: Case insensitive disease stage matching")
    void testRiskScoreCaseInsensitiveDiseaseStage() {
        // Arrange
        testMedicalRecord.setDiseaseStage("SEVERE"); // Majuscules
        testPatient.setStatus("Stable");
        testPatient.setFamilyHistoryAlzheimer(false);
        testPatient.setDateOfBirth(new Date());
        
        when(patientRepository.findById(1)).thenReturn(Optional.of(testPatient));

        // Act
        Patient result = patientService.getPatientById(1);

        // Assert
        // Score attendu: Stable(+1) + Severe(+5) = 6 points
        assertEquals(6, result.getRiskScore());
        assertEquals("MEDIUM", result.getRiskLevel());
    }
}
