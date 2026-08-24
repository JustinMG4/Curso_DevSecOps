package com.devsecops.apisecuritylab.order;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/orders/{orderId}")
    public CustomerOrder getOrderVulnerable(@PathVariable Long orderId, Authentication authentication) {
        return orderService.getOrderVulnerable(orderId, authentication);
    }

    @GetMapping("/orders/secure/{orderId}")
    public CustomerOrder getOrderSecure(@PathVariable Long orderId, Authentication authentication) {
        return orderService.getOrderSecure(orderId, authentication);
    }

    @GetMapping("/orders/{orderId}/client-trust")
    public CustomerOrder getOrderUsingClientUserId(@PathVariable Long orderId, @RequestParam Long userId) {
        return orderService.getOrderUsingClientUserId(orderId, userId);
    }

    @PutMapping("/orders/{orderId}/shipping-address")
    public CustomerOrder updateAddressVulnerable(@PathVariable Long orderId, @Valid @RequestBody ShippingAddressRequest request, Authentication authentication) {
        return orderService.updateAddressVulnerable(orderId, request.address(), authentication);
    }

    @PutMapping("/orders/secure/{orderId}/shipping-address")
    public CustomerOrder updateAddressSecure(@PathVariable Long orderId, @Valid @RequestBody ShippingAddressRequest request, Authentication authentication) {
        return orderService.updateAddressSecure(orderId, request.address(), authentication);
    }

    @DeleteMapping("/orders/{orderId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteVulnerable(@PathVariable Long orderId, Authentication authentication) {
        orderService.deleteVulnerable(orderId, authentication);
    }

    @DeleteMapping("/orders/secure/{orderId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSecure(@PathVariable Long orderId, Authentication authentication) {
        orderService.deleteSecure(orderId, authentication);
    }

    @GetMapping("/users/{userId}/orders/{orderId}")
    public CustomerOrder getNestedOrderVulnerable(@PathVariable Long userId, @PathVariable Long orderId, Authentication authentication) {
        return orderService.getNestedOrderVulnerable(userId, orderId, authentication);
    }

    @GetMapping("/users/{userId}/orders/secure/{orderId}")
    public CustomerOrder getNestedOrderSecure(@PathVariable Long userId, @PathVariable Long orderId, Authentication authentication) {
        return orderService.getNestedOrderSecure(userId, orderId, authentication);
    }
}
