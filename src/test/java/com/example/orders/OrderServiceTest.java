package com.example.orders;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository repository;

    @InjectMocks
    private OrderService service;

    @Test
    void create_validInput_savesPendingOrder() {
        when(repository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order created = service.create("asha@example.com", new BigDecimal("250.00"));

        assertThat(created.getStatus()).isEqualTo(Order.Status.PENDING);
        assertThat(created.getTotal()).isEqualByComparingTo("250.00");
        assertThat(created.getCustomerEmail()).isEqualTo("asha@example.com");
    }

    @Test
    void create_zeroTotal_throwsAndDoesNotTouchRepository() {
        assertThatThrownBy(() -> service.create("asha@example.com", BigDecimal.ZERO))
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(repository);
    }

    @Test
    void get_existingOrder_returnsIt() {
        Order order = new Order("asha@example.com", new BigDecimal("10.00"));
        when(repository.findById(1L)).thenReturn(Optional.of(order));

        assertThat(service.get(1L)).isSameAs(order);
    }

    @Test
    void get_missingOrder_throwsNoSuchElement() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.get(99L))
                .isInstanceOf(NoSuchElementException.class)
                .hasMessageContaining("99");
    }

    @Test
    void listForCustomer_delegatesToRepository() {
        Order order = new Order("asha@example.com", new BigDecimal("10.00"));
        when(repository.findByCustomerEmailOrderByCreatedAtDesc("asha@example.com"))
                .thenReturn(List.of(order));

        assertThat(service.listForCustomer("asha@example.com")).containsExactly(order);
    }

    @Test
    void cancel_pendingOrder_marksCancelled() {
        Order order = new Order("asha@example.com", new BigDecimal("10.00"));
        when(repository.findById(1L)).thenReturn(Optional.of(order));

        Order cancelled = service.cancel(1L);

        assertThat(cancelled.getStatus()).isEqualTo(Order.Status.CANCELLED);
    }

    @Test
    void cancel_paidOrder_throwsIllegalState() {
        Order order = new Order("asha@example.com", new BigDecimal("10.00"));
        order.markPaid();
        when(repository.findById(1L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> service.cancel(1L)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void markPaid_alreadyCancelledOrder_throwsIllegalState() {
        Order order = new Order("asha@example.com", new BigDecimal("10.00"));
        order.cancel();

        assertThatThrownBy(order::markPaid).isInstanceOf(IllegalStateException.class);
    }
}
