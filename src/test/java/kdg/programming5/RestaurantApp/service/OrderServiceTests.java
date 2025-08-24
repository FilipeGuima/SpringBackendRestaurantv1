package kdg.programming5.RestaurantApp.service;

import kdg.programming5.RestaurantApp.domain.*;
import kdg.programming5.RestaurantApp.repository.MenuItemRepository;
import kdg.programming5.RestaurantApp.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class OrderServiceTests {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MenuItemRepository menuItemRepository;

    private Long validCustomerId;
    private Long menuItemId1;
    private Long menuItemId2;

    @BeforeEach
    void setUp() {
        Customer customer = new Customer("Test", "Customer", "customer@test.com", LocalDate.now());

        User user = new User("customer@test.com", "password", Role.USER);
        user.setCustomer(customer);
        User savedUser = userRepository.save(user);
        validCustomerId = savedUser.getCustomer().getId();

        MenuItem item1 = new MenuItem();
        item1.setName("Test Item 1");
        item1.setPrice(10.0);
        menuItemId1 = menuItemRepository.save(item1).getId();

        MenuItem item2 = new MenuItem();
        item2.setName("Test Item 2");
        item2.setPrice(5.5);
        menuItemId2 = menuItemRepository.save(item2).getId();
    }

    @Test
    void addOrder_withValidData_succeeds() {
        Order newOrder = orderService.addOrder(validCustomerId, List.of(menuItemId1, menuItemId2), OrderStatus.PENDING);

        assertThat(newOrder).isNotNull();
        assertThat(newOrder.getId()).isNotNull();
        assertThat(newOrder.getStatus()).isEqualTo(OrderStatus.PENDING);
        assertThat(newOrder.getCustomer().getId()).isEqualTo(validCustomerId);
        assertThat(newOrder.getItems()).hasSize(2);
        assertThat(newOrder.getItems().get(0).getMenuItem().getId()).isEqualTo(menuItemId1);
    }

    @Test
    void addOrder_withInvalidCustomerId_throwsException() {
        Long invalidCustomerId = 999L;
        List<Long> itemIds = List.of(menuItemId1);

        assertThrows(IllegalArgumentException.class, () -> {
            orderService.addOrder(invalidCustomerId, itemIds, OrderStatus.PENDING);
        });
    }

    @Test
    void addOrder_withInvalidMenuItemId_throwsException() {
        Long invalidMenuItemId = 999L;
        List<Long> itemIds = List.of(menuItemId1, invalidMenuItemId);

        assertThrows(IllegalArgumentException.class, () -> {
            orderService.addOrder(validCustomerId, itemIds, OrderStatus.PENDING);
        });
    }
}