package com.PixBrew.vocabMitra.service;

import com.PixBrew.vocabMitra.dto.*;
import org.jspecify.annotations.Nullable;

public interface AuthService {
     SignupResponseDto userSignUp(SignupRequestDto requestDto);

     LoginResponseDto userLogin(LoginRequestDto loginRequestDto);

    void sendPasswordResetLink(ForgotPasswordRequestDto requestDto);

    void verifyAndResetPassword(ResetPasswordRequestDto passwordRequestDto);
}
