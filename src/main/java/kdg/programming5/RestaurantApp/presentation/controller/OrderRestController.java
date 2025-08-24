package kdg.programming5.RestaurantApp.presentation.controller;

import kdg.programming5.RestaurantApp.domain.Role;
import kdg.programming5.RestaurantApp.security.CustomUserDetails;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import kdg.programming5.RestaurantApp.domain.Order;
import kdg.programming5.RestaurantApp.domain.OrderStatus;
import kdg.programming5.RestaurantApp.presentation.dto.OrderDto;
import kdg.programming5.RestaurantApp.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class OrderRestController {

    private final OrderService orderService;

    public OrderRestController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/customers/{customerId}/orders")
    public ResponseEntity<List<OrderDto>> getOrdersForCustomer(@PathVariable Long customerId) {
        List<OrderDto> orderDtos = orderService.getOrdersByCustomerId(customerId)
                .stream()
                .map(OrderDto::new)
                .collect(Collectors.toList());

        if (orderDtos.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(orderDtos);
    }

    @DeleteMapping("/orders/{orderId}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long orderId, @AuthenticationPrincipal CustomUserDetails userDetails) {
        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        return orderService.getOrderByIdWithDetails(orderId)
                .map(order -> {
                    if (userDetails.getRole() == Role.ADMIN || order.getCustomer().getId().equals(userDetails.getUserId())) {
                        orderService.deleteOrder(orderId);
                        return ResponseEntity.noContent().<Void>build();
                    } else {
                        return ResponseEntity.status(HttpStatus.FORBIDDEN).<Void>build();
                    }
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/orders/{orderId}")
    public ResponseEntity<OrderDto> getOrderById(@PathVariable Long orderId) {
        return orderService.getOrderByIdWithDetails(orderId)
                .map(order -> ResponseEntity.ok(new OrderDto(order)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/orders")
    public ResponseEntity<List<OrderDto>> getFilteredOrders(
            @RequestParam(value = "status", required = false) OrderStatus status,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        List<Order> orders;

        if (userDetails.getRole() == Role.ADMIN) {
            orders = (status != null) ?
                    orderService.getOrdersByStatus(status) :
                    orderService.getAllOrders();
        }
        else {
            if (status != null) {
                orders = orderService.getOrdersByCustomerIdAndStatus(userDetails.getUserId(), status);
            } else {
                orders = orderService.getOrdersByCustomerId(userDetails.getUserId());
            }
        }

        List<OrderDto> orderDtos = orders.stream()
                .map(OrderDto::new)
                .collect(Collectors.toList());

        return ResponseEntity.ok(orderDtos);
    }

}