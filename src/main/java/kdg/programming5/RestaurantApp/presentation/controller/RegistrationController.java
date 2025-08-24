package kdg.programming5.RestaurantApp.presentation.controller;

import jakarta.validation.Valid;
import kdg.programming5.RestaurantApp.domain.Customer;
import kdg.programming5.RestaurantApp.domain.Role;
import kdg.programming5.RestaurantApp.domain.User;
import kdg.programming5.RestaurantApp.presentation.viewmodel.CustomerViewModel;
import kdg.programming5.RestaurantApp.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/register")
public class RegistrationController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public String showRegistrationForm(Model model) {
        if (!model.containsAttribute("customerViewModel")) {
            model.addAttribute("customerViewModel", new CustomerViewModel());
        }
        return "register";
    }

    @PostMapping
    public String processRegistration(@Valid @ModelAttribute("customerViewModel") CustomerViewModel customerViewModel,
                                      BindingResult bindingResult,
                                      RedirectAttributes redirectAttributes) {

        if (userRepository.findByUsername(customerViewModel.getEmail()).isPresent()) {
            bindingResult.rejectValue("email", "email.exists", "This email address is already registered.");
        }

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("customerViewModel", customerViewModel);
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.customerViewModel", bindingResult);
            return "redirect:/register";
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

        redirectAttributes.addFlashAttribute("successMessage", "Registration successful! Please log in.");
        return "redirect:/login";
    }
}