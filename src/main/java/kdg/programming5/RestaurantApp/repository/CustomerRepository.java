package kdg.programming5.RestaurantApp.repository;

import kdg.programming5.RestaurantApp.domain.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    List<Customer> findByEmail(String email);

    @Query(value = """
  SELECT c.*
  FROM customers c
  WHERE (:name IS NULL OR c.first_name ILIKE CONCAT('%', :name, '%')
                     OR c.last_name  ILIKE CONCAT('%', :name, '%'))
    AND (:email IS NULL OR c.email ILIKE CONCAT('%', :email, '%'))
    AND (:creation_date IS NULL OR c.creation_date = :creation_date)
    AND (:id IS NULL OR c.customer_id = :id)
""", nativeQuery = true)
    List<Customer> search(@Param("name") String name,
                          @Param("email") String email,
                          @Param("creation_date") LocalDate creationDate,
                          @Param("id") Long id);
}