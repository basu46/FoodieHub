package com.fooddelivery.repository;

import com.fooddelivery.entity.CartItem;
import com.fooddelivery.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CartRepository extends JpaRepository<CartItem, Long> {
    @EntityGraph(attributePaths = {"foodItem"})
    List<CartItem> findByUser(User user);

    void deleteByUser(User user);
}
