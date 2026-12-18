package com.aibookstore.adapter.in.web;

import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

final class WebTestClients {

    private WebTestClients() {
    }

    static WebTestClient forController(Object controller) {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        return WebTestClient.bindToController(controller)
                .controllerAdvice(new ApiExceptionHandler())
                .validator(validator)
                .build();
    }
}
