package com.devsecops.apisecuritylab.order;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "orders")
public class CustomerOrder {
    @Id
    private Long id;
    private Long ownerId;
    private String product;
    private BigDecimal amount;
    private String status;
    private String shippingAddress;

    protected CustomerOrder() {
    }

    public CustomerOrder(Long id, Long ownerId, String product, BigDecimal amount, String status, String shippingAddress) {
        this.id = id;
        this.ownerId = ownerId;
        this.product = product;
        this.amount = amount;
        this.status = status;
        this.shippingAddress = shippingAddress;
    }

    public Long getId() { return id; }
    public Long getOwnerId() { return ownerId; }
    public String getProduct() { return product; }
    public BigDecimal getAmount() { return amount; }
    public String getStatus() { return status; }
    public String getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; }
}
