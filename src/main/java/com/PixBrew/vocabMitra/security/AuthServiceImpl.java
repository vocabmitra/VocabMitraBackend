package com.PixBrew.vocabMitra.security;

import com.PixBrew.vocabMitra.dto.*;
import com.PixBrew.vocabMitra.entity.PasswordResetToken;
import com.PixBrew.vocabMitra.entity.Users;
import com.PixBrew.vocabMitra.exception.DuplicateRecordException;
import com.PixBrew.vocabMitra.exception.InvalidTokenException;
import com.PixBrew.vocabMitra.exception.RecordNotFoundException;
import com.PixBrew.vocabMitra.exception.UserDoesNotExistException;
import com.PixBrew.vocabMitra.repository.PasswordResetTokenRepo;
import com.PixBrew.vocabMitra.repository.UsersRepository;
import com.PixBrew.vocabMitra.service.AuthService;
import com.PixBrew.vocabMitra.type.RoleType;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    @Value("${dev.forgot.password.frontend.url}")
    private String resetPageUrl;

    private final ModelMapper modelMapper;
    private final UsersRepository usersRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthUtil authUtil;
    private final AuthenticationManager authenticationManager;
    private final JavaMailSender mailSender;
    private final PasswordResetTokenRepo tokenRepo;

    @Override
    @Transactional
    public SignupResponseDto userSignUp(SignupRequestDto requestDto) {
        String username = requestDto.getUsername();
        String email = requestDto.getEmail();

       if(usersRepository.existsByUsername(username)){
            throw new DuplicateRecordException("user already present with username: " + username);
        }
       if(usersRepository.existsByEmail(email)){
            throw new DuplicateRecordException("user already present with email: " + email);
        }
        //check if this new user was referred by other existing user or not
        if(requestDto.getReferralCode() != null &&
                !requestDto.getReferralCode().trim().isEmpty()){
            String usedReferralCode = requestDto.getReferralCode().trim().toUpperCase();
            Users referredBy = usersRepository.findByMyReferralCode(usedReferralCode)
                    .orElseThrow(() -> new RecordNotFoundException("Invalid Referral Code. pls try with authentic " +
                            "Referral code or proceed with a simple sign up keeping the referral code section blank"));
            int referralPointBeforeThis = referredBy.getReferralPoint();
            referredBy.setReferralPoint(referralPointBeforeThis + 10);
            usersRepository.save(referredBy);
        }
        String myReferralCode = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        Users user = Users.builder()
                .firstName(requestDto.getFirstName())
                .lastName(requestDto.getLastName())
                .username(requestDto.getUsername())
                .password(passwordEncoder.encode(requestDto.getPassword()))
                .email(requestDto.getEmail())
                .myReferralCode(myReferralCode)
                .role(RoleType.USER)
                .build();
        Users savedUser = usersRepository.save(user);
        return modelMapper.map(savedUser, SignupResponseDto.class);
    }

    @Override
    public LoginResponseDto userLogin(LoginRequestDto loginRequestDto) {
        // 1. Feed username and password to AuthenticationManager
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequestDto.getUsername(), loginRequestDto.getPassword())
        );
        if(!authentication.isAuthenticated()){
            throw new BadCredentialsException("Username or Password incorrect!!");
        }

        // 2. Extract the successfully validated user
        Users users = (Users) authentication.getPrincipal();

        // 3. --- LAZY ROLE DOWNGRADE CHECK ---
        if (users.getRole() == RoleType.SUBSCRIBED_USER && users.getSubscriptionEndDate() != null) {
            if (Instant.now().isAfter(users.getSubscriptionEndDate())) {
                // Subscription has expired! Strip the premium role and reset dates
                users.setRole(RoleType.USER);
                users.setSubscriptionStartDate(null);
                users.setSubscriptionEndDate(null);

                // Save the downgraded user back to the database instantly
                usersRepository.save(users);
            }
        }

        // 4. Create the JWT token
        // If the user was downgraded in step 3, authUtil will securely lock in the new "ROLE_USER" clearance!
        String jwtAccessToken = authUtil.createAccessToken(users);

        return new LoginResponseDto(
                jwtAccessToken,
                users.getId(),
                users.getFirstName(),
                users.getLastName(),
                users.getUsername(),
                users.getEmail(),
                users.getRole() // Returns the downgraded role to the frontend React app
        );
    }
    @Transactional
    public void sendPasswordResetLink(ForgotPasswordRequestDto requestDto) {
        String email = requestDto.getEmail().trim();

        Users user = usersRepository.findByEmail(email)
                .orElseThrow(() -> new UserDoesNotExistException("User not found"));

        // Enforce one active token per user, and flush expired rows before inserting a new one
        tokenRepo.findByUser(user).ifPresent(existingToken -> {
            if (existingToken.getExpiryDate().isAfter(LocalDateTime.now())) {
                throw new IllegalArgumentException(
                        "A reset link was already sent. Please check your inbox or try again after 15 minutes.");
            }
            tokenRepo.delete(existingToken);
            tokenRepo.flush();
        });

        String token = UUID.randomUUID().toString();
        PasswordResetToken passwordResetToken = PasswordResetToken.builder()
                .token(token)
                .user(user)
                .build();
        passwordResetToken.setExpiryDateTo15Minutes();
        tokenRepo.save(passwordResetToken);

        String resetUrl = resetPageUrl.contains("?token=")
                ? resetPageUrl + token
                : resetPageUrl + "?token=" + token;

        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setTo(user.getEmail());
        mailMessage.setSubject("Vocab Mitra - Password Reset");
        mailMessage.setText("Click the link below to reset your password (valid for 15 minutes):\n\n" + resetUrl);
        mailSender.send(mailMessage);
    }

    @Transactional(noRollbackFor = InvalidTokenException.class)
    public void verifyAndResetPassword(ResetPasswordRequestDto passwordRequestDto) {
        String token = passwordRequestDto.getToken().trim();
        PasswordResetToken resetToken = tokenRepo.findByToken(token)
                .orElseThrow(() -> new InvalidTokenException("Invalid Token"));

        if (resetToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            // Commits deletion even though InvalidTokenException is thrown below
            tokenRepo.delete(resetToken);
            throw new InvalidTokenException("Token has expired");
        }

        Users user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(passwordRequestDto.getNewPassword()));
        usersRepository.save(user);

        tokenRepo.delete(resetToken);
    }

    @Scheduled(fixedRate = 900_000) // runs every 15 minutes
    public void purgeExpiredResetTokens() {
        tokenRepo.deleteAllExpiredSince(LocalDateTime.now());
    }
}
