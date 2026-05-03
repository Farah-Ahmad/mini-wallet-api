package com.farah.mini_wallet_api.service;

import com.farah.mini_wallet_api.model.Transaction;
import com.farah.mini_wallet_api.model.TransactionType;
import com.farah.mini_wallet_api.model.User;
import com.farah.mini_wallet_api.model.Wallet;
import com.farah.mini_wallet_api.repository.TransactionRepository;
import com.farah.mini_wallet_api.repository.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.farah.mini_wallet_api.event.TransactionCreatedEvent;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class WalletService {

    private final UserService userService;
    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final ApplicationEventPublisher eventPublisher;

    public boolean userHasWallet(Long userId) {
        return walletRepository.existsByUser_Id(userId);
    }

    public WalletService(
            UserService userService,
            WalletRepository walletRepository,
            TransactionRepository transactionRepository,
            ApplicationEventPublisher eventPublisher) {
        this.userService = userService;
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
        this.eventPublisher = eventPublisher;
    }

    public Wallet createWallet(Long userId) {
        User user = userService.getUserById(userId);

        if (user == null) {
            return null;
        }

        if (walletRepository.existsByUser_Id(userId)) {
            return null;
        }

        Wallet wallet = new Wallet();
        wallet.setUser(user);
        wallet.setBalance(new BigDecimal("0.00"));

        return walletRepository.save(wallet);
    }

    public List<Wallet> getAllWallets() {
        return walletRepository.findAll();
    }

    public Wallet getWalletById(Long id) {
        return walletRepository.findById(id).orElse(null);
    }

    public BigDecimal getBalance(Long walletId) {
        Wallet wallet = getWalletById(walletId);

        if (wallet == null) {
            return null;
        }

        return wallet.getBalance();
    }

    @Transactional
    public Transaction deposit(Long walletId, BigDecimal amount) {
        Wallet wallet = getWalletById(walletId);

        if (wallet == null) {
            return null;
        }

        BigDecimal newBalance = wallet.getBalance().add(amount);
        wallet.setBalance(newBalance);

        walletRepository.save(wallet);

        Transaction transaction = new Transaction();
        transaction.setWallet(wallet);
        transaction.setType(TransactionType.DEPOSIT);
        transaction.setAmount(amount);
        transaction.setBalanceAfter(newBalance);
        transaction.setCreatedAt(LocalDateTime.now());

        Transaction savedTransaction = transactionRepository.save(transaction);

        publishTransactionCreatedEvent(savedTransaction);

        return savedTransaction;
    }

    @Transactional
    public Transaction withdraw(Long walletId, BigDecimal amount) {
        Wallet wallet = getWalletById(walletId);

        if (wallet == null) {
            return null;
        }

        if (wallet.getBalance().compareTo(amount) < 0) {
            return null;
        }

        BigDecimal newBalance = wallet.getBalance().subtract(amount);
        wallet.setBalance(newBalance);

        walletRepository.save(wallet);

        Transaction transaction = new Transaction();
        transaction.setWallet(wallet);
        transaction.setType(TransactionType.WITHDRAWAL);
        transaction.setAmount(amount);
        transaction.setBalanceAfter(newBalance);
        transaction.setCreatedAt(LocalDateTime.now());

        Transaction savedTransaction = transactionRepository.save(transaction);

        publishTransactionCreatedEvent(savedTransaction);

        return savedTransaction;
    }

    public List<Transaction> getTransactionsByWalletId(Long walletId) {
        return transactionRepository.findByWallet_Id(walletId);
    }

    private void publishTransactionCreatedEvent(Transaction transaction) {
    TransactionCreatedEvent event = new TransactionCreatedEvent(
            transaction.getId(),
            transaction.getWalletId(),
            transaction.getType().name(),
            transaction.getAmount(),
            transaction.getBalanceAfter(),
            transaction.getCreatedAt()
    );

    eventPublisher.publishEvent(event);
}
}