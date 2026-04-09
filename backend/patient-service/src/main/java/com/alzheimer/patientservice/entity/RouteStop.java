package com.alzheimer.patientservice.entity;

import lombok.*;
import lombok.experimental.FieldDefaults;

import javax.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RouteStop implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @ManyToOne
    Route route;

    @ManyToOne
    @JoinColumn(nullable = false)
    Patient patient;

    @Column(nullable = false)
    Integer stopOrder;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    StopStatus status = StopStatus.PENDING;

    LocalDateTime deliveredAt;

    @Column(length = 200)
    String notes;

    // Optional delivery address coordinates
    Double latitude;
    Double longitude;
}
