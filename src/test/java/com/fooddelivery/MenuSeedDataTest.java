package com.fooddelivery;

import com.fooddelivery.repository.FoodItemRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class MenuSeedDataTest {

    @Autowired
    private FoodItemRepository foodItemRepository;

    @Test
    void menuItemsShouldBeSeededOnStartup() {
        assertThat(foodItemRepository.count()).isGreaterThanOrEqualTo(20);
    }
}
