package com.alzheimer.patientservice.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LocationResponseDTO {

    Long id;
    Long staffId;
    Long routeId;
    Double latitude;
    Double longitude;
    LocalDateTime timestamp;
}
