package com.mohamadspring.clinic.auth;

import com.mohamadspring.clinic.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class AuthIntegrationTest extends IntegrationTest {

    @Test
    void registerCreatesPatientAndNeverReturnsPassword() {
        String email = newEmail();

        client.post().uri("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("email", email, "password", PASSWORD))
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.email").isEqualTo(email)
                .jsonPath("$.role").isEqualTo("PATIENT")
                .jsonPath("$.password").doesNotExist()
                .jsonPath("$.passwordHash").doesNotExist();
    }

    @Test
    void registerSameEmailTwiceIsConflict() {
        String email = newEmail();
        register(email);

        client.post().uri("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("email", email.toUpperCase(), "password", PASSWORD))
                .exchange()
                .expectStatus().isEqualTo(409);
    }

    @Test
    void registerRejectsShortPassword() {
        client.post().uri("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("email", newEmail(), "password", "short"))
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors.password").exists();
    }

    @Test
    void wrongPasswordAndUnknownEmailGiveTheSameAnswer() {
        String email = newEmail();
        register(email);

        String wrongPassword = loginFailure(email, "wrong-password-123");
        String unknownEmail = loginFailure(newEmail(), PASSWORD);

        assertThat(wrongPassword).isEqualTo(unknownEmail);
    }

    @Test
    void meWithoutTokenIsUnauthorized() {
        client.get().uri("/api/auth/me")
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void meShowsRoleFromToken() {
        String token = patientToken();

        client.get().uri("/api/auth/me")
                .headers(headers -> headers.setBearerAuth(token))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.role").isEqualTo("PATIENT");
    }

    @Test
    void editedTokenIsRejected() {
        String[] parts = patientToken().split("\\.");
        String payload = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8)
                .replace("\"PATIENT\"", "\"ADMIN\"");
        String forged = parts[0] + "."
                + Base64.getUrlEncoder().withoutPadding().encodeToString(payload.getBytes(StandardCharsets.UTF_8))
                + "." + parts[2];

        client.get().uri("/api/auth/me")
                .headers(headers -> headers.setBearerAuth(forged))
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void patientCannotCreateDoctor() {
        String token = patientToken();

        client.post().uri("/api/doctors")
                .headers(headers -> headers.setBearerAuth(token))
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("name", "Dr. Test", "specialty", "Cardiology"))
                .exchange()
                .expectStatus().isForbidden();
    }

    @Test
    void adminCanCreateDoctor() {
        String token = adminToken();

        client.post().uri("/api/doctors")
                .headers(headers -> headers.setBearerAuth(token))
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("name", "Dr. Test", "specialty", "Cardiology"))
                .exchange()
                .expectStatus().isCreated();
    }

    private String loginFailure(String email, String password) {
        return client.post().uri("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("email", email, "password", password))
                .exchange()
                .expectStatus().isUnauthorized()
                .expectBody(String.class)
                .returnResult()
                .getResponseBody();
    }
}