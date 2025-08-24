package kdg.programming5.RestaurantApp.service;

import kdg.programming5.RestaurantApp.domain.Customer;
import kdg.programming5.RestaurantApp.presentation.mapper.CustomerMapper;
import kdg.programming5.RestaurantApp.presentation.dto.CustomerDto;
import kdg.programming5.RestaurantApp.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    public CustomerService(CustomerRepository customerRepository, CustomerMapper customerMapper) {
        this.customerRepository = customerRepository;
        this.customerMapper = customerMapper;
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public Optional<Customer> getCustomerById(Long id) {
        return customerRepository.findById(id);
    }

    public List<Customer> searchCustomers(String name, String email, LocalDate creationDate, Long id) {
        return customerRepository.search(name, email, creationDate, id);
    }

    public Customer addCustomer(Customer customer) {
        customer.setCreationDate(LocalDate.now());
        return customerRepository.save(customer);
    }

    public CustomerDto createCustomer(CustomerDto customerDto) {
        Customer customer = customerMapper.toCustomer(customerDto);
        customer.setCreationDate(LocalDate.now());
        Customer savedCustomer = customerRepository.save(customer);
        return customerMapper.toCustomerDto(savedCustomer);
    }

    public Optional<CustomerDto> updateCustomer(Long id, CustomerDto customerDto) {
        return customerRepository.findById(id).map(existingCustomer -> {
            customerMapper.updateCustomerFromDto(customerDto, existingCustomer);
            Customer updatedCustomer = customerRepository.save(existingCustomer);
            return customerMapper.toCustomerDto(updatedCustomer);
        });
    }

    public List<Customer> findByEmail(String email) {
        return customerRepository.findByEmail(email);
    }

    public void deleteCustomer(Long id) {
        customerRepository.deleteById(id);
    }
    public List<Customer> findAll() {
        return customerRepository.findAll();
    }
}