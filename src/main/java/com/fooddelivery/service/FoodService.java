package com.fooddelivery.service;

import com.fooddelivery.entity.FoodItem;
import com.fooddelivery.repository.FoodItemRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class FoodService {

    private final FoodItemRepository foodItemRepository;

    public FoodService(FoodItemRepository foodItemRepository) {
        this.foodItemRepository = foodItemRepository;
    }

    public List<FoodItem> getAllFoodItems() {
        return foodItemRepository.findAll();
    }

    public List<FoodItem> searchAndFilter(String keyword, String category, Boolean filterVeg, Boolean filterNonVeg,
            String sortBy) {
        String normalizedCategory = category == null ? null : category.trim();
        return foodItemRepository.findAll().stream()
                .filter(f -> keyword == null || keyword.isBlank() ||
                        f.getName().toLowerCase().contains(keyword.toLowerCase()) ||
                        f.getDescription().toLowerCase().contains(keyword.toLowerCase()))
                .filter(f -> {
                    if (normalizedCategory == null || normalizedCategory.isBlank() || "All".equalsIgnoreCase(normalizedCategory)) {
                        return true;
                    }
                    String itemCategoryName = f.getCategory() != null && f.getCategory().getName() != null
                            ? f.getCategory().getName()
                            : "";
                    String itemCategoryKey = itemCategoryName.toLowerCase();
                    String requestedCategoryKey = normalizedCategory.toLowerCase();
                    return itemCategoryKey.equals(requestedCategoryKey)
                            || itemCategoryKey.contains(requestedCategoryKey)
                            || requestedCategoryKey.contains(itemCategoryKey);
                })
                .filter(f -> {
                    if (Boolean.TRUE.equals(filterVeg))
                        return Boolean.TRUE.equals(f.getIsVeg());
                    if (Boolean.TRUE.equals(filterNonVeg))
                        return Boolean.FALSE.equals(f.getIsVeg());
                    return true;
                })
                .sorted((f1, f2) -> {
                    if (sortBy == null)
                        return 0;
                    switch (sortBy) {
                        case "Price Low to High":
                            return Double.compare(f1.getPrice(), f2.getPrice());
                        case "Price High to Low":
                            return Double.compare(f2.getPrice(), f1.getPrice());
                        case "Highest Rated":
                            return Double.compare(f2.getRating(), f1.getRating());
                        default:
                            return 0;
                    }
                })
                .toList();
    }

    public FoodItem getFoodItemById(Long id) {
        return foodItemRepository.findById(java.util.Objects.requireNonNull(id)).orElse(null);
    }
}
