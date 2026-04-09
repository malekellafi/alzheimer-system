package com.alzheimer.patientservice.entity;

import javax.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;

@Entity
@Table(name = "patients")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Patient implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(nullable = false, unique = true)
    String patientCode;

    @Column(nullable = false)
    String firstName;

    @Column(nullable = false)
    String lastName;

    Integer age;

    // GPS coordinates for map display (optional)
    Double latitude;
    Double longitude;
}
