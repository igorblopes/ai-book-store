package com.aibookstore.adapter.in.web;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.reactive.server.WebTestClient;

class RootRedirectControllerTest {

    private final WebTestClient client = WebTestClients.forController(new RootRedirectController());

    @Test
    void shouldRedirectRootToSwaggerUi() {
        client.get().uri("/").exchange()
                .expectStatus().isFound()
                .expectHeader().location(RootRedirectController.SWAGGER_UI_PATH);
    }
}
