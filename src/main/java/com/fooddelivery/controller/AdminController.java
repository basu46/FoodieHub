package com.fooddelivery.controller;

import com.fooddelivery.entity.Category;
import com.fooddelivery.entity.FoodItem;
import com.fooddelivery.entity.Order;
import com.fooddelivery.entity.Payment;
import com.fooddelivery.entity.Restaurant;
import com.fooddelivery.entity.Review;
import com.fooddelivery.entity.User;
import com.fooddelivery.repository.CategoryRepository;
import com.fooddelivery.repository.FoodItemRepository;
import com.fooddelivery.repository.OrderRepository;
import com.fooddelivery.repository.PaymentRepository;
import com.fooddelivery.repository.ReviewRepository;
import com.fooddelivery.repository.UserRepository;
import com.fooddelivery.service.CouponService;
import com.fooddelivery.service.EmailService;
import com.fooddelivery.service.RestaurantService;
import com.fooddelivery.service.UserService;
import org.hibernate.Hibernate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.Month;
import java.time.ZoneId;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final FoodItemRepository foodItemRepository;
    private final CategoryRepository categoryRepository;
    private final EmailService emailService;
    private final UserService userService;
    private final RestaurantService restaurantService;
    private final CouponService couponService;
    private final PaymentRepository paymentRepository;
    private final ReviewRepository reviewRepository;

    public AdminController(UserRepository userRepository, OrderRepository orderRepository,
                           FoodItemRepository foodItemRepository, CategoryRepository categoryRepository,
                           EmailService emailService, UserService userService,
                           RestaurantService restaurantService, CouponService couponService,
                           PaymentRepository paymentRepository, ReviewRepository reviewRepository) {
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
        this.foodItemRepository = foodItemRepository;
        this.categoryRepository = categoryRepository;
        this.emailService = emailService;
        this.userService = userService;
        this.restaurantService = restaurantService;
        this.couponService = couponService;
        this.paymentRepository = paymentRepository;
        this.reviewRepository = reviewRepository;
    }

    @GetMapping("/dashboard")
    @Transactional(readOnly = true)
    public String dashboard(Model model) {
        long totalUsers = userRepository.count();
        long totalOrders = orderRepository.count();
        long totalFoodItems = foodItemRepository.count();
        long totalCategories = categoryRepository.count();

        List<Order> allOrders = orderRepository.findAll(Sort.by(Sort.Direction.DESC, "orderDate"));
        allOrders.forEach(this::initializeOrderForView);
        double totalRevenue = allOrders.stream().mapToDouble(order -> order.getTotalAmount() == null ? 0.0 : order.getTotalAmount()).sum();
        double averageOrderValue = totalOrders > 0 ? totalRevenue / totalOrders : 0.0;

        long pendingOrders = allOrders.stream().filter(order -> "Pending".equalsIgnoreCase(order.getStatus())).count();
        long preparingOrders = allOrders.stream().filter(order -> "Preparing".equalsIgnoreCase(order.getStatus())).count();
        long outForDeliveryOrders = allOrders.stream().filter(order -> "Out for Delivery".equalsIgnoreCase(order.getStatus())).count();
        long deliveredOrders = allOrders.stream().filter(order -> "Delivered".equalsIgnoreCase(order.getStatus())).count();
        long cancelledOrders = allOrders.stream().filter(order -> "Cancelled".equalsIgnoreCase(order.getStatus())).count();

        List<String> monthlyLabels = buildLastSixMonths();
        List<Double> monthlyRevenue = buildMonthlyRevenue(allOrders, monthlyLabels);

        Map<String, Long> statusCounts = new LinkedHashMap<>();
        statusCounts.put("Pending", pendingOrders);
        statusCounts.put("Preparing", preparingOrders);
        statusCounts.put("Out for Delivery", outForDeliveryOrders);
        statusCounts.put("Delivered", deliveredOrders);
        statusCounts.put("Cancelled", cancelledOrders);

        List<Restaurant> topRestaurants = restaurantService.getAllRestaurants().stream()
                .sorted(Comparator.comparing(Restaurant::getRating, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(5)
                .collect(Collectors.toList());

        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("totalOrders", totalOrders);
        model.addAttribute("totalFoodItems", totalFoodItems);
        model.addAttribute("totalCategories", totalCategories);
        model.addAttribute("totalRevenue", totalRevenue);
        model.addAttribute("averageOrderValue", averageOrderValue);
        model.addAttribute("recentOrders", allOrders.stream().limit(5).collect(Collectors.toList()));
        model.addAttribute("monthlyLabels", monthlyLabels);
        model.addAttribute("monthlyRevenue", monthlyRevenue);
        model.addAttribute("statusCounts", statusCounts);
        model.addAttribute("topRestaurants", topRestaurants);
        return "admin/dashboard";
    }

    @GetMapping("/restaurants")
    public String manageRestaurants(Model model) {
        model.addAttribute("restaurants", restaurantService.getAllRestaurants());
        return "admin/restaurants";
    }

    @PostMapping("/restaurants/add")
    public String addRestaurant(@RequestParam String name,
                                @RequestParam String imageUrl,
                                @RequestParam String cuisine,
                                @RequestParam String openingTime,
                                @RequestParam String closingTime,
                                @RequestParam String estimatedDeliveryTime,
                                @RequestParam String description,
                                @RequestParam Double distance) {
        Restaurant restaurant = new Restaurant();
        restaurant.setName(name);
        restaurant.setImageUrl(imageUrl);
        restaurant.setCuisine(cuisine);
        restaurant.setOpeningTime(openingTime);
        restaurant.setClosingTime(closingTime);
        restaurant.setEstimatedDeliveryTime(estimatedDeliveryTime);
        restaurant.setDescription(description);
        restaurant.setDistance(distance);
        restaurantService.saveRestaurant(restaurant);
        return "redirect:/admin/restaurants";
    }

    @PostMapping("/restaurants/delete")
    public String deleteRestaurant(@RequestParam Long id) {
        restaurantService.deleteRestaurant(id);
        return "redirect:/admin/restaurants";
    }

    @GetMapping("/coupons")
    public String manageCoupons(Model model) {
        model.addAttribute("coupons", couponService.getAllCoupons());
        return "admin/coupons";
    }

    @PostMapping("/coupons/add")
    public String addCoupon(@RequestParam String code,
                            @RequestParam Double discountPercentage,
                            @RequestParam Double maxDiscountAmount,
                            @RequestParam(required = false) Double minOrderAmount) {
        com.fooddelivery.entity.Coupon coupon = new com.fooddelivery.entity.Coupon();
        coupon.setCode(code);
        coupon.setDiscountPercentage(discountPercentage);
        coupon.setMaxDiscountAmount(maxDiscountAmount);
        coupon.setMinOrderAmount(minOrderAmount != null ? minOrderAmount : 0.0);
        coupon.setIsActive(true);
        couponService.saveCoupon(coupon);
        return "redirect:/admin/coupons";
    }

    @PostMapping("/coupons/delete")
    public String deleteCoupon(@RequestParam Long id) {
        couponService.deleteCoupon(id);
        return "redirect:/admin/coupons";
    }

    @PostMapping("/coupons/toggle")
    public String toggleCoupon(@RequestParam Long id) {
        couponService.getAllCoupons().stream()
                .filter(coupon -> Objects.equals(coupon.getId(), id))
                .findFirst()
                .ifPresent(coupon -> {
                    coupon.setIsActive(!Boolean.TRUE.equals(coupon.getIsActive()));
                    couponService.saveCoupon(coupon);
                });
        return "redirect:/admin/coupons";
    }

    @GetMapping("/payments")
    @Transactional(readOnly = true)
    public String managePayments(Model model) {
        List<Payment> payments = paymentRepository.findAll();
        payments.forEach(this::initializePaymentForView);
        model.addAttribute("payments", payments);
        return "admin/payments";
    }

    @PostMapping("/payments/update-status")
    public String updatePaymentStatus(@RequestParam Long id, @RequestParam String paymentStatus) {
        paymentRepository.findById(id).ifPresent(payment -> {
            payment.setPaymentStatus(paymentStatus);
            paymentRepository.save(payment);
        });
        return "redirect:/admin/payments";
    }

    @GetMapping("/reviews")
    public String manageReviews(Model model) {
        model.addAttribute("reviews", reviewRepository.findAll());
        return "admin/reviews";
    }

    @PostMapping("/reviews/delete")
    public String deleteReview(@RequestParam Long id) {
        reviewRepository.deleteById(id);
        return "redirect:/admin/reviews";
    }

    @GetMapping("/food")
    public String manageFood(Model model) {
        model.addAttribute("foodItems", foodItemRepository.findAll());
        model.addAttribute("categories", categoryRepository.findAll());
        return "admin/food";
    }

    @PostMapping("/food/add")
    public String addFood(@RequestParam String name,
                          @RequestParam String description,
                          @RequestParam Double price,
                          @RequestParam Long categoryId,
                          @RequestParam String imageUrl) {
        Category category = categoryRepository.findById(Objects.requireNonNull(categoryId)).orElseThrow();
        FoodItem item = new FoodItem(name, description, price, imageUrl);
        item.setCategory(category);
        foodItemRepository.save(item);
        return "redirect:/admin/food";
    }

    @PostMapping("/food/delete")
    public String deleteFood(@RequestParam Long id) {
        foodItemRepository.deleteById(Objects.requireNonNull(id));
        return "redirect:/admin/food";
    }

    @GetMapping("/orders")
    @Transactional(readOnly = true)
    public String manageOrders(Model model) {
        List<Order> orders = orderRepository.findAll(Sort.by(Sort.Direction.DESC, "orderDate"));
        orders.forEach(this::initializeOrderForView);
        model.addAttribute("orders", orders);
        return "admin/orders";
    }

    @PostMapping("/orders/update-status")
    public String updateOrderStatus(@RequestParam Long id, @RequestParam String status) {
        Order order = orderRepository.findById(Objects.requireNonNull(id)).orElseThrow();
        String oldStatus = order.getStatus();
        order.setStatus(status);
        orderRepository.save(order);
        if (oldStatus != null && !oldStatus.equalsIgnoreCase(status)) {
            emailService.sendOrderStatusUpdateEmail(order, oldStatus);
        }
        return "redirect:/admin/orders";
    }

    @GetMapping("/categories")
    public String manageCategories(Model model) {
        model.addAttribute("categories", categoryRepository.findAll());
        return "admin/categories";
    }

    @PostMapping("/categories/add")
    public String addCategory(@RequestParam String name) {
        if (categoryRepository.findByNameIgnoreCase(name) == null) {
            Category cat = new Category();
            cat.setName(name);
            categoryRepository.save(cat);
        }
        return "redirect:/admin/categories";
    }

    @PostMapping("/categories/delete")
    public String deleteCategory(@RequestParam Long id) {
        categoryRepository.deleteById(Objects.requireNonNull(id));
        return "redirect:/admin/categories";
    }

    @GetMapping("/users")
    public String manageUsers(@RequestParam(required = false) String search,
                              @RequestParam(required = false) String role,
                              @RequestParam(required = false) String status,
                              @PageableDefault(size = 10, sort = "id") Pageable pageable,
                              Model model) {
        Page<User> usersPage = userService.getAllUsers(search, role, status, pageable);
        model.addAttribute("usersPage", usersPage);
        model.addAttribute("search", search);
        model.addAttribute("roleFilter", role);
        model.addAttribute("statusFilter", status);
        return "admin/users";
    }

    @PostMapping("/users/toggle-status")
    public String toggleUserStatus(@RequestParam Long id, RedirectAttributes redirectAttributes) {
        try {
            userService.toggleUserStatus(id);
            redirectAttributes.addFlashAttribute("successMessage", "User status updated successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error updating user status.");
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/users/delete")
    public String deleteUser(@RequestParam Long id, RedirectAttributes redirectAttributes) {
        try {
            userService.deleteUser(id);
            redirectAttributes.addFlashAttribute("successMessage", "User deleted successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error deleting user.");
        }
        return "redirect:/admin/users";
    }

    private void initializeOrderForView(Order order) {
        if (order == null) {
            return;
        }
        if (order.getUser() != null) {
            Hibernate.initialize(order.getUser());
            if (order.getUser().getFullName() != null) {
                order.getUser().getFullName();
            }
        }
        if (order.getOrderItems() != null) {
            Hibernate.initialize(order.getOrderItems());
            order.getOrderItems().forEach(item -> {
                if (item != null && item.getFoodItem() != null) {
                    Hibernate.initialize(item.getFoodItem());
                }
            });
        }
    }

    private void initializePaymentForView(Payment payment) {
        if (payment == null) {
            return;
        }
        if (payment.getOrder() != null) {
            Hibernate.initialize(payment.getOrder());
            if (payment.getOrder().getTotalAmount() != null) {
                payment.getOrder().getTotalAmount();
            }
        }
    }

    private List<String> buildLastSixMonths() {
        LocalDate now = LocalDate.now(ZoneId.systemDefault());
        List<String> labels = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            LocalDate month = now.minusMonths(i);
            labels.add(month.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH) + " " + month.getYear());
        }
        return labels;
    }

    private List<Double> buildMonthlyRevenue(List<Order> orders, List<String> labels) {
        Map<String, Double> revenueByMonth = new LinkedHashMap<>();
        labels.forEach(label -> revenueByMonth.put(label, 0.0));

        orders.forEach(order -> {
            if (order.getOrderDate() != null && order.getTotalAmount() != null) {
                String monthLabel = order.getOrderDate().getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
                        + " " + order.getOrderDate().getYear();
                revenueByMonth.computeIfPresent(monthLabel, (key, current) -> current + order.getTotalAmount());
            }
        });

        return new ArrayList<>(revenueByMonth.values());
    }
}
