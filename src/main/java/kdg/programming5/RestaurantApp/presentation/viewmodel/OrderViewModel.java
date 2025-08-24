package kdg.programming5.RestaurantApp.presentation.viewmodel;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import kdg.programming5.RestaurantApp.domain.Customer;
import kdg.programming5.RestaurantApp.domain.OrderStatus;
import java.util.List;

public class OrderViewModel {

    @NotNull(message = "You must select a customer.")
    private Customer customer;

    @NotNull(message = "You cannot have an empty status. Please choose a status.")
    private OrderStatus status;

    @NotEmpty(message = "You cannot place an empty order. Please add at least one item.")
    private List<Long> menuItemIds;

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public List<Long> getMenuItemIds() {
        return menuItemIds;
    }

    public void setMenuItemIds(List<Long> menuItemIds) {
        this.menuItemIds = menuItemIds;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }
}