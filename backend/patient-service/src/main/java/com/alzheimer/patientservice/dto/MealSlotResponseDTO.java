package com.alzheimer.patientservice.dto;

import com.alzheimer.patientservice.entity.MealType;
import lombok.*;

import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MealSlotResponseDTO {
    private Long id;
    private LocalTime time;
    private MealType mealType;
    private Boolean enabled;
}
