package com.smartbank.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Transaction(String id,
    LocalDateTime timestamp,
    TransactionType type,
    BigDecimal amount,
    BigDecimal balanceAfter,
    String status,
    String note) {}
