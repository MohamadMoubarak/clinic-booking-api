package com.mohamadspring.clinic.auth;

import org.springframework.security.oauth2.jwt.Jwt;

public record CurrentUser(long id, boolean admin) {
    public static CurrentUser from(Jwt jwt) {
        long id = Long.parseLong(jwt.getSubject());
        boolean admin = Role.ADMIN.name().equals(jwt.getClaimAsString("role"));
        return new CurrentUser(id, admin);
    }
}