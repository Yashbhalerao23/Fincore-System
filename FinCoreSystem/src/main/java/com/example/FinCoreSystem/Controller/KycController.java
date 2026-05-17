package com.example.FinCoreSystem.Controller;

import com.example.FinCoreSystem.Dto.Request.KycSubmitRequestDto;
import com.example.FinCoreSystem.Dto.Response.KycResponseDto;
import com.example.FinCoreSystem.Enum.KycStatus;
import com.example.FinCoreSystem.Services.KycService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/kyc")
@RequiredArgsConstructor
public class KycController {

    private final KycService kycService;

    @PostMapping("/submit")
    public ResponseEntity<KycResponseDto> submit(@RequestBody KycSubmitRequestDto dto) {
        return ResponseEntity.ok(kycService.submitKyc(dto));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<KycResponseDto> getByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(kycService.getKycByUserId(userId));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<KycResponseDto>> getByStatus(@PathVariable KycStatus status) {
        return ResponseEntity.ok(kycService.getKycByStatus(status));
    }

    @PutMapping("/approve/{kycId}")
    public ResponseEntity<KycResponseDto> approve(@PathVariable Long kycId) {
        return ResponseEntity.ok(kycService.approveKyc(kycId));
    }

    @PutMapping("/reject/{kycId}")
    public ResponseEntity<KycResponseDto> reject(@PathVariable Long kycId, @RequestParam String reason) {
        return ResponseEntity.ok(kycService.rejectKyc(kycId, reason));
    }
}
