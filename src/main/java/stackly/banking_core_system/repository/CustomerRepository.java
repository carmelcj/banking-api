package stackly.banking_core_system.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import stackly.banking_core_system.entity.Customer;

import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByEmail(String email);

    Optional<Customer> findByPanNumber(String panNumber);

    boolean existsByEmail(String email);

    boolean existsByPanNumber(String panNumber);
}
