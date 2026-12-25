package com.PixBrew.vocabMitra.controller;

import com.PixBrew.vocabMitra.dto.*;
import com.PixBrew.vocabMitra.service.AuthService;
import com.PixBrew.vocabMitra.service.UsersService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/signUp")
    public ResponseEntity<SignupResponseDto> signUp(@Valid @RequestBody SignupRequestDto requestDto) {
            return ResponseEntity.status((HttpStatus.CREATED)).body(authService.userSignUp(requestDto));
    }
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@Valid @RequestBody LoginRequestDto loginRequestDto) {
            return ResponseEntity.status(HttpStatus.CREATED).body(authService.userLogin(loginRequestDto));
    }
    @PostMapping("/forgot-Password")
    public ResponseEntity<String> sendResetLinkToEmail(@Valid @RequestBody ForgotPasswordRequestDto requestDto){
        authService.sendPasswordResetLink(requestDto);
        return ResponseEntity.ok("If an account exists, a reset link was sent.");
    }
    @PostMapping("/reset-Password")
    public ResponseEntity<String> resetPassword(@Valid @RequestBody ResetPasswordRequestDto passwordRequestDto) {
            authService.verifyAndResetPassword(passwordRequestDto);
            return ResponseEntity.ok("Password Changed Successfully");
    }
}
