package org.example.migroscourierdistancecalculation.dao.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "courier_location")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourierLocation extends BaseEntity{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long courierId;

    @Column(nullable = false)
    private double lat;
    @Column(nullable = false)
    private double lng;

    @Column(nullable = false)
    private LocalDateTime timestamp;
}
