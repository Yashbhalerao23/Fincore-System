package com.example.FinCoreSystem.Kafka.Producer;

import com.example.FinCoreSystem.Dto.Event.TransactionEventDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void sendTransactionEvent(TransactionEventDto dto) {
        log.info("Sending transaction event to Kafka: {}", dto.getTransactionId());
        kafkaTemplate.send("transaction-events", dto)
            .whenComplete((result, ex) -> {
                if (ex == null) {
                    log.info("Message sent successfully to topic: {}", result.getRecordMetadata().topic());
                } else {
                    log.error("Failed to send message to Kafka", ex);
                }
            });
    }
}
