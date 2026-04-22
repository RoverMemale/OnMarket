package com.onmarket.config;

import com.onmarket.entity.Category;
import com.onmarket.entity.Product;
import com.onmarket.entity.User;
import com.onmarket.repository.CategoryRepository;
import com.onmarket.repository.ProductRepository;
import com.onmarket.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@Slf4j
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0) {
            log.info("开始初始化测试数据...");

            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setEmail("admin@onmarket.com");
            admin.setNickname("管理员");
            admin.setRole(User.Role.ADMIN);
            userRepository.save(admin);
            log.info("创建管理员用户: admin / admin123");

            User user = new User();
            user.setUsername("testuser");
            user.setPassword(passwordEncoder.encode("123456"));
            user.setEmail("test@onmarket.com");
            user.setNickname("测试用户");
            user.setRole(User.Role.USER);
            userRepository.save(user);
            log.info("创建测试用户: testuser / 123456");

            Category electronics = new Category();
            electronics.setName("电子产品");
            electronics.setDescription("手机、电脑、数码配件等");
            categoryRepository.save(electronics);

            Category clothing = new Category();
            clothing.setName("服装鞋帽");
            clothing.setDescription("男装、女装、鞋类等");
            categoryRepository.save(clothing);

            Category food = new Category();
            food.setName("食品饮料");
            food.setDescription("零食、饮料、生鲜等");
            categoryRepository.save(food);

            createProduct(electronics, "iPhone 15 Pro", "最新款苹果手机，性能强大", new BigDecimal("8999.00"), 100, "https://via.placeholder.com/300x300?text=iPhone");
            createProduct(electronics, "MacBook Pro 14", "M3芯片，专业性能怪兽", new BigDecimal("14999.00"), 50, "https://via.placeholder.com/300x300?text=MacBook");
            createProduct(electronics, "AirPods Pro", "主动降噪，沉浸体验", new BigDecimal("1899.00"), 200, "https://via.placeholder.com/300x300?text=AirPods");
            createProduct(electronics, "iPad Air", "轻薄便携，办公娱乐两不误", new BigDecimal("4799.00"), 80, "https://via.placeholder.com/300x300?text=iPad");

            createProduct(clothing, "男士休闲T恤", "纯棉材质，舒适透气", new BigDecimal("99.00"), 500, "https://via.placeholder.com/300x300?text=T-Shirt");
            createProduct(clothing, "女士连衣裙", "时尚优雅，夏季必备", new BigDecimal("299.00"), 300, "https://via.placeholder.com/300x300?text=Dress");
            createProduct(clothing, "运动鞋", "轻便透气，跑步首选", new BigDecimal("399.00"), 250, "https://via.placeholder.com/300x300?text=Shoes");

            createProduct(food, "进口牛奶", "新西兰进口，营养丰富", new BigDecimal("69.00"), 1000, "https://via.placeholder.com/300x300?text=Milk");
            createProduct(food, "坚果礼盒", "多种坚果，健康零食", new BigDecimal("128.00"), 400, "https://via.placeholder.com/300x300?text=Nuts");
            createProduct(food, "有机绿茶", "高山云雾，清香回甘", new BigDecimal("88.00"), 600, "https://via.placeholder.com/300x300?text=Tea");

            log.info("测试数据初始化完成！");
        }
    }

    private void createProduct(Category category, String name, String description, BigDecimal price, Integer stock, String imageUrl) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setStock(stock);
        product.setImageUrl(imageUrl);
        product.setCategory(category);
        product.setActive(true);
        productRepository.save(product);
    }
}
