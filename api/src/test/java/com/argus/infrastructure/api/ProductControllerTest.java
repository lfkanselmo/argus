package com.argus.infrastructure.api;

import java.math.BigDecimal;
import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;

import com.argus.TestcontainersConfiguration;
import com.argus.application.dto.CreateProductRequest;
import com.argus.application.dto.UpdateProductRequest;
import com.argus.domain.model.PriceAlert;
import com.argus.domain.model.PriceRecord;
import com.argus.domain.model.ScrapeStatus;
import com.argus.domain.port.PriceAlertRepository;
import com.argus.domain.port.PriceRecordRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class ProductControllerTest {

    private static final String PRODUCTS = "/api/v1/products";
    private static final String URL = "https://books.toscrape.com/catalogue/libro_1/index.html";
    private static final long MISSING_ID = 999_999L;

    private static final Instant BEFORE_EVERYTHING = Instant.parse("1971-01-01T00:00:00Z");
    private static final Instant T1 = Instant.parse("2026-01-01T06:00:00Z");
    private static final Instant T2 = Instant.parse("2026-01-01T12:00:00Z");
    private static final Instant T3 = Instant.parse("2026-01-01T18:00:00Z");
    private static final Instant FAR_FUTURE = Instant.parse("2999-01-01T00:00:00Z");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private tools.jackson.databind.ObjectMapper objectMapper;

    @Autowired
    private PriceRecordRepository priceRecordRepository;

    @Autowired
    private PriceAlertRepository priceAlertRepository;

    @Test
    void creaYLuegoListaElProductoTrackeado() throws Exception {
        CreateProductRequest request = new CreateProductRequest(
                "https://articulo.mercadolibre.cl/MLC-123456-samsung-galaxy-s24",
                "Samsung Galaxy S24",
                new BigDecimal("400000"));

        String body = mockMvc.perform(post(PRODUCTS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.siteKey").value("mercadolibre"))
                .andExpect(jsonPath("$.active").value(true))
                .andReturn()
                .getResponse()
                .getContentAsString();
        long id = objectMapper.readTree(body).get("id").asLong();

        mockMvc.perform(get(PRODUCTS))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + id + ")].name").value(hasItem("Samsung Galaxy S24")));
    }

    @Test
    void rechazaUnaUrlDeUnSitioNoSoportado() throws Exception {
        CreateProductRequest request = new CreateProductRequest("https://www.amazon.com/dp/B0EXAMPLE", null, null);

        mockMvc.perform(post(PRODUCTS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableContent());
    }

    @Test
    void rechazaUnaPeticionInvalidaIndicandoElCampoQueFalla() throws Exception {
        CreateProductRequest request = new CreateProductRequest(URL, null, BigDecimal.ZERO);

        mockMvc.perform(post(PRODUCTS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("targetPrice: ")));
    }

    @Test
    void rechazaUnaUrlDemasiadoLarga() throws Exception {
        String longUrl = "https://books.toscrape.com/" + "a".repeat(2048);
        CreateProductRequest request = new CreateProductRequest(longUrl, null, null);

        mockMvc.perform(post(PRODUCTS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("url: ")));
    }

    @Test
    void rechazaUnNombreQueNoCabeEnLaBaseDeDatos() throws Exception {
        CreateProductRequest request = new CreateProductRequest(URL, "n".repeat(256), null);

        mockMvc.perform(post(PRODUCTS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("name: ")));
    }

    @Test
    void devuelve404SiElProductoNoExiste() throws Exception {
        mockMvc.perform(get(PRODUCTS + "/" + MISSING_ID)).andExpect(status().isNotFound());
    }

    @Test
    void devuelveElDetalleDelProductoConSuUltimoPrecioValido() throws Exception {
        long id = createProduct(new BigDecimal("20.00"));
        priceRecordRepository.save(PriceRecord.success(id, new BigDecimal("51.77"), T1));
        priceRecordRepository.save(PriceRecord.failure(id, ScrapeStatus.PARSE_ERROR, T2));

        mockMvc.perform(get(PRODUCTS + "/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.lastPrice").value(51.77))
                .andExpect(jsonPath("$.lastCheckedAt").value(T1.toString()));
    }

    @Test
    void devuelveElDetalleSinUltimoPrecioSiNuncaSeLeyoUnPrecio() throws Exception {
        long id = createProduct(null);

        mockMvc.perform(get(PRODUCTS + "/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastPrice").doesNotExist())
                .andExpect(jsonPath("$.lastCheckedAt").doesNotExist());
    }

    @Test
    void elHistorialSinIntervaloVaDesdeElOrigenHastaAhoraEnOrdenCronologico() throws Exception {
        long id = createProduct(null);
        priceRecordRepository.save(PriceRecord.success(id, BigDecimal.TEN, T1));
        priceRecordRepository.save(PriceRecord.success(id, BigDecimal.ONE, BEFORE_EVERYTHING));
        priceRecordRepository.save(PriceRecord.success(id, BigDecimal.TWO, FAR_FUTURE));

        mockMvc.perform(get(PRODUCTS + "/" + id + "/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].scrapedAt").value(BEFORE_EVERYTHING.toString()))
                .andExpect(jsonPath("$[1].scrapedAt").value(T1.toString()));
    }

    @Test
    void elHistorialSeLimitaAlIntervaloIndicadoIncluyendoSusExtremos() throws Exception {
        long id = createProduct(null);
        priceRecordRepository.save(PriceRecord.success(id, BigDecimal.ONE, T1));
        priceRecordRepository.save(PriceRecord.failure(id, ScrapeStatus.NETWORK_ERROR, T2));
        priceRecordRepository.save(PriceRecord.success(id, BigDecimal.TWO, T3));

        mockMvc.perform(get(PRODUCTS + "/" + id + "/history")
                        .param("from", T2.toString())
                        .param("to", T3.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].status").value("NETWORK_ERROR"))
                .andExpect(jsonPath("$[0].price").doesNotExist())
                .andExpect(jsonPath("$[1].price").value(2));
    }

    @Test
    void elHistorialDeUnProductoInexistenteDevuelve404() throws Exception {
        mockMvc.perform(get(PRODUCTS + "/" + MISSING_ID + "/history")).andExpect(status().isNotFound());
    }

    @Test
    void actualizaSoloElPrecioObjetivo() throws Exception {
        long id = createProduct(new BigDecimal("20.00"));

        mockMvc.perform(patchProduct(id, new UpdateProductRequest(new BigDecimal("15.50"), null)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.targetPrice").value(15.5))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void pausaElSeguimientoSinCambiarElPrecioObjetivo() throws Exception {
        long id = createProduct(new BigDecimal("20.00"));

        mockMvc.perform(patchProduct(id, new UpdateProductRequest(null, false)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.targetPrice").value(20.0))
                .andExpect(jsonPath("$.active").value(false));
    }

    @Test
    void actualizaElPrecioObjetivoYPausaEnLaMismaPeticion() throws Exception {
        long id = createProduct(new BigDecimal("20.00"));

        mockMvc.perform(patchProduct(id, new UpdateProductRequest(new BigDecimal("15.50"), false)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.targetPrice").value(15.5))
                .andExpect(jsonPath("$.active").value(false));
    }

    @Test
    void reactivaElSeguimientoDeUnProductoPausado() throws Exception {
        long id = createProduct(new BigDecimal("20.00"));
        mockMvc.perform(patchProduct(id, new UpdateProductRequest(null, false)));

        mockMvc.perform(patchProduct(id, new UpdateProductRequest(null, true)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.targetPrice").value(20.0))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void actualizaElPrecioObjetivoYReactivaEnLaMismaPeticion() throws Exception {
        long id = createProduct(new BigDecimal("20.00"));
        mockMvc.perform(patchProduct(id, new UpdateProductRequest(null, false)));

        mockMvc.perform(patchProduct(id, new UpdateProductRequest(new BigDecimal("15.50"), true)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.targetPrice").value(15.5))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void pedirActivoUnProductoYaActivoLoDejaIgual() throws Exception {
        long id = createProduct(new BigDecimal("20.00"));

        mockMvc.perform(patchProduct(id, new UpdateProductRequest(null, true)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.targetPrice").value(20.0))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void rechazaConPeticionInvalidaUnPrecioObjetivoCeroAlActualizar() throws Exception {
        long id = createProduct(null);

        mockMvc.perform(patchProduct(id, new UpdateProductRequest(BigDecimal.ZERO, null)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("targetPrice: ")));
    }

    @Test
    void actualizarUnProductoInexistenteDevuelve404() throws Exception {
        mockMvc.perform(patchProduct(MISSING_ID, new UpdateProductRequest(BigDecimal.TEN, null)))
                .andExpect(status().isNotFound());
    }

    @Test
    void eliminaElProductoYDejaDeEncontrarlo() throws Exception {
        long id = createProduct(null);

        mockMvc.perform(delete(PRODUCTS + "/" + id)).andExpect(status().isNoContent());

        mockMvc.perform(get(PRODUCTS + "/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void eliminaElProductoJuntoConSuHistorialYSusAlertas() throws Exception {
        long id = createProduct(null);
        priceRecordRepository.save(PriceRecord.success(id, BigDecimal.TEN, T1));
        priceRecordRepository.save(PriceRecord.failure(id, ScrapeStatus.PARSE_ERROR, T2));
        priceAlertRepository.save(PriceAlert.parseFailure(id, T2));

        mockMvc.perform(delete(PRODUCTS + "/" + id)).andExpect(status().isNoContent());

        assertThat(priceRecordRepository.findRecentByProductId(id, 10)).isEmpty();
        assertThat(priceAlertRepository.findByProductId(id)).isEmpty();
    }

    private long createProduct(BigDecimal targetPrice) throws Exception {
        CreateProductRequest request = new CreateProductRequest(URL, "Libro", targetPrice);
        String body = mockMvc.perform(post(PRODUCTS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return objectMapper.readTree(body).get("id").asLong();
    }

    private RequestBuilder patchProduct(long id, UpdateProductRequest request) {
        return patch(PRODUCTS + "/" + id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request));
    }
}
