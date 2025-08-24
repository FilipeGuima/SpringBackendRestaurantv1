package kdg.programming5.RestaurantApp.presentation.controller;

import kdg.programming5.RestaurantApp.domain.*;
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

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class OrderControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private User adminUser;
    private User regularUser;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("TRUNCATE TABLE users, customers, orders, order_menu_items RESTART IDENTITY CASCADE");

        Customer adminCustomer = new Customer("Admin", "User", "admin@test.com", LocalDate.now());
        adminUser = new User("admin@test.com", passwordEncoder.encode("password"), Role.ADMIN);
        adminUser.setCustomer(adminCustomer);
        Order adminOrder = new Order(adminCustomer, LocalDate.now(), OrderStatus.DELIVERED);
        adminCustomer.getOrders().add(adminOrder);
        userRepository.save(adminUser);

        Customer userCustomer = new Customer("Regular", "User", "user@test.com", LocalDate.now());
        regularUser = new User("user@test.com", passwordEncoder.encode("password"), Role.USER);
        regularUser.setCustomer(userCustomer);
        Order userOrder = new Order(userCustomer, LocalDate.now(), OrderStatus.PENDING);
        userCustomer.getOrders().add(userOrder);
        userRepository.save(regularUser);
    }

    @Test
    @WithMockCustomUser(role = "ADMIN", userId = 1L, username = "admin@test.com")
    void whenAdminViewsOrders_thenSeesAllOrdersAndAdminFlagIsTrue() throws Exception {
        mockMvc.perform(get("/orders"))
                .andExpect(status().isOk())
                .andExpect(view().name("orders"))
                .andExpect(model().attribute("isAdmin", true))
                .andExpect(model().attribute("orders", hasSize(2)));
    }

    @Test
    @WithMockCustomUser(role = "USER", userId = 2L, username = "user@test.com")
    void whenUserViewsAddOrderForm_thenSeesOnlyOwnCustomerInfoAndAdminFlagIsFalse() throws Exception {
        mockMvc.perform(get("/orders/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("addOrder"))
                .andExpect(model().attribute("isAdmin", false))
                .andExpect(model().attribute("customers", hasSize(1)))
                .andExpect(model().attribute("customers", contains(hasProperty("id", is(regularUser.getCustomer().getId())))));
    }
}