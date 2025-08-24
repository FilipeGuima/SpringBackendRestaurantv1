package kdg.programming5.RestaurantApp.presentation.controller;

import jakarta.validation.Valid;
import kdg.programming5.RestaurantApp.domain.Customer;
import kdg.programming5.RestaurantApp.domain.Role;
import kdg.programming5.RestaurantApp.domain.User;
import kdg.programming5.RestaurantApp.presentation.viewmodel.CustomerViewModel;
import kdg.programming5.RestaurantApp.repository.UserRepository;
import kdg.programming5.RestaurantApp.service.CustomerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/customers")
public class CustomerController {

    private static final Logger log = LoggerFactory.getLogger(CustomerController.class);
    private final CustomerService customerService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public CustomerController(CustomerService customerService, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.customerService = customerService;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public String showCustomers(
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "email", required = false) String email,
            @RequestParam(value = "creationDate", required = false) LocalDate creationDate,
            @RequestParam(value = "id", required = false) Long id,
            Model model) {

        log.debug("Fetching customers with filters: name={}, email={}, creationDate={}, id={}", name, email, creationDate, id);
        List<Customer> customers = customerService.searchCustomers(name, email, creationDate, id);
        model.addAttribute("customers", customers);
        model.addAttribute("name", name);
        model.addAttribute("email", email);
        model.addAttribute("creationDate", creationDate);
        model.addAttribute("id", id);
        model.addAttribute("page", "customers");
        return "customers";
    }

    @GetMapping("/add")
    public String showAddCustomerForm(Model model) {
        log.debug("Displaying add customer form");
        if (!model.containsAttribute("customerViewModel")) {
            model.addAttribute("customerViewModel", new CustomerViewModel());
        }
        model.addAttribute("page", "addCustomer");
        return "addCustomer";
    }

    @PostMapping("/add")
    public String addCustomer(@Valid @ModelAttribute("customerViewModel") CustomerViewModel customerViewModel,
                              BindingResult bindingResult,
                              RedirectAttributes redirectAttributes) {
        log.debug("Processing add customer request for: {}", customerViewModel.getEmail());

        if (userRepository.findByUsername(customerViewModel.getEmail()).isPresent()) {
            bindingResult.rejectValue("email", "email.exists", "This email address is already registered.");
        }

        if (bindingResult.hasErrors()) {
            log.warn("Validation errors for new customer.");
            redirectAttributes.addFlashAttribute("customerViewModel", customerViewModel);
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.customerViewModel", bindingResult);
            return "redirect:/customers/add";
        }

        Customer newCustomer = new Customer();
        newCustomer.setFirstName(customerViewModel.getFirstName());
        newCustomer.setLastName(customerViewModel.getLastName());
        newCustomer.setEmail(customerViewModel.getEmail());
        newCustomer.setCreationDate(LocalDate.now());

        User newUser = new User();
        newUser.setUsername(customerViewModel.getEmail());
        newUser.setPassword(passwordEncoder.encode(customerViewModel.getPassword()));
        newUser.setRole(Role.USER);
        newUser.setCustomer(newCustomer);

        userRepository.save(newUser);

        redirectAttributes.addFlashAttribute("successMessage", "Customer and user account created successfully!");
        return "redirect:/customers";
    }

    @PostMapping("/{id}/delete")
    public String deleteCustomer(@PathVariable("id") Long customerId, RedirectAttributes redirectAttributes) {
        log.debug("Processing delete request for customer id: {}", customerId);

        try {
            userRepository.findByCustomer_Id(customerId).ifPresent(user -> {
                userRepository.delete(user);
                redirectAttributes.addFlashAttribute("successMessage", "Customer #" + customerId + " and all associated data has been deleted.");
            });
        } catch (Exception e) {
            log.error("Error deleting customer with id {}: {}", customerId, e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "An error occurred while deleting customer #" + customerId + ".");
        }
        return "redirect:/customers";
    }
}