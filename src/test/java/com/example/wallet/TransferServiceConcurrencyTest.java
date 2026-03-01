package com.example.wallet;

import com.example.wallet.api.dto.TransferRequest;
import com.example.wallet.api.dto.WalletCreateRequest;
import com.example.wallet.api.dto.WalletDTO;
import com.example.wallet.domain.service.TransferService;
import com.example.wallet.domain.service.WalletService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
public class TransferServiceConcurrencyTest {

    @Autowired
    private TransferService transferService;

    @Autowired
    private WalletService walletService;

    @Test
    public void testConcurrentTransfersWithOptimisticLocking() throws InterruptedException {
        // Setup
        WalletCreateRequest req1 = new WalletCreateRequest();
        req1.setOwnerName("User A");
        req1.setCurrency("TL");
        WalletDTO sender = walletService.createWallet(req1);
        walletService.addFunds(sender.getUuid(), new BigDecimal("500.00"));

        WalletCreateRequest req2 = new WalletCreateRequest();
        req2.setOwnerName("User B");
        req2.setCurrency("TL");
        WalletDTO receiver = walletService.createWallet(req2);

        int numberOfThreads = 5;
        ExecutorService executorService = Executors.newFixedThreadPool(numberOfThreads);
        CountDownLatch latch = new CountDownLatch(numberOfThreads);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);

        TransferRequest transferRequest = new TransferRequest();
        transferRequest.setSenderWalletUuid(sender.getUuid());
        transferRequest.setReceiverWalletUuid(receiver.getUuid());
        transferRequest.setAmount(new BigDecimal("100.00"));

        // Execute concurrent transfers
        for (int i = 0; i < numberOfThreads; i++) {
            executorService.execute(() -> {
                try {
                    transferService.transfer(transferRequest);
                    successCount.incrementAndGet();
                } catch (ObjectOptimisticLockingFailureException e) {
                    failureCount.incrementAndGet();
                } catch (Exception e) {
                    // unexpected
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();

        // Verify
        WalletDTO updatedSender = walletService.getWallet(sender.getUuid());
        WalletDTO updatedReceiver = walletService.getWallet(receiver.getUuid());

        // Since we fired 5 identical transfers simultaneously on the same entity version,
        // optimistic locking should ensure only some (often just 1) succeed, while others get rejected.
        System.out.println("Successful transfers: " + successCount.get());
        System.out.println("Failed transfers (Optimistic Lock): " + failureCount.get());

        // The expected balance formula based on successful transactions
        BigDecimal expectedSenderBalance = new BigDecimal("500.00").subtract(new BigDecimal("100.00").multiply(new BigDecimal(successCount.get())));
        BigDecimal expectedReceiverBalance = new BigDecimal("100.00").multiply(new BigDecimal(successCount.get()));

        assertEquals(0, expectedSenderBalance.compareTo(updatedSender.getBalance()));
        assertEquals(0, expectedReceiverBalance.compareTo(updatedReceiver.getBalance()));
        assertEquals(numberOfThreads, successCount.get() + failureCount.get());
    }
}
