package com.fooddelivery.service;

import com.fooddelivery.entity.DeliveryPartner;
import com.fooddelivery.entity.Order;
import com.fooddelivery.entity.OrderTracking;
import com.fooddelivery.repository.DeliveryPartnerRepository;
import com.fooddelivery.repository.OrderTrackingRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class TrackingService {

    private final OrderTrackingRepository orderTrackingRepository;
    private final DeliveryPartnerRepository deliveryPartnerRepository;

    public TrackingService(OrderTrackingRepository orderTrackingRepository,
            DeliveryPartnerRepository deliveryPartnerRepository) {
        this.orderTrackingRepository = orderTrackingRepository;
        this.deliveryPartnerRepository = deliveryPartnerRepository;
    }

    public OrderTracking initializeTracking(Order order) {
        Optional<OrderTracking> existing = orderTrackingRepository.findByOrderId(order.getId());
        if (existing.isPresent()) {
            return existing.get();
        }

        OrderTracking tracking = new OrderTracking();
        tracking.setOrder(order);
        tracking.setStatus("Order Confirmed");

        tracking.setRestaurantLat(12.9352);
        tracking.setRestaurantLng(77.6245);
        tracking.setCurrentLat(12.9352);
        tracking.setCurrentLng(77.6245);

        tracking.setDestinationLat(12.9716);
        tracking.setDestinationLng(77.6411);
        tracking.setEstimatedDeliveryTime(LocalDateTime.now().plusMinutes(28));

        ensureDeliveryPartner(tracking);
        return orderTrackingRepository.save(tracking);
    }

    public OrderTracking getTrackingByOrderId(Long orderId) {
        Optional<OrderTracking> trackingOpt = orderTrackingRepository.findByOrderId(orderId);
        if (trackingOpt.isEmpty()) {
            return null;
        }

        OrderTracking tracking = trackingOpt.get();
        if (tracking.getOrder() == null) {
            return tracking;
        }

        ensureDeliveryPartner(tracking);
        simulateProgress(tracking);
        return orderTrackingRepository.save(tracking);
    }

    public OrderTracking updateStatus(Long orderId, String newStatus) {
        Optional<OrderTracking> opt = orderTrackingRepository.findByOrderId(orderId);
        if (opt.isPresent()) {
            OrderTracking tracking = opt.get();
            tracking.setStatus(newStatus);
            return orderTrackingRepository.save(tracking);
        }
        return null;
    }

    private void simulateProgress(OrderTracking tracking) {
        LocalDateTime startedAt = tracking.getOrder() != null ? tracking.getOrder().getOrderDate() : LocalDateTime.now();
        long minutesElapsed = java.time.Duration.between(startedAt, LocalDateTime.now()).toMinutes();

        if (minutesElapsed < 4) {
            tracking.setStatus("Order Confirmed");
        } else if (minutesElapsed < 10) {
            tracking.setStatus("Restaurant Preparing");
        } else if (minutesElapsed < 16) {
            tracking.setStatus("Picked Up");
        } else if (minutesElapsed < 22) {
            tracking.setStatus("On the Way");
        } else if (minutesElapsed < 27) {
            tracking.setStatus("Arriving");
        } else {
            tracking.setStatus("Delivered");
        }

        double progress = Math.min(1.0, Math.max(0.0, (minutesElapsed / 28.0)));
        double newLat = tracking.getRestaurantLat()
                + (tracking.getDestinationLat() - tracking.getRestaurantLat()) * progress;
        double newLng = tracking.getRestaurantLng()
                + (tracking.getDestinationLng() - tracking.getRestaurantLng()) * progress;
        tracking.setCurrentLat(newLat);
        tracking.setCurrentLng(newLng);

        tracking.setEstimatedDeliveryTime(startedAt.plusMinutes(28));
    }

    private void ensureDeliveryPartner(OrderTracking tracking) {
        if (tracking.getDeliveryPartner() != null) {
            return;
        }

        DeliveryPartner partner = new DeliveryPartner();
        partner.setName("Aarav Sharma");
        partner.setPhone("+91 98765 43210");
        partner.setVehicleNumber("KA 05 AB 1234");
        partner.setVehicleType("Bike");
        partner.setRating(4.9);
        partner.setCompletedDeliveries(182);
        partner.setPhotoUrl("https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=200&q=80");
        tracking.setDeliveryPartner(deliveryPartnerRepository.save(partner));
    }
}
