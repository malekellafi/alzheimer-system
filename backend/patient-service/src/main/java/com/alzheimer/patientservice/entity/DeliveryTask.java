package com.alzheimer.patientservice.entity;

import lombok.*;
import lombok.experimental.FieldDefaults;

import javax.persistence.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)

public class DeliveryTask implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long patientId;

    private LocalDate deliveryDate;

    private LocalTime plannedTime;

    @Enumerated(EnumType.STRING)
    private DeliveryStatus status = DeliveryStatus.PLANNED;

    private Long assignedStaffId;

    private LocalDateTime confirmedAt;

    private LocalDateTime deliveredAt;

    @Column(columnDefinition = "TEXT")
    private String notes;
    @ManyToOne
    private MealSlot mealSlot;

}

