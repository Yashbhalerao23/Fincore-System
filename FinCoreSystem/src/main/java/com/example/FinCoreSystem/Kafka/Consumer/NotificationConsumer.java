package com.example.FinCoreSystem.Kafka.Consumer;

import com.example.FinCoreSystem.Dto.Event.TransactionEventDto;
import com.example.FinCoreSystem.Entity.AccountEntity;
import com.example.FinCoreSystem.Entity.Notification;
import com.example.FinCoreSystem.Entity.UserEntity;
import com.example.FinCoreSystem.Enum.NotificationType;
import com.example.FinCoreSystem.Repository.AccountRepository;
import com.example.FinCoreSystem.Repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationConsumer {

    private final AccountRepository accountRepository;
    private final NotificationRepository notificationRepository;

    @KafkaListener(
            topics = "transaction-events",
            groupId = "notification-group"
    )
    public void consume(TransactionEventDto event) {
        log.info(">>>> [NOTIFICATION CONSUMER] Event received from Kafka: {}", event);

        try {
            boolean debitProcessed = false;
            boolean creditProcessed = false;

            // Debit Notification
            var fromAccountOpt = accountRepository.findById(event.getFromAccountId());
            if (fromAccountOpt.isPresent()) {
                UserEntity user = fromAccountOpt.get().getUser();
                saveNotification(user, "Debited amount ₹" + event.getAmount());
                debitProcessed = true;
            } else {
                log.warn("!!! [NOTIFICATION CONSUMER] Sender account ID {} not found for debit notification", event.getFromAccountId());
            }

            // Credit Notification
            var toAccountOpt = accountRepository.findById(event.getToAccountId());
            if (toAccountOpt.isPresent()) {
                UserEntity user = toAccountOpt.get().getUser();
                if (!isSameUser(user, event.getFromAccountId())) {
                    saveNotification(user, "Credited amount ₹" + event.getAmount());
                    creditProcessed = true;
                } else {
                    log.info("Same user transfer. Skipping credit notification for {}", user.getEmail());
                }
            } else {
                log.warn("!!! [NOTIFICATION CONSUMER] Receiver account ID {} not found for credit notification", event.getToAccountId());
            }

            log.info("<<<< [NOTIFICATION CONSUMER] Processing complete for Txn {}. Debit: {}, Credit: {}", 
                event.getTransactionId(), debitProcessed, creditProcessed);

        } catch (Exception ex) {
            log.error("XXXX [NOTIFICATION CONSUMER] Critical error processing event: {}", event, ex);
        }
    }

    private void saveNotification(UserEntity user, String message) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setType(NotificationType.EMAIL);
        notification.setMessage(message);
        notification.setStatus("PENDING");
        notification.setCreatedAt(LocalDateTime.now());

        Notification saved = notificationRepository.save(notification);
        log.info("Notification saved for user: {}. ID: {}", user.getEmail(), saved.getNotificationId());
    }

    private boolean isSameUser(UserEntity user, Long fromAccountId) {
        return accountRepository.findById(fromAccountId)
                .map(AccountEntity::getUser)
                .map(fromUser -> fromUser.getId().equals(user.getId()))
                .orElse(false);
    }
}
