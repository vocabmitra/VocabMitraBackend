package com.PixBrew.vocabMitra.service;

import com.PixBrew.vocabMitra.dto.PaymentVerificationResponseDto;
import com.PixBrew.vocabMitra.dto.SubscriptionPaymentVerificationDto;
import com.PixBrew.vocabMitra.dto.SubscriptionRequestDto;
import com.PixBrew.vocabMitra.dto.SubscriptionResponseDto;
import org.springframework.security.core.Authentication;

public interface SubscriptionOrderService {

    SubscriptionResponseDto createSubscriptionOrderByMoney(Authentication auth, SubscriptionRequestDto request) throws Exception;
    PaymentVerificationResponseDto verifyAndActivateSubscription(Authentication auth, SubscriptionPaymentVerificationDto paymentVerificationDto);
}
