package com.PixBrew.vocabMitra.service.impl;

import com.PixBrew.vocabMitra.dto.SubscriptionPlanAdminRequestDto;
import com.PixBrew.vocabMitra.dto.SubscriptionPlanAdminResponseDto;
import com.PixBrew.vocabMitra.dto.SubscriptionPlanUserResponseDto;
import com.PixBrew.vocabMitra.entity.SubscriptionPlans;
import com.PixBrew.vocabMitra.entity.Users;
import com.PixBrew.vocabMitra.repository.SubscriptionPlanRepo;
import com.PixBrew.vocabMitra.repository.UsersRepository;
import com.PixBrew.vocabMitra.service.SubscriptionPlansService;
import com.PixBrew.vocabMitra.service.UsersService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class SubscriptionPlansServiceImpl implements SubscriptionPlansService {
    
    private final SubscriptionPlanRepo subscriptionPlanRepo;
    private final ModelMapper modelMapper;
    private final UsersService usersService;
    private final UsersRepository usersRepository;

    @Override
    @Transactional(readOnly = true)
    public List<SubscriptionPlanAdminResponseDto> getAllSubscriptionPlans() {
        List<SubscriptionPlans> plans = subscriptionPlanRepo.findAll();

        Set<Long> adminIds = plans.stream()
                .flatMap(p -> Stream.of(p.getCreatedByAdmin(), p.getUpdatedByAdmin()))
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // one query for all admins
        Map<Long, String> adminNames = usersRepository.findAllById(adminIds).stream()
                .collect(Collectors.toMap(Users::getId, Users::getUsername));

        return plans.stream()
                .map(plan -> SubscriptionPlanAdminResponseDto.builder()
                        .subscriptionPlanId(plan.getSubscriptionPlanId())
                        .planName(plan.getPlanName())
                        .planPrice(plan.getPlanPrice())
                        .durationInMonths(plan.getDurationInMonths())
                        .orderCount(plan.getOrderCount())
                        .referralPointsRequired(plan.getReferralPointsRequired())
                        .createdAt(plan.getCreatedAt())
                        .updatedAt(plan.getUpdatedAt())
                        .createdByAdmin(adminNames.get(plan.getCreatedByAdmin()))
                        .updatedByAdmin(adminNames.get(plan.getUpdatedByAdmin()))
                        .build())
                .toList();
    }

    @Override
    @Transactional
    public SubscriptionPlanAdminResponseDto createSubscriptionPlan(
            Authentication auth, SubscriptionPlanAdminRequestDto requestDto) {

        Users adminUser = usersService.findUserByUsername(auth.getName());
        long loggedInAdminId = adminUser.getId();

        SubscriptionPlans newSubscriptionPlan = SubscriptionPlans.builder()
                .planName(requestDto.getPlanName().trim())
                .planPrice(requestDto.getPlanPrice())
                .durationInMonths(requestDto.getDurationInMonths())
                .createdByAdmin(loggedInAdminId)
                .referralPointsRequired(requestDto.getReferralPointsRequired())
                .updatedByAdmin(loggedInAdminId) // avoids saving 0L on NOT NULL column
                .orderCount(0L)
                .build();

        SubscriptionPlans savedPlan = subscriptionPlanRepo.saveAndFlush(newSubscriptionPlan);

        return SubscriptionPlanAdminResponseDto.builder()
                .subscriptionPlanId(savedPlan.getSubscriptionPlanId())
                .planName(savedPlan.getPlanName())
                .planPrice(savedPlan.getPlanPrice())
                .durationInMonths(savedPlan.getDurationInMonths())
                .orderCount(savedPlan.getOrderCount())
                .createdAt(savedPlan.getCreatedAt())
                .updatedAt(savedPlan.getUpdatedAt())
                .createdByAdmin(adminUser.getUsername())
                .updatedByAdmin(adminUser.getUsername())
                .referralPointsRequired(savedPlan.getReferralPointsRequired())
                .build();
    }

    @Override
    @Transactional
    public SubscriptionPlanAdminResponseDto updateExistingSubscriptionPlan(
            Authentication auth, long subscriptionPlanId, Map<String, Object> updates) {

        SubscriptionPlans thePlan = subscriptionPlanRepo.findById(subscriptionPlanId)
                .orElseThrow(() -> new IllegalArgumentException("Plan does not exist with id: " + subscriptionPlanId));

        Users adminUser = usersService.findUserByUsername(auth.getName());

        updates.forEach((field, value) -> {
            if (value == null) {
                return;
            }
            switch (field) {
                case "planName" -> thePlan.setPlanName(value.toString().trim());
                case "planPrice" -> {
                    double price = ((Number) value).doubleValue(); // handles Integer or Double from JSON
                    if (price < 100) {
                        throw new IllegalArgumentException("Plan price must be at least ₹100");
                    }
                    thePlan.setPlanPrice(price);
                }
                case "durationInMonths" -> {
                    int months = ((Number) value).intValue();
                    if (months < 1 || months > 6) {
                        throw new IllegalArgumentException("Duration must be between 1 and 6 months");
                    }
                    thePlan.setDurationInMonths(months);
                }
                case "referralPointsRequired" -> {
                    int referralPointsRequired = ((Number) value).intValue();
                    if(referralPointsRequired < 48){
                        throw new IllegalArgumentException(("Referral point required must be greater than 48"));
                    }
                    thePlan.setReferralPointsRequired(referralPointsRequired);
                }
                default -> throw new IllegalArgumentException("Invalid field for update: " + field);
            }
        });

        thePlan.setUpdatedByAdmin(adminUser.getId());

        // saveAndFlush triggers Hibernate @UpdateTimestamp immediately so the response has the fresh updatedAt
        SubscriptionPlans savedPlan = subscriptionPlanRepo.saveAndFlush(thePlan);

        String createdByUsername = savedPlan.getCreatedByAdmin() > 0
                ? usersRepository.findById(savedPlan.getCreatedByAdmin())
                .map(Users::getUsername)
                .orElse(null)
                : null;

        return SubscriptionPlanAdminResponseDto.builder()
                .subscriptionPlanId(savedPlan.getSubscriptionPlanId())
                .planName(savedPlan.getPlanName())
                .planPrice(savedPlan.getPlanPrice())
                .durationInMonths(savedPlan.getDurationInMonths())
                .orderCount(savedPlan.getOrderCount())
                .createdAt(savedPlan.getCreatedAt())
                .updatedAt(savedPlan.getUpdatedAt())
                .createdByAdmin(createdByUsername)
                .referralPointsRequired(savedPlan.getReferralPointsRequired())
                .updatedByAdmin(adminUser.getUsername())
                .build();
    }

    @Override
    public void deleteSubscriptionPLan(long subscriptionPlanId) {
        subscriptionPlanRepo.deleteById(subscriptionPlanId);
    }

    /**
     * @return
     */
    @Override
    public List<SubscriptionPlanUserResponseDto> getAllSubscriptionPlansPublic(int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size);
        return subscriptionPlanRepo.findAll(pageRequest).getContent()
                .stream()
                .map(subscriptionPlans -> SubscriptionPlanUserResponseDto.builder()
                        .subscriptionPlanId(subscriptionPlans.getSubscriptionPlanId())
                        .planPrice(subscriptionPlans.getPlanPrice())
                        .planName(subscriptionPlans.getPlanName())
                        .referralPointsRequired(subscriptionPlans.getReferralPointsRequired())
                        .durationInMonths(subscriptionPlans.getDurationInMonths())
                        .build())
                .toList();
    }
}
