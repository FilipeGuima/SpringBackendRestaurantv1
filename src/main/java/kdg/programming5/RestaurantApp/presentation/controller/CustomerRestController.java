package kdg.programming5.RestaurantApp.presentation.controller;

import jakarta.validation.Valid;
import kdg.programming5.RestaurantApp.domain.Customer;
import kdg.programming5.RestaurantApp.presentation.dto.CustomerDto;
import kdg.programming5.RestaurantApp.service.CustomerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class CustomerRestController {

    private final CustomerService customerService;

    public CustomerRestController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping("/customers")
    public ResponseEntity<List<CustomerDto>> searchCustomers(
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "email", required = false) String email,
            @RequestParam(value = "creationDate", required = false) LocalDate creationDate) {

        List<Customer> customers = customerService.searchCustomers(name, email, creationDate, null);
        List<CustomerDto> customerDtos = customers.stream()
                .map(CustomerDto::new)
                .collect(Collectors.toList());

        return ResponseEntity.ok(customerDtos);
    }

    @PostMapping("/customers")
    public ResponseEntity<CustomerDto> createCustomer(@Valid @RequestBody CustomerDto customerDto) {
        CustomerDto createdCustomer = customerService.createCustomer(customerDto);
        return ResponseEntity.created(URI.create("/api/customers/" + createdCustomer.getId())).body(createdCustomer);
    }

    @PatchMapping("/customers/{id}")
    public ResponseEntity<CustomerDto> updateCustomer(@PathVariable Long id, @RequestBody CustomerDto customerDto) {
        return customerService.updateCustomer(id, customerDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}