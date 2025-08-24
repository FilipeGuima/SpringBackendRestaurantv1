package kdg.programming5.RestaurantApp.repository;

import kdg.programming5.RestaurantApp.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByCustomer_Id(Long customerId);

}