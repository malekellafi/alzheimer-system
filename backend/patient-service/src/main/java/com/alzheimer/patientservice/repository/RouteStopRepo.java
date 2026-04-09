package com.alzheimer.patientservice.repository;

import com.alzheimer.patientservice.entity.RouteStop;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RouteStopRepo extends JpaRepository<RouteStop, Long> {
    List<RouteStop> findByRouteIdOrderByStopOrderAsc(Long routeId);

    List<RouteStop> findByPatientId(Long patientId);

    @org.springframework.data.jpa.repository.Modifying(flushAutomatically = true, clearAutomatically = true)
    @org.springframework.data.jpa.repository.Query("DELETE FROM RouteStop rs WHERE rs.patient.id = :patientId")
    void deleteByPatientId(@org.springframework.data.repository.query.Param("patientId") Long patientId);
}
