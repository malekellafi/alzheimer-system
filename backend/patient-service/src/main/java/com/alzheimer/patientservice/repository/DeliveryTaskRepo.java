package com.alzheimer.patientservice.repository;

import com.alzheimer.patientservice.entity.DeliveryStatus;
import com.alzheimer.patientservice.entity.DeliveryTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface DeliveryTaskRepo extends JpaRepository<DeliveryTask, Long> {

    List<DeliveryTask> findByDeliveryDate(LocalDate deliveryDate);

    List<DeliveryTask> findByPatientId(Long patientId);

    List<DeliveryTask> findByAssignedStaffId(Long assignedStaffId);

    List<DeliveryTask> findByAssignedStaffIdAndDeliveryDate(Long assignedStaffId, LocalDate deliveryDate);

    List<DeliveryTask> findByDeliveryDateAndStatus(LocalDate deliveryDate, DeliveryStatus status);

    @org.springframework.data.jpa.repository.Modifying(flushAutomatically = true, clearAutomatically = true)
    @org.springframework.data.jpa.repository.Query("DELETE FROM DeliveryTask d WHERE d.patientId = :patientId")
    void deleteByPatientId(@org.springframework.data.repository.query.Param("patientId") Long patientId);
}
