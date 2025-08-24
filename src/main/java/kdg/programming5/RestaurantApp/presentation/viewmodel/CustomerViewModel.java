package kdg.programming5.RestaurantApp.presentation.viewmodel;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class CustomerViewModel {

    @NotEmpty
    @Size(min = 2, max = 35)
    @Pattern(regexp = "^[\\p{L} .'-]*$", message = "First Name can only contain letters, spaces, and characters .'-")
    private String firstName;

    @NotEmpty
    @Size(min = 2, max = 35)
    @Pattern(regexp = "^[\\p{L} .'-]*$", message = "Last name should not contain numbers")
    private String lastName;

    @NotEmpty
    @Email
    private String email;

    @NotEmpty
    @Size(min = 6, message = "Password must be at least 6 characters long")
    private String password;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getPassword() { return password; }

    public void setPassword(String password) { this.password = password; }

}