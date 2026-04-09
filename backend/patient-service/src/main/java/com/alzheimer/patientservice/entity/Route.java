package com.alzheimer.patientservice.entity;

import lombok.*;
import lombok.experimental.FieldDefaults;

import javax.persistence.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Route implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    LocalDate routeDate;

    @ManyToOne
    MealSlot mealSlot;

    @ManyToOne
    StaffProfile staff;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    RouteStatus status = RouteStatus.PLANNED;

    @Builder.Default
    Boolean active = true;

    String label;

    @OneToMany(mappedBy = "route", cascade = CascadeType.ALL, orphanRemoval = true)
    List<RouteStop> stops = new ArrayList<>();
}
