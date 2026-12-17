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
import org.springframework.security.authentication.AuthenticationManager;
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

    @Value("${forgot.password.frontend.url}")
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


//    the password reset logic

    public void sendPasswordResetLink(ForgotPasswordRequestDto requestDto) {
        String email = requestDto.getEmail();
        // 1. Find the user
        Users user = usersRepository.findByEmail(email)
                .orElseThrow(() -> new UserDoesNotExistException("User not found"));
        //2 . Generate the secure token and set expiry to 15 mins
        String token = UUID.randomUUID().toString();
        PasswordResetToken passwordResetToken = PasswordResetToken.builder()
                .token(token)
                .user(user)
                .expiryDate(LocalDateTime.now().plusMinutes(15))
                .build();
        PasswordResetToken SavedPasswordResetToken = tokenRepo.save(passwordResetToken);
        //3 Build the mail lonk pointing to The frontend's Password Reset Form
        String resetUrl = resetPageUrl + token;//add to env file
        //4 Send the email
        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setTo(user.getEmail());
        mailMessage.setSubject("BrewBuy - Password Reset");
        mailMessage.setText("Click here to reset your password: " + resetUrl);
        mailSender.send(mailMessage);
    }
    // --- PART 2: VERIFY TOKEN & SAVE NEW PASSWORD ---
    public void verifyAndResetPassword(ResetPasswordRequestDto passwordRequestDto) {
        //1 find verify that the token exists in db or not
        String token = passwordRequestDto.getToken();
        PasswordResetToken resetToken = tokenRepo.findByToken(token)
                .orElseThrow(() -> new InvalidTokenException("Invalid Token"));
        //2 check if token is valid or has expired
        if(resetToken.getExpiryDate().isBefore(LocalDateTime.now())){
            tokenRepo.delete(resetToken);//clear the dead token
            throw new InvalidTokenException("Token has expired");
        }
        //3 update the password for user
        Users user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(passwordRequestDto.getNewPassword()));
        usersRepository.save(user);
        //4 delete the token now so it cannot be reused
        tokenRepo.delete(resetToken);
    }
}
