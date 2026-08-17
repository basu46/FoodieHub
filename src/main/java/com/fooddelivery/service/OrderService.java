package com.fooddelivery.service;

import com.fooddelivery.entity.*;
import com.fooddelivery.repository.AddressRepository;
import com.fooddelivery.repository.CartRepository;
import com.fooddelivery.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;
    private final AddressRepository addressRepository;
    private final EmailService emailService;
    private final com.fooddelivery.repository.CouponRepository couponRepository;
    private final com.fooddelivery.repository.PaymentRepository paymentRepository;
    private final TrackingService trackingService;

    public OrderService(
            CartRepository cartRepository,
            OrderRepository orderRepository,
            AddressRepository addressRepository,
            EmailService emailService,
            com.fooddelivery.repository.CouponRepository couponRepository,
            com.fooddelivery.repository.PaymentRepository paymentRepository,
            TrackingService trackingService) {
        this.cartRepository = cartRepository;
        this.orderRepository = orderRepository;
        this.addressRepository = addressRepository;
        this.emailService = emailService;
        this.couponRepository = couponRepository;
        this.paymentRepository = paymentRepository;
        this.trackingService = trackingService;
    }

    /**
     * Saves the order first, then attempts to send a confirmation email.
     * Email failures never roll back a successfully saved order.
     */
    @Transactional
    public OrderPlacementResult placeOrder(User user, Long addressId, String paymentMethod, String couponCode,
            String deliveryLocation) {
        Order savedOrder = persistOrderFromCart(user, addressId, paymentMethod, couponCode, deliveryLocation);

        // EmailService catches SMTP errors so the order is never rolled back.
        EmailService.EmailResult emailResult = emailService.sendOrderConfirmation(user, savedOrder);
        return new OrderPlacementResult(savedOrder, emailResult);
    }

    private Order persistOrderFromCart(User user, Long addressId, String paymentMethod, String couponCode,
            String deliveryLocation) {
        List<CartItem> cartItems = cartRepository.findByUser(user);
        if (cartItems == null || cartItems.isEmpty()) {
            throw new IllegalArgumentException("Cart is empty");
        }

        Order order = new Order();
        order.setUser(user);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus("Confirmed");
        String normalizedLocation = (deliveryLocation == null || deliveryLocation.isBlank())
                ? "Location not provided"
                : deliveryLocation.trim();
        order.setDeliveryLocation(normalizedLocation);

        if (addressId != null) {
            addressRepository.findById(addressId).ifPresent(order::setAddress);
        } else {
            addressRepository.findFirstByUserOrderByIdAsc(user).ifPresent(order::setAddress);
        }

        if (cartItems.get(0).getFoodItem().getRestaurant() != null) {
            order.setRestaurant(cartItems.get(0).getFoodItem().getRestaurant());
        }

        double total = 0.0;
        for (CartItem cartItem : cartItems) {
            if (cartItem == null || cartItem.getFoodItem() == null) {
                continue;
            }
            double itemPrice = cartItem.getFoodItem().getPrice() != null ? cartItem.getFoodItem().getPrice() : 0.0;
            int quantity = cartItem.getQuantity() != null ? cartItem.getQuantity() : 1;
            total += itemPrice * quantity;
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setFoodItem(cartItem.getFoodItem());
            orderItem.setQuantity(quantity);
            orderItem.setPrice(itemPrice);
            order.getOrderItems().add(orderItem);
        }

        if (couponCode != null && !couponCode.isBlank()) {
            couponRepository.findByCodeAndIsActiveTrue(couponCode).ifPresent(order::setCoupon);
        }

        double discount = 0.0;
        if (order.getCoupon() != null) {
            discount = total * (order.getCoupon().getDiscountPercentage() / 100.0);
            if (discount > order.getCoupon().getMaxDiscountAmount()) {
                discount = order.getCoupon().getMaxDiscountAmount();
            }
        }
        order.setTotalAmount(Math.max(0.0, total - discount));

        Order savedOrder = orderRepository.save(order);

        Payment payment = new Payment();
        payment.setOrder(savedOrder);
        payment.setPaymentMethod(
                paymentMethod != null && !paymentMethod.isBlank() ? paymentMethod : "Cash On Delivery");
        payment.setPaymentStatus("Completed");
        try {
            paymentRepository.save(payment);
        } catch (Exception ignored) {
            // Keep the order placement successful even if payment persistence fails.
        }

        try {
            trackingService.initializeTracking(savedOrder);
        } catch (Exception ignored) {
            // Tracking is optional for the checkout flow.
        }
        try {
            cartRepository.deleteByUser(user);
        } catch (Exception ignored) {
            // Cart cleanup is best-effort.
        }
        return savedOrder;
    }

    public List<Order> getOrderHistory(User user) {
        return orderRepository.findByUserOrderByOrderDateDesc(user);
    }

    public static class OrderPlacementResult {
        private final Order order;
        private final EmailService.EmailResult emailResult;

        public OrderPlacementResult(Order order, EmailService.EmailResult emailResult) {
            this.order = order;
            this.emailResult = emailResult;
        }

        public Order getOrder() {
            return order;
        }

        public EmailService.EmailResult getEmailResult() {
            return emailResult;
        }

        /**
         * @deprecated Prefer {@link #getEmailResult()}; kept for template
         *             compatibility.
         */
        public EmailService.EmailResult getNotificationResult() {
            return emailResult;
        }
    }
}
