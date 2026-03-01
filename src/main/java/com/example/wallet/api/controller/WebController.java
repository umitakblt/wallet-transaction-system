package com.example.wallet.api.controller;

import com.example.wallet.api.dto.TransferRequest;
import com.example.wallet.api.dto.WalletCreateRequest;
import com.example.wallet.domain.service.TransferService;
import com.example.wallet.domain.service.WalletService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.UUID;

@Slf4j
@Controller
@RequestMapping("/")
@RequiredArgsConstructor
public class WebController {

    private final WalletService walletService;
    private final TransferService transferService;

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("wallets", walletService.getAllWallets());
        model.addAttribute("newWallet", new WalletCreateRequest());
        return "index";
    }

    @PostMapping("/web/wallets")
    public String createWallet(@Valid @ModelAttribute("newWallet") WalletCreateRequest request,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Invalid wallet creation data.");
            return "redirect:/";
        }
        walletService.createWallet(request);
        redirectAttributes.addFlashAttribute("success", "Wallet created successfully!");
        return "redirect:/";
    }

    @PostMapping("/web/wallets/{uuid}/funds")
    public String addFunds(@PathVariable UUID uuid,
            @RequestParam BigDecimal amount,
            RedirectAttributes redirectAttributes) {
        try {
            walletService.addFunds(uuid, amount);
            redirectAttributes.addFlashAttribute("success", "Added " + amount + " to wallet.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/";
    }

    @PostMapping("/web/wallets/{uuid}/block")
    public String toggleBlock(@PathVariable UUID uuid, RedirectAttributes redirectAttributes) {
        try {
            walletService.toggleBlock(uuid);
            redirectAttributes.addFlashAttribute("success", "Wallet block status updated.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/";
    }

    @GetMapping("/web/transfers")
    public String transferPage(Model model) {
        model.addAttribute("transferRequest", new TransferRequest());
        model.addAttribute("wallets", walletService.getAllWallets());
        return "transfer";
    }

    @PostMapping("/web/transfers")
    public String executeTransfer(@Valid @ModelAttribute("transferRequest") TransferRequest request,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Invalid transfer request.");
            return "redirect:/web/transfers";
        }
        try {
            transferService.transfer(request);
            redirectAttributes.addFlashAttribute("success", "Transfer of " + request.getAmount() + " was successful!");
            return "redirect:/web/transfers";
        } catch (Exception e) {
            log.error("Transfer error in UI: ", e);
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/web/transfers";
        }
    }

    @GetMapping("/web/wallets/{uuid}/logs")
    public String viewLogs(@PathVariable UUID uuid, Model model) {
        model.addAttribute("wallet", walletService.getWallet(uuid));
        model.addAttribute("logs", transferService.getLogsForWallet(uuid));
        return "logs";
    }
}
