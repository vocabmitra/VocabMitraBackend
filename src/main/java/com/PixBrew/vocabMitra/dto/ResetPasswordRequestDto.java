package com.PixBrew.vocabMitra.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ResetPasswordRequestDto {
    @NotBlank(message = "Reset token cannot be blank.")
    private String token;

    @NotBlank(message = "New password cannot be blank.")
    @Size(min = 8, max = 50, message = "Password must be between 8 and 50 characters.")
    private String newPassword;
}
