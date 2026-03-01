package com.example.wallet.api.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WalletCreateRequest {
    @NotBlank(message = "Owner name cannot be blank")
    private String ownerName;

    @NotBlank(message = "Currency cannot be blank")
    private String currency;
}
