package com.example.FinCoreSystem.Controller;

import com.example.FinCoreSystem.Dto.Response.BillPaymentResponseDto;
import com.example.FinCoreSystem.Entity.BillerEntity;
import com.example.FinCoreSystem.Enum.BillCategory;
import com.example.FinCoreSystem.Services.BillPaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bill-payments")
@RequiredArgsConstructor
public class BillPaymentController {

    private final BillPaymentService billPaymentService;

    // Get all billers
    @GetMapping("/billers")
    public List<BillerEntity> getAllBillers() {
        return billPaymentService.getAllBillers();
    }

    // Get billers by category
    @GetMapping("/billers/category/{category}")
    public List<BillerEntity> getBillersByCategory(@PathVariable BillCategory category) {
        return billPaymentService.getBillersByCategory(category);
    }

    // Fetch bill details via Setu BBPS (before payment)
    // After this, frontend opens Razorpay Checkout
    // Then calls POST /razorpay/bill/pay after success
    @GetMapping("/fetch")
    public BillPaymentResponseDto fetchBill(@RequestParam Long billerId,
                                            @RequestParam String consumerNumber) {
        return billPaymentService.fetchBill(billerId, consumerNumber);
    }

    // Get payment history for user
    @GetMapping("/user/{userId}")
    public List<BillPaymentResponseDto> getByUser(@PathVariable Long userId) {
        return billPaymentService.getByUser(userId);
    }

    // Get single payment receipt
    @GetMapping("/{id}")
    public BillPaymentResponseDto getById(@PathVariable Long id) {
        return billPaymentService.getById(id);
    }
}
