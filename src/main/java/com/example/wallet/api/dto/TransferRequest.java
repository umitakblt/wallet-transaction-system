package com.example.wallet.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
public class TransferRequest {

    @NotNull(message = "Sender Wallet UUID cannot be null")
    private UUID senderWalletUuid;

    @NotNull(message = "Receiver Wallet UUID cannot be null")
    private UUID receiverWalletUuid;

    @NotNull(message = "Amount cannot be null")
    @DecimalMin(value = "0.01", message = "Transfer amount must be greater than zero")
    private BigDecimal amount;
}
