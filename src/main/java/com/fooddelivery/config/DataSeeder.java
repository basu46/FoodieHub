package com.fooddelivery.config;

import com.fooddelivery.entity.Category;
import com.fooddelivery.entity.FoodItem;
import com.fooddelivery.entity.Restaurant;
import com.fooddelivery.entity.User;
import com.fooddelivery.repository.CategoryRepository;
import com.fooddelivery.repository.FoodItemRepository;
import com.fooddelivery.repository.RestaurantRepository;
import com.fooddelivery.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

        private final CategoryRepository categoryRepository;
        private final FoodItemRepository foodItemRepository;
        private final RestaurantRepository restaurantRepository;
        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;

        public DataSeeder(CategoryRepository categoryRepository, FoodItemRepository foodItemRepository,
                        RestaurantRepository restaurantRepository, UserRepository userRepository,
                        PasswordEncoder passwordEncoder) {
                this.categoryRepository = categoryRepository;
                this.foodItemRepository = foodItemRepository;
                this.restaurantRepository = restaurantRepository;
                this.userRepository = userRepository;
                this.passwordEncoder = passwordEncoder;
        }

        @Override
        public void run(String... args) throws Exception {
                seedUsers();
                seedRestaurants();

                if (foodItemRepository.count() >= 30) {
                        return; // Data already seeded
                }

                List<String> categoryNames = Arrays.asList(
                                "Pizza", "Burger", "Biryani", "Pasta", "Sandwich",
                                "Chinese", "Snacks", "Desserts", "Drinks", "South Indian", "North Indian");

                for (String name : categoryNames) {
                        if (categoryRepository.findByNameIgnoreCase(name) == null) {
                                Category cat = new Category();
                                cat.setName(name);
                                categoryRepository.save(cat);
                        }
                }

                // 30 unique items covering all categories!
                seedFoodItem("Margherita Pizza", "Classic cheese and tomato pizza", 250.0, "Pizza",
                                "https://images.unsplash.com/photo-1574071318508-1cdbab80d002");
                seedFoodItem("Pepperoni Pizza", "Spicy pepperoni with mozzarella", 350.0, "Pizza",
                                "https://images.unsplash.com/photo-1628840042765-356cda07504e");
                seedFoodItem("BBQ Chicken Pizza", "Smoky BBQ chicken pizza", 400.0, "Pizza",
                                "https://images.unsplash.com/photo-1565299624946-b28f40a0ae38");

                seedFoodItem("Classic Burger", "Juicy beef patty with lettuce", 150.0, "Burger",
                                "https://images.unsplash.com/photo-1568901346375-23c9450c58cd");
                seedFoodItem("Cheese Burger", "Double cheese with secret sauce", 180.0, "Burger",
                                "https://images.unsplash.com/photo-1550547660-d9450f859349");
                seedFoodItem("Veggie Burger", "Healthy plant-based burger", 140.0, "Burger",
                                "https://images.unsplash.com/photo-1585238342024-78d387f4a707");

                seedFoodItem("Chicken Biryani", "Aromatic basmati rice with chicken", 300.0, "Biryani",
                                "https://images.unsplash.com/photo-1563379091339-03b21ab4a4f8");
                seedFoodItem("Mutton Biryani", "Rich and spicy mutton biryani", 450.0, "Biryani",
                                "https://images.unsplash.com/photo-1589302168068-964664d93cb0");
                seedFoodItem("Veg Biryani", "Mixed vegetables with saffron rice", 250.0, "Biryani",
                                "https://images.unsplash.com/photo-1631515243349-e0cb75fb8d3a");

                seedFoodItem("Penne Arrabbiata", "Spicy tomato pasta", 220.0, "Pasta",
                                "https://images.unsplash.com/photo-1555949258-eb67b1ef0ceb");
                seedFoodItem("Alfredo Pasta", "Creamy cheese and mushroom", 260.0, "Pasta",
                                "https://images.unsplash.com/photo-1645112411341-6c4fd023714a");
                seedFoodItem("Mac and Cheese", "Comforting baked mac and cheese", 200.0, "Pasta",
                                "https://images.unsplash.com/photo-1543339494-b4cd4f7ba686");

                seedFoodItem("Club Sandwich", "Triple decker chicken sandwich", 180.0, "Sandwich",
                                "https://images.unsplash.com/photo-1528735602780-2552fd46c7af");
                seedFoodItem("Grilled Cheese", "Classic melted cheese sandwich", 120.0, "Sandwich",
                                "https://images.unsplash.com/photo-1528736235302-52922df5c122");
                seedFoodItem("Veg Paneer Tikka Sandwich", "Spicy paneer filling", 160.0, "Sandwich",
                                "https://images.unsplash.com/photo-1550508139-b967012fd168");

                seedFoodItem("Hakka Noodles", "Stir fried noodles with veggies", 190.0, "Chinese",
                                "https://images.unsplash.com/photo-1585032226651-759b368d7246");
                seedFoodItem("Manchurian", "Spicy Indo-Chinese vegetable balls", 210.0, "Chinese",
                                "https://images.unsplash.com/photo-1626804475297-41609ea005cb");

                seedFoodItem("French Fries", "Crispy golden salted fries", 100.0, "Snacks",
                                "https://images.unsplash.com/photo-1576107232684-1279f39085ac");
                seedFoodItem("Nachos", "Cheesy nachos with salsa", 150.0, "Snacks",
                                "https://images.unsplash.com/photo-1513456852971-30db7fdfa759");

                seedFoodItem("Chocolate Brownie", "Rich and fudgy chocolate brownie", 150.0, "Desserts",
                                "https://images.unsplash.com/photo-1606313564200-e75d5e30476c");
                seedFoodItem("Cheesecake", "New York style cherry cheesecake", 200.0, "Desserts",
                                "https://images.unsplash.com/photo-1533134242443-d4fd215305ad");
                seedFoodItem("Ice Cream Sundae", "Vanilla, chocolate, and strawberry scoops", 180.0, "Desserts",
                                "https://images.unsplash.com/photo-1563805042-7684c8a9e9ce");

                seedFoodItem("Cold Coffee", "Refreshing iced coffee", 120.0, "Drinks",
                                "https://images.unsplash.com/photo-1461023058943-07fcbe16d735");
                seedFoodItem("Mojito", "Minty fresh lime fizz", 140.0, "Drinks",
                                "https://images.unsplash.com/photo-1551024709-8f23befc6f87");
                seedFoodItem("Mango Shake", "Thick mango milkshake", 130.0, "Drinks",
                                "https://images.unsplash.com/photo-1553530666-ba11a7da3888");

                seedFoodItem("Masala Dosa", "Crispy crepe with potato filling", 140.0, "South Indian",
                                "https://images.unsplash.com/photo-1589301760014-d929f39ce9b1");
                seedFoodItem("Idli Sambar", "Steamed rice cakes with lentil soup", 100.0, "South Indian",
                                "https://images.unsplash.com/photo-1630383249896-424e482d0a2b");

                seedFoodItem("Butter Chicken", "Creamy tomato chicken curry", 350.0, "North Indian",
                                "https://images.unsplash.com/photo-1603894584373-5ac82b2ae398");
                seedFoodItem("Paneer Butter Masala", "Cottage cheese in rich gravy", 280.0, "North Indian",
                                "https://images.unsplash.com/photo-1631452180519-c014fe946bc0");
                seedFoodItem("Garlic Naan", "Soft bread with garlic and butter", 60.0, "North Indian",
                                "https://images.unsplash.com/photo-1610197775079-0dfbeb73daaf");
        }

        private void seedUsers() {
                if (userRepository.count() > 0)
                        return;

                User admin = new User();
                admin.setFullName("Admin User");
                admin.setEmail("admin@foodiehub.com");
                admin.setPhoneNumber("9999999999");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setRole("ROLE_ADMIN");
                admin.setStatus("Active");
                userRepository.save(admin);

                User customer = new User();
                customer.setFullName("John Doe");
                customer.setEmail("customer@foodiehub.com");
                customer.setPhoneNumber("8888888888");
                customer.setPassword(passwordEncoder.encode("customer123"));
                customer.setRole("ROLE_CUSTOMER");
                customer.setStatus("Active");
                userRepository.save(customer);
        }

        private void seedRestaurants() {
                if (restaurantRepository.count() > 0)
                        return;

                createRes("Pizza Hut", "Italian", "10:00 AM", "11:00 PM", "30 mins",
                                "https://images.unsplash.com/photo-1513104890-38f65296a9b0", 4.5);
                createRes("Burger King", "American Fast Food", "09:00 AM", "11:00 PM", "25 mins",
                                "https://images.unsplash.com/photo-1568901346375-23c9450c58cd", 4.2);
                createRes("Behrouz Biryani", "Indian", "11:00 AM", "12:00 AM", "45 mins",
                                "https://images.unsplash.com/photo-1563379091339-03b21ab4a4f8", 4.7);
                createRes("Mainland China", "Chinese", "12:00 PM", "10:30 PM", "40 mins",
                                "https://images.unsplash.com/photo-1585032226651-759b368d7246", 4.4);
        }

        private void createRes(String name, String cuisine, String open, String close, String eta, String img,
                        Double rating) {
                Restaurant r = new Restaurant();
                r.setName(name);
                r.setCuisine(cuisine);
                r.setOpeningTime(open);
                r.setClosingTime(close);
                r.setEstimatedDeliveryTime(eta);
                r.setImageUrl(img);
                r.setRating(rating);
                r.setTotalReviews((int) (Math.random() * 500) + 100);
                r.setDistance(Math.round((Math.random() * 8.0 + 1.0) * 10.0) / 10.0); // e.g. 3.5 km
                r.setIsOpen(true);
                r.setDescription("Best " + cuisine + " food in town!");
                restaurantRepository.save(r);
        }

        private void seedFoodItem(String name, String desc, Double price, String catName, String imgUrl) {
                if (foodItemRepository.count() > 35)
                        return;
                Category category = categoryRepository.findByNameIgnoreCase(catName);
                if (category == null)
                        return;

                FoodItem item = new FoodItem(name, desc, price, imgUrl);
                item.setCategory(category);
                item.setAvailability(true);
                item.setRating(Math.round((Math.random() * 2.0 + 3.0) * 10.0) / 10.0); // Random rating between 3.0 and
                                                                                       // 5.0

                // Randomly assign to a restaurant
                List<Restaurant> allRes = restaurantRepository.findAll();
                if (!allRes.isEmpty()) {
                        item.setRestaurant(allRes.get((int) (Math.random() * allRes.size())));
                }

                foodItemRepository.save(item);
        }
}
