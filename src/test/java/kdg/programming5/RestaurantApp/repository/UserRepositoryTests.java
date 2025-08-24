package kdg.programming5.RestaurantApp.repository;

import kdg.programming5.RestaurantApp.domain.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UserRepositoryTests {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private OrderRepository orderRepository;

    @BeforeEach
    void setUp() {
        Customer customer = new Customer("Test", "User", "test@user.com", LocalDate.now());

        customer.setCreationDate(LocalDate.now());

        Order order = new Order();
        order.setCustomer(customer);
        order.setDate(LocalDate.now());
        order.setStatus(OrderStatus.PENDING);
        customer.setOrders(List.of(order));

        User user = new User("test@user.com", "password", Role.USER);
        user.setCustomer(customer);

        userRepository.save(user);
    }

    @Test
    void whenUserIsDeleted_thenAssociatedCustomerAndOrdersAreAlsoDeleted() {

        User user = userRepository.findByUsername("test@user.com").orElseThrow();
        userRepository.delete(user);
        userRepository.flush();

        assertThat(userRepository.findByUsername("test@user.com")).isEmpty();
        assertThat(customerRepository.findByEmail("test@user.com")).isEmpty();
        assertThat(orderRepository.findAll()).isEmpty();
    }

    @Test
    void whenSavingUserWithDuplicateUsername_thenThrowsDataIntegrityViolationException() {


        Customer anotherCustomer = new Customer();
        anotherCustomer.setFirstName("Another");
        anotherCustomer.setLastName("User");
        anotherCustomer.setEmail("test@user.com");
        anotherCustomer.setCreationDate(LocalDate.now());

        User duplicateUser = new User();
        duplicateUser.setUsername("test@user.com");
        duplicateUser.setPassword("password123");
        duplicateUser.setRole(Role.USER);
        duplicateUser.setCustomer(anotherCustomer);

        assertThrows(DataIntegrityViolationException.class, () -> {
            userRepository.saveAndFlush(duplicateUser);
        });
    }
}