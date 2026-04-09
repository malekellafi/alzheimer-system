package com.alzheimer.patientservice.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

import javax.validation.constraints.NotNull;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LocationUpdateDTO {

    @NotNull(message = "staffId is required")
    Long staffId;

    @NotNull(message = "routeId is required")
    Long routeId;

    @NotNull(message = "latitude is required")
    Double latitude;

    @NotNull(message = "longitude is required")
    Double longitude;
}
