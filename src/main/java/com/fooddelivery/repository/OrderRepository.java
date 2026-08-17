package com.fooddelivery.repository;

import com.fooddelivery.entity.Order;
import com.fooddelivery.entity.User;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {
    @EntityGraph(attributePaths = {"user", "orderItems", "orderItems.foodItem"})
    List<Order> findByUserOrderByOrderDateDesc(User user);

    @Override
    @EntityGraph(attributePaths = {"user", "orderItems", "orderItems.foodItem"})
    Optional<Order> findById(Long id);

    @Override
    @EntityGraph(attributePaths = {"user", "orderItems", "orderItems.foodItem"})
    List<Order> findAll(Sort sort);
}
