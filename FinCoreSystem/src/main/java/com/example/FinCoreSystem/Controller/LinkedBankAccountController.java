package com.example.FinCoreSystem.Controller;

import com.example.FinCoreSystem.Entity.LinkedBankAccountEntity;
import com.example.FinCoreSystem.Services.LinkedBankAccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/linked-accounts")
@RequiredArgsConstructor
public class LinkedBankAccountController {

    private final LinkedBankAccountService linkedBankAccountService;

    // Fixed: Passing userId as @RequestParam and the entity in @RequestBody
    @PostMapping("/link")
    public ResponseEntity<LinkedBankAccountEntity> link(@RequestParam Long userId, @RequestBody LinkedBankAccountEntity entity) {
        return ResponseEntity.ok(linkedBankAccountService.linkAccount(userId, entity));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<LinkedBankAccountEntity>> getByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(linkedBankAccountService.getUserAccounts(userId));
    }

    @GetMapping("/user/{userId}/primary")
    public ResponseEntity<LinkedBankAccountEntity> getPrimary(@PathVariable Long userId) {
        return ResponseEntity.ok(linkedBankAccountService.getPrimaryAccount(userId));
    }

    @PutMapping("/{id}/verify")
    public ResponseEntity<LinkedBankAccountEntity> verify(@PathVariable Long id) {
        return ResponseEntity.ok(linkedBankAccountService.verifyAccount(id));
    }

    // Fixed: Return Type is now Map to avoid conversion error
    @GetMapping("/validate/ifsc")
    public ResponseEntity<Map<String, Object>> validateIfsc(@RequestParam String ifscCode) {
        return ResponseEntity.ok(linkedBankAccountService.validateIfsc(ifscCode));
    }

    @GetMapping("/validate/upi")
    public ResponseEntity<Map<String, Object>> validateUpi(@RequestParam String upiId) {
        return ResponseEntity.ok(linkedBankAccountService.validateUpi(upiId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        linkedBankAccountService.deleteAccount(id);
        return ResponseEntity.ok("Linked account removed");
    }
}
