package com.fooddelivery.repository;

import com.fooddelivery.entity.Category;
import com.fooddelivery.entity.FoodItem;
import com.fooddelivery.entity.Restaurant;
import com.fooddelivery.service.FoodService;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

class FoodItemRepositoryTest {

    @Test
    void searchAndFilterShouldExposeCategoryAndRestaurantDataForViewRendering() {
        Category category = new Category();
        category.setName("Burger");

        Restaurant restaurant = new Restaurant();
        restaurant.setName("Burger House");
        restaurant.setEstimatedDeliveryTime("25 mins");

        FoodItem foodItem = new FoodItem();
        foodItem.setName("Classic Burger");
        foodItem.setDescription("Tasty burger");
        foodItem.setPrice(199.0);
        foodItem.setImageUrl("https://example.com/burger.jpg");
        foodItem.setCategory(category);
        foodItem.setRestaurant(restaurant);
        foodItem.setIsVeg(false);

        FoodItemRepository repository = (FoodItemRepository) Proxy.newProxyInstance(
                FoodItemRepository.class.getClassLoader(),
                new Class<?>[]{FoodItemRepository.class},
                (proxy, method, args) -> {
                    if ("findAll".equals(method.getName())) {
                        return List.of(foodItem);
                    }
                    if ("findById".equals(method.getName())) {
                        return Optional.of(foodItem);
                    }
                    throw new UnsupportedOperationException("Not needed for this test");
                }
        );

        FoodService foodService = new FoodService(repository);

        List<FoodItem> items = foodService.searchAndFilter("Burger", "Burger", null, null, null);

        assertThat(items).hasSize(1);
        assertThatCode(() -> items.get(0).getCategory().getName()).doesNotThrowAnyException();
        assertThatCode(() -> items.get(0).getRestaurant().getEstimatedDeliveryTime()).doesNotThrowAnyException();
    }
}
