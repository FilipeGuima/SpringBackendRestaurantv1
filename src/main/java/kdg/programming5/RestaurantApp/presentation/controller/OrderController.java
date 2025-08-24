package kdg.programming5.RestaurantApp.presentation.controller;

import jakarta.validation.Valid;
import kdg.programming5.RestaurantApp.domain.MenuItem;
import kdg.programming5.RestaurantApp.domain.Order;
import kdg.programming5.RestaurantApp.domain.OrderStatus;
import kdg.programming5.RestaurantApp.domain.Role;
import kdg.programming5.RestaurantApp.presentation.viewmodel.OrderViewModel;
import kdg.programming5.RestaurantApp.security.CustomUserDetails;
import kdg.programming5.RestaurantApp.service.CustomerService;
import kdg.programming5.RestaurantApp.service.MenuItemService;
import kdg.programming5.RestaurantApp.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.support.SessionStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import kdg.programming5.RestaurantApp.security.CustomUserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;


import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("/orders")
@SessionAttributes({"cart", "orderViewModel"})
public class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);
    private final OrderService orderService;
    private final MenuItemService menuItemService;
    private final CustomerService customerService;

    public OrderController(OrderService orderService, MenuItemService menuItemService, CustomerService customerService) {
        this.orderService = orderService;
        this.menuItemService = menuItemService;
        this.customerService = customerService;
    }

    @ModelAttribute("cart")
    public List<Long> initializeCart() {
        return new ArrayList<>();
    }

    @GetMapping
    public String showOrders(@RequestParam(value = "status", required = false) OrderStatus status,
                             Model model,
                             @AuthenticationPrincipal CustomUserDetails userDetails) {
        log.debug("GET request for orders page with status: {}", status);

        List<Order> orders;

        if (userDetails.getRole() == Role.ADMIN) {
            orders = (status != null) ? orderService.getOrdersByStatus(status) : orderService.getAllOrders();
        }
        else {
            if (status != null) {
                orders = orderService.getOrdersByCustomerIdAndStatus(userDetails.getUserId(), status);
            } else {
                orders = orderService.getOrdersByCustomerId(userDetails.getUserId());
            }
        }

        model.addAttribute("orders", orders);
        model.addAttribute("statuses", OrderStatus.values());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("page", "orders");
        model.addAttribute("isAdmin", userDetails.getRole() == Role.ADMIN);

        return "orders";
    }

    @GetMapping("/add")
    public String showAddOrderForm(Model model, @ModelAttribute("cart") List<Long> cart, @AuthenticationPrincipal CustomUserDetails userDetails) {
        log.debug("Displaying add order form");

        if (!model.containsAttribute("orderViewModel")) {
            OrderViewModel viewModel = new OrderViewModel();
            if (userDetails.getRole() == Role.USER) {
                customerService.getCustomerById(userDetails.getUserId()).ifPresent(viewModel::setCustomer);
            }
            model.addAttribute("orderViewModel", viewModel);
        }
        ((OrderViewModel) model.getAttribute("orderViewModel")).setMenuItemIds(new ArrayList<>(cart));

        if (userDetails.getRole() == Role.ADMIN) {
            model.addAttribute("customers", customerService.getAllCustomers());
        } else {
            customerService.getCustomerById(userDetails.getUserId())
                    .map(Collections::singletonList)
                    .ifPresentOrElse(
                            customers -> model.addAttribute("customers", customers),
                            () -> model.addAttribute("customers", Collections.emptyList())
                    );
        }

        model.addAttribute("isAdmin", userDetails.getRole() == Role.ADMIN);
        model.addAttribute("menuItems", menuItemService.getAllMenuItems());
        model.addAttribute("allStatuses", OrderStatus.values());
        model.addAttribute("selectedItemIds", cart);
        model.addAttribute("page", "addOrder");
        return "addOrder";
    }

    @PostMapping("/add-item")
    public String addItemToCart(@RequestParam("itemId") Long itemId, @ModelAttribute("cart") List<Long> cart) {
        log.info("Adding item {} to cart", itemId);
        if (!cart.contains(itemId)) {
            cart.add(itemId);
        }
        return "redirect:/menu/item/" + itemId;
    }

    @PostMapping("/remove-item")
    public String removeItemFromCart(@RequestParam("itemId") Long itemId, @ModelAttribute("cart") List<Long> cart) {
        log.info("Removing item {} from cart", itemId);
        cart.remove(itemId);
        return "redirect:/menu/item/" + itemId;
    }

    @PostMapping("/clear-cart")
    public String clearCart(@ModelAttribute("cart") List<Long> cart, SessionStatus sessionStatus) {
        log.info("Clearing all items from cart");
        sessionStatus.setComplete();
        return "redirect:/orders/add";
    }

    @PostMapping("/add")
    public String addOrder(@Valid @ModelAttribute("orderViewModel") OrderViewModel orderViewModel,
                           BindingResult bindingResult,
                           SessionStatus sessionStatus,
                           RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            log.warn("Validation failed for order submission. Errors: {}", bindingResult.getAllErrors());
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.orderViewModel", bindingResult);
            redirectAttributes.addFlashAttribute("orderViewModel", orderViewModel);
            return "redirect:/orders/add";
        }

        orderService.addOrder(
                orderViewModel.getCustomer().getId(),
                orderViewModel.getMenuItemIds(),
                orderViewModel.getStatus()
        );

        sessionStatus.setComplete();
        redirectAttributes.addFlashAttribute("successMessage", "Order placed successfully!");
        return "redirect:/orders";
    }

    @GetMapping("/{id}")
    public String showOrderDetails(@PathVariable("id") Long id, Model model, @AuthenticationPrincipal CustomUserDetails userDetails) {
        log.debug("Request for details of order with id: {}", id);
        return orderService.getOrderByIdWithDetails(id)
                .map(order -> {
                    if (userDetails.getRole() == Role.ADMIN || order.getCustomer().getId().equals(userDetails.getUserId())) {
                        model.addAttribute("order", order);
                        double totalPrice = order.getItems().stream()
                                .mapToDouble(orderItem -> orderItem.getMenuItem().getPrice())
                                .sum();
                        model.addAttribute("totalPrice", totalPrice);
                        model.addAttribute("page", "orderDetails");
                        return "orderDetails";
                    }
                    return "redirect:/orders";
                })
                .orElse("redirect:/orders");
    }

    @PostMapping("/{id}/delete")
    public String deleteOrder(@PathVariable("id") Long id,
                              RedirectAttributes redirectAttributes,
                              @AuthenticationPrincipal CustomUserDetails userDetails) {
        log.debug("Processing delete request for order id: {}", id);

        orderService.getOrderByIdWithDetails(id).ifPresent(order -> {
            if (userDetails.getRole() == Role.ADMIN || order.getCustomer().getId().equals(userDetails.getUserId())) {
                try {
                    orderService.deleteOrder(id);
                    redirectAttributes.addFlashAttribute("successMessage", "Order #" + id + " has been deleted.");
                } catch (Exception e) {
                    log.error("Error deleting order with id {}: {}", id, e);
                    redirectAttributes.addFlashAttribute("errorMessage", "Error deleting order #" + id + ".");
                }
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "You are not authorized to delete this order.");
            }
        });

        return "redirect:/orders";
    }
}