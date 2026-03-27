package stackly.banking_core_system.dto.request;


import jakarta.validation.constraints.*;
import lombok.Data;
import stackly.banking_core_system.entity.enums.AccountType;

@Data
public class CustomerRequestDTO {

    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    @Email(message = "Invalid email format")
    @NotBlank(message = "Email is required")
    private String email;

    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Invalid Indian mobile number")
    @NotBlank(message = "Phone is required")
    private String phone;

    private String address;

    @NotBlank(message = "PAN number is required")
    @Pattern(regexp = "[A-Z]{5}[0-9]{4}[A-Z]{1}", message = "Invalid PAN format (e.g. ABCDE1234F)")
    private String panNumber;

    @NotNull(message = "Initial account type is required")
    private AccountType accountType;
}