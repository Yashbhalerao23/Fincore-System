package com.example.FinCoreSystem.Controller;

import com.example.FinCoreSystem.Dto.Request.BeneficiaryRequestDto;
import com.example.FinCoreSystem.Dto.Response.BeneficiaryResponseDto;
import com.example.FinCoreSystem.Services.BeneficiaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/beneficiaries")
@RequiredArgsConstructor
public class BeneficiaryController {

    private final BeneficiaryService beneficiaryService;

    @PostMapping
    public BeneficiaryResponseDto add(@RequestBody BeneficiaryRequestDto dto) {
        return beneficiaryService.addBeneficiary(dto);
    }

    @GetMapping("/user/{userId}")
    public List<BeneficiaryResponseDto> getByUser(@PathVariable Long userId) {
        return beneficiaryService.getByUser(userId);
    }

    @GetMapping("/user/{userId}/verified")
    public List<BeneficiaryResponseDto> getVerified(@PathVariable Long userId) {
        return beneficiaryService.getVerifiedByUser(userId);
    }

    @PutMapping("/{id}/verify")
    public BeneficiaryResponseDto verify(@PathVariable Long id) {
        return beneficiaryService.verifyBeneficiary(id);
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        beneficiaryService.deleteBeneficiary(id);
        return "Beneficiary deleted";
    }
}
