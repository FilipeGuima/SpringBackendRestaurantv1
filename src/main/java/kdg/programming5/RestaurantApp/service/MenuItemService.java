package kdg.programming5.RestaurantApp.service;

import kdg.programming5.RestaurantApp.domain.Customer;
import kdg.programming5.RestaurantApp.domain.MenuItem;
import kdg.programming5.RestaurantApp.repository.MenuItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class MenuItemService {
    private final MenuItemRepository menuItemRepository;

    public MenuItemService(MenuItemRepository menuItemRepository) {
        this.menuItemRepository = menuItemRepository;
    }


    public List<MenuItem> getAllMenuItems() {
        return menuItemRepository.findAll();
    }

    public Optional<MenuItem> getMenuItemById(Long Id) {
        return menuItemRepository.findById(Id);
    }

    public List<MenuItem> findAll() {
        return menuItemRepository.findAll();
    }

}