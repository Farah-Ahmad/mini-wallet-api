package com.farah.mini_wallet_api;

import com.farah.mini_wallet_api.model.Transaction;
import com.farah.mini_wallet_api.model.TransactionType;
import com.farah.mini_wallet_api.model.User;
import com.farah.mini_wallet_api.model.Wallet;
import com.farah.mini_wallet_api.repository.TransactionRepository;
import com.farah.mini_wallet_api.repository.WalletRepository;
import com.farah.mini_wallet_api.service.UserService;
import com.farah.mini_wallet_api.service.WalletService;

import org.springframework.context.ApplicationEventPublisher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WalletServiceTest {

    @Mock
    private UserService userService;

    @Mock
    private WalletRepository walletRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private WalletService walletService;

    @Test
    void createWallet_whenUserExists_shouldCreateWalletWithZeroBalance() {
        User user = new User(1L, "Farah", "farah@example.com");

        Wallet savedWallet = new Wallet();
        savedWallet.setId(1L);
        savedWallet.setUser(user);
        savedWallet.setBalance(new BigDecimal("0.00"));

        when(userService.getUserById(1L)).thenReturn(user);
        when(walletRepository.existsByUser_Id(1L)).thenReturn(false);
        when(walletRepository.save(any(Wallet.class))).thenReturn(savedWallet);

        Wallet result = walletService.createWallet(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(1L, result.getUser().getId());
        assertEquals(new BigDecimal("0.00"), result.getBalance());

        verify(userService).getUserById(1L);
        verify(walletRepository).existsByUser_Id(1L);
        verify(walletRepository).save(any(Wallet.class));
    }

    @Test
    void createWallet_whenUserDoesNotExist_shouldReturnNull() {
        when(userService.getUserById(99L)).thenReturn(null);

        Wallet result = walletService.createWallet(99L);

        assertNull(result);

        verify(userService).getUserById(99L);
        verify(walletRepository, never()).save(any(Wallet.class));
    }

    @Test
    void createWallet_whenUserAlreadyHasWallet_shouldReturnNull() {
        User user = new User(1L, "Farah", "farah@example.com");

        when(userService.getUserById(1L)).thenReturn(user);
        when(walletRepository.existsByUser_Id(1L)).thenReturn(true);

        Wallet result = walletService.createWallet(1L);

        assertNull(result);

        verify(userService).getUserById(1L);
        verify(walletRepository).existsByUser_Id(1L);
        verify(walletRepository, never()).save(any(Wallet.class));
    }

    @Test
    void getWalletById_whenWalletExists_shouldReturnWallet() {
        User user = new User(1L, "Farah", "farah@example.com");

        Wallet wallet = new Wallet();
        wallet.setId(1L);
        wallet.setUser(user);
        wallet.setBalance(new BigDecimal("50.00"));

        when(walletRepository.findById(1L)).thenReturn(Optional.of(wallet));

        Wallet result = walletService.getWalletById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(new BigDecimal("50.00"), result.getBalance());

        verify(walletRepository).findById(1L);
    }

    @Test
    void getBalance_whenWalletExists_shouldReturnBalance() {
        User user = new User(1L, "Farah", "farah@example.com");

        Wallet wallet = new Wallet();
        wallet.setId(1L);
        wallet.setUser(user);
        wallet.setBalance(new BigDecimal("75.00"));

        when(walletRepository.findById(1L)).thenReturn(Optional.of(wallet));

        BigDecimal result = walletService.getBalance(1L);

        assertEquals(new BigDecimal("75.00"), result);

        verify(walletRepository).findById(1L);
    }

    @Test
    void deposit_whenWalletExists_shouldIncreaseBalanceAndSaveTransaction() {
        User user = new User(1L, "Farah", "farah@example.com");

        Wallet wallet = new Wallet();
        wallet.setId(1L);
        wallet.setUser(user);
        wallet.setBalance(new BigDecimal("0.00"));

        Transaction savedTransaction = new Transaction();
        savedTransaction.setId(1L);
        savedTransaction.setWallet(wallet);
        savedTransaction.setType(TransactionType.DEPOSIT);
        savedTransaction.setAmount(new BigDecimal("100.00"));
        savedTransaction.setBalanceAfter(new BigDecimal("100.00"));

        when(walletRepository.findById(1L)).thenReturn(Optional.of(wallet));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(savedTransaction);

        Transaction result = walletService.deposit(1L, new BigDecimal("100.00"));

        assertNotNull(result);
        assertEquals(TransactionType.DEPOSIT, result.getType());
        assertEquals(new BigDecimal("100.00"), wallet.getBalance());
        assertEquals(new BigDecimal("100.00"), result.getBalanceAfter());

        verify(walletRepository).findById(1L);
        verify(walletRepository).save(wallet);
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void withdraw_whenBalanceIsEnough_shouldDecreaseBalanceAndSaveTransaction() {
        User user = new User(1L, "Farah", "farah@example.com");

        Wallet wallet = new Wallet();
        wallet.setId(1L);
        wallet.setUser(user);
        wallet.setBalance(new BigDecimal("100.00"));

        Transaction savedTransaction = new Transaction();
        savedTransaction.setId(1L);
        savedTransaction.setWallet(wallet);
        savedTransaction.setType(TransactionType.WITHDRAWAL);
        savedTransaction.setAmount(new BigDecimal("30.00"));
        savedTransaction.setBalanceAfter(new BigDecimal("70.00"));

        when(walletRepository.findById(1L)).thenReturn(Optional.of(wallet));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(savedTransaction);

        Transaction result = walletService.withdraw(1L, new BigDecimal("30.00"));

        assertNotNull(result);
        assertEquals(TransactionType.WITHDRAWAL, result.getType());
        assertEquals(new BigDecimal("70.00"), wallet.getBalance());
        assertEquals(new BigDecimal("70.00"), result.getBalanceAfter());

        verify(walletRepository).findById(1L);
        verify(walletRepository).save(wallet);
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void withdraw_whenBalanceIsNotEnough_shouldReturnNull() {
        User user = new User(1L, "Farah", "farah@example.com");

        Wallet wallet = new Wallet();
        wallet.setId(1L);
        wallet.setUser(user);
        wallet.setBalance(new BigDecimal("50.00"));

        when(walletRepository.findById(1L)).thenReturn(Optional.of(wallet));

        Transaction result = walletService.withdraw(1L, new BigDecimal("100.00"));

        assertNull(result);
        assertEquals(new BigDecimal("50.00"), wallet.getBalance());

        verify(walletRepository).findById(1L);
        verify(walletRepository, never()).save(wallet);
        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void getTransactionsByWalletId_shouldReturnWalletTransactions() {
        User user = new User(1L, "Farah", "farah@example.com");

        Wallet wallet = new Wallet();
        wallet.setId(1L);
        wallet.setUser(user);
        wallet.setBalance(new BigDecimal("70.00"));

        Transaction deposit = new Transaction();
        deposit.setId(1L);
        deposit.setWallet(wallet);
        deposit.setType(TransactionType.DEPOSIT);
        deposit.setAmount(new BigDecimal("100.00"));
        deposit.setBalanceAfter(new BigDecimal("100.00"));

        Transaction withdrawal = new Transaction();
        withdrawal.setId(2L);
        withdrawal.setWallet(wallet);
        withdrawal.setType(TransactionType.WITHDRAWAL);
        withdrawal.setAmount(new BigDecimal("30.00"));
        withdrawal.setBalanceAfter(new BigDecimal("70.00"));

        when(transactionRepository.findByWallet_Id(1L)).thenReturn(List.of(deposit, withdrawal));

        List<Transaction> result = walletService.getTransactionsByWalletId(1L);

        assertEquals(2, result.size());
        assertEquals(TransactionType.DEPOSIT, result.get(0).getType());
        assertEquals(TransactionType.WITHDRAWAL, result.get(1).getType());

        verify(transactionRepository).findByWallet_Id(1L);
    }
}