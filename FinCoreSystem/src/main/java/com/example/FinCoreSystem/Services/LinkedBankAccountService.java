package com.example.FinCoreSystem.Services;

import com.example.FinCoreSystem.Entity.LinkedBankAccountEntity;
import java.util.List;
import java.util.Map;

public interface LinkedBankAccountService {
    LinkedBankAccountEntity linkAccount(Long userId, LinkedBankAccountEntity entity);
    List<LinkedBankAccountEntity> getUserAccounts(Long userId);
    LinkedBankAccountEntity getPrimaryAccount(Long userId);
    LinkedBankAccountEntity verifyAccount(Long id);
    void deleteAccount(Long id);
    
    // Validate IFSC using Razorpay External API
    Map<String, Object> validateIfsc(String ifscCode);
    
    // UPI validation placeholder
    Map<String, Object> validateUpi(String upiId);
}
