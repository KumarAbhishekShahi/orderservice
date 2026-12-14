package com.example.orders;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final OrderRepository orders;

    public OrderService(OrderRepository orders) {
        this.orders = orders;
    }

    @Transactional
    public Order create(String customerEmail, BigDecimal total) {
        if (total == null || total.signum() <= 0) {
            throw new IllegalArgumentException("total must be greater than zero");
        }
        return orders.save(new Order(customerEmail, total));
    }

    @Transactional(readOnly = true)
    public Order get(Long id) {
        return orders.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Order " + id + " not found"));
    }

    @Transactional(readOnly = true)
    public List<Order> listForCustomer(String customerEmail) {
        return orders.findByCustomerEmailOrderByCreatedAtDesc(customerEmail);
    }

    @Transactional
    public Order cancel(Long id) {
        Order order = get(id);
        order.cancel(); // dirty checking persists the change
        return order;
    }
}
