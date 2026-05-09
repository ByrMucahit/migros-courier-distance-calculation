package org.example.migroscourierdistancecalculation.observer;

import org.example.migroscourierdistancecalculation.dto.Store;

import java.time.LocalDateTime;

public interface StoreEntryObserver {
    void onStoreEntry(String courierId, Store store, LocalDateTime time);
}
