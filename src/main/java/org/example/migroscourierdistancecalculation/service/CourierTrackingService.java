package org.example.migroscourierdistancecalculation.service;

import org.example.migroscourierdistancecalculation.core.distance.DistanceCalculator;
import org.example.migroscourierdistancecalculation.dao.entity.CourierLocation;
import org.example.migroscourierdistancecalculation.dao.repository.CourierLocationRepository;
import org.example.migroscourierdistancecalculation.dao.repository.StoreEntryLogRepository;
import org.example.migroscourierdistancecalculation.dto.Store;
import org.example.migroscourierdistancecalculation.observer.StoreEntryObserver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CourierTrackingService {
    private static final double STORE_RADIUS_METERS  = 100.0;
    private static final long   REENTRY_COOLDOWN_MIN = 1;

    private static final Logger log = LoggerFactory.getLogger(CourierTrackingService.class);

    @Autowired
    private DistanceCalculator distanceCalculator;

    @Autowired
    private CourierLocationRepository locationRepository;
    @Autowired
    private StoreEntryLogRepository storeEntryLogRepository;

    @Autowired
    private List<StoreEntryObserver> observers;

    @Autowired
    private List<Store> stores;

    private void saveLocation(String courierId, double lat, double lng, LocalDateTime time) {
        CourierLocation location = new CourierLocation();
        location.setCourierId(courierId);
        location.setLat(lat);
        location.setLng(lng);
        location.setTimestamp(time);
        locationRepository.save(location);
    }

    public void processLocation(String courierId, double lat, double lng) {
        LocalDateTime now = LocalDateTime.now();

        // 1. Konumu PostgreSQL'e kaydet
        saveLocation(courierId, lat, lng, now);

        // 2. Her mağaza için mesafe kontrolü
        for (Store store : stores) {
            double distance = distanceCalculator.calculate(
                    lat, lng,
                    store.getLat(), store.getLng()
            );

            log.info("Kurye: {} → Mağaza: {} → Mesafe: {:.2f}m",
                    courierId, store.getName(), distance);

            boolean withinRadius   = distance <= STORE_RADIUS_METERS;
            boolean notRecentEntry = !hasRecentEntry(courierId, store.getName(), now);

            if (withinRadius && notRecentEntry) {
                notifyObservers(courierId, store, now);
            }
        }
    }


    public Double getTotalTravelDistance(String courierId) {
        List<CourierLocation> locations = locationRepository
                .findByCourierIdOrderByTimestampAsc(courierId);

        if (locations.size() < 2) return 0.0;

        double total = 0.0;
        for (int i = 1; i < locations.size(); i++) {
            CourierLocation prev = locations.get(i - 1);
            CourierLocation curr = locations.get(i);
            total += distanceCalculator.calculate(
                    prev.getLat(), prev.getLng(),
                    curr.getLat(), curr.getLng()
            );
        }

        return total;
    }

    private boolean hasRecentEntry(String courierId, String storeName, LocalDateTime now) {
        LocalDateTime cooldownStart = now.minusMinutes(REENTRY_COOLDOWN_MIN);
        return storeEntryLogRepository.existsRecentEntry(courierId, storeName, cooldownStart);
    }

    private void notifyObservers(String courierId, Store store, LocalDateTime time) {
        observers.forEach(o -> o.onStoreEntry(courierId, store, time));
    }
}
