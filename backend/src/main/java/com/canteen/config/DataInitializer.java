package com.canteen.config;

import com.canteen.entity.MenuItem;
import com.canteen.entity.Role;
import com.canteen.entity.User;
import com.canteen.repository.MenuItemRepository;
import com.canteen.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final MenuItemRepository menuItemRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           MenuItemRepository menuItemRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.menuItemRepository = menuItemRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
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
                    new MenuItem("Masala Dosa", "Crispy golden crepe filled with spiced potato masala, served with chutney and sambar", new BigDecimal("50.00"), true),
                    new MenuItem("Veg Burger", "Grilled vegetable patty with lettuce, tomatoes, cheese, and special sauce", new BigDecimal("70.00"), true),
                    new MenuItem("Paneer Roll", "Flaky paratha wrapped around marinated cottage cheese cubes and sautéed onions", new BigDecimal("80.00"), true),
                    new MenuItem("Veg Biryani", "Aromatic basmati rice cooked with garden-fresh veggies and spices, served with raita", new BigDecimal("100.00"), true),
                    new MenuItem("Cold Coffee", "Chilled, creamy espresso blended with milk and topped with chocolate drizzle", new BigDecimal("40.00"), true),
                    new MenuItem("Samosa (2 pcs)", "Flaky fried pastry with spicy potato and peas filling", new BigDecimal("30.00"), true)
            );
            menuItemRepository.saveAll(sampleItems);
        }
    }
}
