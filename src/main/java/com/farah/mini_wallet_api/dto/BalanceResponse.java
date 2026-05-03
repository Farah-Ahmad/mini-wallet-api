package com.farah.mini_wallet_api.dto;

import java.math.BigDecimal;

public class BalanceResponse {

    private Long walletId;
    private BigDecimal balance;

    public BalanceResponse() {
    }

    public BalanceResponse(Long walletId, BigDecimal balance) {
        this.walletId = walletId;
        this.balance = balance;
    }

    public Long getWalletId() {
        return walletId;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setWalletId(Long walletId) {
        this.walletId = walletId;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
}