package com.fooddelivery.controller;

import com.fooddelivery.entity.Order;
import com.fooddelivery.entity.User;
import com.fooddelivery.service.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/checkout")
    public String checkout(HttpSession session) {
        User user = (User) session.getAttribute("loggedUser");
        if (user == null) {
            return "redirect:/login";
        }
        return "checkout";
    }

    @PostMapping("/order/place")
    public String placeOrder(
            @RequestParam(required = false) Long addressId,
            @RequestParam(required = false) String paymentMethod,
            @RequestParam(required = false) String couponCode,
            @RequestParam(required = false) String deliveryLocation,
            @RequestParam(required = false, name = "delivery") String deliveryField,
            HttpSession session, RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("loggedUser");
        if (user == null) {
            return "redirect:/login";
        }

        String resolvedLocation = deliveryLocation;
        if ((resolvedLocation == null || resolvedLocation.isBlank()) && deliveryField != null && !deliveryField.isBlank()) {
            resolvedLocation = deliveryField;
        }

        try {
            OrderService.OrderPlacementResult result = orderService.placeOrder(user, addressId, paymentMethod,
                    couponCode, resolvedLocation);
            session.setAttribute("lastOrder", result.getOrder());
            session.setAttribute("lastOrderNotification", result.getEmailResult().getMessage());
            session.setAttribute("lastOrderEmailSent", result.getEmailResult().isSent());
            return "redirect:/order/confirmation";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/home";
        }
    }

    @GetMapping("/order/confirmation")
    public String showConfirmation(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedUser");
        if (user == null) {
            return "redirect:/login";
        }

        Order order = (Order) session.getAttribute("lastOrder");
        if (order == null) {
            return "redirect:/orders";
        }
        model.addAttribute("order", order);
        model.addAttribute("notificationMessage", session.getAttribute("lastOrderNotification"));
        model.addAttribute("emailSent", session.getAttribute("lastOrderEmailSent"));
        return "order-confirmation";
    }

    @GetMapping("/orders")
    @Transactional(readOnly = true)
    public String orderHistory(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedUser");
        if (user == null) {
            return "redirect:/login";
        }

        List<Order> orders = orderService.getOrderHistory(user);
        model.addAttribute("orders", orders);
        return "orders";
    }
}