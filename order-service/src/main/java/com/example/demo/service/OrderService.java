
package com.example.demo.service;

import com.example.demo.client.ProductClient;
import com.example.demo.client.UserClient;
import com.example.demo.dto.Product;
import com.example.demo.dto.User;
import com.example.demo.entity.Order;
import com.example.demo.repository.OrderRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserClient userClient;
    private final ProductClient productClient;

    public OrderService(OrderRepository orderRepository,
                        UserClient userClient,
                        ProductClient productClient) {
        this.orderRepository = orderRepository;
        this.userClient = userClient;
        this.productClient = productClient;
    }

    public Order createOrder(Order order, String email) {

        User user = userClient.getUserByEmail(email);

        if (user == null) {
            throw new RuntimeException("User not found");
        }

        Product product = productClient.getProduct(order.getProductId());

        if (product == null) {
            throw new RuntimeException("Product not found");
        }

        // Always use the logged-in customer's ID
        order.setUserId(user.getId());

        order.setPurchaseStatus("COMPLETED");
        order.setCreatedAt(LocalDateTime.now());

        return orderRepository.save(order);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public List<Order> getOrdersByUserId(Long userId) {
        return orderRepository.findByUserId(userId);
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id).orElse(null);
    }
}
