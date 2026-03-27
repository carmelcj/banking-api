package stackly.banking_core_system.service;


import stackly.banking_core_system.dto.response.StatementResponseDTO;

import java.time.LocalDate;

public interface ReportService {

    StatementResponseDTO getAccountStatement(String accountNumber, LocalDate from, LocalDate to);

    StatementResponseDTO getDailyStatement(String accountNumber, LocalDate date);
}