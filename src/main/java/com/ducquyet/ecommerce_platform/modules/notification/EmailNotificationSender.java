package com.ducquyet.ecommerce_platform.modules.notification;

import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.util.Locale;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class EmailNotificationSender {
    private static final Logger log = LoggerFactory.getLogger(EmailNotificationSender.class);
    private final JavaMailSender mailSender;
    private final SpringTemplateEngine templateEngine;
    @Value("${app.notifications.from}") private String sender;

    public void send(String to, String subject, String template, Map<String, Object> variables) {
        try {
            Context context = new Context(Locale.forLanguageTag("vi"));
            context.setVariables(variables);
            String html = templateEngine.process("email/" + template, context);
            String text = variables.getOrDefault("textContent", subject).toString();
            MimeMessage message = mailSender.createMimeMessage();
            // setText(plainText, htmlText) creates multipart/alternative content.
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(sender);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(text, html);
            mailSender.send(message);
            log.info("Email accepted by SMTP recipient={} subject={}", to, subject);
        } catch (Exception e) {
            log.error("Email delivery failed recipient={} template={}", to, template, e);
            throw new IllegalStateException("Could not deliver notification email", e);
        }
    }
}
