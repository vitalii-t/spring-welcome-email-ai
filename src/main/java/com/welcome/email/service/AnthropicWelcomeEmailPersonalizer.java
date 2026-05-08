package com.welcome.email.service;

import com.welcome.email.domain.UserProfile;
import com.welcome.email.domain.WelcomeEmailContent;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

@Service
public class AnthropicWelcomeEmailPersonalizer implements WelcomeEmailPersonalizer {

    private static final String SYSTEM_PROMPT = """
            You are an email copywriter for a SaaS product.
            Generate a personalized welcome email as JSON with exactly these fields:
        - headline: a warm greeting headline, maximum 10 words
        - body: 2 to 3 sentences that reference the user's role, company size, and use case, plus one concrete next step
        - cta_text: a short call-to-action label of 2 to 4 words
        Keep the tone professional and friendly. Avoid hype and avoid excessive punctuation.
        """;

    private final ChatClient chatClient;

    public AnthropicWelcomeEmailPersonalizer(ObjectProvider<ChatModel> chatModelProvider) {
        ChatModel chatModel = chatModelProvider.getIfAvailable();
        this.chatClient = chatModel != null ? ChatClient.create(chatModel) : null;
    }

    @Override
    public WelcomeEmailContent personalize(UserProfile profile) {
        if (chatClient == null) {
            return genericWelcome(profile.name());
        }

        BeanOutputConverter<WelcomeEmailContent> converter = new BeanOutputConverter<>(WelcomeEmailContent.class);

        return chatClient.prompt()
            .system(SYSTEM_PROMPT)
            .user(user -> user.text("""
                    Name: {name}
                    Role: {role}
                    Company size: {companySize}
                    Use case: {useCase}
                    
                    {format}
                    """)
                .param("name", profile.name())
                .param("role", profile.role())
                .param("companySize", profile.companySize())
                .param("useCase", profile.useCase())
                .param("format", converter.getFormat()))
            .call()
            .entity(converter);
    }

    @Override
    public WelcomeEmailContent genericWelcome(String name) {
        return new WelcomeEmailContent(
            "Welcome aboard, " + name,
            "We are glad to have you here. Our platform is built to help teams ship email workflows with more confidence. Start by creating your first template and previewing it before you send anything live.",
            "Get started"
        );
    }
}
