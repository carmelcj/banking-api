package stackly.banking_core_system.service;


import stackly.banking_core_system.dto.request.CustomerRequestDTO;
import stackly.banking_core_system.dto.response.CustomerResponseDTO;

import java.util.List;

public interface CustomerService {

    CustomerResponseDTO createCustomer(CustomerRequestDTO request);

    CustomerResponseDTO getCustomerById(Long id);

    List<CustomerResponseDTO> getAllCustomers();

    CustomerResponseDTO updateCustomer(Long id, CustomerRequestDTO request);

    void deactivateCustomer(Long id);
}