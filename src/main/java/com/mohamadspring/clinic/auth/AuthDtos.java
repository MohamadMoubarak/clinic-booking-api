package com.mohamadspring.clinic.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

final class AuthDtos{
    private AuthDtos() {}

    record RegisterRequest(
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Size(min = 12, max = 72) String password
    ){}

    record LoginRequest(@NotBlank String email, @NotBlank String password) {}

    record  TokenResponse(String accessToken, String tokenType, long expiresIn) {}

    record UserResponse(Long id, String email, Role role) {
        static UserResponse from(AppUser user){
            return new UserResponse(user.getId(), user.getEmail(), user.getRole());
        }
    }
}
