package stackly.banking_core_system.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import stackly.banking_core_system.dto.response.CustomerResponseDTO;
import stackly.banking_core_system.entity.Customer;

import java.util.List;

@Mapper(componentModel = "spring", uses = {AccountMapper.class})
public interface CustomerMapper {

    @Mapping(target = "accounts", source = "accounts")
    CustomerResponseDTO toDTO(Customer customer);

    List<CustomerResponseDTO> toDTOList(List<Customer> customers);
}
