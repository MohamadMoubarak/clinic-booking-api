package com.mohamadspring.clinic.appointment;

import com.mohamadspring.clinic.IntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;

class AppointmentIntegrationTest extends IntegrationTest {

    private String admin;
    private String alice;
    private String bob;
    private long doctorId;
    private OffsetDateTime slot;

    @BeforeEach
    void setUp() {
        admin = adminToken();
        alice = patientToken();
        bob = patientToken();
        doctorId = createDoctor();
        slot = OffsetDateTime.now(ZoneOffset.UTC).plusDays(7).truncatedTo(ChronoUnit.HOURS);
    }

    @Test
    void ownerComesFromTokenNotFromBody() {
        long aliceId = userId(alice);

        client.post().uri("/api/appointments")
                .headers(headers -> headers.setBearerAuth(alice))
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("doctorId", doctorId, "patientName", "Test Patient",
                        "startsAt", slot.toString(), "patientId", 999999))
                .exchange()
                .expectStatus().isCreated()
                .expectHeader().exists("Location")
                .expectBody()
                .jsonPath("$.patientId").isEqualTo(aliceId)
                .jsonPath("$.doctorId").isEqualTo(doctorId);
    }

    @Test
    void overlappingSlotIsConflictButNextSlotIsFree() {
        bookId(alice, slot);

        book(bob, slot.plusMinutes(15)).expectStatus().isEqualTo(409);
        book(bob, slot.plusMinutes(30)).expectStatus().isCreated();
    }

    @Test
    void pastTimeIsBadRequest() {
        book(alice, OffsetDateTime.now(ZoneOffset.UTC).minusDays(1))
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors.startsAt").exists();
    }

    @Test
    void unknownDoctorIsNotFound() {
        client.post().uri("/api/appointments")
                .headers(headers -> headers.setBearerAuth(alice))
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("doctorId", 999999, "patientName", "Test Patient", "startsAt", slot.toString()))
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void otherPatientCannotReadOrCancel() {
        long id = bookId(alice, slot);

        client.get().uri("/api/appointments/{id}", id)
                .headers(headers -> headers.setBearerAuth(bob))
                .exchange()
                .expectStatus().isNotFound();

        client.delete().uri("/api/appointments/{id}", id)
                .headers(headers -> headers.setBearerAuth(bob))
                .exchange()
                .expectStatus().isNotFound();

        client.get().uri("/api/appointments/{id}", id)
                .headers(headers -> headers.setBearerAuth(alice))
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    void mineShowsOnlyMyAppointments() {
        long aliceAppointment = bookId(alice, slot);
        bookId(bob, slot.plusHours(1));

        client.get().uri("/api/appointments/mine")
                .headers(headers -> headers.setBearerAuth(alice))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(1)
                .jsonPath("$[0].id").isEqualTo(aliceAppointment);
    }

    @Test
    void adminSeesAllPatientSeesOwn() {
        bookId(alice, slot);
        bookId(bob, slot.plusHours(1));

        client.get().uri("/api/appointments?doctorId={id}", doctorId)
                .headers(headers -> headers.setBearerAuth(admin))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(2);

        client.get().uri("/api/appointments?doctorId={id}", doctorId)
                .headers(headers -> headers.setBearerAuth(bob))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(1);
    }

    @Test
    void ownerAndAdminCanCancel() {
        long aliceAppointment = bookId(alice, slot);
        long bobAppointment = bookId(bob, slot.plusHours(1));

        client.delete().uri("/api/appointments/{id}", aliceAppointment)
                .headers(headers -> headers.setBearerAuth(alice))
                .exchange()
                .expectStatus().isNoContent();

        client.delete().uri("/api/appointments/{id}", bobAppointment)
                .headers(headers -> headers.setBearerAuth(admin))
                .exchange()
                .expectStatus().isNoContent();

        client.get().uri("/api/appointments/{id}", bobAppointment)
                .headers(headers -> headers.setBearerAuth(admin))
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void appointmentsNeedToken() {
        client.get().uri("/api/appointments/mine")
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void parallelBookingsOfSameSlotCreateOnlyOne() throws Exception {
        int count = 20;
        CyclicBarrier startTogether = new CyclicBarrier(count);
        List<Callable<Integer>> attempts = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            String token = patientToken();
            attempts.add(() -> {
                startTogether.await();
                return book(token, slot).expectBody(String.class).returnResult().getStatus().value();
            });
        }

        List<Integer> statuses = new ArrayList<>();
        try (ExecutorService pool = Executors.newFixedThreadPool(count)) {
            for (Future<Integer> result : pool.invokeAll(attempts)) {
                statuses.add(result.get());
            }
        }

        assertThat(statuses).filteredOn(status -> status == 201).hasSize(1);
        assertThat(statuses).filteredOn(status -> status == 409).hasSize(count - 1);
    }

    private long createDoctor() {
        Map<?, ?> body = client.post().uri("/api/doctors")
                .headers(headers -> headers.setBearerAuth(admin))
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("name", "Dr. Test", "specialty", "Cardiology"))
                .exchange()
                .expectStatus().isCreated()
                .expectBody(Map.class)
                .returnResult()
                .getResponseBody();
        return ((Number) body.get("id")).longValue();
    }

    private RestTestClient.ResponseSpec book(String token, OffsetDateTime startsAt) {
        return client.post().uri("/api/appointments")
                .headers(headers -> headers.setBearerAuth(token))
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("doctorId", doctorId, "patientName", "Test Patient", "startsAt", startsAt.toString()))
                .exchange();
    }

    private long bookId(String token, OffsetDateTime startsAt) {
        Map<?, ?> body = book(token, startsAt)
                .expectStatus().isCreated()
                .expectBody(Map.class)
                .returnResult()
                .getResponseBody();
        return ((Number) body.get("id")).longValue();
    }

    private long userId(String token) {
        Map<?, ?> body = client.get().uri("/api/auth/me")
                .headers(headers -> headers.setBearerAuth(token))
                .exchange()
                .expectStatus().isOk()
                .expectBody(Map.class)
                .returnResult()
                .getResponseBody();
        return Long.parseLong((String) body.get("userId"));
    }
}