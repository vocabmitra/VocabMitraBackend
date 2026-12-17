package com.PixBrew.vocabMitra.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SubscriptionPlanUserResponseDto {
    private long subscriptionPlanId;
    private String planName;
    private int durationInMonths;
    private double planPrice;
    private int referralPointsRequired;
}
