package kdg.programming5.RestaurantApp.security;

import kdg.programming5.RestaurantApp.domain.Role;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import java.util.List;

public class CustomUserDetails extends User {
    private final Long userId;
    private final Role role;

    public CustomUserDetails(
            final String username,
            final String password,
            final Long userId,
            final Role role) {
        super(username, password, List.of(new SimpleGrantedAuthority("ROLE_" + role.toString())));
        this.userId = userId;
        this.role = role;
    }

    public Long getUserId() {
        return userId;
    }

    public Role getRole() {
        return role;
    }
}