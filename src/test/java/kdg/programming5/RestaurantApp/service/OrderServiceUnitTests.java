package kdg.programming5.RestaurantApp.service;

import kdg.programming5.RestaurantApp.domain.Customer;
import kdg.programming5.RestaurantApp.domain.MenuItem;
import kdg.programming5.RestaurantApp.domain.Order;
import kdg.programming5.RestaurantApp.domain.OrderStatus;
import kdg.programming5.RestaurantApp.repository.CustomerRepository;
import kdg.programming5.RestaurantApp.repository.MenuItemRepository;
import kdg.programming5.RestaurantApp.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceUnitTests {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private MenuItemRepository menuItemRepository;

    @InjectMocks
    private OrderService orderService;

    @Test
    void addOrder_withValidData_succeeds() {
        Customer customer = new Customer("Test", "User", "test@test.com", LocalDate.now());
        MenuItem menuItem = new MenuItem();
        menuItem.setId(10L);

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(menuItemRepository.findById(10L)).thenReturn(Optional.of(menuItem));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Order result = orderService.addOrder(1L, List.of(10L), OrderStatus.PENDING);

        assertThat(result).isNotNull();
        assertThat(result.getCustomer()).isEqualTo(customer);
        assertThat(result.getItems()).hasSize(1);
        assertThat(result.getStatus()).isEqualTo(OrderStatus.PENDING);
    }

    @Test
    void addOrder_withInvalidCustomerId_throwsException() {
        when(customerRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> {
            orderService.addOrder(99L, List.of(10L), OrderStatus.PENDING);
        });
    }

    @Test
    void deleteOrder_whenOrderExists_repositoryIsCalled() {
        Customer customer = new Customer();
        Order order = new Order();
        order.setCustomer(customer);

        when(orderRepository.findById(101L)).thenReturn(Optional.of(order));
        doNothing().when(orderRepository).delete(order);

        orderService.deleteOrder(101L);

        verify(orderRepository).delete(order);
    }

    @Test
    void deleteOrder_whenOrderDoesNotExist_nothingHappens() {
        when(orderRepository.findById(anyLong())).thenReturn(Optional.empty());

        orderService.deleteOrder(999L);

        verify(orderRepository, never()).delete(any());
    }
}