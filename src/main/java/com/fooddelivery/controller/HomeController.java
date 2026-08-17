package com.fooddelivery.controller;

import com.fooddelivery.entity.CartItem;
import com.fooddelivery.entity.FoodItem;
import com.fooddelivery.entity.User;
import com.fooddelivery.repository.CartRepository;
import com.fooddelivery.repository.FoodItemRepository;
import com.fooddelivery.service.FoodService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Controller
public class HomeController {

    private final FoodService foodService;
    private final CartRepository cartRepository;
    private final FoodItemRepository foodItemRepository;
    private final com.fooddelivery.service.RestaurantService restaurantService;

    public HomeController(FoodService foodService, CartRepository cartRepository,
            FoodItemRepository foodItemRepository, com.fooddelivery.service.RestaurantService restaurantService) {
        this.foodService = foodService;
        this.cartRepository = cartRepository;
        this.foodItemRepository = foodItemRepository;
        this.restaurantService = restaurantService;
    }

    @GetMapping("/home")
    public String home(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Boolean filterVeg,
            @RequestParam(required = false) Boolean filterNonVeg,
            @RequestParam(required = false) String sortBy,
            HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedUser");
        if (user == null) {
            return "redirect:/login";
        }

        List<FoodItem> foodItems = foodService.searchAndFilter(keyword, category, filterVeg, filterNonVeg, sortBy);
        List<CartItem> cartItems = cartRepository.findByUser(user);
        double total = 0.0;
        for (CartItem cartItem : cartItems) {
            total += cartItem.getFoodItem().getPrice() * cartItem.getQuantity();
        }

        model.addAttribute("foodItems", foodItems);
        model.addAttribute("allRestaurants", restaurantService.getAllRestaurants());
        model.addAttribute("cartItems", cartItems);
        model.addAttribute("cartTotal", total);
        model.addAttribute("loggedUser", user);
        model.addAttribute("keyword", keyword);
        model.addAttribute("currentCategory", category == null ? "All" : category);
        return "home";
    }

    @PostMapping("/cart/add")
    public String addToCart(@RequestParam Long foodItemId, HttpSession session) {
        User user = (User) session.getAttribute("loggedUser");
        if (user == null) {
            return "redirect:/login";
        }

        FoodItem foodItem = foodItemRepository.findById(java.util.Objects.requireNonNull(foodItemId)).orElse(null);
        if (foodItem == null) {
            return "redirect:/home";
        }

        List<CartItem> existingItems = cartRepository.findByUser(user);
        for (CartItem item : existingItems) {
            if (item.getFoodItem().getId().equals(foodItemId)) {
                item.setQuantity(item.getQuantity() + 1);
                cartRepository.save(item);
                return "redirect:/home";
            }
        }

        CartItem cartItem = new CartItem();
        cartItem.setUser(user);
        cartItem.setFoodItem(foodItem);
        cartItem.setQuantity(1);
        cartRepository.save(cartItem);
        return "redirect:/home";
    }

    @PostMapping("/cart/update")
    public String updateCart(@RequestParam Long cartItemId, @RequestParam Integer quantity, HttpSession session) {
        User user = (User) session.getAttribute("loggedUser");
        if (user == null) {
            return "redirect:/login";
        }

        CartItem cartItem = cartRepository.findById(java.util.Objects.requireNonNull(cartItemId)).orElse(null);
        if (cartItem != null && cartItem.getUser().getId().equals(user.getId())) {
            if (quantity <= 0) {
                cartRepository.delete(cartItem);
            } else {
                cartItem.setQuantity(quantity);
                cartRepository.save(cartItem);
            }
        }
        return "redirect:/home";
    }
}
