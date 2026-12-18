package com.aibookstore;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.ai.openai.api-key=test-key")
class OpenApiDocumentationTest {

    @LocalServerPort
    int port;

    private WebTestClient webTestClient() {
        return WebTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
    }

    @Test
    void shouldDocumentAllEndpointsIncludingServerSentEvents() {
        String document = webTestClient().get().uri("/v3/api-docs").exchange()
                .expectStatus().isOk()
                .expectBody(String.class).returnResult().getResponseBody();

        assertThat(document).contains("\"/api/chat\"", "\"/api/chat/stream\"", "\"/api/skills\"",
                "\"/api/conversations/{conversationId}/messages\"", MediaType.TEXT_EVENT_STREAM_VALUE,
                "AI Book Store");
    }

    @Test
    void shouldServeSwaggerUi() {
        webTestClient().get().uri("/swagger-ui/index.html").exchange().expectStatus().isOk();
    }

    @Test
    void shouldOpenSwaggerUiFromTheRootPath() {
        String body = webTestClient().get().uri("/")
                .exchange()
                .expectStatus().is3xxRedirection()
                .expectHeader().location("/swagger-ui.html")
                .returnResult(String.class).getResponseBody().blockFirst();

        assertThat(body).isNull();
    }

    @Test
    void shouldNotListTheRootRedirectInTheDocumentation() {
        String document = webTestClient().get().uri("/v3/api-docs").exchange()
                .expectBody(String.class).returnResult().getResponseBody();

        assertThat(document).doesNotContain("redirectToSwaggerUi");
    }
}
