package com.canteen.config;

import com.canteen.entity.MenuItem;
import com.canteen.entity.Order;
import com.canteen.entity.Role;
import com.canteen.entity.User;
import com.canteen.repository.MenuItemRepository;
import com.canteen.repository.OrderRepository;
import com.canteen.repository.UserRepository;
import com.canteen.service.OrderService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final MenuItemRepository menuItemRepository;
    private final OrderRepository orderRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           MenuItemRepository menuItemRepository,
                           OrderRepository orderRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.menuItemRepository = menuItemRepository;
        this.orderRepository = orderRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        // Seed Admin User if not exists
        if (!userRepository.existsByEmail("admin@canteen.com")) {
            User admin = new User(
                    "Canteen Admin",
                    "admin@canteen.com",
                    passwordEncoder.encode("admin123"),
                    Role.ADMIN
            );
            userRepository.save(admin);
        }

        // Seed Sample Student User if not exists
        if (!userRepository.existsByEmail("student@canteen.com")) {
            User student = new User(
                    "Student User",
                    "student@canteen.com",
                    passwordEncoder.encode("student123"),
                    Role.STUDENT
            );
            userRepository.save(student);
        }

        // Seed Sample Menu Items if empty
        if (menuItemRepository.count() == 0) {
            List<MenuItem> sampleItems = List.of(
                    new MenuItem("Masala Dosa", "Crispy golden crepe filled with spiced potato masala, served with chutney and sambar", new BigDecimal("50.00"), true, "South Indian", null),
                    new MenuItem("Veg Burger", "Grilled vegetable patty with lettuce, tomatoes, cheese, and special sauce", new BigDecimal("70.00"), true, "Fast Food", null),
                    new MenuItem("Paneer Roll", "Flaky paratha wrapped around marinated cottage cheese cubes and sautéed onions", new BigDecimal("80.00"), true, "Snacks", null),
                    new MenuItem("Veg Biryani", "Aromatic basmati rice cooked with garden-fresh veggies and spices, served with raita", new BigDecimal("100.00"), true, "Meals", null),
                    new MenuItem("Cold Coffee", "Chilled, creamy espresso blended with milk and topped with chocolate drizzle", new BigDecimal("40.00"), true, "Beverages", null),
                    new MenuItem("Samosa (2 pcs)", "Flaky fried pastry with spicy potato and peas filling", new BigDecimal("30.00"), true, "Snacks", null)
            );
            menuItemRepository.saveAll(sampleItems);
        } else {
            // Backfill categories for existing items created prior to category support
            Map<String, String> defaultCategories = Map.of(
                    "Masala Dosa", "South Indian",
                    "Veg Burger", "Fast Food",
                    "Paneer Roll", "Snacks",
                    "Veg Biryani", "Meals",
                    "Cold Coffee", "Beverages",
                    "Samosa (2 pcs)", "Snacks"
            );
            for (MenuItem item : menuItemRepository.findAll()) {
                if (item.getCategory() == null || item.getCategory().isBlank()) {
                    item.setCategory(defaultCategories.getOrDefault(item.getName(), "Snacks"));
                    menuItemRepository.save(item);
                }
            }
        }

        // Backfill pickup tokens for any pre-existing orders without losing existing order data
        for (Order order : orderRepository.findAll()) {
            if (order.getTokenNumber() == null || order.getTokenNumber().isBlank()) {
                order.setTokenNumber(OrderService.generateTokenNumber(order.getId()));
                orderRepository.save(order);
            }
        }
    }
}
