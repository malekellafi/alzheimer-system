package com.alzheimer.patientservice.dto;

import com.alzheimer.patientservice.entity.MealType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.DayOfWeek;
import java.time.LocalTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MealSlotRequestDTO {
    @javax.validation.constraints.NotNull(message = "Time is required")
    private LocalTime time;

    @javax.validation.constraints.NotNull(message = "Meal type is required")
    private MealType mealType;
}
