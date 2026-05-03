package com.farah.mini_wallet_api.event;

import com.farah.mini_wallet_api.config.KafkaTopicConfig;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class TransactionEventProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;

    public TransactionEventProducer(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(TransactionCreatedEvent event) {
        String message = buildMessage(event);

        kafkaTemplate.send(
                KafkaTopicConfig.WALLET_TRANSACTIONS_TOPIC,
                String.valueOf(event.getWalletId()),
                message
        );
    }

    private String buildMessage(TransactionCreatedEvent event) {
        return "transactionId=" + event.getTransactionId()
                + ", walletId=" + event.getWalletId()
                + ", type=" + event.getType()
                + ", amount=" + event.getAmount()
                + ", balanceAfter=" + event.getBalanceAfter()
                + ", createdAt=" + event.getCreatedAt();
    }
}