
package com.example.Route.service;

import com.example.Route.WalletTransactionType;
import com.example.Route.entity.Booking;
import com.example.Route.entity.User;
import com.example.Route.entity.Wallet;
import com.example.Route.entity.WalletTransaction;
import com.example.Route.repository.UserRepository;
import com.example.Route.repository.WalletRepository;
import com.example.Route.repository.WalletTransactionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class WalletService {

    private final WalletRepository walletRepository;
    private final WalletTransactionRepository transactionRepository;
    private final UserRepository userRepository;

    public WalletService(
            WalletRepository walletRepository,
            WalletTransactionRepository transactionRepository,
            UserRepository userRepository) {

        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
    }

    // Create a wallet for a user if one does not already exist
    public Wallet createWallet(Long userId) {

        if (userId == null) {
            throw new IllegalArgumentException("User ID is required");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        return walletRepository.findByUserId(userId)
                .orElseGet(() -> walletRepository.save(
                        Wallet.builder()
                                .user(user)
                                .availableBalance(BigDecimal.ZERO)
                                .heldBalance(BigDecimal.ZERO)
                                .build()
                ));
    }

    // Get wallet details
    @Transactional(readOnly = true)
    public Wallet getWallet(Long userId) {

        if (userId == null) {
            throw new IllegalArgumentException("User ID is required");
        }

        return walletRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new RuntimeException("Wallet not found"));
    }

    // Get available wallet balance
    @Transactional(readOnly = true)
    public BigDecimal getAvailableBalance(Long userId) {

        return requireBalance(getWallet(userId).getAvailableBalance());
    }

    // Get held wallet balance
    @Transactional(readOnly = true)
    public BigDecimal getHeldBalance(Long userId) {

        return requireBalance(getWallet(userId).getHeldBalance());
    }

    // Get wallet transaction history
    @Transactional(readOnly = true)
    public List<WalletTransaction> getTransactionHistory(Long userId) {

        Wallet wallet = getWallet(userId);

        return transactionRepository
                .findByWalletIdOrderByCreatedAtDesc(wallet.getId());
    }

    // Debit passenger wallet and hold the fare in driver's wallet
    public void holdBookingFare(
            Long passengerId,
            Long driverId,
            BigDecimal amount,
            Booking booking) {

        validateAmount(amount);
        validatePartyIds(passengerId, driverId);
        validateBookingParties(booking, passengerId, driverId);

        // Lock wallets in consistent user-ID order
        Wallet firstWallet;
        Wallet secondWallet;

        if (Long.compare(passengerId, driverId) < 0) {
            firstWallet = lockWallet(passengerId);
            secondWallet = lockWallet(driverId);
        } else {
            firstWallet = lockWallet(driverId);
            secondWallet = lockWallet(passengerId);
        }

        Wallet passengerWallet =
                Long.compare(passengerId, driverId) < 0
                        ? firstWallet : secondWallet;

        Wallet driverWallet =
                Long.compare(passengerId, driverId) < 0
                        ? secondWallet : firstWallet;

        // Prevent duplicate booking payment
        if (hasTransaction(
                booking,
                passengerWallet.getId(),
                WalletTransactionType.BOOKING_DEBIT)
                || hasTransaction(
                booking,
                driverWallet.getId(),
                WalletTransactionType.DRIVER_HOLD)) {

            throw new IllegalStateException(
                    "Wallet transaction already exists for this booking");
        }

        BigDecimal passengerBefore =
                requireBalance(passengerWallet.getAvailableBalance());

        BigDecimal passengerHeldBefore =
                requireBalance(passengerWallet.getHeldBalance());

        BigDecimal driverAvailableBefore =
                requireBalance(driverWallet.getAvailableBalance());

        BigDecimal driverHeldBefore =
                requireBalance(driverWallet.getHeldBalance());

        // Strictly greater than the requested fare
        if (passengerBefore.compareTo(amount) <= 0) {
            throw new IllegalStateException(
                    "Wallet balance must be greater than the booking fare");
        }

        // Debit passenger
        passengerWallet.setAvailableBalance(
                passengerBefore.subtract(amount));

        // Add fare to driver's held balance
        driverWallet.setHeldBalance(
                driverHeldBefore.add(amount));

        walletRepository.save(passengerWallet);
        walletRepository.save(driverWallet);

        // Passenger debit ledger entry
        saveTransaction(
                passengerWallet,
                WalletTransactionType.BOOKING_DEBIT,
                amount,
                passengerBefore,
                passengerWallet.getAvailableBalance(),
                passengerHeldBefore,
                passengerHeldBefore,
                booking,
                "Booking fare debited from passenger wallet"
        );

        // Driver held-balance ledger entry
        saveTransaction(
                driverWallet,
                WalletTransactionType.DRIVER_HOLD,
                amount,
                driverAvailableBefore,
                driverAvailableBefore,
                driverHeldBefore,
                driverWallet.getHeldBalance(),
                booking,
                "Booking fare placed in driver's held balance"
        );
    }

    // Release driver's held fare after successful ride completion
    public void releaseHeldFare(
            Long driverId,
            BigDecimal amount,
            Booking booking) {

        validateAmount(amount);

        if (driverId == null) {
            throw new IllegalArgumentException("Driver ID is required");
        }

        validateDriverBooking(booking, driverId);

        Wallet driverWallet = lockWallet(driverId);

        // Prevent duplicate release or release after refund
        if (hasTransaction(
                booking,
                driverWallet.getId(),
                WalletTransactionType.HOLD_RELEASE)
                || hasTransaction(
                booking,
                driverWallet.getId(),
                WalletTransactionType.REFUND)) {

            throw new IllegalStateException(
                    "Booking funds have already been released or refunded");
        }

        if (!hasTransaction(
                booking,
                driverWallet.getId(),
                WalletTransactionType.DRIVER_HOLD)) {

            throw new IllegalStateException(
                    "No held booking fare found for this driver");
        }

        BigDecimal availableBefore =
                requireBalance(driverWallet.getAvailableBalance());

        BigDecimal heldBefore =
                requireBalance(driverWallet.getHeldBalance());

        if (heldBefore.compareTo(amount) < 0) {
            throw new IllegalStateException(
                    "Insufficient held balance to release");
        }

        driverWallet.setHeldBalance(
                heldBefore.subtract(amount));

        driverWallet.setAvailableBalance(
                availableBefore.add(amount));

        walletRepository.save(driverWallet);

        saveTransaction(
                driverWallet,
                WalletTransactionType.HOLD_RELEASE,
                amount,
                availableBefore,
                driverWallet.getAvailableBalance(),
                heldBefore,
                driverWallet.getHeldBalance(),
                booking,
                "Held booking fare released after ride completion"
        );
    }
    // Add money to the authenticated user's wallet (testing purpose)
    public void deposit(Long userId, BigDecimal amount) {

        validateAmount(amount);

        // Lock wallet to prevent concurrent balance updates
        Wallet wallet = lockWallet(userId);

        BigDecimal balanceBefore =
                requireBalance(wallet.getAvailableBalance());

        BigDecimal heldBalance =
                requireBalance(wallet.getHeldBalance());

        BigDecimal balanceAfter = balanceBefore.add(amount);

        // Update available balance
        wallet.setAvailableBalance(balanceAfter);

        walletRepository.save(wallet);

        // Record deposit transaction
        saveTransaction(
                wallet,
                WalletTransactionType.DEPOSIT,
                amount,
                balanceBefore,
                balanceAfter,
                heldBalance,
                heldBalance,
                null,
                "Wallet deposit (testing)"
        );
    }
    // Refund customer from driver's held balance
    public void refundHeldFare(
            Long passengerId,
            Long driverId,
            BigDecimal amount,
            Booking booking) {

        validateAmount(amount);
        validatePartyIds(passengerId, driverId);
        validateBookingParties(booking, passengerId, driverId);

        // Lock both wallets in consistent user-ID order
        Wallet firstWallet;
        Wallet secondWallet;

        if (Long.compare(passengerId, driverId) < 0) {
            firstWallet = lockWallet(passengerId);
            secondWallet = lockWallet(driverId);
        } else {
            firstWallet = lockWallet(driverId);
            secondWallet = lockWallet(passengerId);
        }

        Wallet passengerWallet =
                Long.compare(passengerId, driverId) < 0
                        ? firstWallet : secondWallet;

        Wallet driverWallet =
                Long.compare(passengerId, driverId) < 0
                        ? secondWallet : firstWallet;

        // Prevent duplicate refund or refund after release
        if (hasTransaction(
                booking,
                driverWallet.getId(),
                WalletTransactionType.REFUND)
                || hasTransaction(
                booking,
                driverWallet.getId(),
                WalletTransactionType.HOLD_RELEASE)) {

            throw new IllegalStateException(
                    "Booking funds have already been refunded or released");
        }

        if (!hasTransaction(
                booking,
                driverWallet.getId(),
                WalletTransactionType.DRIVER_HOLD)) {

            throw new IllegalStateException(
                    "No held booking fare found for this driver");
        }

        BigDecimal passengerBefore =
                requireBalance(passengerWallet.getAvailableBalance());

        BigDecimal passengerHeldBefore =
                requireBalance(passengerWallet.getHeldBalance());

        BigDecimal driverAvailableBefore =
                requireBalance(driverWallet.getAvailableBalance());

        BigDecimal driverHeldBefore =
                requireBalance(driverWallet.getHeldBalance());

        if (driverHeldBefore.compareTo(amount) < 0) {
            throw new IllegalStateException(
                    "Insufficient driver's held balance for refund");
        }

        // Reverse driver's held amount
        driverWallet.setHeldBalance(
                driverHeldBefore.subtract(amount));

        // Return money to passenger
        passengerWallet.setAvailableBalance(
                passengerBefore.add(amount));

        walletRepository.save(passengerWallet);
        walletRepository.save(driverWallet);

        // Driver refund ledger entry
        saveTransaction(
                driverWallet,
                WalletTransactionType.REFUND,
                amount,
                driverAvailableBefore,
                driverAvailableBefore,
                driverHeldBefore,
                driverWallet.getHeldBalance(),
                booking,
                "Held fare reversed for passenger refund"
        );

        // Passenger refund ledger entry
        saveTransaction(
                passengerWallet,
                WalletTransactionType.REFUND,
                amount,
                passengerBefore,
                passengerWallet.getAvailableBalance(),
                passengerHeldBefore,
                passengerHeldBefore,
                booking,
                "Booking fare refunded to passenger"
        );
    }

    // Check whether a transaction already exists for a wallet and booking
    private boolean hasTransaction(
            Booking booking,
            Long walletId,
            WalletTransactionType type) {

        if (booking == null || booking.getId() == null) {
            return false;
        }

        return transactionRepository
                .findByBookingIdOrderByCreatedAtDesc(booking.getId())
                .stream()
                .anyMatch(transaction ->
                        transaction.getWallet() != null
                                && transaction.getWallet().getId().equals(walletId)
                                && transaction.getType() == type);
    }

    // Retrieve wallet with a database write lock
    private Wallet lockWallet(Long userId) {

        return walletRepository.findByUserIdForUpdate(userId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Wallet not found for user ID: " + userId));
    }

    // Save a complete wallet transaction record
    private void saveTransaction(
            Wallet wallet,
            WalletTransactionType type,
            BigDecimal amount,
            BigDecimal balanceBefore,
            BigDecimal balanceAfter,
            BigDecimal heldBefore,
            BigDecimal heldAfter,
            Booking booking,
            String description) {

        WalletTransaction transaction =
                WalletTransaction.builder()
                        .wallet(wallet)
                        .type(type)
                        .amount(amount)
                        .balanceBefore(balanceBefore)
                        .balanceAfter(balanceAfter)
                        .heldBalanceBefore(heldBefore)
                        .heldBalanceAfter(heldAfter)
                        .booking(booking)
                        .description(description)
                        .build();

        transactionRepository.save(transaction);
    }

    // Validate positive transaction amount
    private void validateAmount(BigDecimal amount) {

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Transaction amount must be greater than zero");
        }
    }

    // Validate wallet owner IDs
    private void validatePartyIds(Long passengerId, Long driverId) {

        if (passengerId == null || driverId == null) {
            throw new IllegalArgumentException(
                    "Passenger ID and driver ID are required");
        }

        if (passengerId.equals(driverId)) {
            throw new IllegalArgumentException(
                    "A user cannot pay themselves");
        }
    }

    // Validate booking ownership before moving money
    private void validateBookingParties(
            Booking booking,
            Long passengerId,
            Long driverId) {

        if (booking == null ||
                booking.getId() == null ||
                booking.getPassenger() == null ||
                booking.getPassenger().getId() == null ||
                booking.getRide() == null ||
                booking.getRide().getDriver() == null ||
                booking.getRide().getDriver().getId() == null) {

            throw new IllegalArgumentException(
                    "A saved booking with valid passenger and driver details is required");
        }

        if (!booking.getPassenger().getId().equals(passengerId) ||
                !booking.getRide().getDriver().getId().equals(driverId)) {

            throw new IllegalArgumentException(
                    "Booking does not belong to the specified passenger and driver");
        }
    }

    // Validate driver ownership for held-fare release
    private void validateDriverBooking(
            Booking booking,
            Long driverId) {

        if (booking == null ||
                booking.getId() == null ||
                booking.getRide() == null ||
                booking.getRide().getDriver() == null ||
                booking.getRide().getDriver().getId() == null) {

            throw new IllegalArgumentException(
                    "A saved booking with valid driver details is required");
        }

        if (!booking.getRide().getDriver().getId().equals(driverId)) {
            throw new IllegalArgumentException(
                    "Booking does not belong to this driver");
        }
    }

    // Validate that stored balances are present and non-negative
    private BigDecimal requireBalance(BigDecimal balance) {

        if (balance == null ||
                balance.compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalStateException(
                    "Invalid wallet balance detected");
        }

        return balance;
    }
}
