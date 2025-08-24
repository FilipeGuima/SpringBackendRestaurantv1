package kdg.programming5.RestaurantApp.presentation.controller;

import kdg.programming5.RestaurantApp.domain.Customer;
import kdg.programming5.RestaurantApp.domain.Order;
import kdg.programming5.RestaurantApp.domain.OrderStatus;
import kdg.programming5.RestaurantApp.domain.Role;
import kdg.programming5.RestaurantApp.repository.CustomerRepository;
import kdg.programming5.RestaurantApp.security.CustomUserDetails;
import kdg.programming5.RestaurantApp.security.UserDetailsServiceImpl;
import kdg.programming5.RestaurantApp.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Optional;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderRestController.class)
public class OrderRestControllerUnitTests {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService;

    @MockBean
    private CustomerRepository customerRepository;

    @MockBean
    private UserDetailsServiceImpl userDetailsService;


    private CustomUserDetails adminUser;
    private CustomUserDetails regularUser;
    private Order testOrder;

    @BeforeEach
    void setUp() {
        adminUser = new CustomUserDetails("admin@test.com", "password", 1L, Role.ADMIN);
        regularUser = new CustomUserDetails("user@test.com", "password", 2L, Role.USER);

        Customer customer = new Customer("Test", "User", "user@test.com", LocalDate.now());
        customer.setId(2L); // Manually set ID to match the user's details

        testOrder = new Order(customer, LocalDate.now(), OrderStatus.PENDING);
        testOrder.setId(101L);
    }

    @Test
    @WithMockUser
    void whenAdminDeletesOrder_thenSucceeds() throws Exception {
        when(orderService.getOrderByIdWithDetails(testOrder.getId())).thenReturn(Optional.of(testOrder));

        mockMvc.perform(delete("/api/orders/{orderId}", testOrder.getId())
                        .with(user(adminUser))
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(orderService).deleteOrder(testOrder.getId());
    }

    @Test
    @WithMockUser
    void whenUserDeletesOwnOrder_thenSucceeds() throws Exception {
        when(orderService.getOrderByIdWithDetails(testOrder.getId())).thenReturn(Optional.of(testOrder));

        mockMvc.perform(delete("/api/orders/{orderId}", testOrder.getId())
                        .with(user(regularUser))
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(orderService).deleteOrder(testOrder.getId());
    }

    @Test
    @WithMockUser
    void whenUserDeletesAnotherUsersOrder_thenIsForbidden() throws Exception {
        testOrder.getCustomer().setId(99L);
        when(orderService.getOrderByIdWithDetails(testOrder.getId())).thenReturn(Optional.of(testOrder));

        mockMvc.perform(delete("/api/orders/{orderId}", testOrder.getId())
                        .with(user(regularUser))
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser
    void whenDeletingNonExistentOrder_thenIsNotFound() throws Exception {
        when(orderService.getOrderByIdWithDetails(999L)).thenReturn(Optional.empty());

        mockMvc.perform(delete("/api/orders/999")
                        .with(user(adminUser))
                        .with(csrf()))
                .andExpect(status().isNotFound());
    }
}