package com.alzheimer.patientservice.entity;

import lombok.*;
import lombok.experimental.FieldDefaults;

import javax.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "location_updates", indexes = {
        @Index(name = "idx_loc_staff_route", columnList = "staffId, routeId"),
        @Index(name = "idx_loc_route_ts", columnList = "routeId, timestamp")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LocationUpdate implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(nullable = false)
    Long staffId;

    @Column(nullable = false)
    Long routeId;

    @Column(nullable = false)
    Double latitude;

    @Column(nullable = false)
    Double longitude;

    @Column(nullable = false, updatable = false)
    @Builder.Default
    LocalDateTime timestamp = LocalDateTime.now();
}
