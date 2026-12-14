package com.argus.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;

import reactor.netty.http.client.HttpClient;

@Configuration
public class ScraperHttpConfig {

    private static final String USER_AGENT = "ArgusPriceTracker/1.0 (+uso personal, seguimiento de precios)";

    // Las URL las da el usuario: seguir una redirección podría llevar la petición a un host interno (SSRF).
    @Bean
    public WebClient scraperWebClient(WebClient.Builder builder) {
        return builder.clientConnector(
                        new ReactorClientHttpConnector(HttpClient.create().followRedirect(false)))
                .defaultStatusHandler(HttpStatusCode::is3xxRedirection, ClientResponse::createException)
                .defaultHeader(HttpHeaders.USER_AGENT, USER_AGENT)
                .build();
    }
}
