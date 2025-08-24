package kdg.programming5.RestaurantApp.repository;

import kdg.programming5.RestaurantApp.domain.Order;
import kdg.programming5.RestaurantApp.domain.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    String FIND_ALL_QUERY = "SELECT DISTINCT o FROM Order o " +
            "LEFT JOIN FETCH o.customer " +
            "LEFT JOIN FETCH o.items i " +
            "LEFT JOIN FETCH i.menuItem mi";

    @Query(FIND_ALL_QUERY)
    @Override
    List<Order> findAll();

    @Query(FIND_ALL_QUERY + " WHERE o.status = :status")
    List<Order> findByStatus(OrderStatus status);

    @Query(FIND_ALL_QUERY + " WHERE o.customer.id = :customerId")
    List<Order> findByCustomerId(Long customerId);

    @Query(FIND_ALL_QUERY + " WHERE o.id = :id")
    @Override
    Optional<Order> findById(Long id);

    @Query(FIND_ALL_QUERY + " WHERE o.customer.id = :customerId AND o.status = :status")
    List<Order> findByCustomerIdAndStatus(Long customerId, OrderStatus status);
}