package com.welcome.email;

import org.springframework.ai.model.chat.client.autoconfigure.ChatClientAutoConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
@ImportAutoConfiguration(exclude = ChatClientAutoConfiguration.class)
public class SpringWelcomeEmailAiApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringWelcomeEmailAiApplication.class, args);
    }
}
