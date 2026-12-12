
package com.example.Route.controller;

import com.example.Route.WalletTransactionType;
import com.example.Route.entity.Wallet;
import com.example.Route.entity.WalletTransaction;
import com.example.Route.service.CurrentUserService;
import com.example.Route.service.WalletService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/wallet")
public class WalletController {

    private final WalletService walletService;
    private final CurrentUserService currentUserService;

    public WalletController(
            WalletService walletService,
            CurrentUserService currentUserService) {

        this.walletService = walletService;
        this.currentUserService = currentUserService;
    }

    // Get current user's wallet
    @GetMapping
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('DRIVER', 'PASSENGER')")
    public ResponseEntity<WalletResponse> getMyWallet() {

        Long userId = currentUserService.getCurrentUserId();

        Wallet wallet = walletService.getWallet(userId);

        return ResponseEntity.ok(
                mapToWalletResponse(wallet)
        );
    }

    // Get current user's available balance
    @GetMapping("/balance")
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('DRIVER', 'PASSENGER')")
    public ResponseEntity<BigDecimal> getMyBalance() {

        Long userId = currentUserService.getCurrentUserId();

        return ResponseEntity.ok(
                walletService.getAvailableBalance(userId)
        );
    }

    // Get current user's held balance
    @GetMapping("/held-balance")
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<BigDecimal> getMyHeldBalance() {

        Long userId = currentUserService.getCurrentUserId();

        return ResponseEntity.ok(
                walletService.getHeldBalance(userId)
        );
    }

    // Get current user's wallet transaction history
    @GetMapping("/transactions")
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('DRIVER', 'PASSENGER')")
    public ResponseEntity<List<WalletTransactionResponse>>
    getMyTransactions() {

        Long userId = currentUserService.getCurrentUserId();

        List<WalletTransactionResponse> transactions =
                walletService.getTransactionHistory(userId)
                        .stream()
                        .map(this::mapToTransactionResponse)
                        .toList();

        return ResponseEntity.ok(transactions);
    }

    // Convert Wallet entity to response DTO
    private WalletResponse mapToWalletResponse(Wallet wallet) {

        if (wallet == null) {
            throw new IllegalStateException("Wallet data is unavailable");
        }

        return new WalletResponse(
                wallet.getId(),
                wallet.getAvailableBalance(),
                wallet.getHeldBalance(),
                wallet.getCreatedAt(),
                wallet.getUpdatedAt()
        );
    }

    // Convert WalletTransaction entity to response DTO
    private WalletTransactionResponse mapToTransactionResponse(
            WalletTransaction transaction) {

        Long bookingId = transaction.getBooking() != null
                ? transaction.getBooking().getId()
                : null;

        return new WalletTransactionResponse(
                transaction.getId(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getBalanceBefore(),
                transaction.getBalanceAfter(),
                transaction.getHeldBalanceBefore(),
                transaction.getHeldBalanceAfter(),
                bookingId,
                transaction.getReferenceId(),
                transaction.getDescription(),
                transaction.getCreatedAt()
        );
    }

    // Wallet response DTO
    public record WalletResponse(
            Long id,
            BigDecimal availableBalance,
            BigDecimal heldBalance,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {}

    // Wallet transaction response DTO
    public record WalletTransactionResponse(
            Long id,
            WalletTransactionType type,
            BigDecimal amount,
            BigDecimal balanceBefore,
            BigDecimal balanceAfter,
            BigDecimal heldBalanceBefore,
            BigDecimal heldBalanceAfter,
            Long bookingId,
            String referenceId,
            String description,
            LocalDateTime createdAt
    ) {}
}
