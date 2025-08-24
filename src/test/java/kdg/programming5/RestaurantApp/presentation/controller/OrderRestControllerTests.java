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

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class OrderRestControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("TRUNCATE TABLE users, customers, orders, order_menu_items RESTART IDENTITY CASCADE");

        Customer adminCustomer = new Customer("Admin", "API", "admin.api@test.com", LocalDate.now());
        User admin = new User("admin.api@test.com", passwordEncoder.encode("password"), Role.ADMIN);
        admin.setCustomer(adminCustomer);
        Order adminOrder = new Order(adminCustomer, LocalDate.now(), OrderStatus.DELIVERED);
        adminCustomer.getOrders().add(adminOrder);
        userRepository.save(admin);

        Customer userCustomer = new Customer("Regular", "API", "user.api@test.com", LocalDate.now());
        User user = new User("user.api@test.com", passwordEncoder.encode("password"), Role.USER);
        user.setCustomer(userCustomer);
        Order userOrder = new Order(userCustomer, LocalDate.now(), OrderStatus.PENDING);
        userCustomer.getOrders().add(userOrder);
        userRepository.save(user);
    }

    @Test
    @WithMockCustomUser(username = "admin.api@test.com", role = "ADMIN", userId = 1L)
    void whenAdminGetsFilteredOrders_thenReturnsAllMatchingOrders() throws Exception {
        mockMvc.perform(get("/api/orders").param("status", "DELIVERED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].status").value("DELIVERED"));
    }

    @Test
    @WithMockCustomUser(username = "user.api@test.com", role = "USER", userId = 2L)
    void whenUserGetsFilteredOrders_thenReturnsOnlyTheirMatchingOrders() throws Exception {
        mockMvc.perform(get("/api/orders").param("status", "DELIVERED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/api/orders").param("status", "PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].status").value("PENDING"));
    }

    @Test
    void whenUnauthenticatedUserGetsOrders_thenIsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isUnauthorized());
    }
}