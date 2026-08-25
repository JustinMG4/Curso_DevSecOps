package com.devsecops.apisecuritylab.order;

import com.devsecops.apisecuritylab.exception.ResourceNotFoundException;
import com.devsecops.apisecuritylab.security.UserPrincipal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    /*
     * INTENTIONALLY VULNERABLE
     * Training purpose only.
     */
    public CustomerOrder    getOrderVulnerable(Long orderId, Authentication authentication) {
        CustomerOrder order = findOrder(orderId);
        log.info("AUTHENTICATED_USER={} REQUESTED_ORDER={} ORDER_OWNER={} AUTHORIZATION_RESULT=NOT_CHECKED",
            currentUser(authentication).userId(), orderId, order.getOwnerId());
        return order;
    }

    public CustomerOrder getOrderSecure(Long orderId, Authentication authentication) {
        Long authenticatedUserId = currentUser(authentication).userId();
        return orderRepository.findByIdAndOwnerId(orderId, authenticatedUserId)
            .map(order -> {
                log.info("AUTHENTICATED_USER={} REQUESTED_ORDER={} ORDER_OWNER={} AUTHORIZATION_RESULT=ALLOWED",
                    authenticatedUserId, orderId, order.getOwnerId());
                return order;
            })
            .orElseThrow(() -> {
                log.info("AUTHENTICATED_USER={} REQUESTED_ORDER={} AUTHORIZATION_RESULT=DENIED", authenticatedUserId, orderId);
                return new ResourceNotFoundException("Resource not found");
            });
    }

    @Transactional
    public CustomerOrder updateAddressVulnerable(Long orderId, String address, Authentication authentication) {
        CustomerOrder order = findOrder(orderId);
        log.info("AUTHENTICATED_USER={} REQUESTED_ORDER={} ORDER_OWNER={} ACTION=UPDATE_ADDRESS AUTHORIZATION_RESULT=NOT_CHECKED",
            currentUser(authentication).userId(), orderId, order.getOwnerId());
        order.setShippingAddress(address);
        return order;
    }

    @Transactional
    public CustomerOrder updateAddressSecure(Long orderId, String address, Authentication authentication) {
        CustomerOrder order = getOrderSecure(orderId, authentication);
        order.setShippingAddress(address);
        return order;
    }

    @Transactional
    public void deleteVulnerable(Long orderId, Authentication authentication) {
        CustomerOrder order = findOrder(orderId);
        log.info("AUTHENTICATED_USER={} REQUESTED_ORDER={} ORDER_OWNER={} ACTION=DELETE AUTHORIZATION_RESULT=NOT_CHECKED",
            currentUser(authentication).userId(), orderId, order.getOwnerId());
        orderRepository.delete(order);
    }

    @Transactional
    public void deleteSecure(Long orderId, Authentication authentication) {
        CustomerOrder order = getOrderSecure(orderId, authentication);
        orderRepository.delete(order);
    }

    /*
     * INTENTIONALLY VULNERABLE
     * Training purpose only: userId from the client is not a trustworthy identity source.
     */
    public CustomerOrder getOrderUsingClientUserId(Long orderId, Long userIdFromClient) {
        return orderRepository.findByIdAndOwnerId(orderId, userIdFromClient)
            .orElseThrow(() -> new ResourceNotFoundException("Resource not found"));
    }

    /*
     * INTENTIONALLY VULNERABLE
     * Verifies that the path userId matches the authenticated user, but does not verify that orderId belongs to that user.
     */
    public CustomerOrder getNestedOrderVulnerable(Long userId, Long orderId, Authentication authentication) {
        if (!currentUser(authentication).userId().equals(userId)) {
            throw new ResourceNotFoundException("Resource not found");
        }
        return findOrder(orderId);
    }

    public CustomerOrder getNestedOrderSecure(Long userId, Long orderId, Authentication authentication) {
        UserPrincipal principal = currentUser(authentication);
        if (!principal.userId().equals(userId)) {
            throw new ResourceNotFoundException("Resource not found");
        }
        return getOrderSecure(orderId, authentication);
    }

    private CustomerOrder findOrder(Long orderId) {
        return orderRepository.findById(orderId).orElseThrow(() -> new ResourceNotFoundException("Resource not found"));
    }

    private UserPrincipal currentUser(Authentication authentication) {
        return (UserPrincipal) authentication.getPrincipal();
    }
}
