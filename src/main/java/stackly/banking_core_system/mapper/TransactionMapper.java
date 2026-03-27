package stackly.banking_core_system.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import stackly.banking_core_system.dto.response.TransactionResponseDTO;
import stackly.banking_core_system.entity.Transaction;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TransactionMapper {

    @Mapping(target = "accountNumber", source = "account.accountNumber")
    TransactionResponseDTO toDTO(Transaction transaction);

    List<TransactionResponseDTO> toDTOList(List<Transaction> transactions);
}