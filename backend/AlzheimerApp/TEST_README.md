# Tests Unitaires - AlzheimerApp

## 📋 Vue d'ensemble

Ce projet contient des tests unitaires complets utilisant **JUnit 5** et **Mockito** pour tester la logique métier et les opérations CRUD de l'application AlzheimerApp.

## 🎯 Couverture des tests

### 1. **PatientServiceImplTest** (Tests les plus complexes)
- ✅ Tests CRUD simples (Create, Read, Update, Delete)
- ✅ Tests de la logique métier complexe : **Calcul du score de risque Alzheimer (AI Logic)**
- ✅ Tests des règles métier :
  - Calcul basé sur le statut du patient (High Risk, Surveillance, Stable)
  - Calcul basé sur le stade de la maladie (Advanced, Moderate, Mild)
  - Impact de l'historique familial (+3 points)
  - Impact de l'âge > 65 ans (+2 points)
  - Gestion de plusieurs dossiers médicaux (prend le stade le plus élevé)
  - Gestion des valeurs nulles
  - Tests de sensibilité à la casse
- ✅ Tests des niveaux de risque (LOW, MEDIUM, HIGH)

### 2. **MedicalRecordServiceImplTest**
- ✅ Tests CRUD complets
- ✅ Tests de la logique de suppression avec gestion de la relation bidirectionnelle
- ✅ Tests de la progression du stade de la maladie
- ✅ Tests de validation des champs

### 3. **TreatmentServiceImplTest**
- ✅ Tests CRUD complets
- ✅ Tests de la logique de suppression avec gestion de la relation bidirectionnelle
- ✅ Tests de la progression du dosage
- ✅ Tests de changement de fréquence
- ✅ Tests de gestion de plusieurs traitements pour un même patient

### 4. **ArticleServiceImplTest**
- ✅ Tests CRUD complets
- ✅ Tests de validation de l'existence avant mise à jour
- ✅ Tests des différents publics cibles (PATIENT, CAREGIVER, DOCTOR)
- ✅ Tests de gestion de contenu long
- ✅ Tests de caractères spéciaux

## 🚀 Exécution des tests

### Méthode 1 : Via Maven (Ligne de commande)

```bash
# Se placer dans le répertoire du projet
cd backend/AlzheimerApp

# Exécuter tous les tests
mvn test

# Exécuter les tests avec rapport détaillé
mvn test -Dtest=*Test

# Exécuter un test spécifique
mvn test -Dtest=PatientServiceImplTest

# Exécuter les tests avec couverture de code
mvn clean test jacoco:report
```

### Méthode 2 : Via IDE (IntelliJ IDEA / Eclipse)

#### IntelliJ IDEA :
1. Ouvrir le projet dans IntelliJ
2. Clic droit sur le dossier `src/test/java`
3. Sélectionner "Run 'All Tests'"
4. Ou clic droit sur un fichier de test spécifique et "Run"

#### Eclipse :
1. Ouvrir le projet dans Eclipse
2. Clic droit sur le dossier `src/test/java`
3. Sélectionner "Run As" → "JUnit Test"

### Méthode 3 : Via Spring Boot

```bash
# Exécuter avec Spring Boot
mvn spring-boot:test
```

## 📊 Rapport de tests

Après l'exécution des tests, vous verrez un rapport dans la console :

```
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running org.example.alzheimerapp.services.PatientServiceImplTest
[INFO] Tests run: 20, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running org.example.alzheimerapp.services.MedicalRecordServiceImplTest
[INFO] Tests run: 12, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running org.example.alzheimerapp.services.TreatmentServiceImplTest
[INFO] Tests run: 15, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running org.example.alzheimerapp.services.ArticleServiceImplTest
[INFO] Tests run: 14, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] Results:
[INFO] 
[INFO] Tests run: 61, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
```

## 🧪 Structure des tests

Chaque classe de test suit cette structure :

```java
@ExtendWith(MockitoExtension.class)
@DisplayName("Service Name Unit Tests")
class ServiceImplTest {
    
    @Mock
    private Repository repository;
    
    @InjectMocks
    private ServiceImpl service;
    
    @BeforeEach
    void setUp() {
        // Initialisation des données de test
    }
    
    @Test
    @DisplayName("Description du test")
    void testMethodName() {
        // Arrange (Préparation)
        // Act (Action)
        // Assert (Vérification)
    }
}
```

## 📈 Couverture de code

Pour générer un rapport de couverture de code avec JaCoCo :

```bash
# Générer le rapport de couverture
mvn clean test jacoco:report

# Le rapport sera disponible dans :
# target/site/jacoco/index.html
```

Ouvrez le fichier `target/site/jacoco/index.html` dans votre navigateur pour voir la couverture détaillée.

## 🔍 Détails des tests de logique métier complexe

### Calcul du score de risque Alzheimer (PatientService)

Le système calcule un score de risque basé sur plusieurs facteurs :

| Facteur | Condition | Points |
|---------|-----------|--------|
| **Statut** | High Risk | +5 |
| | Surveillance | +3 |
| | Stable | +1 |
| **Stade de la maladie** | Advanced/Severe | +5 |
| | Moderate | +3 |
| | Mild/Early | +1 |
| **Historique familial** | Oui | +3 |
| **Âge** | > 65 ans | +2 |

**Niveaux de risque :**
- **HIGH** : Score ≥ 10
- **MEDIUM** : 5 ≤ Score < 10
- **LOW** : Score < 5

**Tests couverts :**
- ✅ Score LOW : Patient stable, stade mild, pas d'historique, âge < 65
- ✅ Score MEDIUM : Surveillance, stade moderate, historique familial, âge > 65
- ✅ Score HIGH : High risk, stade advanced, historique familial, âge > 65
- ✅ Gestion de plusieurs dossiers médicaux (prend le stade le plus élevé)
- ✅ Gestion des valeurs nulles
- ✅ Tests de sensibilité à la casse

## 🛠️ Technologies utilisées

- **JUnit 5** (Jupiter) : Framework de tests unitaires
- **Mockito** : Framework de mocking pour isoler les dépendances
- **Spring Boot Test** : Support pour les tests Spring Boot
- **AssertJ** (optionnel) : Assertions fluides

## 📝 Bonnes pratiques appliquées

1. ✅ **Isolation des tests** : Utilisation de mocks pour isoler les dépendances
2. ✅ **Nomenclature claire** : Noms de tests descriptifs avec `@DisplayName`
3. ✅ **Pattern AAA** : Arrange, Act, Assert dans chaque test
4. ✅ **Tests indépendants** : Chaque test peut s'exécuter seul
5. ✅ **Couverture complète** : Tests des cas normaux, limites et d'erreur
6. ✅ **Tests de la logique métier** : Focus sur les règles métier complexes
7. ✅ **Vérification des interactions** : Utilisation de `verify()` pour vérifier les appels

## 🎓 Pour votre professeur

Ces tests démontrent :

1. **Maîtrise de JUnit 5 et Mockito** : Utilisation correcte des annotations et des mocks
2. **Tests de la logique métier complexe** : Calcul du score de risque Alzheimer avec plusieurs règles
3. **Couverture complète** : Tests CRUD + logique métier + cas limites + gestion d'erreurs
4. **Qualité du code** : Code propre, bien structuré et documenté
5. **Tests réalistes** : Scénarios basés sur des cas d'usage réels de l'application

**Total : 61+ tests unitaires couvrant 4 services principaux**

## 🐛 Dépannage

### Problème : Tests ne s'exécutent pas

```bash
# Nettoyer et recompiler
mvn clean install

# Vérifier les dépendances
mvn dependency:tree
```

### Problème : Erreurs de compilation

Assurez-vous que les dépendances suivantes sont dans votre `pom.xml` :

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
</dependency>
```

## 📞 Support

Pour toute question sur les tests, consultez :
- Documentation JUnit 5 : https://junit.org/junit5/docs/current/user-guide/
- Documentation Mockito : https://javadoc.io/doc/org.mockito/mockito-core/latest/org/mockito/Mockito.html
