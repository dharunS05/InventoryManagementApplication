package com.Ekart.EMart.seeding;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.Ekart.EMart.entity.Product;
import com.Ekart.EMart.entity.ProductImage;
import com.Ekart.EMart.repository.ProductRepository;

@Component
public class ProductSeed implements CommandLineRunner {

    @Autowired
    private ProductRepository productRepository;

    @Override
    public void run(String... args) throws Exception {

        if (productRepository.count() == 0) {

            List<Product> products = List.of(
                buildProduct(
                    "Apple iPhone 15", 799.0,
                    "SmartPhone with A16 Chip", "Phones", "Amazon",
                    4.8, 5, "/products/1.jpg"),

                buildProduct(
                    "Samsung Galaxy S23", 749.0,
                    "Flagship Android with Snapdragon 8 Gen 2", "Phones", "Flipkart",
                    4.7, 8, "/products/2.jpg"),

                buildProduct(
                    "Dell XPS 13", 1199.0,
                    "Ultrabook with Intel i7 and 16GB RAM", "Laptops", "Amazon",
                    4.6, 3, "/products/3.jpg"),

                buildProduct(
                    "Sony WH-1000XM5", 349.0,
                    "Noise Cancelling Wireless Headphones", "Audio", "Croma",
                    4.9, 10, "/products/4.jpg"),

                buildProduct(
                    "Apple MacBook Air M2", 999.0,
                    "Lightweight laptop with M2 chip", "Laptops", "Amazon",
                    4.8, 4, "/products/5.jpg"),

                buildProduct(
                    "Canon EOS R50", 679.0,
                    "Mirrorless Camera with 24MP sensor", "Cameras", "Reliance Digital",
                    4.5, 2, "/products/6.jpg"),

                buildProduct(
                    "OnePlus 11", 699.0,
                    "Flagship killer with Snapdragon 8 Gen 2", "Phones", "Amazon",
                    4.6, 6, "/products/7.jpg"),

                buildProduct(
                    "JBL Flip 6", 129.0,
                    "Portable Bluetooth Speaker", "Audio", "Flipkart",
                    4.4, 12, "/products/8.jpg"),

                buildProduct(
                    "HP Envy x360", 899.0,
                    "2-in-1 Laptop with Ryzen 7", "Laptops", "Amazon",
                    4.7, 5, "/products/9.jpg"),

                buildProduct(
                    "Google Pixel 7", 649.0,
                    "Clean Android experience with Tensor chip", "Phones", "Flipkart",
                    4.5, 7, "/products/10.jpg")
            );

            productRepository.saveAll(products);
            System.out.println("Seeding Successfully......");

        } else {
            System.out.println("Data Already Present ");
        }
    }

    /**
     * Helper to build a Product with default numOfReview=0 and empty review list,
     * and a single ProductImage for the given path.
     */
    private Product buildProduct(String name, Double price, String description,
                                 String category, String seller,
                                 Double rating, Integer stock, String imagePath) {

        Product product = new Product();
        product.setName(name);
        product.setPrice(price);
        product.setDescription(description);
        product.setCategory(category);
        product.setSeller(seller);
        product.setRating(rating);
        product.setNumOfReview(0);
        product.setStock(stock);

        // Images — wrap path into a ProductImage entity
        ProductImage image = new ProductImage();
        image.setUrl("/uploads"+imagePath);
        image.setPublicId(imagePath);
        product.setImages(new ArrayList<>(List.of(image)));

        // Review list — initialize empty (required for the @OneToMany mapping)
        product.setReview(new ArrayList<>());

        return product;
    }
}