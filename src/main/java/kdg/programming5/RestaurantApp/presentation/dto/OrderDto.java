package kdg.programming5.RestaurantApp.presentation.dto;

import kdg.programming5.RestaurantApp.domain.Order;
import kdg.programming5.RestaurantApp.domain.OrderStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class OrderDto {
    private Long id;
    private LocalDate date;
    private OrderStatus status;
    private List<MenuItemDto> items;
    private String customerName;
    public OrderDto(Order order) {
        this.id = order.getId();
        this.date = order.getDate();
        this.status = order.getStatus();
        if (order.getCustomer() != null) {
            this.customerName = order.getCustomer().getName();
        }
        this.items = order.getItems().stream()
                .map(orderItem -> new MenuItemDto(
                        orderItem.getMenuItem().getId(),
                        orderItem.getMenuItem().getName(),
                        orderItem.getMenuItem().getPrice()))
                .collect(Collectors.toList());
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }
    public List<MenuItemDto> getItems() { return items; }
    public void setItems(List<MenuItemDto> items) { this.items = items; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
}