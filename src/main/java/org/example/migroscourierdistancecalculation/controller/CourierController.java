package org.example.migroscourierdistancecalculation.controller;

import org.example.migroscourierdistancecalculation.service.CourierTrackingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController()
@RequestMapping("/courier")
public class CourierController {
    @Autowired
    private CourierTrackingService trackingService;

    // Toplam mesafe sorgusu
    @GetMapping("/{courierId}/distance")
    public ResponseEntity<Double> getTotalDistance(@PathVariable String courierId) {
        return ResponseEntity.ok(trackingService.getTotalTravelDistance(courierId));
    }
}
