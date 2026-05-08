package com.welcome.email.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.mailtrap")
public record MailtrapProperties(
    String token,
    String templateUuid,
    String senderEmail,
    String senderName,
    boolean sandbox,
    long inboxId
) {
    public String modeLabel() {
        return sandbox ? "sandbox" : "production";
    }
}
