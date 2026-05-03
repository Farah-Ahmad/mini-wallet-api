package com.farah.mini_wallet_api.repository;

import com.farah.mini_wallet_api.model.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WalletRepository extends JpaRepository<Wallet, Long> {

    boolean existsByUser_Id(Long userId);
}