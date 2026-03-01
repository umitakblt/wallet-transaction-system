package com.example.wallet.api.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@Builder
public class WalletDTO {
    private UUID uuid;
    private String ownerName;
    private BigDecimal balance;
    private String currency;
    private boolean isBlocked;
}
