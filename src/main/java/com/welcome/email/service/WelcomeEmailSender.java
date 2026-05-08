package com.welcome.email.service;

import java.util.Map;

public interface WelcomeEmailSender {

    void send(String recipientEmail, Map<String, Object> templateVariables);
}
