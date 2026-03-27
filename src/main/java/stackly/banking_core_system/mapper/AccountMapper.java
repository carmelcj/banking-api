package stackly.banking_core_system.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import stackly.banking_core_system.dto.response.AccountResponseDTO;
import stackly.banking_core_system.entity.Account;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AccountMapper {

    @Mapping(target = "customerId",   source = "customer.id")
    @Mapping(target = "customerName", expression = "java(account.getCustomer().getFirstName() + ' ' + account.getCustomer().getLastName())")
    AccountResponseDTO toDTO(Account account);

    List<AccountResponseDTO> toDTOList(List<Account> accounts);
}