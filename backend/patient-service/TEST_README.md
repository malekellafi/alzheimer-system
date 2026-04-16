# Patient Service - Tests Unitaires

## Vue d'ensemble

Ce document décrit les tests unitaires créés pour le microservice **patient-service** du projet AlzheimerApp. Les tests couvrent les services principaux avec JUnit 5 et Mockito.

## Technologies utilisées

- **JUnit 5** : Framework de test
- **Mockito** : Framework de mock pour isoler les dépendances
- **Maven Surefire** : Plugin pour exécuter les tests

## Structure des tests

```
src/test/java/com/alzheimer/patientservice/service/
├── StaffProfileImplTest.java       (21 tests)
├── DeliveryTaskImplTest.java       (31 tests)
├── RouteImplTest.java              (30 tests)
└── ShiftImplTest.java              (32 tests)
```

## Services testés

### 1. StaffProfileImplTest (21 tests)
Tests pour la gestion des profils du personnel.

**Fonctionnalités testées :**
- ✅ Création de profils staff
- ✅ Mise à jour des informations
- ✅ Recherche par ID, username
- ✅ Récupération de tous les profils
- ✅ Recherche avec filtres (actifs uniquement)
- ✅ Désactivation de profils
- ✅ Suppression de profils
- ✅ Validation des données (username unique, champs requis)
- ✅ Gestion des cas d'erreur (EntityNotFoundException)

**Logique métier complexe :**
- Recherche insensible à la casse (case-insensitive)
- Gestion des espaces (trimming)
- Filtrage actif/inactif

### 2. DeliveryTaskImplTest (31 tests)
Tests pour la gestion des tâches de livraison de repas.

**Fonctionnalités testées :**
- ✅ Création de tâches de livraison
- ✅ Mise à jour des tâches
- ✅ Assignation/désassignation du personnel
- ✅ Recherche par date, patient, staff
- ✅ Filtrage par date et statut
- ✅ Confirmation de livraison (business logic)
- ✅ Marquage comme livré (business logic)
- ✅ Suppression de tâches
- ✅ Validation des données requises
- ✅ Gestion des cas d'erreur

**Logique métier complexe :**
- Workflow de statut : PLANNED → CONFIRMED → DELIVERED
- Horodatage automatique (confirmedAt, deliveredAt)
- Recherche insensible à la casse pour patient et staff
- Gestion optionnelle du staff assigné

### 3. RouteImplTest (30 tests)
Tests pour la gestion des itinéraires de livraison.

**Fonctionnalités testées :**
- ✅ Création d'itinéraires
- ✅ Mise à jour partielle et complète
- ✅ Changement de statut (PLANNED → IN_PROGRESS → DONE)
- ✅ Recherche par date, staff, statut
- ✅ Gestion des arrêts (route stops)
- ✅ Suppression d'itinéraires
- ✅ Validation des données requises
- ✅ Gestion des cas d'erreur

**Logique métier complexe :**
- Priorité des coordonnées : utilise les coordonnées du patient si disponibles, sinon celles de l'arrêt
- Ordre des arrêts (stopOrder) maintenu correctement
- Association avec MealSlot et Staff
- Gestion des statuts multiples (DRAFT, PLANNED, IN_PROGRESS, CANCELLED, DONE)

### 4. ShiftImplTest (32 tests)
Tests pour la gestion des horaires de travail du personnel.

**Fonctionnalités testées :**
- ✅ Création de shifts
- ✅ Mise à jour des horaires
- ✅ Recherche par staff (avec/sans filtre actif)
- ✅ Recherche par jour de la semaine
- ✅ Désactivation de shifts
- ✅ Suppression de shifts
- ✅ Validation des données requises
- ✅ Gestion des cas d'erreur

**Logique métier complexe :**
- Support de tous les jours de la semaine (DayOfWeek enum)
- Gestion des shifts de matin, soir, et nuit
- Shifts qui traversent minuit (ex: 22h00 → 06h00)
- Flag actif par défaut (true)
- Filtrage actif/inactif pour les requêtes

## Exécution des tests

### Tous les tests
```bash
mvn test
```

### Tests spécifiques
```bash
# Un service spécifique
mvn test -Dtest=StaffProfileImplTest

# Plusieurs services
mvn test -Dtest=DeliveryTaskImplTest,RouteImplTest

# Un test spécifique
mvn test -Dtest=StaffProfileImplTest#testCreate_Success
```

## Résultats des tests

```
Tests run: 115
Failures: 0
Errors: 0
Skipped: 0
Success rate: 100%
```

### Détails par service
| Service | Tests | Passed | Failed |
|---------|-------|--------|--------|
| StaffProfileImpl | 21 | 21 | 0 |
| DeliveryTaskImpl | 31 | 31 | 0 |
| RouteImpl | 30 | 30 | 0 |
| ShiftImpl | 32 | 32 | 0 |
| **TOTAL** | **115** | **115** | **0** |

## Couverture des tests

Les tests couvrent :
- ✅ **Opérations CRUD** : Create, Read, Update, Delete
- ✅ **Logique métier complexe** :
  - Workflow de statuts (DeliveryTask)
  - Priorité des coordonnées GPS (Route)
  - Gestion des horaires de travail (Shift)
  - Recherche et filtrage avancés
- ✅ **Validation des données** : Champs requis, contraintes d'unicité
- ✅ **Gestion des erreurs** : EntityNotFoundException, IllegalArgumentException
- ✅ **Cas limites** : Valeurs nulles, chaînes vides, données invalides
- ✅ **Insensibilité à la casse** : Recherches case-insensitive
- ✅ **Trimming** : Suppression des espaces

## Bonnes pratiques appliquées

1. **Isolation** : Utilisation de mocks pour isoler les dépendances
2. **Nomenclature claire** : Noms de tests descriptifs (testMethodName_Scenario_ExpectedResult)
3. **Arrange-Act-Assert** : Structure claire des tests
4. **Couverture complète** : Tests positifs et négatifs
5. **Vérifications** : Utilisation de verify() pour valider les interactions
6. **Setup** : Méthode @BeforeEach pour initialiser les données de test

## Notes importantes

- Les tests utilisent des mocks, donc **aucune base de données réelle n'est requise**
- Tous les tests sont **indépendants** et peuvent être exécutés dans n'importe quel ordre
- Les tests vérifient à la fois le **comportement** et les **interactions** avec les repositories
- La logique métier complexe est testée avec des scénarios réalistes

## Maintenance

Pour ajouter de nouveaux tests :
1. Créer une classe de test avec le suffixe `Test`
2. Utiliser `@ExtendWith(MockitoExtension.class)`
3. Mocker les dépendances avec `@Mock`
4. Injecter le service avec `@InjectMocks`
5. Initialiser les données de test dans `@BeforeEach`
6. Écrire des tests avec des noms descriptifs

## Auteur

Tests créés pour le projet AlzheimerApp - Patient Service
Date : Avril 2026
