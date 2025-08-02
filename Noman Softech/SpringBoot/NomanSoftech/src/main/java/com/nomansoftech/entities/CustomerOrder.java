package com.nomansoftech.entities;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.math.BigDecimal; // Add this import!

@Entity
@Table(name = "customerorder")
public class CustomerOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "orderId")
    private Integer orderId;

    @Column(name = "customerId", nullable = false)
    private Integer customerId;

    @Column(name = "userId", nullable = false)
    private Integer userId;

    @Column(name = "orderDate", nullable = false)
    private LocalDateTime orderDate;

    @Column(name = "orderStatus", length = 50, nullable = false)
    private String orderStatus;

    // --- CHANGE THIS LINE ---
    @Column(name = "totalAmount", precision = 10, scale = 2, nullable = false)
    private BigDecimal totalAmount; // Changed from Double to BigDecimal

    @Column(name = "deliveryAddress", length = 255, nullable = false)
    private String deliveryAddress;

    // --- Constructors ---
    public CustomerOrder() {
    }

    // Update constructor parameter type
    public CustomerOrder(Integer customerId, Integer userId, LocalDateTime orderDate, String orderStatus, BigDecimal totalAmount, String deliveryAddress) {
        this.customerId = customerId;
        this.userId = userId;
        this.orderDate = orderDate;
        this.orderStatus = orderStatus;
        this.totalAmount = totalAmount;
        this.deliveryAddress = deliveryAddress;
    }

    // --- Getters and Setters ---
    // Update getter and setter return/parameter types
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    // ... rest of your getters and setters (no changes needed for other fields)
    public Integer getOrderId() { return orderId; }
    public void setOrderId(Integer orderId) { this.orderId = orderId; }
    public Integer getCustomerId() { return customerId; }
    public void setCustomerId(Integer customerId) { this.customerId = customerId; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public LocalDateTime getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDateTime orderDate) { this.orderDate = orderDate; }
    public String getOrderStatus() { return orderStatus; }
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }

    @Override
    public String toString() {
        return "CustomerOrder{" +
               "orderId=" + orderId +
               ", customerId=" + customerId +
               ", userId=" + userId +
               ", orderDate=" + orderDate +
               ", orderStatus='" + orderStatus + '\'' +
               ", totalAmount=" + totalAmount +
               ", deliveryAddress='" + deliveryAddress + '\'' +
               '}';
    }
}