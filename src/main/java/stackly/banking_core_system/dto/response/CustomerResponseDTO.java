package stackly.banking_core_system.dto.response;


import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class CustomerResponseDTO {

    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String address;
    private String panNumber;
    private boolean active;
    private LocalDateTime createdAt;
    private List<AccountResponseDTO> accounts;
}