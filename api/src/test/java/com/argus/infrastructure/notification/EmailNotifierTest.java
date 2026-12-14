package com.argus.infrastructure.notification;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Properties;

import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.javamail.JavaMailSender;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import com.argus.domain.model.PriceRecord;
import com.argus.domain.model.Product;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EmailNotifierTest {

    private static final Instant NOW = Instant.parse("2026-01-01T12:00:00Z");

    private static final Product PRODUCT = new Product(
            1L,
            "https://articulo.mercadolibre.cl/MLC-1",
            "Producto de prueba",
            new BigDecimal("400000"),
            "mercadolibre",
            true,
            NOW);

    private JavaMailSender mailSender;
    private SpringTemplateEngine templateEngine;

    @BeforeEach
    void setUp() {
        mailSender = mock(JavaMailSender.class);
        when(mailSender.createMimeMessage())
                .thenAnswer(invocation -> new MimeMessage(Session.getInstance(new Properties())));

        ClassLoaderTemplateResolver templateResolver = new ClassLoaderTemplateResolver();
        templateResolver.setPrefix("templates/");
        templateResolver.setSuffix(".html");
        templateEngine = new SpringTemplateEngine();
        templateEngine.setTemplateResolver(templateResolver);
    }

    @Test
    void envaiaElCorreoDeBajadaDePrecioCuandoHayDestinatarioConfigurado() {
        EmailNotifier notifier = new EmailNotifier(mailSender, templateEngine, "yo@example.com", "argus@localhost");

        notifier.notifyPriceDrop(
                PRODUCT,
                PriceRecord.success(1L, new BigDecimal("450000"), NOW),
                PriceRecord.success(1L, new BigDecimal("380000"), NOW));

        verify(mailSender).send(any(MimeMessage.class));
    }

    @Test
    void envaiaElCorreoDeFalloDeParseoCuandoHayDestinatarioConfigurado() {
        EmailNotifier notifier = new EmailNotifier(mailSender, templateEngine, "yo@example.com", "argus@localhost");

        notifier.notifyParseFailure(PRODUCT, 3);

        verify(mailSender).send(any(MimeMessage.class));
    }

    @Test
    void noEnviaNadaSiNoHayDestinatarioConfigurado() {
        EmailNotifier notifier = new EmailNotifier(mailSender, templateEngine, "", "argus@localhost");

        notifier.notifyPriceDrop(
                PRODUCT,
                PriceRecord.success(1L, new BigDecimal("450000"), NOW),
                PriceRecord.success(1L, new BigDecimal("380000"), NOW));

        verify(mailSender, never()).send(any(MimeMessage.class));
    }

    @Test
    void usaLaUrlComoNombreEnElAsuntoSiElProductoNoTieneNombre() throws Exception {
        EmailNotifier notifier = new EmailNotifier(mailSender, templateEngine, "yo@example.com", "argus@localhost");
        Product unnamed = new Product(1L, PRODUCT.url(), null, null, "mercadolibre", true, NOW);

        notifier.notifyParseFailure(unnamed, 3);

        ArgumentCaptor<MimeMessage> message = ArgumentCaptor.forClass(MimeMessage.class);
        verify(mailSender).send(message.capture());
        assertThat(message.getValue().getSubject()).isEqualTo("Revisar scraper: " + PRODUCT.url());
    }

    @Test
    void usaElNombreDelProductoEnElAsunto() throws Exception {
        EmailNotifier notifier = new EmailNotifier(mailSender, templateEngine, "yo@example.com", "argus@localhost");

        notifier.notifyParseFailure(PRODUCT, 3);

        ArgumentCaptor<MimeMessage> message = ArgumentCaptor.forClass(MimeMessage.class);
        verify(mailSender).send(message.capture());
        assertThat(message.getValue().getSubject()).isEqualTo("Revisar scraper: Producto de prueba");
    }

    @Test
    void fallaSinEnviarSiElRemitenteNoEsUnaDireccionValida() {
        EmailNotifier notifier =
                new EmailNotifier(mailSender, templateEngine, "yo@example.com", "uno@example.com, dos@example.com");

        assertThatThrownBy(() -> notifier.notifyParseFailure(PRODUCT, 3))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("No se pudo construir el correo de alerta")
                .hasCauseInstanceOf(MessagingException.class);
        verify(mailSender, never()).send(any(MimeMessage.class));
    }
}
