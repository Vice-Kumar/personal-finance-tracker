package com.aditya.finance.transaction.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;
import jakarta.validation.constraints.*;

import org.springframework.format.annotation.DateTimeFormat;

import com.aditya.finance.transaction.enums.TransactionType;
@Getter
@Setter
public class TransactionRequest {

    @NotNull(message = "Amount is required")
    @DecimalMin(
            value = "0.01",
            message = "Amount must be greater than zero"
    )
    private BigDecimal amount;

    @NotNull(message = "Date is required")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate date;

    @Size(max = 500)
    private String description;

    @NotNull(message = "Select transaction type")
    private TransactionType type;

    @NotNull(message = "Select a category")
    private Long categoryId;


}