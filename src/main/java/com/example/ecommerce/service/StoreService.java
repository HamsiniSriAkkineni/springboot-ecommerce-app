package com.example.ecommerce.service;

import com.example.ecommerce.model.*;
import com.example.ecommerce.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StoreService {
    private final ProductRepository productRepo;
    private final CartItemRepository cartRepo;
    private final OrderRepository orderRepo;

    public Product addProduct(Product product) {
        return productRepo.save(product);
    }

    public List<Product> getAllProducts() {
        return productRepo.findAll();
    }

    public CartItem addToCart(String email, Long productId, int qty) {
        Product product = productRepo.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        if (product.getStock() < qty) {
            throw new RuntimeException("Insufficient stock");
        }
        return cartRepo.save(new CartItem(null, email, product, qty));
    }

    @Transactional
    public Order checkout(String email) {
        List<CartItem> items = cartRepo.findByUserEmail(email);
        if (items.isEmpty()) throw new RuntimeException("Cart is empty");

        double total = 0;
        for (CartItem item : items) {
            Product p = item.getProduct();
            if (p.getStock() < item.getQuantity()) {
                throw new RuntimeException("Out of stock: " + p.getName());
            }
            p.setStock(p.getStock() - item.getQuantity());
            productRepo.save(p);
            total += p.getPrice() * item.getQuantity();
        }

        cartRepo.deleteByUserEmail(email);
        return orderRepo.save(new Order(null, email, total, "CONFIRMED", LocalDateTime.now()));
    }
}
