
package com.example.demo.controller;

import com.example.demo.client.UserClient;
import com.example.demo.dto.User;
import com.example.demo.entity.Order;
import com.example.demo.service.OrderService;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;
    private final UserClient userClient;

    public OrderController(OrderService orderService, UserClient userClient) {
        this.orderService = orderService;
        this.userClient = userClient;
    }

    @PostMapping
    public Order createOrder(
            @RequestBody Order order,
            Authentication authentication) {

        return orderService.createOrder(
                order, authentication.getName());
    }

    @GetMapping
    public List<Order> getAllOrders(Authentication authentication) {

        if (isAdmin(authentication)) {
            return orderService.getAllOrders();
        }

        Long userId = getUserId(authentication.getName());

        return orderService.getOrdersByUserId(userId);
    }

    @GetMapping("/{id}")
    public Order getOrder(
            @PathVariable Long id,
            Authentication authentication) {

        Order order = orderService.getOrderById(id);

        if (order == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Order not found");
        }

        if (isAdmin(authentication)) {
            return order;
        }

        Long userId = getUserId(authentication.getName());

        if (!order.getUserId().equals(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Access denied");
        }

        return order;
    }

    private Long getUserId(String email) {
        User user = userClient.getUserByEmail(email);

        if (user == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "User not found");
        }

        return user.getId();
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}

