package org.example.migroscourierdistancecalculation.service;

import org.example.migroscourierdistancecalculation.core.distance.DistanceCalculator;
import org.example.migroscourierdistancecalculation.dao.entity.CourierLocation;
import org.example.migroscourierdistancecalculation.dao.repository.CourierLocationRepository;
import org.example.migroscourierdistancecalculation.dao.repository.StoreEntryLogRepository;
import org.example.migroscourierdistancecalculation.dto.Store;
import org.example.migroscourierdistancecalculation.observer.StoreEntryObserver;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourierTrackingServiceTest {

    @Mock
    private DistanceCalculator distanceCalculator;

    @Mock
    private CourierLocationRepository locationRepository;

    @Mock
    private StoreEntryLogRepository storeEntryLogRepository;

    @Mock
    private List<StoreEntryObserver> observers;

    @Mock
    private List<Store> stores;

    @InjectMocks
    private CourierTrackingService service;

    @Test
    void testProcessLocation_NoStores() {
        // Given
        when(stores.isEmpty()).thenReturn(true);

        // When & Then
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> service.processLocation(1L, 40.0, 29.0));
        assertEquals("Mağaza listesi boş. Lütfen mağaza verilerini yükleyin.", exception.getMessage());
        verify(locationRepository).save(any(CourierLocation.class));
        verify(stores).isEmpty();
        verifyNoInteractions(distanceCalculator);
        verifyNoInteractions(storeEntryLogRepository);
        verifyNoInteractions(observers);
    }

    @Test
    void testGetTotalTravelDistance_NoLocations() {
        // Given
        when(locationRepository.findByCourierIdOrderByTimestampAsc(1L)).thenReturn(Collections.emptyList());

        // When
        Double result = service.getTotalTravelDistance(1L);

        // Then
        assert result == 0.0;
        verify(locationRepository).findByCourierIdOrderByTimestampAsc(1L);
        verifyNoInteractions(distanceCalculator);
    }

    @Test
    void testGetTotalTravelDistance_OneLocation() {
        // Given
        CourierLocation loc = new CourierLocation();
        loc.setCourierId(1L);
        loc.setLat(40.0);
        loc.setLng(29.0);
        loc.setTimestamp(LocalDateTime.now());
        when(locationRepository.findByCourierIdOrderByTimestampAsc(1L)).thenReturn(List.of(loc));

        // When
        Double result = service.getTotalTravelDistance(1L);

        // Then
        assert result == 0.0;
        verify(locationRepository).findByCourierIdOrderByTimestampAsc(1L);
        verifyNoInteractions(distanceCalculator);
    }

    @Test
    void testGetTotalTravelDistance_TwoLocations() {
        // Given
        CourierLocation loc1 = new CourierLocation();
        loc1.setCourierId(1L);
        loc1.setLat(40.0);
        loc1.setLng(29.0);
        loc1.setTimestamp(LocalDateTime.now().minusMinutes(2));

        CourierLocation loc2 = new CourierLocation();
        loc2.setCourierId(1L);
        loc2.setLat(40.1);
        loc2.setLng(29.1);
        loc2.setTimestamp(LocalDateTime.now().minusMinutes(1));

        when(locationRepository.findByCourierIdOrderByTimestampAsc(1L)).thenReturn(List.of(loc1, loc2));
        when(distanceCalculator.calculate(40.0, 29.0, 40.1, 29.1)).thenReturn(100.0);

        // When
        Double result = service.getTotalTravelDistance(1L);

        // Then
        assert result == 100.0;
        verify(locationRepository).findByCourierIdOrderByTimestampAsc(1L);
        verify(distanceCalculator).calculate(40.0, 29.0, 40.1, 29.1);
    }

    @Test
    void testGetTotalTravelDistance_MultipleLocations() {
        // Given
        CourierLocation loc1 = new CourierLocation();
        loc1.setCourierId(1L);
        loc1.setLat(40.0);
        loc1.setLng(29.0);
        loc1.setTimestamp(LocalDateTime.now().minusMinutes(3));

        CourierLocation loc2 = new CourierLocation();
        loc2.setCourierId(1L);
        loc2.setLat(40.1);
        loc2.setLng(29.1);
        loc2.setTimestamp(LocalDateTime.now().minusMinutes(2));

        CourierLocation loc3 = new CourierLocation();
        loc3.setCourierId(1L);
        loc3.setLat(40.2);
        loc3.setLng(29.2);
        loc3.setTimestamp(LocalDateTime.now().minusMinutes(1));

        when(locationRepository.findByCourierIdOrderByTimestampAsc(1L)).thenReturn(List.of(loc1, loc2, loc3));
        when(distanceCalculator.calculate(40.0, 29.0, 40.1, 29.1)).thenReturn(100.0);
        when(distanceCalculator.calculate(40.1, 29.1, 40.2, 29.2)).thenReturn(200.0);

        // When
        Double result = service.getTotalTravelDistance(1L);

        // Then
        assert result == 300.0;
        verify(locationRepository).findByCourierIdOrderByTimestampAsc(1L);
        verify(distanceCalculator).calculate(40.0, 29.0, 40.1, 29.1);
        verify(distanceCalculator).calculate(40.1, 29.1, 40.2, 29.2);
    }
}
