package com.fooddelivery.repository;

import com.fooddelivery.entity.FoodItem;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FoodItemRepository extends JpaRepository<FoodItem, Long> {

    @Override
    @EntityGraph(attributePaths = {"category", "restaurant"})
    List<FoodItem> findAll();

    @Override
    @EntityGraph(attributePaths = {"category", "restaurant"})
    Optional<FoodItem> findById(Long id);
}
