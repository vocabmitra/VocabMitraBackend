package com.PixBrew.vocabMitra.service;

import com.PixBrew.vocabMitra.dto.ProfileResponseDto;
import com.PixBrew.vocabMitra.entity.Users;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import java.util.Map;

public interface UsersService {
     ProfileResponseDto loadUserProfile(Authentication auth);

     ProfileResponseDto updateUserProfile(Authentication authentication, Map<String, Object> requestDto);


    void delete(Authentication auth);

    Users findUserByUsername(String username);

    void saveUser(Users user);
}
