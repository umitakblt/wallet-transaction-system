package com.example.wallet;

import com.example.wallet.api.dto.TransferRequest;
import com.example.wallet.api.dto.WalletCreateRequest;
import com.example.wallet.api.dto.WalletDTO;
import com.example.wallet.core.exception.InsufficientBalanceException;
import com.example.wallet.core.exception.WalletBlockedException;
import com.example.wallet.domain.service.TransferService;
import com.example.wallet.domain.service.WalletService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

@SpringBootTest
public class TransferServiceTest {

    @Autowired
    private TransferService transferService;

    @Autowired
    private WalletService walletService;

    @Test
    public void testSuccessfulTransfer() {
        WalletCreateRequest req1 = new WalletCreateRequest();
        req1.setOwnerName("Alice");
        req1.setCurrency("TL");
        WalletDTO sender = walletService.createWallet(req1);
        walletService.addFunds(sender.getUuid(), new BigDecimal("500.00"));

        WalletCreateRequest req2 = new WalletCreateRequest();
        req2.setOwnerName("Bob");
        req2.setCurrency("TL");
        WalletDTO receiver = walletService.createWallet(req2);
        walletService.addFunds(receiver.getUuid(), new BigDecimal("100.00"));

        TransferRequest req = new TransferRequest();
        req.setSenderWalletUuid(sender.getUuid());
        req.setReceiverWalletUuid(receiver.getUuid());
        req.setAmount(new BigDecimal("200.00"));

        transferService.transfer(req);

        WalletDTO updatedSender = walletService.getWallet(sender.getUuid());
        WalletDTO updatedReceiver = walletService.getWallet(receiver.getUuid());

        Assertions.assertEquals(new BigDecimal("300.00"), updatedSender.getBalance());
        Assertions.assertEquals(new BigDecimal("300.00"), updatedReceiver.getBalance());
    }

    @Test
    public void testTransferFailsWhenSenderInsufficientBalance_TransactionRollback() {
        WalletCreateRequest req1 = new WalletCreateRequest();
        req1.setOwnerName("Charlie");
        req1.setCurrency("TL");
        WalletDTO sender = walletService.createWallet(req1);
        walletService.addFunds(sender.getUuid(), new BigDecimal("50.00")); // Only 50 TL

        WalletCreateRequest req2 = new WalletCreateRequest();
        req2.setOwnerName("Dave");
        req2.setCurrency("TL");
        WalletDTO receiver = walletService.createWallet(req2);
        walletService.addFunds(receiver.getUuid(), new BigDecimal("100.00"));

        TransferRequest req = new TransferRequest();
        req.setSenderWalletUuid(sender.getUuid());
        req.setReceiverWalletUuid(receiver.getUuid());
        req.setAmount(new BigDecimal("200.00")); // Tries to send 200 TL

        Assertions.assertThrows(InsufficientBalanceException.class, () -> {
            transferService.transfer(req);
        });

        // Verify balance hasn't changed (Rollback)
        WalletDTO updatedSender = walletService.getWallet(sender.getUuid());
        WalletDTO updatedReceiver = walletService.getWallet(receiver.getUuid());

        Assertions.assertEquals(new BigDecimal("50.00"), updatedSender.getBalance());
        Assertions.assertEquals(new BigDecimal("100.00"), updatedReceiver.getBalance());
    }

    @Test
    public void testTransferFailsWhenReceiverBlocked_TransactionRollback() {
        WalletCreateRequest req1 = new WalletCreateRequest();
        req1.setOwnerName("Eve");
        req1.setCurrency("TL");
        WalletDTO sender = walletService.createWallet(req1);
        walletService.addFunds(sender.getUuid(), new BigDecimal("500.00"));

        WalletCreateRequest req2 = new WalletCreateRequest();
        req2.setOwnerName("Frank");
        req2.setCurrency("TL");
        WalletDTO receiver = walletService.createWallet(req2);
        // Block the receiver
        walletService.toggleBlock(receiver.getUuid());

        TransferRequest req = new TransferRequest();
        req.setSenderWalletUuid(sender.getUuid());
        req.setReceiverWalletUuid(receiver.getUuid());
        req.setAmount(new BigDecimal("100.00"));

        Assertions.assertThrows(WalletBlockedException.class, () -> {
            transferService.transfer(req);
        });

        // Verify sender was NOT charged (Rollback)
        WalletDTO updatedSender = walletService.getWallet(sender.getUuid());
        Assertions.assertEquals(new BigDecimal("500.00"), updatedSender.getBalance());
    }
}
