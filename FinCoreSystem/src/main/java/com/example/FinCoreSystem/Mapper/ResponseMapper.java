package com.example.FinCoreSystem.Mapper;

import com.example.FinCoreSystem.Dto.Response.*;
import com.example.FinCoreSystem.Entity.*;
import java.math.BigDecimal;

public class ResponseMapper {

    private ResponseMapper() {
    }

    public static AccountResponseDto toAccountResponse(AccountEntity account) {
        Long orgId = account.getOrganization() == null ? null : account.getOrganization().getId();
        String orgName = account.getOrganization() == null ? null : account.getOrganization().getOrgName();

        return new AccountResponseDto(
                account.getAccountId(),
                account.getUser().getId(),
                account.getUser().getEmail(),
                orgId,
                orgName,
                account.getAccountType(),
                account.getBalance(),
                account.getStatus(),
                account.getCreatedAt()
        );
    }

    public static AuditLogResponseDto toAuditLogResponse(AuditLogs audit) {
        Long userId = audit.getUser() == null ? null : audit.getUser().getId();
        String userEmail = audit.getUser() == null ? null : audit.getUser().getEmail();

        return new AuditLogResponseDto(
                audit.getLogId(),
                userId,
                userEmail,
                audit.getAction(),
                audit.getDetails(),
                audit.getIpAddress(),
                audit.getTimestamp()
        );
    }

    public static FraudLogResponseDto toFraudLogResponse(FraudLogs fraud) {
        Long txnId = fraud.getTransaction() == null ? null : fraud.getTransaction().getTxnId();

        return new FraudLogResponseDto(
                fraud.getAlertId(),
                txnId,
                fraud.getRiskLevel(),
                fraud.getReason(),
                fraud.getStatus(),
                fraud.getCreatedAt()
        );
    }

    public static LedgerResponseDto toLedgerResponse(LedgerEntity ledger) {
        Long txnId = ledger.getTransaction() == null ? null : ledger.getTransaction().getTxnId();
        Long accountId = ledger.getAccount() == null ? null : ledger.getAccount().getAccountId();

        BigDecimal balance = ledger.getBalanceAfter() != null ? ledger.getBalanceAfter() : BigDecimal.ZERO;

        return new LedgerResponseDto(
                ledger.getLedgerId(),
                txnId,
                accountId,
                ledger.getEntryType(),
                ledger.getAmount(),
                balance,
                ledger.getTimestamp()
        );
    }

    public static NotificationResponseDto toNotificationResponse(Notification notification) {
        Long userId = notification.getUser() == null ? null : notification.getUser().getId();
        String userEmail = notification.getUser() == null ? null : notification.getUser().getEmail();

        return new NotificationResponseDto(
                notification.getNotificationId(),
                userId,
                userEmail,
                notification.getType(),
                notification.getMessage(),
                notification.getStatus(),
                notification.getCreatedAt()
        );
    }

    public static OrganisationResponseDto toOrganisationResponse(OrganisationEntity organisation) {
        return new OrganisationResponseDto(
                organisation.getId(),
                organisation.getOrgName(),
                organisation.getIndustry(),
                organisation.getStatus(),
                organisation.getApprovalStatus(),
                organisation.getCreatedAt()
        );
    }

    public static OrgUserResponseDto toOrgUserResponse(UserOrgEntity orgUser) {
        UserEntity user = orgUser.getUser();
        OrganisationEntity org = orgUser.getOrganization();

        return new OrgUserResponseDto(
                orgUser.getId(),
                user.getId(),
                user.getFirstname(),
                user.getLastname(),
                user.getEmail(),
                user.getPhoneNo(),
                user.getUserType(),
                user.getStatus(),
                org.getId(),
                org.getOrgName(),
                orgUser.getOrgRole(),
                orgUser.getApprovalStatus()
        );
    }

    public static TransactionResponseDto toTransactionResponse(TransactionEntity transaction) {
        Long fromAccountId = transaction.getFromAccount() == null ? null : transaction.getFromAccount().getAccountId();
        Long toAccountId = transaction.getToAccount() == null ? null : transaction.getToAccount().getAccountId();

        TransactionResponseDto dto = new TransactionResponseDto();
        dto.setTxnId(transaction.getTxnId());
        dto.setFromAccountId(fromAccountId);
        dto.setToAccountId(toAccountId);
        dto.setAmount(transaction.getAmount());
        dto.setTxnType(transaction.getTxnType());
        dto.setStatus(transaction.getStatus());
        dto.setTransactionReference(transaction.getTransactionReference());
        dto.setNarration(transaction.getNarration());
        dto.setCategory(transaction.getCategory());
        dto.setMakerCheckerStatus(transaction.getMakerCheckerStatus());
        dto.setFlagged(transaction.isFlagged());
        dto.setFlagReason(transaction.getFlagReason());
        dto.setCompletedAt(transaction.getCompletedAt());
        dto.setCreatedAt(transaction.getCreatedAt());
        return dto;
    }
}
