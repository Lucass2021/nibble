package com.lucasdias.nibble.common.infrastructure.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Profile("dev")
@RequiredArgsConstructor
public class DocsLinksLogger {
    private final AppProperties appProperties;

    @EventListener(ApplicationReadyEvent.class)
    public void logDocsLinks() {
        log.info("Swagger: {}/swagger-ui.html", appProperties.baseUrl());
        log.info("Scalar:  {}/scalar", appProperties.baseUrl());
    }
}
