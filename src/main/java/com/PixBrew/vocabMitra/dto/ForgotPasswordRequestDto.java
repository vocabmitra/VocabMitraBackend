package com.PixBrew.vocabMitra.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ForgotPasswordRequestDto {
    @NotBlank(message = "Email cannot be blank.")
    @Email(message = "Please enter a valid email.")
    private String email;
}
