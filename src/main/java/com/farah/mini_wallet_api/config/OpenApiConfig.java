package com.farah.mini_wallet_api.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Mini Wallet API",
                version = "1.0.0",
                description = "A fintech-style backend API for users, wallets, deposits, withdrawals, balance checking, and transaction history."
        )
)
public class OpenApiConfig {
}