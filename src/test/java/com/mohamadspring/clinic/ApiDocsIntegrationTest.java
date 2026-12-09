package com.mohamadspring.clinic;

import org.junit.jupiter.api.Test;

class ApiDocsIntegrationTest extends IntegrationTest {

    @Test
    void openApiDocsArePublicAndListEndpoints() {
        client.get().uri("/v3/api-docs")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.info.title").isEqualTo("Clinic Booking API")
                .jsonPath("$.paths['/api/appointments/mine']").exists()
                .jsonPath("$.components.securitySchemes.bearerAuth.scheme").isEqualTo("bearer");
    }

    @Test
    void swaggerUiIsPublic() {
        client.get().uri("/swagger-ui/index.html")
                .exchange()
                .expectStatus().isOk();
    }
}