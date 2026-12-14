package com.argus.infrastructure.api;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;

import com.argus.TestcontainersConfiguration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = "argus.cors.allowed-origins=http://localhost:4200, https://argus.example")
@AutoConfigureMockMvc
class CorsTest {

    private static final String WEB_ORIGIN = "http://localhost:4200";

    @Autowired
    private MockMvc mockMvc;

    @ParameterizedTest
    @ValueSource(strings = {"GET", "POST", "PATCH", "DELETE"})
    void permiteALaWebLosMetodosQueUsa(String method) throws Exception {
        mockMvc.perform(preflight(WEB_ORIGIN, method))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, WEB_ORIGIN));
    }

    @Test
    void admiteOrigenesSeparadosPorComaYEspacio() throws Exception {
        mockMvc.perform(preflight("https://argus.example", "PATCH")).andExpect(status().isOk());
    }

    @Test
    void rechazaUnOrigenNoConfigurado() throws Exception {
        mockMvc.perform(preflight("https://otro-sitio.example", "GET")).andExpect(status().isForbidden());
    }

    private static RequestBuilder preflight(String origin, String method) {
        return options("/api/v1/products/1")
                .header(HttpHeaders.ORIGIN, origin)
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, method);
    }
}
