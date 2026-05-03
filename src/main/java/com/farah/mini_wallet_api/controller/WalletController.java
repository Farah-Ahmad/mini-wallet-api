package com.farah.mini_wallet_api.controller;

import com.farah.mini_wallet_api.dto.BalanceResponse;
import com.farah.mini_wallet_api.dto.ErrorResponse;
import com.farah.mini_wallet_api.dto.MoneyRequest;
import com.farah.mini_wallet_api.dto.TransactionResponse;
import com.farah.mini_wallet_api.dto.WalletResponse;
import com.farah.mini_wallet_api.model.Transaction;
import com.farah.mini_wallet_api.model.Wallet;
import com.farah.mini_wallet_api.service.WalletService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/wallets")
@Tag(name = "Wallets", description = "APIs for wallets, deposits, withdrawals, balances, and transactions")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @Operation(summary = "Create wallet for user")
    @PostMapping("/user/{userId}")
    public ResponseEntity<?> createWallet(@PathVariable Long userId) {
        if (walletService.userHasWallet(userId)) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(new ErrorResponse("User already has a wallet"));
        }

        Wallet wallet = walletService.createWallet(userId);

        if (wallet == null) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("User not found"));
        }

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(toWalletResponse(wallet));
    }

    @Operation(summary = "Get all wallets")
    @GetMapping
    public ResponseEntity<List<WalletResponse>> getAllWallets() {
        List<WalletResponse> wallets = walletService.getAllWallets()
                .stream()
                .map(this::toWalletResponse)
                .toList();

        return ResponseEntity.ok(wallets);
    }

    @Operation(summary = "Get wallet by ID")
    @GetMapping("/{walletId}")
    public ResponseEntity<?> getWalletById(@PathVariable Long walletId) {
        Wallet wallet = walletService.getWalletById(walletId);

        if (wallet == null) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Wallet not found"));
        }

        return ResponseEntity.ok(toWalletResponse(wallet));
    }

    @Operation(summary = "Get wallet balance")
    @GetMapping("/{walletId}/balance")
    public ResponseEntity<?> getBalance(@PathVariable Long walletId) {
        BigDecimal balance = walletService.getBalance(walletId);

        if (balance == null) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Wallet not found"));
        }

        return ResponseEntity.ok(new BalanceResponse(walletId, balance));
    }

    @Operation(summary = "Deposit money into wallet")
    @PostMapping("/{walletId}/deposit")
    public ResponseEntity<?> deposit(
            @PathVariable Long walletId,
            @Valid @RequestBody MoneyRequest request) {
        Wallet wallet = walletService.getWalletById(walletId);

        if (wallet == null) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Wallet not found"));
        }

        Transaction transaction = walletService.deposit(walletId, request.getAmount());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(toTransactionResponse(transaction));
    }

    @Operation(summary = "Withdraw money from wallet")
    @PostMapping("/{walletId}/withdraw")
    public ResponseEntity<?> withdraw(
            @PathVariable Long walletId,
            @Valid @RequestBody MoneyRequest request) {
        Wallet wallet = walletService.getWalletById(walletId);

        if (wallet == null) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Wallet not found"));
        }

        if (wallet.getBalance().compareTo(request.getAmount()) < 0) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Insufficient balance"));
        }

        Transaction transaction = walletService.withdraw(walletId, request.getAmount());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(toTransactionResponse(transaction));
    }

    @Operation(summary = "Get wallet transaction history")
    @GetMapping("/{walletId}/transactions")
    public ResponseEntity<?> getTransactionsByWalletId(@PathVariable Long walletId) {
        Wallet wallet = walletService.getWalletById(walletId);

        if (wallet == null) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Wallet not found"));
        }

        List<TransactionResponse> transactions = walletService.getTransactionsByWalletId(walletId)
                .stream()
                .map(this::toTransactionResponse)
                .toList();

        return ResponseEntity.ok(transactions);
    }

    private WalletResponse toWalletResponse(Wallet wallet) {
        Long userId = null;
        String userName = null;

        if (wallet.getUser() != null) {
            userId = wallet.getUser().getId();
            userName = wallet.getUser().getName();
        }

        return new WalletResponse(
                wallet.getId(),
                userId,
                userName,
                wallet.getBalance());
    }

    private TransactionResponse toTransactionResponse(Transaction transaction) {
        String type = null;

        if (transaction.getType() != null) {
            type = transaction.getType().name();
        }

        return new TransactionResponse(
                transaction.getId(),
                transaction.getWalletId(),
                type,
                transaction.getAmount(),
                transaction.getBalanceAfter(),
                transaction.getCreatedAt());
    }
}