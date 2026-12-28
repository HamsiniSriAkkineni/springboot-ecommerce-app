package com.example.ecommerce.controller;

import com.example.ecommerce.model.*;
import com.example.ecommerce.service.StoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class StoreController {
    private final StoreService storeService;

    @PostMapping("/products")
    public Product createProduct(@RequestBody Product product) {
        return storeService.addProduct(product);
    }

    @GetMapping("/products")
    public List<Product> listProducts() {
        return storeService.getAllProducts();
    }

    @PostMapping("/cart")
    public CartItem addToCart(@RequestParam String email, @RequestParam Long productId, @RequestParam int qty) {
        return storeService.addToCart(email, productId, qty);
    }

    @PostMapping("/checkout")
    public Order checkout(@RequestParam String email) {
        return storeService.checkout(email);
    }
}
