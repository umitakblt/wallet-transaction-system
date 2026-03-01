package com.example.wallet.domain.entity;

import com.example.wallet.core.entity.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Version;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Wallet extends BaseEntity {

    private String ownerName;

    @Builder.Default
    private BigDecimal balance = BigDecimal.ZERO;

    private String currency;

    private boolean isBlocked;

    @Version
    private Long version;
}
