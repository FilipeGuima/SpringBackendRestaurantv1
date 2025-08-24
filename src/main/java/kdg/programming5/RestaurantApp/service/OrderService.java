package kdg.programming5.RestaurantApp.service;

import kdg.programming5.RestaurantApp.domain.*;
import kdg.programming5.RestaurantApp.repository.CustomerRepository;
import kdg.programming5.RestaurantApp.repository.MenuItemRepository;
import kdg.programming5.RestaurantApp.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class OrderService {
    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final MenuItemRepository menuItemRepository;

    public OrderService(OrderRepository orderRepository, CustomerRepository customerRepository, MenuItemRepository menuItemRepository) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.menuItemRepository = menuItemRepository;
    }

    public List<Order> getOrdersByCustomerIdAndStatus(Long customerId, OrderStatus status) {
        return orderRepository.findByCustomerIdAndStatus(customerId, status);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Optional<Order> getOrderByIdWithDetails(Long orderId) {
        return orderRepository.findById(orderId);
    }

    public List<Order> getOrdersByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status);
    }

    public Order addOrder(long customerId, List<Long> menuIds, OrderStatus status) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid customer ID"));

        Order newOrder = new Order();
        newOrder.setCustomer(customer);
        newOrder.setStatus(status);
        newOrder.setDate(LocalDate.now());

        if (menuIds != null) {
            for (Long menuId : menuIds) {
                MenuItem menuItem = menuItemRepository.findById(menuId)
                        .orElseThrow(() -> new IllegalArgumentException("Invalid menu item ID: " + menuId));
                OrderMenuItem orderMenuItem = new OrderMenuItem(newOrder, menuItem);
                newOrder.getItems().add(orderMenuItem);
            }
        }
        return orderRepository.save(newOrder);
    }

    public void deleteOrder(Long orderId) {
        orderRepository.findById(orderId).ifPresent(order -> {
            if (order.getCustomer() != null) {
                order.getCustomer().getOrders().remove(order);
            }
            orderRepository.delete(order);
        });
    }
    public List<Order> getOrdersByCustomerId(Long customerId) {
        return orderRepository.findByCustomerId(customerId);
    }

}