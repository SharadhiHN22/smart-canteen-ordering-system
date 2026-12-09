package com.canteen.service;

import com.canteen.dto.OrderItemRequest;
import com.canteen.dto.OrderRequest;
import com.canteen.dto.OrderResponse;
import com.canteen.entity.*;
import com.canteen.exception.BadRequestException;
import com.canteen.exception.ResourceNotFoundException;
import com.canteen.exception.UnauthorizedException;
import com.canteen.repository.MenuItemRepository;
import com.canteen.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final MenuItemRepository menuItemRepository;

    public OrderService(OrderRepository orderRepository, MenuItemRepository menuItemRepository) {
        this.orderRepository = orderRepository;
        this.menuItemRepository = menuItemRepository;
    }

    @Transactional
    public OrderResponse createOrder(User user, OrderRequest request) {
        if (request == null || request.getItems() == null || request.getItems().isEmpty()) {
            throw new BadRequestException("Cart is empty. Please add items to place an order.");
        }

        BigDecimal calculatedTotal = BigDecimal.ZERO;
        Order order = new Order(user, BigDecimal.ZERO, OrderStatus.PLACED);

        for (OrderItemRequest itemReq : request.getItems()) {
            if (itemReq.getMenuItemId() == null) {
                throw new BadRequestException("Menu item ID is required");
            }
            if (itemReq.getQuantity() == null || itemReq.getQuantity() < 1 || itemReq.getQuantity() > 50) {
                throw new BadRequestException("Quantity must be between 1 and 50");
            }

            MenuItem menuItem = menuItemRepository.findById(itemReq.getMenuItemId())
                    .orElseThrow(() -> new ResourceNotFoundException("Food item not found with id: " + itemReq.getMenuItemId()));

            if (Boolean.FALSE.equals(menuItem.getAvailable())) {
                throw new BadRequestException("Food item '" + menuItem.getName() + "' is currently unavailable.");
            }

            BigDecimal itemPrice = menuItem.getPrice();
            BigDecimal subtotal = itemPrice.multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            calculatedTotal = calculatedTotal.add(subtotal);

            OrderItem orderItem = new OrderItem(order, menuItem, itemReq.getQuantity(), itemPrice);
            order.addItem(orderItem);
        }

        order.setTotalAmount(calculatedTotal);
        Order savedOrder = orderRepository.save(order);
        if (savedOrder.getTokenNumber() == null || savedOrder.getTokenNumber().isBlank()) {
            savedOrder.setTokenNumber(generateTokenNumber(savedOrder.getId()));
        }
        return OrderResponse.fromEntity(savedOrder);
    }

    /**
     * Generates a unique, concurrency-safe pickup token from the DB-assigned order ID.
     * Since the order is only saved after all validations pass, failed orders never receive a token.
     */
    public static String generateTokenNumber(Long orderId) {
        if (orderId == null) {
            return "TKN-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        }
        return String.format("TKN-%04d", orderId);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByUser(User user) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(OrderResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id, User currentUser) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));

        // Ensure user is the owner or an admin
        boolean isOwner = order.getUser().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == Role.ADMIN;
        if (!isOwner && !isAdmin) {
            throw new UnauthorizedException("You are not authorized to view this order");
        }

        return OrderResponse.fromEntity(order);
    }

    @Transactional
    public OrderResponse cancelOrder(Long id, User currentUser) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));

        // Ensure student owns this order (or is admin)
        boolean isOwner = order.getUser().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == Role.ADMIN;
        if (!isOwner && !isAdmin) {
            throw new UnauthorizedException("You are not authorized to cancel this order");
        }

        // Cancellation rule: only before PREPARING (i.e. status PLACED or ACCEPTED)
        if (!order.getStatus().isCancellableByStudent()) {
            throw new BadRequestException("Order #" + id + " cannot be cancelled because it is in '"
                    + order.getStatus() + "' status. Cancellation is only allowed before PREPARING.");
        }

        order.setStatus(OrderStatus.CANCELLED);
        Order updated = orderRepository.save(order);
        return OrderResponse.fromEntity(updated);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrdersForAdmin(OrderStatus filterStatus) {
        List<Order> orders = filterStatus != null
                ? orderRepository.findByStatusOrderByCreatedAtDesc(filterStatus)
                : orderRepository.findAllByOrderByCreatedAtDesc();

        return orders.stream()
                .map(OrderResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional
    public OrderResponse updateOrderStatus(Long id, OrderStatus newStatus) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));

        OrderStatus currentStatus = order.getStatus();

        if (!currentStatus.canTransitionTo(newStatus)) {
            throw new BadRequestException("Invalid status transition: Cannot transition from '"
                    + currentStatus + "' to '" + newStatus + "'");
        }

        order.setStatus(newStatus);
        Order updated = orderRepository.save(order);
        return OrderResponse.fromEntity(updated);
    }
}
