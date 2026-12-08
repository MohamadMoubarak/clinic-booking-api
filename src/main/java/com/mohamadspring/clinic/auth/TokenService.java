package com.mohamadspring.clinic.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
public class TokenService {
    private final JwtEncoder jwtEncoder;
    private final String issuer;
    private final Duration lifetime;

    public TokenService(JwtEncoder jwtEncoder,
                        @Value("${app.jwt.issuer}") String issuer,
                        @Value("${app.jwt.lifetime}") Duration lifetime) {
        this.jwtEncoder = jwtEncoder;
        this.issuer = issuer;
        this.lifetime = lifetime;
    }

    public AuthDtos.TokenResponse issue(AppUser user){
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject(user.getId().toString())
                .issuedAt(now)
                .expiresAt(now.plus(lifetime))
                .claim("role", user.getRole().name())
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

        String token = jwtEncoder.encode(JwtEncoderParameters.from(header,claims)).getTokenValue();
        return new AuthDtos.TokenResponse(token, "Bearer", lifetime.toSeconds());
    }
}
