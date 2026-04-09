package com.alzheimer.patientservice.entity;

import lombok.*;
import lombok.experimental.FieldDefaults;

import javax.persistence.*;
import java.io.Serializable;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MealSlot implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    LocalTime time;

    @Enumerated(EnumType.STRING)
    MealType mealType;

    @Builder.Default
    Boolean enabled = true;

    String label;

    @OneToMany(mappedBy = "mealSlot", cascade = CascadeType.ALL)
    @Builder.Default
    List<DeliveryTask> tasks = new ArrayList<>();
}
