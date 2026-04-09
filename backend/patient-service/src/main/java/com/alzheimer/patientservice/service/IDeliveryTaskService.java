package com.alzheimer.patientservice.service;

import com.alzheimer.patientservice.dto.DeliveryTaskRequestDTO;
import com.alzheimer.patientservice.dto.DeliveryTaskResponseDTO;
import com.alzheimer.patientservice.entity.DeliveryStatus;

import java.time.LocalDate;
import java.util.List;

public interface IDeliveryTaskService {
    DeliveryTaskResponseDTO create(DeliveryTaskRequestDTO dto);

    DeliveryTaskResponseDTO update(Long id, DeliveryTaskRequestDTO dto);

    DeliveryTaskResponseDTO getById(Long id);

    List<DeliveryTaskResponseDTO> getAll();

    List<DeliveryTaskResponseDTO> getByDate(LocalDate date);

    List<DeliveryTaskResponseDTO> getByPatient(String patientCode);

    List<DeliveryTaskResponseDTO> getByStaff(String assignedStaffUsername);

    List<DeliveryTaskResponseDTO> getByDateAndStatus(LocalDate date, DeliveryStatus status);

    DeliveryTaskResponseDTO confirm(Long id);

    DeliveryTaskResponseDTO markDelivered(Long id);

    void delete(Long id);
}
