package com.farah.mini_wallet_api.dto;

import java.math.BigDecimal;

public class WalletResponse {

    private Long id;
    private Long userId;
    private String userName;
    private BigDecimal balance;

    public WalletResponse() {
    }

    public WalletResponse(Long id, Long userId, String userName, BigDecimal balance) {
        this.id = id;
        this.userId = userId;
        this.userName = userName;
        this.balance = balance;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public String getUserName() {
        return userName;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
}