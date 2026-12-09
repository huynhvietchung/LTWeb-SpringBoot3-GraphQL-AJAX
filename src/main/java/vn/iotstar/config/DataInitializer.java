package vn.iotstar.config;

import java.util.ArrayList;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initSampleGraphqlData(CategoryRepository categoryRepository, ProductRepository productRepository) {
        return args -> {
            if (categoryRepository.count() > 0) {
                return;
            }

            Category laptop = categoryRepository.save(new Category(null, "Laptop", "https://placehold.co/80x80/2563eb/white?text=Laptop", new ArrayList<>()));
            Category phone = categoryRepository.save(new Category(null, "Smartphone", "https://placehold.co/80x80/16a34a/white?text=Phone", new ArrayList<>()));
            Category accessory = categoryRepository.save(new Category(null, "Phụ kiện", "https://placehold.co/80x80/d97706/white?text=Gear", new ArrayList<>()));

            productRepository.save(new Product(null, "Chuột không dây Logitech M331", 45,
                    "Chuột văn phòng siêu êm Quiet Plus", 350000.0,
                    "https://placehold.co/300x200/fef3c7/92400e?text=Logitech+M331", accessory));
            productRepository.save(new Product(null, "Bàn phím cơ Keychron K8 Pro", 20,
                    "Bàn phím cơ Bluetooth Hotswap RGB", 2390000.0,
                    "https://placehold.co/300x200/fef3c7/92400e?text=Keychron+K8", accessory));
            productRepository.save(new Product(null, "Samsung Galaxy A55 5G", 25,
                    "Màn hình Super AMOLED 120Hz, Pin 5000mAh", 9490000.0,
                    "https://placehold.co/300x200/dcfce7/166534?text=Galaxy+A55", phone));
            productRepository.save(new Product(null, "Laptop ASUS Vivobook 15", 15,
                    "Intel Core i5-1335U, RAM 16GB, SSD 512GB", 15990000.0,
                    "https://placehold.co/300x200/dbeafe/1e40af?text=Vivobook+15", laptop));
            productRepository.save(new Product(null, "MacBook Air M3 13 inch", 10,
                    "Apple M3, RAM 16GB, SSD 256GB", 27990000.0,
                    "https://placehold.co/300x200/dbeafe/1e40af?text=MacBook+Air+M3", laptop));
            productRepository.save(new Product(null, "iPhone 16 Pro Max 256GB", 12,
                    "Chip A18 Pro, Khung Titan Tự Nhiên", 33990000.0,
                    "https://placehold.co/300x200/dcfce7/166534?text=iPhone+16+Pro", phone));
        };
    }
}
