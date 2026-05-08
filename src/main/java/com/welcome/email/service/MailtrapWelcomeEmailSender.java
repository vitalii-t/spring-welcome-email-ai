package com.welcome.email.service;

import com.welcome.email.config.MailtrapProperties;
import io.mailtrap.client.MailtrapClient;
import io.mailtrap.config.MailtrapConfig;
import io.mailtrap.factory.MailtrapClientFactory;
import io.mailtrap.model.request.emails.Address;
import io.mailtrap.model.request.emails.MailtrapMail;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;

@Service
public class MailtrapWelcomeEmailSender implements WelcomeEmailSender {

    private static final Logger log = LoggerFactory.getLogger(MailtrapWelcomeEmailSender.class);

    private final MailtrapProperties properties;

    public MailtrapWelcomeEmailSender(MailtrapProperties properties) {
        this.properties = properties;
    }

    @Override
    public void send(String recipientEmail, Map<String, Object> templateVariables) {
        if (!StringUtils.hasText(properties.templateUuid())) {
            log.warn("Mailtrap template UUID not configured, skipping welcome email for {}", recipientEmail);
            return;
        }

        if (!StringUtils.hasText(properties.token())) {
            log.warn("Mailtrap API token not configured, skipping welcome email for {}", recipientEmail);
            return;
        }

        if (properties.sandbox() && properties.inboxId() <= 0) {
            log.warn("Mailtrap sandbox inbox ID not configured, skipping welcome email for {}", recipientEmail);
            return;
        }

        MailtrapMail mail = MailtrapMail.builder()
            .from(new Address(properties.senderEmail(), properties.senderName()))
            .to(List.of(new Address(recipientEmail)))
            .templateUuid(properties.templateUuid())
            .templateVariables(templateVariables)
            .build();

        MailtrapClient client = MailtrapClientFactory.createMailtrapClient(mailtrapConfig());
        client.send(mail);

        log.info("Welcome email sent to {} using {} mode", recipientEmail, properties.modeLabel());
    }

    private MailtrapConfig mailtrapConfig() {
        MailtrapConfig.Builder builder = new MailtrapConfig.Builder()
            .token(properties.token());

        if (properties.sandbox()) {
            builder.sandbox(true);
            builder.inboxId(properties.inboxId());
        }

        return builder.build();
    }
}
