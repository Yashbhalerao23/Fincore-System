package com.example.FinCoreSystem.Kafka.Consumer;

import com.example.FinCoreSystem.Dto.Event.TransactionEventDto;
import com.example.FinCoreSystem.Entity.FraudLogs;
import com.example.FinCoreSystem.Repository.FraudRepository;
import com.example.FinCoreSystem.Repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class FraudConsumer {

    private final FraudRepository fraudRepository;
    private final TransactionRepository transactionRepository;

    @Value("${fraud.limit}")
    private Double fraudLimit;

    @KafkaListener(
            topics = "transaction-events",
            groupId = "fraud-group"
    )
    public void consume(TransactionEventDto event) {

        log.info("Fraud event received: {}", event);

        try {

            if (event.getAmount().doubleValue() > fraudLimit) {

                FraudLogs alert = new FraudLogs();

                transactionRepository.findById(event.getTransactionId())
                        .ifPresent(alert::setTransaction);

                alert.setReason("High transaction amount");

                alert.setRiskLevel("HIGH");

                alert.setStatus("OPEN");

                alert.setCreatedAt(LocalDateTime.now());

                fraudRepository.save(alert);

                log.warn(
                        "Fraud alert created for transaction: {}",
                        event.getTransactionId()
                );
            }

        } catch (Exception ex) {

            log.error(
                    "Failed to process fraud event for transaction: {}",
                    event.getTransactionId(),
                    ex
            );
        }
    }
}