package com.farah.mini_wallet_api.event;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class TransactionEventListener {

    private final TransactionEventProducer transactionEventProducer;

    public TransactionEventListener(TransactionEventProducer transactionEventProducer) {
        this.transactionEventProducer = transactionEventProducer;
    }

    @EventListener
    public void handleTransactionCreated(TransactionCreatedEvent event) {
        transactionEventProducer.publish(event);
    }
}