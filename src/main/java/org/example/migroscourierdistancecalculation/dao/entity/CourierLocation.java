package org.example.migroscourierdistancecalculation.dao.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "courier_location")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourierLocation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String courierId;

    private double lat;
    private double lng;

    @Column(nullable = false)
    private LocalDateTime timestamp;
}
