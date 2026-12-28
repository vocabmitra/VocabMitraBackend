package com.PixBrew.vocabMitra.dto;

import com.PixBrew.vocabMitra.entity.Users;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class SubscriptionPlanAdminResponseDto {
    private long subscriptionPlanId;
    private String planName;
    private int durationInMonths;
    private double planPrice;
    private long orderCount;
    private Instant createdAt;
    private Instant updatedAt;
    private String updatedByAdmin;
    private String createdByAdmin;
    private int referralPointsRequired;
}
