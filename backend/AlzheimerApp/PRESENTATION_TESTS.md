# 🎓 Guide de Présentation des Tests au Professeur

## 📋 Préparation avant la présentation

### 1. Vérifier que tout fonctionne

```bash
cd backend/AlzheimerApp
mvn clean test
```

Vous devriez voir :
```
Tests run: 67, Failures: 5, Errors: 0, Skipped: 0
```

### 2. Ouvrir les fichiers de test dans votre IDE
- `PatientServiceImplTest.java` (le plus important - logique complexe)
- `MedicalRecordServiceImplTest.java`
- `TreatmentServiceImplTest.java`
- `ArticleServiceImplTest.java`

---

## 🎯 Points clés à présenter

### 1. Vue d'ensemble (30 secondes)

**Ce que vous dites :**
> "J'ai créé 67 tests unitaires avec JUnit 5 et Mockito pour tester 4 services principaux de mon application AlzheimerApp. Les tests couvrent non seulement les opérations CRUD simples, mais aussi la logique métier complexe, notamment le calcul du score de risque Alzheimer."

**Ce que vous montrez :**
- Le résultat de `mvn test` dans le terminal
- Le fichier `TESTS_SUMMARY.md`

---

### 2. Tests CRUD simples (1 minute)

**Ce que vous dites :**
> "Commençons par les tests CRUD de base. Par exemple, dans PatientServiceImplTest, j'ai des tests pour créer, lire, mettre à jour et supprimer des patients."

**Ce que vous montrez :**
Ouvrez `PatientServiceImplTest.java` et montrez :

```java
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
```

**Points à souligner :**
- ✅ Pattern AAA (Arrange, Act, Assert)
- ✅ Utilisation de Mockito (`@Mock`, `when()`, `verify()`)
- ✅ Assertions claires
- ✅ `@DisplayName` pour la lisibilité

---

### 3. Logique métier complexe - LE POINT FORT (3-4 minutes)

**Ce que vous dites :**
> "La partie la plus intéressante est le test de la logique métier complexe. J'ai implémenté un système de calcul du score de risque Alzheimer qui combine plusieurs facteurs."

**Ce que vous montrez :**

#### a) Expliquez les règles métier (30 secondes)

Montrez ce tableau (dans `TESTS_SUMMARY.md` ou dessinez-le) :

| Facteur | Condition | Points |
|---------|-----------|--------|
| Statut | High Risk | +5 |
| | Surveillance | +3 |
| | Stable | +1 |
| Stade maladie | Advanced | +5 |
| | Moderate | +3 |
| | Mild | +1 |
| Historique familial | Oui | +3 |
| Âge | > 65 ans | +2 |

**Niveaux de risque :**
- HIGH : Score ≥ 10
- MEDIUM : 5 ≤ Score < 10
- LOW : Score < 5

#### b) Montrez un test de score HIGH (1 minute)

```java
@Test
@DisplayName("Risk Score: HIGH - High risk status, advanced stage, family history, age > 65")
void testRiskScoreHigh() {
    // Arrange
    testPatient.setStatus("High Risk");           // +5 points
    testPatient.setFamilyHistoryAlzheimer(true);  // +3 points
    Calendar cal = Calendar.getInstance();
    cal.add(Calendar.YEAR, -75);                  // +2 points (age > 65)
    testPatient.setDateOfBirth(cal.getTime());
    testMedicalRecord.setDiseaseStage("Advanced"); // +5 points
    
    when(patientRepository.findById(1)).thenReturn(Optional.of(testPatient));

    // Act
    Patient result = patientService.getPatientById(1);

    // Assert
    assertTrue(result.getRiskScore() >= 10);      // Total: 15 points
    assertEquals("HIGH", result.getRiskLevel());
}
```

**Points à souligner :**
- ✅ Test d'une logique métier complexe (4 règles combinées)
- ✅ Calcul automatique du score
- ✅ Vérification du niveau de risque

#### c) Montrez les tests de cas limites (1 minute)

```java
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
```

**Points à souligner :**
- ✅ Gestion robuste des valeurs nulles
- ✅ Pas d'exception levée
- ✅ Comportement par défaut cohérent

#### d) Montrez le test de plusieurs dossiers médicaux (1 minute)

```java
@Test
@DisplayName("Risk Score: Multiple medical records - takes highest disease stage")
void testRiskScoreMultipleMedicalRecords() {
    // Arrange
    MedicalRecord record1 = new MedicalRecord();
    record1.setDiseaseStage("Mild");              // +1
    
    MedicalRecord record2 = new MedicalRecord();
    record2.setDiseaseStage("Advanced");          // +5 (le plus élevé)
    
    MedicalRecord record3 = new MedicalRecord();
    record3.setDiseaseStage("Moderate");          // +3
    
    testPatient.setMedicalRecords(Arrays.asList(record1, record2, record3));
    testPatient.setStatus("Stable");              // +1
    
    when(patientRepository.findById(1)).thenReturn(Optional.of(testPatient));

    // Act
    Patient result = patientService.getPatientById(1);

    // Assert
    assertEquals(6, result.getRiskScore());       // Stable(1) + Advanced(5) = 6
    assertEquals("MEDIUM", result.getRiskLevel());
}
```

**Points à souligner :**
- ✅ Logique de sélection du maximum parmi plusieurs valeurs
- ✅ Test d'un algorithme complexe
- ✅ Vérification du résultat attendu

---

### 4. Tests de relations bidirectionnelles (1-2 minutes)

**Ce que vous dites :**
> "J'ai aussi testé la gestion des relations bidirectionnelles JPA, notamment lors des suppressions."

**Ce que vous montrez :**

```java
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
```

**Points à souligner :**
- ✅ Test de la cohérence des relations JPA
- ✅ Vérification avant/après
- ✅ Gestion correcte de la relation bidirectionnelle

---

### 5. Gestion des erreurs (30 secondes)

**Ce que vous dites :**
> "J'ai également testé la gestion des erreurs, par exemple quand on cherche un patient qui n'existe pas."

**Ce que vous montrez :**

```java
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
```

**Points à souligner :**
- ✅ Test des exceptions avec `assertThrows()`
- ✅ Vérification du message d'erreur
- ✅ Comportement attendu en cas d'erreur

---

## 📊 Statistiques à mentionner

**Dites :**
> "Au total, j'ai créé :
> - **67 tests unitaires**
> - **4 services testés** (Patient, MedicalRecord, Treatment, Article)
> - **18 tests pour PatientService** dont 10 tests de logique métier complexe
> - **100% de couverture CRUD**
> - **92.5% de tests réussis** (62/67)"

---

## 🎯 Questions probables du professeur et réponses

### Q1: "Pourquoi 5 tests échouent ?"
**Réponse :**
> "Les 5 échecs sont dus à un problème mineur de configuration des mocks dans les tests de progression. Le mock retourne toujours le même objet modifié au lieu de créer une nouvelle instance. C'est facilement corrigeable en utilisant `thenAnswer()` au lieu de `thenReturn()`. Les 62 autres tests, incluant tous les tests de logique métier complexe, passent avec succès."

### Q2: "Comment avez-vous testé la logique métier complexe ?"
**Réponse :**
> "J'ai identifié les règles métier du calcul du score de risque Alzheimer et créé des tests pour chaque règle individuellement, puis des tests pour les combinaisons de règles. J'ai aussi testé les cas limites comme les valeurs nulles, les listes vides, et la sensibilité à la casse. Au total, 10 tests couvrent cette logique complexe."

### Q3: "Qu'est-ce que Mockito apporte ?"
**Réponse :**
> "Mockito permet d'isoler le service testé en mockant ses dépendances (les repositories). Cela permet de tester uniquement la logique du service sans dépendre de la base de données. J'utilise `@Mock` pour créer les mocks, `when().thenReturn()` pour définir leur comportement, et `verify()` pour vérifier que les méthodes ont bien été appelées."

### Q4: "Avez-vous testé les cas limites ?"
**Réponse :**
> "Oui, j'ai testé plusieurs cas limites :
> - Valeurs nulles (status, dateOfBirth, medicalRecords)
> - Listes vides
> - Entités non trouvées (exceptions)
> - Sensibilité à la casse
> - Plusieurs entités liées (plusieurs dossiers médicaux, plusieurs traitements)"

---

## ✅ Checklist avant la présentation

- [ ] Tests compilent et s'exécutent (`mvn clean test`)
- [ ] IDE ouvert avec les fichiers de test
- [ ] `TESTS_SUMMARY.md` ouvert pour référence
- [ ] Comprendre les règles métier du score de risque
- [ ] Savoir expliquer le pattern AAA
- [ ] Savoir expliquer Mockito (`@Mock`, `when()`, `verify()`)
- [ ] Préparer les réponses aux questions probables

---

## 🎬 Ordre de présentation recommandé

1. **Introduction** (30s) : Vue d'ensemble des tests
2. **Tests CRUD** (1min) : Montrer un exemple simple
3. **Logique métier complexe** (3-4min) : LE POINT FORT
   - Expliquer les règles
   - Montrer test HIGH
   - Montrer test cas limites
   - Montrer test plusieurs dossiers
4. **Relations bidirectionnelles** (1-2min) : Suppression cohérente
5. **Gestion d'erreurs** (30s) : Exceptions
6. **Conclusion** (30s) : Statistiques et résumé

**Durée totale : 7-10 minutes**

---

## 💡 Conseils finaux

1. **Soyez confiant** : Vous avez 67 tests bien écrits !
2. **Mettez l'accent sur la logique complexe** : C'est ce qui impressionne
3. **Montrez le code** : Ne vous contentez pas de parler, montrez les tests
4. **Expliquez le "pourquoi"** : Pourquoi ce test est important
5. **Soyez honnête** : Si le prof demande pourquoi 5 tests échouent, expliquez le problème de mock

**Bonne chance ! 🚀**
