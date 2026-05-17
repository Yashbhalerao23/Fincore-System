package com.example.FinCoreSystem.Services;

import com.example.FinCoreSystem.Dto.Request.BeneficiaryRequestDto;
import com.example.FinCoreSystem.Dto.Response.BeneficiaryResponseDto;
import com.example.FinCoreSystem.Entity.BeneficiaryEntity;
import com.example.FinCoreSystem.Entity.UserEntity;
import com.example.FinCoreSystem.Enum.BeneficiaryStatus;
import com.example.FinCoreSystem.Repository.BeneficiaryRepository;
import com.example.FinCoreSystem.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BeneficiaryService {

    private final BeneficiaryRepository beneficiaryRepository;
    private final UserRepository userRepository;

    public BeneficiaryResponseDto addBeneficiary(BeneficiaryRequestDto dto) {
        UserEntity user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Prevent duplicate beneficiary
        if (!dto.isUpiTransfer()) {
            beneficiaryRepository.findByUser_IdAndAccountNumberAndIfscCode(
                    dto.getUserId(), dto.getAccountNumber(), dto.getIfscCode())
                    .ifPresent(b -> { throw new RuntimeException("Beneficiary already exists"); });
        } else {
            if (beneficiaryRepository.existsByUser_IdAndUpiId(dto.getUserId(), dto.getUpiId())) {
                throw new RuntimeException("UPI beneficiary already exists");
            }
        }

        BeneficiaryEntity entity = new BeneficiaryEntity();
        entity.setUser(user);
        entity.setAccountHolderName(dto.getAccountHolderName());
        entity.setAccountNumber(dto.getAccountNumber());
        entity.setIfscCode(dto.getIfscCode() != null ? dto.getIfscCode().toUpperCase() : null);
        entity.setBankName(dto.getBankName());
        entity.setUpiId(dto.getUpiId());
        entity.setNickname(dto.getNickname());
        entity.setUpiTransfer(dto.isUpiTransfer());
        entity.setStatus(BeneficiaryStatus.PENDING_VERIFICATION);

        return toDto(beneficiaryRepository.save(entity));
    }

    // Simulate verification (in real flow: penny drop or UPI VPA lookup)
    public BeneficiaryResponseDto verifyBeneficiary(Long id) {
        BeneficiaryEntity entity = getById(id);
        entity.setStatus(BeneficiaryStatus.VERIFIED);
        return toDto(beneficiaryRepository.save(entity));
    }

    public List<BeneficiaryResponseDto> getByUser(Long userId) {
        return beneficiaryRepository.findByUser_Id(userId)
                .stream().map(this::toDto).toList();
    }

    public List<BeneficiaryResponseDto> getVerifiedByUser(Long userId) {
        return beneficiaryRepository.findByUser_IdAndStatus(userId, BeneficiaryStatus.VERIFIED)
                .stream().map(this::toDto).toList();
    }

    public void deleteBeneficiary(Long id) {
        beneficiaryRepository.deleteById(id);
    }

    private BeneficiaryEntity getById(Long id) {
        return beneficiaryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Beneficiary not found"));
    }

    private BeneficiaryResponseDto toDto(BeneficiaryEntity e) {
        BeneficiaryResponseDto dto = new BeneficiaryResponseDto();
        dto.setId(e.getId());
        dto.setUserId(e.getUser().getId());
        dto.setAccountHolderName(e.getAccountHolderName());
        dto.setAccountNumber(e.getAccountNumber());
        dto.setIfscCode(e.getIfscCode());
        dto.setBankName(e.getBankName());
        dto.setUpiId(e.getUpiId());
        dto.setNickname(e.getNickname());
        dto.setStatus(e.getStatus());
        dto.setUpiTransfer(e.isUpiTransfer());
        dto.setCreatedAt(e.getCreatedAt());
        return dto;
    }
}
