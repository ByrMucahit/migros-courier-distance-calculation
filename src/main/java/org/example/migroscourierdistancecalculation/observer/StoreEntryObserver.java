package org.example.migroscourierdistancecalculation.observer;

import org.example.migroscourierdistancecalculation.dto.Store;

import java.time.LocalDateTime;

public interface StoreEntryObserver {
    void onStoreEntry(Long courierId, Store store, LocalDateTime time);
}
