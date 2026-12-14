package com.argus.infrastructure.notification;

import com.argus.domain.model.PriceRecord;
import com.argus.domain.model.Product;
import com.argus.domain.port.NotificationPort;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.nio.charset.StandardCharsets;

@Component
public class EmailNotifier implements NotificationPort {

    private static final Logger log = LoggerFactory.getLogger(EmailNotifier.class);

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;
    private final String recipient;
    private final String sender;

    public EmailNotifier(JavaMailSender mailSender, TemplateEngine templateEngine,
                          @Value("${argus.alert.recipient}") String recipient,
                          @Value("${argus.alert.sender}") String sender) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
        this.recipient = recipient;
        this.sender = sender;
    }

    @Override
    public void notifyPriceDrop(Product product, PriceRecord previous, PriceRecord current) {
        Context context = new Context();
        context.setVariable("productName", displayName(product));
        context.setVariable("productUrl", product.url());
        context.setVariable("previousPrice", previous.price());
        context.setVariable("currentPrice", current.price());
        context.setVariable("targetPrice", product.targetPrice());
        send("Bajo de precio: " + displayName(product), "price-drop", context);
    }

    @Override
    public void notifyParseFailure(Product product, int consecutiveFailures) {
        Context context = new Context();
        context.setVariable("productName", displayName(product));
        context.setVariable("productUrl", product.url());
        context.setVariable("consecutiveFailures", consecutiveFailures);
        send("Revisar scraper: " + displayName(product), "parse-failure", context);
    }

    private void send(String subject, String template, Context context) {
        if (recipient.isBlank()) {
            log.warn("Se omitio el envio de '{}' porque argus.alert.recipient no esta configurado", subject);
            return;
        }
        String html = templateEngine.process(template, context);
        MimeMessage message = mailSender.createMimeMessage();
        try {
            MimeMessageHelper helper = new MimeMessageHelper(message, StandardCharsets.UTF_8.name());
            helper.setFrom(sender);
            helper.setTo(recipient);
            helper.setSubject(subject);
            helper.setText(html, true);
        } catch (MessagingException e) {
            throw new IllegalStateException("No se pudo construir el correo de alerta", e);
        }
        mailSender.send(message);
    }

    private String displayName(Product product) {
        return product.name() != null ? product.name() : product.url();
    }
}
