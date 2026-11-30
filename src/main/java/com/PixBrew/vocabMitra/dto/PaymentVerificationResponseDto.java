package com.PixBrew.vocabMitra.dto;

import com.PixBrew.vocabMitra.type.RoleType;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class PaymentVerificationResponseDto {
    private boolean verified;
    private String message;
    private String jwt;
    private RoleType role;
    private Instant subscriptionEndDate;
}
