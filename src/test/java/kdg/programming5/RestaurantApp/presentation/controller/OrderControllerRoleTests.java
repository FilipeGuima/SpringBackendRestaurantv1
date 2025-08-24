package kdg.programming5.RestaurantApp.presentation.controller;

import jakarta.persistence.EntityManager;
import kdg.programming5.RestaurantApp.domain.*;
import kdg.programming5.RestaurantApp.repository.OrderRepository;
import kdg.programming5.RestaurantApp.repository.UserRepository;
import kdg.programming5.RestaurantApp.security.WithMockCustomUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class OrderControllerRoleTests {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private EntityManager entityManager;

    private User owner;
    private User otherUser;
    private Order testOrder;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("TRUNCATE TABLE users, customers, orders, order_menu_items RESTART IDENTITY CASCADE");

        User admin = new User("admin.roles@test.com", passwordEncoder.encode("password"), Role.ADMIN);
        admin.setCustomer(new Customer("Admin", "Roles", "admin.roles@test.com", LocalDate.now()));
        userRepository.save(admin);

        owner = new User("owner@test.com", passwordEncoder.encode("password"), Role.USER);
        Customer ownerCustomer = new Customer("Order", "Owner", "owner@test.com", LocalDate.now());
        owner.setCustomer(ownerCustomer);
        testOrder = new Order(ownerCustomer, LocalDate.now(), OrderStatus.PENDING);
        ownerCustomer.getOrders().add(testOrder);
        userRepository.save(owner);

        otherUser = new User("other.user@test.com", passwordEncoder.encode("password"), Role.USER);
        otherUser.setCustomer(new Customer("Other", "User", "other.user@test.com", LocalDate.now()));
        userRepository.save(otherUser);
    }

    @Test
    @WithMockCustomUser(username = "admin.roles@test.com", role = "ADMIN", userId = 1L)
    void whenAdminDeletesOrder_thenSucceeds() throws Exception {
        mockMvc.perform(post("/orders/{id}/delete", testOrder.getId()).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders"))
                .andExpect(flash().attribute("successMessage", "Order #" + testOrder.getId() + " has been deleted."));

        entityManager.flush();
        entityManager.clear();

        assertThat(orderRepository.findById(testOrder.getId())).isEmpty();
    }

    @Test
    @WithMockCustomUser(username = "owner@test.com", role = "USER", userId = 2L)
    void whenOwnerDeletesOwnOrder_thenSucceeds() throws Exception {
        mockMvc.perform(post("/orders/{id}/delete", testOrder.getId()).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders"))
                .andExpect(flash().attribute("successMessage", "Order #" + testOrder.getId() + " has been deleted."));

        entityManager.flush();
        entityManager.clear();

        assertThat(orderRepository.findById(testOrder.getId())).isEmpty();
    }

    @Test
    @WithMockCustomUser(username = "other.user@test.com", role = "USER", userId = 3L)
    void whenOtherUserDeletesOrder_thenIsForbidden() throws Exception {
        mockMvc.perform(post("/orders/{id}/delete", testOrder.getId()).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders"))
                .andExpect(flash().attribute("errorMessage", "You are not authorized to delete this order."));

        assertThat(orderRepository.findById(testOrder.getId())).isPresent();
    }
}