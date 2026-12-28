package com.PixBrew.vocabMitra.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.Instant;

@Data
public class SubscriptionPlanAdminRequestDto {
    @NotBlank(message = "Plan name cannot be blank.")
    private String planName;
    @NotNull(message = "Plan Duration cannot be Null.")
    @Max(value = 6, message = "Plan duration cannot be more than 6 Months.")
    private int durationInMonths;
    @NotNull(message = "Subscription Plan Price cannot be Null.")
    @Min(value = 98, message = "Subscription Plan Price cannot be less than 98(INR).")
    private double planPrice;
    @Min(value = 49, message = "Minimum point value must be greater than 49")
    private int referralPointsRequired;
}
