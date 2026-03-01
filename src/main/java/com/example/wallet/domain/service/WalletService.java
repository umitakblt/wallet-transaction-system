package com.example.wallet.domain.service;

import com.example.wallet.api.dto.WalletCreateRequest;
import com.example.wallet.api.dto.WalletDTO;
import com.example.wallet.core.exception.ResourceNotFoundException;
import com.example.wallet.domain.entity.Wallet;
import com.example.wallet.domain.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WalletService {

    private final WalletRepository walletRepository;

    @Transactional
    public WalletDTO createWallet(WalletCreateRequest request) {
        Wallet wallet = Wallet.builder()
                .ownerName(request.getOwnerName())
                .currency(request.getCurrency())
                .balance(BigDecimal.ZERO)
                .isBlocked(false)
                .build();

        wallet = walletRepository.save(wallet);
        return mapToDTO(wallet);
    }

    @Transactional(readOnly = true)
    public WalletDTO getWallet(UUID uuid) {
        Wallet wallet = getWalletEntity(uuid);
        return mapToDTO(wallet);
    }

    @Transactional
    public WalletDTO addFunds(UUID uuid, BigDecimal amount) {
        Wallet wallet = getWalletEntity(uuid);
        wallet.setBalance(wallet.getBalance().add(amount));
        wallet = walletRepository.save(wallet);
        return mapToDTO(wallet);
    }

    @Transactional
    public WalletDTO toggleBlock(UUID uuid) {
        Wallet wallet = getWalletEntity(uuid);
        wallet.setBlocked(!wallet.isBlocked());
        wallet = walletRepository.save(wallet);
        return mapToDTO(wallet);
    }

    public Wallet getWalletEntity(UUID uuid) {
        return walletRepository.findByUuidAndIsActiveTrue(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found with UUID: " + uuid));
    }

    public List<WalletDTO> getAllWallets() {
        return walletRepository.findAll().stream()
                .filter(Wallet::isActive)
                .map(this::mapToDTO)
                .toList();
    }

    private WalletDTO mapToDTO(Wallet wallet) {
        return WalletDTO.builder()
                .uuid(wallet.getUuid())
                .ownerName(wallet.getOwnerName())
                .balance(wallet.getBalance())
                .currency(wallet.getCurrency())
                .isBlocked(wallet.isBlocked())
                .build();
    }
}
