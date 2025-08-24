package kdg.programming5.RestaurantApp.presentation.controller;

import kdg.programming5.RestaurantApp.service.MenuItemService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/menu")
@SessionAttributes("cart")
public class MenuItemController {

    private final Logger logger = LoggerFactory.getLogger(MenuItemController.class);
    private final MenuItemService menuItemService;

    public MenuItemController(MenuItemService menuItemService) {
        this.menuItemService = menuItemService;
    }

    @GetMapping("/item/{id}")
    public String showItemDetails(@PathVariable Long id, Model model, @ModelAttribute("cart") List<Long> cart) {
        logger.info("Request for menu item details with id: {}", id);

        return menuItemService.getMenuItemById(id)
                .map(item -> {
                    model.addAttribute("item", item);
                    model.addAttribute("isInCart", cart.contains(item.getId()));
                    model.addAttribute("page", "addOrder");
                    return "itemDetails";
                })
                .orElse("redirect:/orders/add");
    }
}