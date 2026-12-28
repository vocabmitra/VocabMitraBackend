package com.PixBrew.vocabMitra.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PasswordResetToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    @Column(nullable = false, unique = true)
    private String token;
    @OneToOne(targetEntity = Users.class, fetch = FetchType.EAGER)
    @JoinColumn(nullable = false, name = "user_id")
    private Users user;
    private LocalDateTime expiryDate;

    // Helper method to set expiration to 15 minutes from creation
    public void setExpiryDateTo15Minutes() {
        this.expiryDate = LocalDateTime.now().plusMinutes(15);
    }
}
