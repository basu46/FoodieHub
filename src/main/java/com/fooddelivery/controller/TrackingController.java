package com.fooddelivery.controller;

import com.fooddelivery.entity.Order;
import com.fooddelivery.entity.OrderTracking;
import com.fooddelivery.repository.PaymentRepository;
import com.fooddelivery.service.TrackingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/tracking")
public class TrackingController {

    private final TrackingService trackingService;
    private final PaymentRepository paymentRepository;

    public TrackingController(TrackingService trackingService, PaymentRepository paymentRepository) {
        this.trackingService = trackingService;
        this.paymentRepository = paymentRepository;
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<Map<String, Object>> getTrackingDetails(@PathVariable Long orderId) {
        OrderTracking tracking = trackingService.getTrackingByOrderId(orderId);

        if (tracking == null) {
            return ResponseEntity.notFound().build();
        }

        Order order = tracking.getOrder();
        Map<String, Object> response = new HashMap<>();
        response.put("status", tracking.getStatus());
        response.put("currentLat", tracking.getCurrentLat());
        response.put("currentLng", tracking.getCurrentLng());
        response.put("restaurantLat", tracking.getRestaurantLat());
        response.put("restaurantLng", tracking.getRestaurantLng());
        response.put("destinationLat", tracking.getDestinationLat());
        response.put("destinationLng", tracking.getDestinationLng());
        response.put("eta", tracking.getEstimatedDeliveryTime().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        response.put("orderId", order != null ? order.getId() : orderId);
        response.put("totalAmount", order != null ? order.getTotalAmount() : 0.0);
        response.put("paymentStatus", paymentRepository.findByOrderId(orderId).map(p -> p.getPaymentStatus()).orElse("Completed"));

        if (order != null) {
            response.put("items", order.getOrderItems().stream().map(item -> Map.of(
                    "name", item.getFoodItem().getName(),
                    "quantity", item.getQuantity())).toList());
        }

        if (tracking.getDeliveryPartner() != null) {
            Map<String, Object> dp = new HashMap<>();
            dp.put("name", tracking.getDeliveryPartner().getName());
            dp.put("phone", tracking.getDeliveryPartner().getPhone());
            dp.put("vehicle", tracking.getDeliveryPartner().getVehicleNumber());
            dp.put("rating", tracking.getDeliveryPartner().getRating());
            dp.put("photo", tracking.getDeliveryPartner().getPhotoUrl());
            response.put("deliveryPartner", dp);
        }

        double dist = distance(tracking.getCurrentLat(), tracking.getCurrentLng(), tracking.getDestinationLat(),
                tracking.getDestinationLng());
        response.put("remainingDistanceKm", Math.round(dist * 100.0) / 100.0);
        response.put("progressPercent", Math.round(Math.min(1.0, Math.max(0.0, distance(tracking.getRestaurantLat(), tracking.getRestaurantLng(), tracking.getCurrentLat(), tracking.getCurrentLng()) / distance(tracking.getRestaurantLat(), tracking.getRestaurantLng(), tracking.getDestinationLat(), tracking.getDestinationLng()))) * 100.0));

        return ResponseEntity.ok(response);
    }

    @PostMapping("/update")
    public ResponseEntity<OrderTracking> updateTrackingStatus(@RequestParam Long orderId,
            @RequestParam String newStatus) {
        OrderTracking tracking = trackingService.updateStatus(orderId, newStatus);
        if (tracking != null)
            return ResponseEntity.ok(tracking);
        return ResponseEntity.notFound().build();
    }

    private double distance(double lat1, double lon1, double lat2, double lon2) {
        if (lat1 == 0 || lat2 == 0)
            return 0.0;
        final int R = 6371;
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                        * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }
}
