package com.fooddelivery.controller;

import com.fooddelivery.entity.Order;
import com.fooddelivery.repository.OrderRepository;
import com.fooddelivery.repository.PaymentRepository;
import com.fooddelivery.service.TrackingService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Controller
public class TrackingPageController {

    private final OrderRepository orderRepository;
    private final TrackingService trackingService;
    private final PaymentRepository paymentRepository;

    @Value("${google.maps.api-key:}")
    private String googleMapsApiKey;

    public TrackingPageController(OrderRepository orderRepository, TrackingService trackingService,
            PaymentRepository paymentRepository) {
        this.orderRepository = orderRepository;
        this.trackingService = trackingService;
        this.paymentRepository = paymentRepository;
    }

    @GetMapping("/track-order/{id}")
    @Transactional(readOnly = true)
    public String showTrackingPage(@PathVariable Long id, Model model) {
        Optional<Order> order = orderRepository.findById(id);
        if (order.isPresent()) {
            Order existingOrder = order.get();
            try {
                trackingService.initializeTracking(existingOrder);
            } catch (Exception ignored) {
                // Keep the page rendering resilient even if tracking initialization hits a transient issue.
            }
            model.addAttribute("order", existingOrder);
            model.addAttribute("googleMapsApiKey", googleMapsApiKey);
            String paymentStatus = paymentRepository.findByOrderId(existingOrder.getId())
                    .map(p -> p.getPaymentStatus())
                    .orElse("Completed");
            model.addAttribute("paymentStatus", paymentStatus);
            return "tracking";
        }
        return "redirect:/orders";
    }
}
