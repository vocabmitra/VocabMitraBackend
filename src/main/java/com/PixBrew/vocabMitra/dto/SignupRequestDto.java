package com.PixBrew.vocabMitra.dto;

import jakarta.persistence.Column;
import jakarta.validation.constraints.*;
import lombok.*;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SignupRequestDto {

    @NotBlank(message = "First Name cannot be blank.")
    private String firstName;
    @NotBlank(message = "Last Name cannot be blank.")
    private String lastName;
    @NotBlank(message = "We require username for authentication so it cannot be blank.")
    private String username;
    @Email(message = "Please enter a valid email.")
    @NotBlank(message = "Email is Required, it cannot be blank")
    private String email;
    @NotBlank(message = "Password cannot be blank.")
    @Size(min = 8, max = 50, message = "Password must contain minimum 8 characters.")
    private String password;
    private String referralCode;
}
