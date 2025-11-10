
package com.example.backend.config;

import com.example.backend.model.Property;
import com.example.backend.model.Review;
import com.example.backend.model.User;
import com.example.backend.repository.PropertyRepository;
import com.example.backend.repository.ReviewRepository;
import com.example.backend.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataSeeder.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PropertyRepository propertyRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() > 0) {
            logger.info("Database already contains data. Skipping seeding.");
            return;
        }

        logger.info("Starting database seeding...");

        // Создаём пользователей
        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword("admin123");
        admin.setEmail("admin@rental.com");
        admin.setFullName("Администратор Системы");
        admin.setPhone("+77001234567");
        admin.setRole("ADMIN");
        userRepository.save(admin);

        User landlord1 = new User();
        landlord1.setUsername("landlord1");
        landlord1.setPassword("pass123");
        landlord1.setEmail("landlord1@rental.com");
        landlord1.setFullName("Иван Иванов");
        landlord1.setPhone("+77011234567");
        landlord1.setRole("LANDLORD");
        userRepository.save(landlord1);

        User landlord2 = new User();
        landlord2.setUsername("landlord2");
        landlord2.setPassword("pass123");
        landlord2.setEmail("landlord2@rental.com");
        landlord2.setFullName("Мария Петрова");
        landlord2.setPhone("+77021234567");
        landlord2.setRole("LANDLORD");
        userRepository.save(landlord2);

        User tenant1 = new User();
        tenant1.setUsername("tenant1");
        tenant1.setPassword("pass123");
        tenant1.setEmail("tenant1@rental.com");
        tenant1.setFullName("Алексей Сидоров");
        tenant1.setPhone("+77031234567");
        tenant1.setRole("TENANT");
        userRepository.save(tenant1);

        User tenant2 = new User();
        tenant2.setUsername("tenant2");
        tenant2.setPassword("pass123");
        tenant2.setEmail("tenant2@rental.com");
        tenant2.setFullName("Елена Козлова");
        tenant2.setPhone("+77041234567");
        tenant2.setRole("TENANT");
        userRepository.save(tenant2);

        logger.info("Created {} users", userRepository.count());

        // Создаём объявления
        Property prop1 = new Property(
                "Уютная 2-комнатная квартира в центре Астаны",
                "Прекрасная квартира с современным ремонтом, рядом с ТРЦ Мега. " +
                        "Вся необходимая техника и мебель. Развитая инфраструктура.",
                150000.0,
                "Астана, район Есиль",
                "Квартира",
                2, 1, 65.0,
                true,
                landlord1
        );
        propertyRepository.save(prop1);

        Property prop2 = new Property(
                "Просторный дом с садом",
                "Трёхэтажный коттедж в элитном районе. Закрытая территория, охрана 24/7. " +
                        "Гараж на 2 машины, баня, беседка.",
                500000.0,
                "Астана, район Алматы",
                "Дом",
                5, 3, 250.0,
                true,
                landlord2
        );
        propertyRepository.save(prop2);

        Property prop3 = new Property(
                "Студия для студентов",
                "Компактная студия возле университета им. Гумилёва. " +
                        "Всё необходимое для комфортного проживания.",
                80000.0,
                "Астана, район Сарыарка",
                "Квартира",
                1, 1, 28.0,
                true,
                landlord1
        );
        propertyRepository.save(prop3);

        Property prop4 = new Property(
                "Офисное помещение в бизнес-центре",
                "Современный офис площадью 120 кв.м. на 5 этаже бизнес-центра. " +
                        "Панорамные окна, кондиционирование, парковка.",
                300000.0,
                "Астана, район Есиль",
                "Коммерческая",
                0, 2, 120.0,
                true,
                landlord2
        );
        propertyRepository.save(prop4);

        Property prop5 = new Property(
                "3-комнатная квартира с видом на Байтерек",
                "Премиум жильё в новом ЖК. Евроремонт, встроенная техника, " +
                        "консьерж-сервис. Потрясающий вид на главную достопримечательность столицы.",
                250000.0,
                "Астана, район Есиль",
                "Квартира",
                3, 2, 95.0,
                false,
                landlord1
        );
        propertyRepository.save(prop5);

        logger.info("Created {} properties", propertyRepository.count());

        // Создаём отзывы
        Review review1 = new Review(
                "Отличная квартира! Всё как на фото, хозяин приветливый. Рекомендую!",
                5,
                tenant1,
                prop1
        );
        review1.setApproved(true);
        reviewRepository.save(review1);

        Review review2 = new Review(
                "Замечательный дом для большой семьи. Детям особенно понравился сад и бассейн.",
                5,
                tenant2,
                prop2
        );
        review2.setApproved(true);
        reviewRepository.save(review2);

        Review review3 = new Review(
                "Для студента - идеальный вариант. Близко к университету, цена приемлемая.",
                4,
                tenant1,
                prop3
        );
        review3.setApproved(true);
        reviewRepository.save(review3);

        Review review4 = new Review(
                "Хорошее расположение, но хотелось бы больше места для парковки.",
                4,
                tenant2,
                prop1
        );
        review4.setApproved(false);
        reviewRepository.save(review4);

        logger.info("Created {} reviews", reviewRepository.count());
        logger.info("Database seeding completed successfully!");

        logger.info("=== DEMO CREDENTIALS ===");
        logger.info("Admin: username=admin, password=admin123");
        logger.info("Landlord: username=landlord1, password=pass123");
        logger.info("Tenant: username=tenant1, password=pass123");
    }
}