package stackly.banking_core_system.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import stackly.banking_core_system.dto.response.StatementResponseDTO;
import stackly.banking_core_system.service.ReportService;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
@Tag(name = "Reporting", description = "Account statements and balance summaries")
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/statement/{accountNumber}")
    @Operation(summary = "Get account statement for a date range")
    public ResponseEntity<StatementResponseDTO> getStatement(
            @PathVariable String accountNumber,
            @Parameter(description = "Start date (yyyy-MM-dd)")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @Parameter(description = "End date (yyyy-MM-dd)")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(reportService.getAccountStatement(accountNumber, from, to));
    }

    @GetMapping("/daily/{accountNumber}")
    @Operation(summary = "Get daily mini-statement for a specific date")
    public ResponseEntity<StatementResponseDTO> getDailyStatement(
            @PathVariable String accountNumber,
            @Parameter(description = "Date (yyyy-MM-dd), defaults to today")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDate targetDate = (date != null) ? date : LocalDate.now();
        return ResponseEntity.ok(reportService.getDailyStatement(accountNumber, targetDate));
    }
}