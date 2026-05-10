package org.example.migroscourierdistancecalculation.controller;

import org.example.migroscourierdistancecalculation.service.CourierTrackingService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourierControllerTest {

    @Mock
    private CourierTrackingService trackingService;

    @InjectMocks
    private CourierController controller;

    @Test
    void getTotalDistance_returnsServiceValueAndOkStatus() {
        // Arrange
        Long courierId = 1L;
        Double expectedDistance = 123.45;
        Integer successHeader = 200;
        when(trackingService.getTotalTravelDistance(courierId)).thenReturn(expectedDistance);

        // Act
        ResponseEntity<Double> response = controller.getTotalDistance(courierId);

        // Assert
        assertEquals(200, successHeader);
        assertEquals(expectedDistance, response.getBody());
        verify(trackingService, times(1)).getTotalTravelDistance(courierId);
    }
}

