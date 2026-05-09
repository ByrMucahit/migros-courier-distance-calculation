package org.example.migroscourierdistancecalculation.dao.repository;

import org.example.migroscourierdistancecalculation.dao.entity.StoreEntryLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface StoreEntryLogRepository extends JpaRepository<StoreEntryLog, Long> {
    @Query("""
        SELECT COUNT(s) > 0 FROM StoreEntryLog s
        WHERE s.courierId  = :courierId
        AND   s.storeName  = :storeName
        AND   s.entryTime >= :cooldownStart
    """)
    boolean existsRecentEntry(
            @Param("courierId")     String courierId,
            @Param("storeName")     String storeName,
            @Param("cooldownStart") LocalDateTime cooldownStart
    );
}
