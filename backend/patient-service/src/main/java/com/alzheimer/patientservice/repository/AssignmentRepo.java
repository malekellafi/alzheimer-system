package com.alzheimer.patientservice.repository;

import com.alzheimer.patientservice.entity.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AssignmentRepo extends JpaRepository<Assignment, Long> {

    List<Assignment> findByPatient_Id(Long patientId);

    List<Assignment> findByStaff_Id(Long staffId);

    List<Assignment> findByStaff_IdAndActiveTrue(Long staffId);

    List<Assignment> findByPatient_IdAndActiveTrue(Long patientId);

    boolean existsByStaff_IdAndPatient_IdAndActiveTrue(Long staffId, Long patientId);

    @org.springframework.data.jpa.repository.Modifying(flushAutomatically = true, clearAutomatically = true)
    @org.springframework.data.jpa.repository.Query("DELETE FROM Assignment a WHERE a.patient.id = :patientId")
    void deleteByPatientId(@org.springframework.data.repository.query.Param("patientId") Long patientId);
}
