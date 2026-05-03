package com.farah.mini_wallet_api.repository;

import com.farah.mini_wallet_api.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByWallet_Id(Long walletId);
}