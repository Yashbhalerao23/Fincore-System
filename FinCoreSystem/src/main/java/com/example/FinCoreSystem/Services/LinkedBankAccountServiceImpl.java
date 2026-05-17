package com.example.FinCoreSystem.Services;

import com.example.FinCoreSystem.Entity.LinkedBankAccountEntity;
import com.example.FinCoreSystem.Entity.UserEntity;
import com.example.FinCoreSystem.Enum.ExternalProvider;
import com.example.FinCoreSystem.Enum.KycStatus;
import com.example.FinCoreSystem.Repository.LinkedBankAccountRepository;
import com.example.FinCoreSystem.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Service
@RequiredArgsConstructor
public class LinkedBankAccountServiceImpl implements LinkedBankAccountService {

    private final LinkedBankAccountRepository linkedBankAccountRepository;
    private final UserRepository userRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public LinkedBankAccountEntity linkAccount(Long userId, LinkedBankAccountEntity entity) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Validate IFSC before saving
        Map<String, Object> ifscData = validateIfsc(entity.getIfscCode());
        if (ifscData == null || ifscData.containsKey("error")) {
            throw new RuntimeException("Invalid IFSC Code. Please check and try again.");
        }

        entity.setUser(user);
        entity.setVerificationStatus(KycStatus.APPROVED); 
        entity.setProvider(ExternalProvider.RAZORPAY);
        return linkedBankAccountRepository.save(entity);
    }

    @Override
    public List<LinkedBankAccountEntity> getUserAccounts(Long userId) {
        return linkedBankAccountRepository.findByUser_Id(userId);
    }

    @Override
    public LinkedBankAccountEntity getPrimaryAccount(Long userId) {
        return linkedBankAccountRepository.findByUser_Id(userId).stream()
                .filter(LinkedBankAccountEntity::isPrimary)
                .findFirst()
                .orElse(null);
    }

    @Override
    public LinkedBankAccountEntity verifyAccount(Long id) {
        LinkedBankAccountEntity account = linkedBankAccountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Linked account not found"));
        account.setVerificationStatus(KycStatus.APPROVED);
        return linkedBankAccountRepository.save(account);
    }

    @Override
    public void deleteAccount(Long id) {
        linkedBankAccountRepository.deleteById(id);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, Object> validateIfsc(String ifscCode) {
        String url = "https://ifsc.razorpay.com/" + ifscCode;
        try {
            return restTemplate.getForObject(url, Map.class);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "IFSC not found or invalid");
            return error;
        }
    }

    @Override
    public Map<String, Object> validateUpi(String upiId) {
        // Placeholder for UPI validation
        Map<String, Object> response = new HashMap<>();
        response.put("upiId", upiId);
        response.put("valid", true);
        return response;
    }
}
