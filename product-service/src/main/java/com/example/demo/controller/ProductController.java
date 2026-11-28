
package com.example.demo.controller;

import com.example.demo.entity.Product;
import com.example.demo.repository.ProductRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductRepository repository;

    @Value("${server.port}")
    private String serverPort;

    public ProductController(ProductRepository repository) {
        this.repository = repository;
    }

    // CREATE
    @PostMapping
    public Product createProduct(@RequestBody Product product) {
        return repository.save(product);
    }

    // READ ALL
    @GetMapping
    public List<Product> getAllProducts() {
        return repository.findAll();
    }

    // READ BY ID
    @GetMapping("/{id}")
    public Product getProduct(@PathVariable Long id) {
        return repository.findById(id).orElse(null);
    }

    // UPDATE
    @PutMapping("/{id}")
    public Product updateProduct(@PathVariable Long id,
                                 @RequestBody Product product) {

        Product existingProduct = repository.findById(id).orElse(null);

        if (existingProduct == null) {
            return null;
        }

        existingProduct.setName(product.getName());
        existingProduct.setType(product.getType());
        existingProduct.setPrice(product.getPrice());
        existingProduct.setDownloadUrl(product.getDownloadUrl());

        return repository.save(existingProduct);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public String deleteProduct(@PathVariable Long id) {

        if (!repository.existsById(id)) {
            return "Product not found";
        }

        repository.deleteById(id);
        return "Product deleted successfully";
    }

    // CHECK SERVICE INSTANCE
    @GetMapping("/instance")
    public String getInstance() {
        return "Product Service running on port: " + serverPort;
    }
}
