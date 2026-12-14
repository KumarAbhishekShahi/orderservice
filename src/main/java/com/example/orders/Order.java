package com.example.orders;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "orders")
public class Order {

    public enum Status { PENDING, PAID, SHIPPED, CANCELLED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_email", nullable = false)
    private String customerEmail;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status = Status.PENDING;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected Order() {
        // required by JPA
    }

    public Order(String customerEmail, BigDecimal total) {
        this.customerEmail = customerEmail;
        this.total = total;
    }

    public Long getId() { return id; }

    public String getCustomerEmail() { return customerEmail; }

    public BigDecimal getTotal() { return total; }

    public Status getStatus() { return status; }

    public LocalDateTime getCreatedAt() { return createdAt; }

    public void markPaid() {
        if (status != Status.PENDING) {
            throw new IllegalStateException("Only PENDING orders can be paid, but order is " + status);
        }
        status = Status.PAID;
    }

    public void cancel() {
        if (status != Status.PENDING) {
            throw new IllegalStateException("Only PENDING orders can be cancelled, but order is " + status);
        }
        status = Status.CANCELLED;
    }
}
