package com.alzheimer.patientservice.repository;

import com.alzheimer.patientservice.entity.Route;
import com.alzheimer.patientservice.entity.RouteStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface RouteRepo extends JpaRepository<Route, Long> {
    List<Route> findByRouteDate(LocalDate routeDate);

    List<Route> findByStaffId(Long staffId);

    List<Route> findByRouteDateAndStatus(LocalDate routeDate, RouteStatus status);
}
