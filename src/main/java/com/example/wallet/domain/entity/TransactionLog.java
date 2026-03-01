package com.example.wallet.domain.entity;

import com.example.wallet.core.entity.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionLog extends BaseEntity {

    private UUID senderWalletUuid;

    private UUID receiverWalletUuid;

    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    private TransactionStatus status;

    private String failureReason;

    public enum TransactionStatus {
        SUCCESS,
        FAILED
    }
}
