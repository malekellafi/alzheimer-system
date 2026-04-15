package com.alzheimer.patientservice.service.impl;

import com.alzheimer.patientservice.dto.ChatbotAskRequestDTO;
import com.alzheimer.patientservice.dto.ChatbotAskResponseDTO;
import com.alzheimer.patientservice.dto.ChatbotQuestionDTO;
import com.alzheimer.patientservice.entity.DeliveryStatus;
import com.alzheimer.patientservice.entity.DeliveryTask;
import com.alzheimer.patientservice.entity.Patient;
import com.alzheimer.patientservice.entity.Route;
import com.alzheimer.patientservice.entity.RouteStatus;
import com.alzheimer.patientservice.entity.RouteStop;
import com.alzheimer.patientservice.entity.Shift;
import com.alzheimer.patientservice.entity.StaffProfile;
import com.alzheimer.patientservice.repository.DeliveryTaskRepo;
import com.alzheimer.patientservice.repository.PatientRepository;
import com.alzheimer.patientservice.repository.RouteRepo;
import com.alzheimer.patientservice.repository.RouteStopRepo;
import com.alzheimer.patientservice.repository.ShiftRepo;
import com.alzheimer.patientservice.repository.StaffProfileRepo;
import com.alzheimer.patientservice.service.ILivreurChatbotService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class LivreurChatbotServiceImpl implements ILivreurChatbotService {

    private final PatientRepository patientRepository;
    private final StaffProfileRepo staffProfileRepo;
    private final RouteRepo routeRepo;
    private final RouteStopRepo routeStopRepo;
    private final ShiftRepo shiftRepo;
    private final DeliveryTaskRepo deliveryTaskRepo;
    private final ObjectMapper objectMapper;

    public LivreurChatbotServiceImpl(
            PatientRepository patientRepository,
            StaffProfileRepo staffProfileRepo,
            RouteRepo routeRepo,
            RouteStopRepo routeStopRepo,
            ShiftRepo shiftRepo,
            DeliveryTaskRepo deliveryTaskRepo,
            ObjectMapper objectMapper) {
        this.patientRepository = patientRepository;
        this.staffProfileRepo = staffProfileRepo;
        this.routeRepo = routeRepo;
        this.routeStopRepo = routeStopRepo;
        this.shiftRepo = shiftRepo;
        this.deliveryTaskRepo = deliveryTaskRepo;
        this.objectMapper = objectMapper;
    }

    @Value("${gemini.api.key:}")
    private String geminiApiKey;

    @Value("${gemini.model:gemini-1.5-flash}")
    private String geminiModel;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final Map<String, String> QUESTION_LABELS;

    private static final Map<String, String> QUESTION_INSTRUCTIONS;

    static {
        Map<String, String> labels = new LinkedHashMap<String, String>();
        labels.put("TODAY_DELIVERY_SUMMARY", "Quel est le statut des livraisons aujourd'hui ?");
        labels.put("PENDING_PATIENTS", "Quels patients restent a livrer aujourd'hui ?");
        labels.put("ROUTES_PROGRESS", "Quel est l'etat des tournees du jour ?");
        labels.put("STAFF_AVAILABILITY", "Quel personnel est disponible aujourd'hui ?");
        QUESTION_LABELS = Collections.unmodifiableMap(labels);

        Map<String, String> instructions = new LinkedHashMap<String, String>();
        instructions.put("TODAY_DELIVERY_SUMMARY",
                "Donne un resume court des livraisons du jour avec les chiffres cles et une priorite d'action.");
        instructions.put("PENDING_PATIENTS",
                "Liste les patients restants a livrer aujourd'hui et suggere une priorisation pratique.");
        instructions.put("ROUTES_PROGRESS",
                "Explique l'avancement des tournees du jour (planifiees, en cours, terminees) et propose le prochain focus.");
        instructions.put("STAFF_AVAILABILITY",
                "Resumee la disponibilite du personnel aujourd'hui et indique si la capacite semble suffisante.");
        QUESTION_INSTRUCTIONS = Collections.unmodifiableMap(instructions);
    }

    @Override
    public List<ChatbotQuestionDTO> getPredefinedQuestions() {
        List<ChatbotQuestionDTO> questions = new ArrayList<ChatbotQuestionDTO>();
        for (Map.Entry<String, String> entry : QUESTION_LABELS.entrySet()) {
            questions.add(ChatbotQuestionDTO.builder()
                    .key(entry.getKey())
                    .label(entry.getValue())
                    .build());
        }
        return questions;
    }

    @Override
    public ChatbotAskResponseDTO askPredefinedQuestion(ChatbotAskRequestDTO request) {
        if (request == null || request.getQuestionKey() == null || request.getQuestionKey().trim().isEmpty()) {
            throw new IllegalArgumentException("questionKey is required.");
        }

        String normalizedKey = request.getQuestionKey().trim().toUpperCase();
        String questionLabel = QUESTION_LABELS.get(normalizedKey);

        if (questionLabel == null) {
            throw new IllegalArgumentException("Unknown questionKey: " + normalizedKey);
        }

        String operationalSnapshot = buildOperationalSnapshot(request.getStaffUsername());
        String instruction = QUESTION_INSTRUCTIONS.get(normalizedKey);

        String answer = generateAnswer(normalizedKey, questionLabel, instruction, operationalSnapshot);

        return ChatbotAskResponseDTO.builder()
                .questionKey(normalizedKey)
                .questionLabel(questionLabel)
                .answer(answer)
                .generatedAt(LocalDateTime.now())
                .build();
    }

    private String buildOperationalSnapshot(String staffUsername) {
        LocalDate today = LocalDate.now();
        Long selectedStaffId = null;

        if (staffUsername != null && !staffUsername.trim().isEmpty()) {
            StaffProfile staff = staffProfileRepo.findByUsernameIgnoreCase(staffUsername.trim())
                    .orElseThrow(() -> new IllegalArgumentException("Staff not found with username: " + staffUsername));
            selectedStaffId = staff.getId();
        }

        long totalPatients = patientRepository.count();
        List<StaffProfile> activeStaff = staffProfileRepo.findByActiveTrue();
        List<Shift> shiftsToday = shiftRepo.findByDayOfWeek(today.getDayOfWeek()).stream()
                .filter(s -> Boolean.TRUE.equals(s.getActive()))
                .collect(Collectors.toList());

        List<Route> routesToday = routeRepo.findByRouteDate(today);
        if (selectedStaffId != null) {
            final Long staffFilter = selectedStaffId;
            routesToday = routesToday.stream()
                    .filter(route -> route.getStaff() != null && staffFilter.equals(route.getStaff().getId()))
                    .collect(Collectors.toList());
        }

        List<DeliveryTask> tasksToday = deliveryTaskRepo.findByDeliveryDate(today);
        if (selectedStaffId != null) {
            final Long staffFilter = selectedStaffId;
            tasksToday = tasksToday.stream()
                    .filter(task -> staffFilter.equals(task.getAssignedStaffId()))
                    .collect(Collectors.toList());
        }

        Map<RouteStatus, Long> routeStatusCount = routesToday.stream()
                .collect(Collectors.groupingBy(
                        route -> route.getStatus() != null ? route.getStatus() : RouteStatus.PLANNED,
                        Collectors.counting()));

        Map<DeliveryStatus, Long> taskStatusCount = tasksToday.stream()
                .collect(Collectors.groupingBy(
                        task -> task.getStatus() != null ? task.getStatus() : DeliveryStatus.PLANNED,
                        Collectors.counting()));

        List<Long> pendingPatientIds = tasksToday.stream()
                .filter(task -> task.getPatientId() != null)
                .filter(task -> task.getStatus() != DeliveryStatus.DELIVERED)
                .filter(task -> task.getStatus() != DeliveryStatus.CANCELLED)
                .map(DeliveryTask::getPatientId)
                .distinct()
                .collect(Collectors.toList());

        Map<Long, String> patientNamesById = patientRepository.findAllById(pendingPatientIds).stream()
                .collect(Collectors.toMap(Patient::getId, p -> p.getFirstName() + " " + p.getLastName()));

        List<String> pendingPatients = pendingPatientIds.stream()
                .map(patientNamesById::get)
                .filter(name -> name != null && !name.trim().isEmpty())
                .collect(Collectors.toList());

        long totalStops = 0;
        long deliveredStops = 0;
        for (Route route : routesToday) {
            List<RouteStop> stops = routeStopRepo.findByRouteIdOrderByStopOrderAsc(route.getId());
            totalStops += stops.size();
            deliveredStops += stops.stream().filter(s -> "DELIVERED".equals(String.valueOf(s.getStatus()))).count();
        }

        Set<String> staffWithShift = shiftsToday.stream()
                .map(Shift::getStaff)
                .filter(s -> s != null && s.getUsername() != null)
                .map(StaffProfile::getUsername)
                .collect(Collectors.toSet());

        StringBuilder snapshot = new StringBuilder();
        snapshot.append("Date: ").append(today.format(DATE_FORMATTER)).append("\n");
        if (selectedStaffId != null) {
            snapshot.append("Filtre staff: ").append(Optional.ofNullable(staffUsername).orElse("N/A")).append("\n");
        }
        snapshot.append("Patients total: ").append(totalPatients).append("\n");
        snapshot.append("Staff actif total: ").append(activeStaff.size()).append("\n");
        snapshot.append("Staff avec shift aujourd'hui: ").append(staffWithShift.size()).append("\n");

        snapshot.append("Routes aujourd'hui: ").append(routesToday.size()).append("\n");
        snapshot.append("Routes PLANNED: ").append(routeStatusCount.getOrDefault(RouteStatus.PLANNED, 0L)).append("\n");
        snapshot.append("Routes IN_PROGRESS: ").append(routeStatusCount.getOrDefault(RouteStatus.IN_PROGRESS, 0L)).append("\n");
        snapshot.append("Routes DONE: ").append(routeStatusCount.getOrDefault(RouteStatus.DONE, 0L)).append("\n");
        snapshot.append("Routes CANCELLED: ").append(routeStatusCount.getOrDefault(RouteStatus.CANCELLED, 0L)).append("\n");

        snapshot.append("Stops total: ").append(totalStops).append("\n");
        snapshot.append("Stops livres: ").append(deliveredStops).append("\n");

        snapshot.append("Livraisons aujourd'hui: ").append(tasksToday.size()).append("\n");
        snapshot.append("Tasks PLANNED: ").append(taskStatusCount.getOrDefault(DeliveryStatus.PLANNED, 0L)).append("\n");
        snapshot.append("Tasks CONFIRMED: ").append(taskStatusCount.getOrDefault(DeliveryStatus.CONFIRMED, 0L)).append("\n");
        snapshot.append("Tasks DELIVERED: ").append(taskStatusCount.getOrDefault(DeliveryStatus.DELIVERED, 0L)).append("\n");
        snapshot.append("Tasks MISSED: ").append(taskStatusCount.getOrDefault(DeliveryStatus.MISSED, 0L)).append("\n");
        snapshot.append("Tasks CANCELLED: ").append(taskStatusCount.getOrDefault(DeliveryStatus.CANCELLED, 0L)).append("\n");

        snapshot.append("Patients restants (max 10): ");
        if (pendingPatients.isEmpty()) {
            snapshot.append("Aucun");
        } else {
            snapshot.append(pendingPatients.stream().limit(10).collect(Collectors.joining(", ")));
        }
        snapshot.append("\n");

        return snapshot.toString();
    }

    private String generateAnswer(String questionKey, String questionLabel, String instruction, String snapshot) {
        String deterministicAnswer = buildQuestionSpecificAnswer(questionKey, snapshot);

        if (geminiApiKey == null || geminiApiKey.trim().isEmpty()) {
            return deterministicAnswer;
        }

        String prompt = buildPrompt(questionLabel, instruction, snapshot, deterministicAnswer);

        try {
            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> body = new HashMap<String, Object>();

            Map<String, Object> part = new HashMap<String, Object>();
            part.put("text", prompt);

            Map<String, Object> content = new HashMap<String, Object>();
            content.put("parts", Collections.singletonList(part));

            body.put("contents", Collections.singletonList(content));

            Map<String, Object> generationConfig = new HashMap<String, Object>();
            generationConfig.put("temperature", 0.2);
            generationConfig.put("maxOutputTokens", 250);
            body.put("generationConfig", generationConfig);

            String url = "https://generativelanguage.googleapis.com/v1beta/models/"
                    + geminiModel + ":generateContent?key=" + geminiApiKey;

            HttpEntity<Map<String, Object>> request = new HttpEntity<Map<String, Object>>(body, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);

            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                return deterministicAnswer;
            }

            JsonNode root = objectMapper.readTree(response.getBody());
            String parsedAnswer = parseGeminiAnswer(root);

            if (parsedAnswer == null || parsedAnswer.trim().isEmpty()) {
                return deterministicAnswer;
            }

            return parsedAnswer.trim();
        } catch (Exception ex) {
            return deterministicAnswer;
        }
    }

    private String parseGeminiAnswer(JsonNode root) {
        if (root == null) {
            return null;
        }

        JsonNode candidates = root.get("candidates");
        if (candidates == null || !candidates.isArray() || candidates.size() == 0) {
            return null;
        }

        JsonNode firstCandidate = candidates.get(0);
        JsonNode content = firstCandidate.get("content");
        if (content == null) {
            return null;
        }

        JsonNode parts = content.get("parts");
        if (parts == null || !parts.isArray()) {
            return null;
        }

        StringBuilder text = new StringBuilder();
        for (JsonNode part : parts) {
            JsonNode partText = part.get("text");
            if (partText != null) {
                text.append(partText.asText()).append("\n");
            }
        }

        return text.toString();
    }

    private String buildPrompt(String questionLabel, String instruction, String snapshot, String deterministicAnswer) {
        return "Tu es un assistant operationnel pour un livreur d'une application de sante. "
                + "Reformule uniquement la reponse de base ci-dessous en francais clair. "
                + "Conserve strictement les memes chiffres, noms et faits. "
                + "Maximum 6 lignes. Ne pas ajouter d'information nouvelle.\n\n"
                + "Question choisie: " + questionLabel + "\n"
                + "Consigne: " + instruction + "\n\n"
                + "Donnees de reference:\n" + snapshot + "\n"
                + "Reponse de base a reformuler:\n" + deterministicAnswer;
    }

    private String buildQuestionSpecificAnswer(String questionKey, String snapshot) {
        long tasksPlanned = extractLong(snapshot, "Tasks PLANNED:");
        long tasksConfirmed = extractLong(snapshot, "Tasks CONFIRMED:");
        long tasksDelivered = extractLong(snapshot, "Tasks DELIVERED:");
        long tasksMissed = extractLong(snapshot, "Tasks MISSED:");
        long tasksCancelled = extractLong(snapshot, "Tasks CANCELLED:");

        long routesPlanned = extractLong(snapshot, "Routes PLANNED:");
        long routesInProgress = extractLong(snapshot, "Routes IN_PROGRESS:");
        long routesDone = extractLong(snapshot, "Routes DONE:");
        long routesCancelled = extractLong(snapshot, "Routes CANCELLED:");

        long stopsTotal = extractLong(snapshot, "Stops total:");
        long stopsDelivered = extractLong(snapshot, "Stops livres:");

        long activeStaff = extractLong(snapshot, "Staff actif total:");
        long staffWithShift = extractLong(snapshot, "Staff avec shift aujourd'hui:");

        String pendingPatientsRaw = extractString(snapshot, "Patients restants (max 10):");
        List<String> pendingPatients = new ArrayList<String>();
        if (pendingPatientsRaw != null && !pendingPatientsRaw.trim().isEmpty()
                && !"Aucun".equalsIgnoreCase(pendingPatientsRaw.trim())) {
            pendingPatients = Arrays.stream(pendingPatientsRaw.split(","))
                    .map(String::trim)
                    .filter(s -> s != null && !s.isEmpty())
                    .collect(Collectors.toList());
        }

        if ("TODAY_DELIVERY_SUMMARY".equals(questionKey)) {
            long remaining = tasksPlanned + tasksConfirmed + tasksMissed;
            return "Resume livraisons du jour:\n"
                    + "- Livrees: " + tasksDelivered + "\n"
                    + "- Restantes (planifiees/confirmees/en retard): " + remaining + "\n"
                    + "- Annulees: " + tasksCancelled + "\n"
                    + "Action: prioriser les livraisons confirmees puis les planifiees.";
        }

        if ("PENDING_PATIENTS".equals(questionKey)) {
            if (pendingPatients.isEmpty()) {
                return "Patients restants aujourd'hui: aucun patient en attente de livraison.";
            }
            return "Patients restants a livrer aujourd'hui (" + pendingPatients.size() + "):\n"
                    + "- " + pendingPatients.stream().limit(10).collect(Collectors.joining("\n- ")) + "\n"
                    + "Action: traiter en priorite les patients avec livraison confirmee.";
        }

        if ("ROUTES_PROGRESS".equals(questionKey)) {
            String progression;
            if (stopsTotal <= 0) {
                progression = "aucun stop planifie";
            } else {
                long percent = (stopsDelivered * 100) / stopsTotal;
                progression = stopsDelivered + "/" + stopsTotal + " stops livres (" + percent + "%)";
            }

            return "Etat des tournees du jour:\n"
                    + "- Planifiees: " + routesPlanned + "\n"
                    + "- En cours: " + routesInProgress + "\n"
                    + "- Terminees: " + routesDone + "\n"
                    + "- Annulees: " + routesCancelled + "\n"
                    + "Progression globale: " + progression + ".";
        }

        if ("STAFF_AVAILABILITY".equals(questionKey)) {
            long staffWithoutShift = Math.max(activeStaff - staffWithShift, 0);
            return "Disponibilite du personnel aujourd'hui:\n"
                    + "- Staff actif total: " + activeStaff + "\n"
                    + "- Staff avec shift: " + staffWithShift + "\n"
                    + "- Staff actif sans shift: " + staffWithoutShift + "\n"
                    + "Action: affecter en priorite le staff sans shift si la charge augmente.";
        }

        return "Question non reconnue. Merci de choisir une question predefinie.";
    }

    private long extractLong(String snapshot, String key) {
        String value = extractString(snapshot, key);
        if (value == null || value.trim().isEmpty()) {
            return 0L;
        }
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException ex) {
            return 0L;
        }
    }

    private String extractString(String snapshot, String key) {
        if (snapshot == null || key == null) {
            return null;
        }
        String[] lines = snapshot.split("\\n");
        for (String line : lines) {
            if (line != null && line.startsWith(key)) {
                return line.substring(key.length()).trim();
            }
        }
        return null;
    }
}
