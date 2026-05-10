package org.example.migroscourierdistancecalculation.dao.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "store_entry_log")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class StoreEntryLog extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long courierId;

    @Column(nullable = false)
    private String storeName;

    @Column(nullable = false)
    private LocalDateTime entryTime;
}
