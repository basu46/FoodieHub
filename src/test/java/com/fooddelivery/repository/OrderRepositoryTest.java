package com.fooddelivery.repository;

import com.fooddelivery.entity.Category;
import com.fooddelivery.entity.FoodItem;
import com.fooddelivery.entity.Order;
import com.fooddelivery.entity.OrderItem;
import com.fooddelivery.entity.User;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.TestPropertySource;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

@DataJpaTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:order-test;MODE=MYSQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.test.mockito.reset-mocks=false"
})
class OrderRepositoryTest {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void findByIdShouldLoadOrderItemsAndFoodItemsForTrackingView() {
        User user = createUser();
        Category category = createCategory();
        FoodItem foodItem = createFoodItem(category);
        Order order = createOrder(user, foodItem);

        entityManager.flush();
        entityManager.clear();

        Optional<Order> found = orderRepository.findById(order.getId());
        entityManager.clear();

        assertThat(found).isPresent();
        assertThatCode(() -> found.get().getOrderItems().size()).doesNotThrowAnyException();
        assertThatCode(() -> found.get().getOrderItems().get(0).getFoodItem().getName()).doesNotThrowAnyException();
    }

    @Test
    void findByUserOrderByOrderDateDescShouldLoadOrderItemsAndFoodItemsForOrderHistory() {
        User user = createUser();
        Category category = createCategory();
        FoodItem foodItem = createFoodItem(category);
        createOrder(user, foodItem);

        entityManager.flush();
        entityManager.clear();

        var orders = orderRepository.findByUserOrderByOrderDateDesc(user);

        assertThat(orders).hasSize(1);
        assertThatCode(() -> orders.get(0).getOrderItems().size()).doesNotThrowAnyException();
        assertThatCode(() -> orders.get(0).getOrderItems().get(0).getFoodItem().getName()).doesNotThrowAnyException();
    }

    @Test
    void findAllWithSortShouldLoadUserAndOrderItemsForAdminViews() {
        User user = createUser();
        Category category = createCategory();
        FoodItem foodItem = createFoodItem(category);
        createOrder(user, foodItem);

        entityManager.flush();
        entityManager.clear();

        var orders = orderRepository.findAll(Sort.by(Sort.Direction.DESC, "orderDate"));

        assertThat(orders).hasSize(1);
        assertThatCode(() -> orders.get(0).getUser().getFullName()).doesNotThrowAnyException();
        assertThatCode(() -> orders.get(0).getOrderItems().get(0).getFoodItem().getName()).doesNotThrowAnyException();
    }

    private User createUser() {
        User user = new User();
        user.setFullName("Test User");
        user.setEmail("test@example.com");
        user.setPhoneNumber("1234567890");
        user.setPassword("secret");
        user.setRole("ROLE_CUSTOMER");
        user.setStatus("Active");
        entityManager.persist(user);
        return user;
    }

    private Category createCategory() {
        Category category = new Category();
        category.setName("Pizza");
        entityManager.persist(category);
        return category;
    }

    private FoodItem createFoodItem(Category category) {
        FoodItem foodItem = new FoodItem();
        foodItem.setName("Pepperoni Pizza");
        foodItem.setDescription("Tasty pizza");
        foodItem.setPrice(350.0);
        foodItem.setImageUrl("https://example.com/pizza.jpg");
        foodItem.setCategory(category);
        foodItem.setIsVeg(false);
        entityManager.persist(foodItem);
        return foodItem;
    }

    private Order createOrder(User user, FoodItem foodItem) {
        Order order = new Order();
        order.setUser(user);
        order.setOrderDate(LocalDateTime.now());
        order.setTotalAmount(350.0);
        order.setStatus("Pending");
        entityManager.persist(order);

        OrderItem orderItem = new OrderItem();
        orderItem.setOrder(order);
        orderItem.setFoodItem(foodItem);
        orderItem.setQuantity(1);
        orderItem.setPrice(350.0);
        entityManager.persist(orderItem);
        return order;
    }
}
