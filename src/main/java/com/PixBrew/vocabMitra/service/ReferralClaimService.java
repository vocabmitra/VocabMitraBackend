package com.PixBrew.vocabMitra.service;

import com.PixBrew.vocabMitra.dto.PaymentVerificationResponseDto;
import com.PixBrew.vocabMitra.dto.SubscriptionRequestDto;
import org.springframework.security.core.Authentication;

public interface ReferralClaimService {
    PaymentVerificationResponseDto claimSubscriptionUsingPoints(Authentication authentication, SubscriptionRequestDto requestDto);
}
