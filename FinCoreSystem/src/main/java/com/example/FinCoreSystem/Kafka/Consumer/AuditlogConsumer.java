package com.example.FinCoreSystem.Kafka.Consumer;

import com.example.FinCoreSystem.Dto.Event.TransactionEventDto;
import com.example.FinCoreSystem.Entity.AccountEntity;
import com.example.FinCoreSystem.Entity.AuditLogs;
import com.example.FinCoreSystem.Repository.AccountRepository;
import com.example.FinCoreSystem.Repository.AuditRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditlogConsumer {

    private final AuditRepository auditRepository;
    private final AccountRepository accountRepository;

    @KafkaListener(
            topics = "transaction-events",
            groupId = "audit-group"
    )
    public void consume(TransactionEventDto event) {
        log.info(">>>> [AUDIT CONSUMER] Event received from Kafka: {}", event);

        try {
            AuditLogs logEntity = new AuditLogs();

            // Attempt to find the user associated with the sender account
            accountRepository.findById(event.getFromAccountId())
                    .map(AccountEntity::getUser)
                    .ifPresentOrElse(
                        user -> {
                            log.info("Found user for audit: {}", user.getEmail());
                            logEntity.setUser(user);
                        },
                        () -> log.warn("!!! [AUDIT CONSUMER] No user found for account ID: {}", event.getFromAccountId())
                    );

            logEntity.setAction("TRANSACTION_" + event.getStatus());
            logEntity.setDetails(
                    String.format("TxnId: %d, From: %d, To: %d, Amount: %s, Status: %s",
                            event.getTransactionId(),
                            event.getFromAccountId(),
                            event.getToAccountId(),
                            event.getAmount(),
                            event.getStatus())
            );

            logEntity.setTimestamp(LocalDateTime.now());

            AuditLogs saved = auditRepository.save(logEntity);
            log.info("<<<< [AUDIT CONSUMER] Audit log saved successfully. ID: {}", saved.getLogId());

        } catch (Exception ex) {
            log.error("XXXX [AUDIT CONSUMER] Critical error processing event: {}", event, ex);
        }
    }
}
