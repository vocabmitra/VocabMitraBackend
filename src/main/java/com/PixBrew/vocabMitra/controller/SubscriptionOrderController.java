package com.PixBrew.vocabMitra.controller;

import com.PixBrew.vocabMitra.dto.*;
import com.PixBrew.vocabMitra.service.SubscriptionOrderService;
import com.PixBrew.vocabMitra.service.SubscriptionPlansService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/subscription")
@RequiredArgsConstructor
public class SubscriptionOrderController {

    private final SubscriptionOrderService subscriptionOrderService;
    private final SubscriptionPlansService subscriptionPlansService;

    //    Frontend asks for an Order ID to start the Razorpay popup
    @PostMapping("/private/create-order")
    public ResponseEntity<SubscriptionResponseDto> createSubscriptionOrder(Authentication auth,
                                                                           @RequestBody SubscriptionRequestDto requestDto) {
        try{
//            System.out.println(requestDto.getDurationMonths());
            SubscriptionResponseDto response = subscriptionOrderService.createSubscriptionOrder(auth, requestDto);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(response);
        } catch (Exception e) {
            throw new RuntimeException("Error creating Razorpay order: " + e.getMessage());
        }
    }
//    Frontend sends the success details back for cryptographic verification
    @PostMapping("/private/verify-payment")
    public ResponseEntity<PaymentVerificationResponseDto> verifyPaymentForSubscriptionOrder(Authentication authentication,
                                                                                            @RequestBody SubscriptionPaymentVerificationDto verificationDto) {
        try {
            PaymentVerificationResponseDto response = subscriptionOrderService.verifyAndActivateSubscription(authentication, verificationDto);
            if(!response.isVerified()){
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(response);
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            throw new RuntimeException("Error verifying razorpay Payment: " + e.getMessage());
        }
    }
//    Method to publically view subscription plans
    @GetMapping("/public")
    public ResponseEntity<List<SubscriptionPlanUserResponseDto>> subscriptionPlanList(@RequestParam(defaultValue = "0") int page,
                                                                                      @RequestParam(defaultValue = "10") int size){
        return ResponseEntity.ok(subscriptionPlansService.getAllSubscriptionPlansPublic(page, size));
    }
}
