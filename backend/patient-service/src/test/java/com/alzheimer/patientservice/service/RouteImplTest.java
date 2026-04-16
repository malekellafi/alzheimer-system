package com.alzheimer.patientservice.service;

import com.alzheimer.patientservice.dto.RouteRequestDTO;
import com.alzheimer.patientservice.dto.RouteResponseDTO;
import com.alzheimer.patientservice.entity.*;
import com.alzheimer.patientservice.repository.MealSlotRepo;
import com.alzheimer.patientservice.repository.RouteRepo;
import com.alzheimer.patientservice.repository.RouteStopRepo;
import com.alzheimer.patientservice.repository.StaffProfileRepo;
import com.alzheimer.patientservice.service.impl.RouteImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.persistence.EntityNotFoundException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RouteImplTest {

    @Mock
    private RouteRepo routeRepo;

    @Mock
    private MealSlotRepo mealSlotRepo;

    @Mock
    private StaffProfileRepo staffRepo;

    @Mock
    private RouteStopRepo routeStopRepo;

    @InjectMocks
    private RouteImpl routeService;

    private Route testRoute;
    private MealSlot testMealSlot;
    private StaffProfile testStaff;
    private RouteRequestDTO testRequestDTO;
    private Patient testPatient;
    private RouteStop testRouteStop;

    @BeforeEach
    void setUp() {
        // Setup test meal slot
        testMealSlot = new MealSlot();
        testMealSlot.setId(1L);
        testMealSlot.setTime(LocalTime.of(12, 0));
        testMealSlot.setMealType(MealType.LUNCH);
        testMealSlot.setLabel("Lunch");
        testMealSlot.setEnabled(true);

        // Setup test staff
        testStaff = new StaffProfile();
        testStaff.setId(1L);
        testStaff.setUsername("staff001");
        testStaff.setFullName("Jane Smith");

        // Setup test patient
        testPatient = new Patient();
        testPatient.setId(1L);
        testPatient.setPatientCode("PAT001");
        testPatient.setFirstName("John");
        testPatient.setLastName("Doe");
        testPatient.setLatitude(45.5017);
        testPatient.setLongitude(-73.5673);

        // Setup test route
        testRoute = new Route();
        testRoute.setId(1L);
        testRoute.setRouteDate(LocalDate.now());
        testRoute.setMealSlot(testMealSlot);
        testRoute.setStaff(testStaff);
        testRoute.setLabel("Morning Route");
        testRoute.setStatus(RouteStatus.PLANNED);
        testRoute.setActive(true);

        // Setup test route stop
        testRouteStop = new RouteStop();
        testRouteStop.setId(1L);
        testRouteStop.setRoute(testRoute);
        testRouteStop.setPatient(testPatient);
        testRouteStop.setStopOrder(1);
        testRouteStop.setStatus(StopStatus.PENDING);
        testRouteStop.setLatitude(45.5017);
        testRouteStop.setLongitude(-73.5673);

        // Setup test request DTO
        testRequestDTO = new RouteRequestDTO();
        testRequestDTO.setRouteDate(LocalDate.now());
        testRequestDTO.setMealSlotId(1L);
        testRequestDTO.setStaffId(1L);
        testRequestDTO.setLabel("Morning Route");
    }

    // ========== CREATE TESTS ==========

    @Test
    void testCreate_Success() {
        when(mealSlotRepo.findById(1L)).thenReturn(Optional.of(testMealSlot));
        when(staffRepo.findById(1L)).thenReturn(Optional.of(testStaff));
        when(routeRepo.save(any(Route.class))).thenReturn(testRoute);
        when(routeStopRepo.findByRouteIdOrderByStopOrderAsc(1L)).thenReturn(Arrays.asList());

        RouteResponseDTO result = routeService.create(testRequestDTO);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Morning Route", result.getLabel());
        verify(routeRepo, times(1)).save(any(Route.class));
    }

    @Test
    void testCreate_MealSlotNotFound_ThrowsException() {
        when(mealSlotRepo.findById(1L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> routeService.create(testRequestDTO));
        verify(routeRepo, never()).save(any());
    }

    @Test
    void testCreate_StaffNotFound_ThrowsException() {
        when(mealSlotRepo.findById(1L)).thenReturn(Optional.of(testMealSlot));
        when(staffRepo.findById(1L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> routeService.create(testRequestDTO));
        verify(routeRepo, never()).save(any());
    }

    @Test
    void testCreate_NullRouteDate_ThrowsException() {
        testRequestDTO.setRouteDate(null);

        assertThrows(IllegalArgumentException.class, () -> routeService.create(testRequestDTO));
        verify(routeRepo, never()).save(any());
    }

    @Test
    void testCreate_NullMealSlotId_ThrowsException() {
        testRequestDTO.setMealSlotId(null);

        assertThrows(IllegalArgumentException.class, () -> routeService.create(testRequestDTO));
        verify(routeRepo, never()).save(any());
    }

    @Test
    void testCreate_NullStaffId_ThrowsException() {
        testRequestDTO.setStaffId(null);

        assertThrows(IllegalArgumentException.class, () -> routeService.create(testRequestDTO));
        verify(routeRepo, never()).save(any());
    }

    // ========== UPDATE TESTS ==========

    @Test
    void testUpdate_Success() {
        testRequestDTO.setLabel("Updated Route");
        
        when(routeRepo.findById(1L)).thenReturn(Optional.of(testRoute));
        when(mealSlotRepo.findById(1L)).thenReturn(Optional.of(testMealSlot));
        when(staffRepo.findById(1L)).thenReturn(Optional.of(testStaff));
        when(routeStopRepo.findByRouteIdOrderByStopOrderAsc(1L)).thenReturn(Arrays.asList());

        RouteResponseDTO result = routeService.update(1L, testRequestDTO);

        assertNotNull(result);
        verify(routeRepo, times(1)).findById(1L);
    }

    @Test
    void testUpdate_PartialUpdate_Success() {
        RouteRequestDTO partialDTO = new RouteRequestDTO();
        partialDTO.setLabel("New Label Only");
        
        when(routeRepo.findById(1L)).thenReturn(Optional.of(testRoute));
        when(routeStopRepo.findByRouteIdOrderByStopOrderAsc(1L)).thenReturn(Arrays.asList());

        RouteResponseDTO result = routeService.update(1L, partialDTO);

        assertNotNull(result);
        verify(mealSlotRepo, never()).findById(anyLong());
        verify(staffRepo, never()).findById(anyLong());
    }

    @Test
    void testUpdate_RouteNotFound_ThrowsException() {
        when(routeRepo.findById(1L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> routeService.update(1L, testRequestDTO));
    }

    @Test
    void testUpdate_NewMealSlotNotFound_ThrowsException() {
        testRequestDTO.setMealSlotId(999L);
        
        when(routeRepo.findById(1L)).thenReturn(Optional.of(testRoute));
        when(mealSlotRepo.findById(999L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> routeService.update(1L, testRequestDTO));
    }

    @Test
    void testUpdate_NewStaffNotFound_ThrowsException() {
        testRequestDTO.setStaffId(999L);
        
        when(routeRepo.findById(1L)).thenReturn(Optional.of(testRoute));
        when(mealSlotRepo.findById(1L)).thenReturn(Optional.of(testMealSlot));
        when(staffRepo.findById(999L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> routeService.update(1L, testRequestDTO));
    }

    // ========== GET BY ID TESTS ==========

    @Test
    void testGetById_Success() {
        when(routeRepo.findById(1L)).thenReturn(Optional.of(testRoute));
        when(routeStopRepo.findByRouteIdOrderByStopOrderAsc(1L)).thenReturn(Arrays.asList());

        RouteResponseDTO result = routeService.getById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Morning Route", result.getLabel());
    }

    @Test
    void testGetById_WithStops_Success() {
        when(routeRepo.findById(1L)).thenReturn(Optional.of(testRoute));
        when(routeStopRepo.findByRouteIdOrderByStopOrderAsc(1L)).thenReturn(Arrays.asList(testRouteStop));

        RouteResponseDTO result = routeService.getById(1L);

        assertNotNull(result);
        assertNotNull(result.getStops());
        assertEquals(1, result.getStops().size());
    }

    @Test
    void testGetById_NotFound_ThrowsException() {
        when(routeRepo.findById(1L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> routeService.getById(1L));
    }

    // ========== GET ALL TESTS ==========

    @Test
    void testGetAll_Success() {
        Route route2 = new Route();
        route2.setId(2L);
        route2.setRouteDate(LocalDate.now());
        route2.setMealSlot(testMealSlot);
        route2.setStaff(testStaff);
        route2.setStatus(RouteStatus.IN_PROGRESS);

        when(routeRepo.findAll()).thenReturn(Arrays.asList(testRoute, route2));
        when(routeStopRepo.findByRouteIdOrderByStopOrderAsc(anyLong())).thenReturn(Arrays.asList());

        List<RouteResponseDTO> result = routeService.getAll();

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    void testGetAll_EmptyList() {
        when(routeRepo.findAll()).thenReturn(Arrays.asList());

        List<RouteResponseDTO> result = routeService.getAll();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ========== GET BY DATE TESTS ==========

    @Test
    void testGetByDate_Success() {
        LocalDate testDate = LocalDate.now();
        when(routeRepo.findByRouteDate(testDate)).thenReturn(Arrays.asList(testRoute));
        when(routeStopRepo.findByRouteIdOrderByStopOrderAsc(1L)).thenReturn(Arrays.asList());

        List<RouteResponseDTO> result = routeService.getByDate(testDate);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetByDate_NoResults() {
        LocalDate testDate = LocalDate.now().plusDays(10);
        when(routeRepo.findByRouteDate(testDate)).thenReturn(Arrays.asList());

        List<RouteResponseDTO> result = routeService.getByDate(testDate);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ========== GET BY STAFF TESTS ==========

    @Test
    void testGetByStaff_Success() {
        when(routeRepo.findByStaffId(1L)).thenReturn(Arrays.asList(testRoute));
        when(routeStopRepo.findByRouteIdOrderByStopOrderAsc(1L)).thenReturn(Arrays.asList());

        List<RouteResponseDTO> result = routeService.getByStaff(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    // ========== GET BY DATE AND STATUS TESTS ==========

    @Test
    void testGetByDateAndStatus_Success() {
        LocalDate testDate = LocalDate.now();
        when(routeRepo.findByRouteDateAndStatus(testDate, RouteStatus.PLANNED))
                .thenReturn(Arrays.asList(testRoute));
        when(routeStopRepo.findByRouteIdOrderByStopOrderAsc(1L)).thenReturn(Arrays.asList());

        List<RouteResponseDTO> result = routeService.getByDateAndStatus(testDate, RouteStatus.PLANNED);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetByDateAndStatus_DifferentStatus_NoResults() {
        LocalDate testDate = LocalDate.now();
        when(routeRepo.findByRouteDateAndStatus(testDate, RouteStatus.DONE))
                .thenReturn(Arrays.asList());

        List<RouteResponseDTO> result = routeService.getByDateAndStatus(testDate, RouteStatus.DONE);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ========== CHANGE STATUS TESTS (Business Logic) ==========

    @Test
    void testChangeStatus_ToInProgress_Success() {
        when(routeRepo.findById(1L)).thenReturn(Optional.of(testRoute));
        when(routeStopRepo.findByRouteIdOrderByStopOrderAsc(1L)).thenReturn(Arrays.asList());

        RouteResponseDTO result = routeService.changeStatus(1L, RouteStatus.IN_PROGRESS);

        assertNotNull(result);
        verify(routeRepo, times(1)).findById(1L);
    }

    @Test
    void testChangeStatus_ToCompleted_Success() {
        when(routeRepo.findById(1L)).thenReturn(Optional.of(testRoute));
        when(routeStopRepo.findByRouteIdOrderByStopOrderAsc(1L)).thenReturn(Arrays.asList());

        RouteResponseDTO result = routeService.changeStatus(1L, RouteStatus.DONE);

        assertNotNull(result);
    }

    @Test
    void testChangeStatus_ToCancelled_Success() {
        when(routeRepo.findById(1L)).thenReturn(Optional.of(testRoute));
        when(routeStopRepo.findByRouteIdOrderByStopOrderAsc(1L)).thenReturn(Arrays.asList());

        RouteResponseDTO result = routeService.changeStatus(1L, RouteStatus.CANCELLED);

        assertNotNull(result);
    }

    @Test
    void testChangeStatus_RouteNotFound_ThrowsException() {
        when(routeRepo.findById(1L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, 
            () -> routeService.changeStatus(1L, RouteStatus.DONE));
    }

    // ========== DELETE TESTS ==========

    @Test
    void testDelete_Success() {
        when(routeRepo.existsById(1L)).thenReturn(true);

        routeService.delete(1L);

        verify(routeRepo, times(1)).deleteById(1L);
    }

    @Test
    void testDelete_NotFound_ThrowsException() {
        when(routeRepo.existsById(1L)).thenReturn(false);

        assertThrows(EntityNotFoundException.class, () -> routeService.delete(1L));
        verify(routeRepo, never()).deleteById(anyLong());
    }

    // ========== ROUTE STOP COORDINATE LOGIC TESTS ==========

    @Test
    void testGetById_StopUsesPatientCoordinates() {
        testPatient.setLatitude(45.5017);
        testPatient.setLongitude(-73.5673);
        testRouteStop.setLatitude(40.0);
        testRouteStop.setLongitude(-70.0);
        
        when(routeRepo.findById(1L)).thenReturn(Optional.of(testRoute));
        when(routeStopRepo.findByRouteIdOrderByStopOrderAsc(1L)).thenReturn(Arrays.asList(testRouteStop));

        RouteResponseDTO result = routeService.getById(1L);

        assertNotNull(result);
        assertNotNull(result.getStops());
        assertEquals(1, result.getStops().size());
        // Should use patient coordinates, not stop coordinates
        assertEquals(45.5017, result.getStops().get(0).getLatitude());
        assertEquals(-73.5673, result.getStops().get(0).getLongitude());
    }

    @Test
    void testGetById_StopFallsBackToStopCoordinates() {
        testPatient.setLatitude(null);
        testPatient.setLongitude(null);
        testRouteStop.setLatitude(40.0);
        testRouteStop.setLongitude(-70.0);
        
        when(routeRepo.findById(1L)).thenReturn(Optional.of(testRoute));
        when(routeStopRepo.findByRouteIdOrderByStopOrderAsc(1L)).thenReturn(Arrays.asList(testRouteStop));

        RouteResponseDTO result = routeService.getById(1L);

        assertNotNull(result);
        assertNotNull(result.getStops());
        assertEquals(1, result.getStops().size());
        // Should fall back to stop coordinates
        assertEquals(40.0, result.getStops().get(0).getLatitude());
        assertEquals(-70.0, result.getStops().get(0).getLongitude());
    }

    // ========== MULTIPLE STOPS ORDERING TESTS ==========

    @Test
    void testGetById_MultipleStopsOrderedCorrectly() {
        RouteStop stop2 = new RouteStop();
        stop2.setId(2L);
        stop2.setRoute(testRoute);
        stop2.setPatient(testPatient);
        stop2.setStopOrder(2);
        stop2.setStatus(StopStatus.PENDING);

        RouteStop stop3 = new RouteStop();
        stop3.setId(3L);
        stop3.setRoute(testRoute);
        stop3.setPatient(testPatient);
        stop3.setStopOrder(3);
        stop3.setStatus(StopStatus.PENDING);

        when(routeRepo.findById(1L)).thenReturn(Optional.of(testRoute));
        when(routeStopRepo.findByRouteIdOrderByStopOrderAsc(1L))
                .thenReturn(Arrays.asList(testRouteStop, stop2, stop3));

        RouteResponseDTO result = routeService.getById(1L);

        assertNotNull(result);
        assertNotNull(result.getStops());
        assertEquals(3, result.getStops().size());
        assertEquals(1, result.getStops().get(0).getStopOrder());
        assertEquals(2, result.getStops().get(1).getStopOrder());
        assertEquals(3, result.getStops().get(2).getStopOrder());
    }
}
