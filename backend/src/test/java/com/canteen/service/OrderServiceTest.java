package com.canteen.service;

import com.canteen.dto.OrderItemRequest;
import com.canteen.dto.OrderRequest;
import com.canteen.dto.OrderResponse;
import com.canteen.entity.*;
import com.canteen.exception.BadRequestException;
import com.canteen.exception.ResourceNotFoundException;
import com.canteen.repository.MenuItemRepository;
import com.canteen.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private MenuItemRepository menuItemRepository;

    @InjectMocks
    private OrderService orderService;

    private User studentUser;
    private MenuItem burger;
    private MenuItem coffee;
    private MenuItem unavailablePizza;

    @BeforeEach
    void setUp() {
        studentUser = new User("Alice", "alice@college.edu", "pass123", Role.STUDENT);
        studentUser.setId(10L);

        burger = new MenuItem("Veg Burger", "Crispy", new BigDecimal("70.00"), true);
        burger.setId(1L);

        coffee = new MenuItem("Cold Coffee", "Chilled", new BigDecimal("40.00"), true);
        coffee.setId(2L);

        unavailablePizza = new MenuItem("Cheese Pizza", "Out of stock", new BigDecimal("120.00"), false);
        unavailablePizza.setId(3L);
    }

    @Test
    @DisplayName("Should successfully place an order and accurately calculate backend total")
    void testPlaceOrderSuccess() {
        OrderRequest request = new OrderRequest(List.of(
                new OrderItemRequest(1L, 2), // 2 * 70.00 = 140.00
                new OrderItemRequest(2L, 1)  // 1 * 40.00 = 40.00 -> Total = 180.00
        ));

        when(menuItemRepository.findById(1L)).thenReturn(Optional.of(burger));
        when(menuItemRepository.findById(2L)).thenReturn(Optional.of(coffee));

        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order o = invocation.getArgument(0);
            o.setId(100L);
            return o;
        });

        OrderResponse response = orderService.createOrder(studentUser, request);

        assertNotNull(response);
        assertEquals(100L, response.getId());
        assertEquals("TKN-0100", response.getTokenNumber());
        assertEquals(new BigDecimal("180.00"), response.getTotalAmount());
        assertEquals(OrderStatus.PLACED, response.getStatus());
        assertEquals(2, response.getItems().size());
        assertTrue(response.isCancellable());
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    @DisplayName("Should generate unique tokens for simultaneous orders")
    void testUniqueTokensForMultipleOrders() {
        OrderRequest req1 = new OrderRequest(List.of(new OrderItemRequest(1L, 1)));
        OrderRequest req2 = new OrderRequest(List.of(new OrderItemRequest(2L, 1)));

        when(menuItemRepository.findById(1L)).thenReturn(Optional.of(burger));
        when(menuItemRepository.findById(2L)).thenReturn(Optional.of(coffee));

        final long[] idSeq = {201L};
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order o = invocation.getArgument(0);
            o.setId(idSeq[0]++);
            return o;
        });

        OrderResponse res1 = orderService.createOrder(studentUser, req1);
        OrderResponse res2 = orderService.createOrder(studentUser, req2);

        assertEquals("TKN-0201", res1.getTokenNumber());
        assertEquals("TKN-0202", res2.getTokenNumber());
        assertNotEquals(res1.getTokenNumber(), res2.getTokenNumber());
    }

    @Test
    @DisplayName("Should reject order if cart is empty")
    void testPlaceOrderEmptyCart() {
        OrderRequest emptyRequest = new OrderRequest(Collections.emptyList());

        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> orderService.createOrder(studentUser, emptyRequest));

        assertTrue(ex.getMessage().contains("Cart is empty"));
        verify(orderRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should reject order if an item is unavailable")
    void testPlaceOrderUnavailableItem() {
        OrderRequest request = new OrderRequest(List.of(
                new OrderItemRequest(3L, 1)
        ));

        when(menuItemRepository.findById(3L)).thenReturn(Optional.of(unavailablePizza));

        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> orderService.createOrder(studentUser, request));

        assertTrue(ex.getMessage().contains("currently unavailable"));
        verify(orderRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should allow cancellation when order status is PLACED")
    void testCancelOrderWhenPlaced() {
        Order order = new Order(studentUser, new BigDecimal("70.00"), OrderStatus.PLACED);
        order.setId(101L);

        when(orderRepository.findById(101L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenReturn(order);

        OrderResponse cancelled = orderService.cancelOrder(101L, studentUser);

        assertEquals(OrderStatus.CANCELLED, cancelled.getStatus());
        verify(orderRepository, times(1)).save(order);
    }

    @Test
    @DisplayName("Should allow cancellation when order status is ACCEPTED")
    void testCancelOrderWhenAccepted() {
        Order order = new Order(studentUser, new BigDecimal("70.00"), OrderStatus.ACCEPTED);
        order.setId(102L);

        when(orderRepository.findById(102L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenReturn(order);

        OrderResponse cancelled = orderService.cancelOrder(102L, studentUser);

        assertEquals(OrderStatus.CANCELLED, cancelled.getStatus());
    }

    @Test
    @DisplayName("Should reject student cancellation once order reaches PREPARING status")
    void testCancelOrderWhenPreparingFails() {
        Order order = new Order(studentUser, new BigDecimal("70.00"), OrderStatus.PREPARING);
        order.setId(103L);

        when(orderRepository.findById(103L)).thenReturn(Optional.of(order));

        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> orderService.cancelOrder(103L, studentUser));

        assertTrue(ex.getMessage().contains("Cancellation is only allowed before PREPARING"));
        verify(orderRepository, never()).save(order);
    }

    @Test
    @DisplayName("Should validate valid status transitions: PLACED -> ACCEPTED -> PREPARING -> READY -> COMPLETED")
    void testValidStatusTransitions() {
        Order order = new Order(studentUser, new BigDecimal("70.00"), OrderStatus.PLACED);
        order.setId(104L);

        when(orderRepository.findById(104L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // PLACED -> ACCEPTED
        orderService.updateOrderStatus(104L, OrderStatus.ACCEPTED);
        assertEquals(OrderStatus.ACCEPTED, order.getStatus());

        // ACCEPTED -> PREPARING
        orderService.updateOrderStatus(104L, OrderStatus.PREPARING);
        assertEquals(OrderStatus.PREPARING, order.getStatus());

        // PREPARING -> READY
        orderService.updateOrderStatus(104L, OrderStatus.READY);
        assertEquals(OrderStatus.READY, order.getStatus());

        // READY -> COMPLETED
        orderService.updateOrderStatus(104L, OrderStatus.COMPLETED);
        assertEquals(OrderStatus.COMPLETED, order.getStatus());
    }

    @Test
    @DisplayName("Should reject invalid status transition (e.g. PLACED -> COMPLETED directly)")
    void testInvalidStatusTransition() {
        Order order = new Order(studentUser, new BigDecimal("70.00"), OrderStatus.PLACED);
        order.setId(105L);

        when(orderRepository.findById(105L)).thenReturn(Optional.of(order));

        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> orderService.updateOrderStatus(105L, OrderStatus.COMPLETED));

        assertTrue(ex.getMessage().contains("Invalid status transition"));
    }
}
