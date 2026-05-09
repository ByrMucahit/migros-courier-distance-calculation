package org.example.migroscourierdistancecalculation.observer;

import org.example.migroscourierdistancecalculation.dao.entity.StoreEntryLog;
import org.example.migroscourierdistancecalculation.dao.repository.StoreEntryLogRepository;
import org.example.migroscourierdistancecalculation.dto.Store;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class StoreEntryLogger implements StoreEntryObserver{
    private static final Logger log = LoggerFactory.getLogger(StoreEntryLogger.class);
    @Autowired
    private StoreEntryLogRepository entryLogRepository;

    @Override
    public void onStoreEntry(String courierId, Store store, LocalDateTime time) {
        StoreEntryLog entryLog = new StoreEntryLog();
        entryLog.setCourierId(courierId);
        entryLog.setStoreName(store.getName());
        entryLog.setEntryTime(time);
        entryLogRepository.save(entryLog);

        log.info("[STORE ENTRY] Kurye: {} → Mağaza: {} → Zaman: {}",
                courierId, store.getName(), time);
    }
    }

