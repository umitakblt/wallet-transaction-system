package com.example.wallet.api.controller;

import com.example.wallet.api.dto.WalletCreateRequest;
import com.example.wallet.api.dto.WalletDTO;
import com.example.wallet.domain.entity.TransactionLog;
import com.example.wallet.domain.service.TransferService;
import com.example.wallet.domain.service.WalletService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/wallets")
@RequiredArgsConstructor
public class WalletController {

    private final WalletService walletService;
    private final TransferService transferService;

    @PostMapping
    public ResponseEntity<WalletDTO> createWallet(@Valid @RequestBody WalletCreateRequest request) {
        return new ResponseEntity<>(walletService.createWallet(request), HttpStatus.CREATED);
    }

    @GetMapping("/{uuid}")
    public ResponseEntity<WalletDTO> getWallet(@PathVariable UUID uuid) {
        return ResponseEntity.ok(walletService.getWallet(uuid));
    }

    @PostMapping("/{uuid}/funds")
    public ResponseEntity<WalletDTO> addFunds(@PathVariable UUID uuid, @RequestParam BigDecimal amount) {
        return ResponseEntity.ok(walletService.addFunds(uuid, amount));
    }

    @PatchMapping("/{uuid}/block")
    public ResponseEntity<WalletDTO> toggleBlock(@PathVariable UUID uuid) {
        return ResponseEntity.ok(walletService.toggleBlock(uuid));
    }

    @GetMapping("/{uuid}/transactions")
    public ResponseEntity<List<TransactionLog>> getTransactions(@PathVariable UUID uuid) {
        return ResponseEntity.ok(transferService.getLogsForWallet(uuid));
    }
}
