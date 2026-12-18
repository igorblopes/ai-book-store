package com.aibookstore.adapter.in.web;

import java.net.URI;

import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@Hidden
@RestController
public class RootRedirectController {

    static final String SWAGGER_UI_PATH = "/swagger-ui.html";

    @GetMapping("/")
    public ResponseEntity<Void> redirectToSwaggerUi() {
        return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(SWAGGER_UI_PATH)).build();
    }
}
