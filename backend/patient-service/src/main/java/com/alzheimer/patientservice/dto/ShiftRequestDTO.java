package com.alzheimer.patientservice.dto;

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
public class ShiftRequestDTO {
    @javax.validation.constraints.NotNull(message = "Staff ID is required")
    private Long staffId;

    @javax.validation.constraints.NotNull(message = "Day of week is required")
    private DayOfWeek dayOfWeek;

    @javax.validation.constraints.NotNull(message = "Start time is required")
    private LocalTime startTime;

    @javax.validation.constraints.NotNull(message = "End time is required")
    private LocalTime endTime;

    private Boolean active;
}
