package com.ecommerce.notification.infrastructure.config;

import com.ecommerce.notification.infrastructure.logging.CorrelationIdFilter;
import com.ecommerce.notification.infrastructure.logging.CorrelationIdUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Configuration
public class WebClientConfig {

    private static final String CORRELATION_ID_HEADER = CorrelationIdFilter.CORRELATION_ID_HEADER;

    @Bean
    @NonNull
    public WebClient webClient() {
        ExchangeFilterFunction correlationFilter = correlationIdPropagationFilter();
        ExchangeFilterFunction logFilter = loggingFilter();

        return WebClient.builder()
            .filter(correlationFilter)
            .filter(logFilter)
            .build();
    }

    @NonNull
    private ExchangeFilterFunction correlationIdPropagationFilter() {
        return ExchangeFilterFunction.ofRequestProcessor(clientRequest -> {
            if (clientRequest == null) {
                return Mono.empty();
            }

            return CorrelationIdUtils.getCorrelationId()
                .map(correlationId -> ClientRequest.from(clientRequest)
                    .header(CORRELATION_ID_HEADER, correlationId)
                    .build())
                .switchIfEmpty(Mono.just(clientRequest));
        });
    }

    @NonNull
    private ExchangeFilterFunction loggingFilter() {
        return ExchangeFilterFunction.ofRequestProcessor(clientRequest -> {
            if (clientRequest == null) {
                return Mono.empty();
            }

            return CorrelationIdUtils.getCorrelationId()
                .doOnNext(correlationId ->
                    org.slf4j.LoggerFactory.getLogger(WebClientConfig.class)
                        .info("Outbound HTTP request: {} {} [correlationId={}]",
                            clientRequest.method(), clientRequest.url(), correlationId))
                .then(Mono.just(clientRequest));
        });
    }
}