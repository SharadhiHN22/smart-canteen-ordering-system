package com.canteen.controller;

import com.canteen.dto.ApiResponse;
import com.canteen.dto.OrderRequest;
import com.canteen.dto.OrderResponse;
import com.canteen.entity.User;
import com.canteen.service.AuthService;
import com.canteen.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final AuthService authService;

    public OrderController(OrderService orderService, AuthService authService) {
        this.orderService = orderService;
        this.authService = authService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> placeOrder(@Valid @RequestBody OrderRequest request) {
        User currentUser = authService.getCurrentAuthenticatedUser();
        OrderResponse order = orderService.createOrder(currentUser, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Order placed successfully", order));
    }

    @GetMapping("/my-orders")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getMyOrders() {
        User currentUser = authService.getCurrentAuthenticatedUser();
        List<OrderResponse> orders = orderService.getOrdersByUser(currentUser);
        return ResponseEntity.ok(ApiResponse.ok("Orders retrieved successfully", orders));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(@PathVariable Long id) {
        User currentUser = authService.getCurrentAuthenticatedUser();
        OrderResponse order = orderService.getOrderById(id, currentUser);
        return ResponseEntity.ok(ApiResponse.ok("Order retrieved successfully", order));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<OrderResponse>> cancelOrder(@PathVariable Long id) {
        User currentUser = authService.getCurrentAuthenticatedUser();
        OrderResponse cancelled = orderService.cancelOrder(id, currentUser);
        return ResponseEntity.ok(ApiResponse.ok("Order cancelled successfully", cancelled));
    }
}
