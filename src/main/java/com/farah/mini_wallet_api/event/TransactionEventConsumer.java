package com.farah.mini_wallet_api.event;

import com.farah.mini_wallet_api.config.KafkaTopicConfig;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class TransactionEventConsumer {

    @KafkaListener(
            topics = KafkaTopicConfig.WALLET_TRANSACTIONS_TOPIC,
            groupId = "mini-wallet-api"
    )
    public void consume(String message) {
        System.out.println("Kafka message received: " + message);
    }
}