package com.PixBrew.vocabMitra.service.impl;

import com.PixBrew.vocabMitra.dto.PaymentVerificationResponseDto;
import com.PixBrew.vocabMitra.dto.SubscriptionRequestDto;
import com.PixBrew.vocabMitra.entity.SubscriptionOrder;
import com.PixBrew.vocabMitra.entity.SubscriptionPlans;
import com.PixBrew.vocabMitra.entity.Users;
import com.PixBrew.vocabMitra.exception.RecordNotFoundException;
import com.PixBrew.vocabMitra.exception.UserDoesNotExistException;
import com.PixBrew.vocabMitra.repository.SubscriptionOrderRepo;
import com.PixBrew.vocabMitra.repository.SubscriptionPlanRepo;
import com.PixBrew.vocabMitra.repository.UsersRepository;
import com.PixBrew.vocabMitra.security.AuthUtil;
import com.PixBrew.vocabMitra.service.ReferralClaimService;
import com.PixBrew.vocabMitra.type.OrderPaymentStatus;
import com.PixBrew.vocabMitra.type.PaidByType;
import com.PixBrew.vocabMitra.type.RoleType;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReferralClaimServiceImpl implements ReferralClaimService {

    private final UsersRepository usersRepository;
    private final SubscriptionPlanRepo subscriptionPlanRepo;
    private final SubscriptionOrderRepo subscriptionOrderRepo;
    private final AuthUtil authUtil;
    /**
     * @param authentication
     * @param requestDto
     * @return
     */
    @Override
    @Transactional
    public PaymentVerificationResponseDto claimSubscriptionUsingPoints(Authentication authentication, SubscriptionRequestDto requestDto) {
//       Finding the user
        String username = authentication.getName();
       Users currentUser = usersRepository.findByUsername(username)
               .orElseThrow(() -> new UserDoesNotExistException("User not found with username: " + username));
//       Finding the subscriptionPlan
        SubscriptionPlans selectedPlan = subscriptionPlanRepo.findById(requestDto.getSubscriptionPlanId())
                .orElseThrow(() -> new RecordNotFoundException("Plan not found with id: " + requestDto.getSubscriptionPlanId()));
        int referralPointRequired = selectedPlan.getReferralPointsRequired();
//        checking if user has required referral points or not
      if(referralPointRequired <= 0){
          return PaymentVerificationResponseDto.builder()
                  .verified(false)
                  .message("This plan is not eligible for referral point redemption.")
                  .build();
        }
      int updatedRows = usersRepository.deductReferralPointsIfSufficient(
              currentUser.getId(), referralPointRequired);
        System.out.println(updatedRows);
        if (updatedRows == 0) {
            return PaymentVerificationResponseDto.builder()
                    .verified(false)
                    .message("You don't have sufficient Referral Points")
                    .build();
        }
//        now the happy flow: user has sufficient referral points
        //1) create a subscriptionOrder
        SubscriptionOrder subscriptionOrder = SubscriptionOrder.builder()
                .plan(selectedPlan)
                .user(currentUser)
                .paidByType(PaidByType.REFERRAL_POINT)
                .amountPaid(0)
                .durationMonths(selectedPlan.getDurationInMonths())
                .razorpayOrderId("byReferralPoint" + currentUser.getId() + UUID.randomUUID())
                .status(OrderPaymentStatus.SUCCESS)
                .razorpayPaymentId("byReferralPoint" + UUID.randomUUID())
                .plan(selectedPlan)
                .pointsUsed(referralPointRequired)
                .createdAt(Instant.now())
                .build();
        subscriptionOrderRepo.save(subscriptionOrder);
        //3} upgrade user role
        Users user = subscriptionOrder.getUser();
        Instant now = Instant.now();

        if (user.getSubscriptionEndDate() == null || user.getSubscriptionEndDate().isBefore(now)) {
            user.setSubscriptionStartDate(now);
            Instant newEndDate = now.atZone(ZoneOffset.UTC)
                    .plusMonths(subscriptionOrder.getDurationMonths())
                    .toInstant();
            user.setSubscriptionEndDate(newEndDate);
        } else {
            // Stack the new months on top of their existing remaining time
            Instant newEndDate = user.getSubscriptionEndDate()
                    .atZone(ZoneOffset.UTC)
                    .plusMonths(subscriptionOrder.getDurationMonths())
                    .toInstant();
            user.setSubscriptionEndDate(newEndDate);
        }
        user.setRole(RoleType.SUBSCRIBED_USER);
        user.setReferralPoint(user.getReferralPoint() - subscriptionOrder.getPointsUsed());
        Users updatedUser = usersRepository.save(user);

        String freshJwtToken = authUtil.createAccessToken(updatedUser);

        return PaymentVerificationResponseDto.builder()
                .verified(true)
                .message("Referral Point claim successful and subscription activated.")
                .jwt(freshJwtToken)
                .role(updatedUser.getRole())
                .subscriptionEndDate(updatedUser.getSubscriptionEndDate())
                .build();
    }
}
