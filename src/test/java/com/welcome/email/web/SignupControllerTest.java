package com.welcome.email.web;

import com.welcome.email.domain.UserProfile;
import com.welcome.email.domain.WelcomeEmailContent;
import com.welcome.email.service.WelcomeEmailPersonalizer;
import com.welcome.email.service.WelcomeEmailSender;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.ai.model.chat=none",
        "app.mailtrap.sandbox=true",
        "app.mailtrap.inbox-id=12345",
        "app.mailtrap.template-uuid=test-template",
        "app.mailtrap.token=test-token"
})
@AutoConfigureMockMvc
@SuppressWarnings("unchecked")
class SignupControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WelcomeEmailPersonalizer personalizer;

    @MockitoBean
    private WelcomeEmailSender welcomeEmailSender;

    @Test
    void signupBuildsExpectedTemplateVariables() throws Exception {
        when(personalizer.personalize(any(UserProfile.class))).thenReturn(
                new WelcomeEmailContent(
                        "Welcome, Jane",
                        "Personalized content for a developer at a growing team.",
                        "Explore the API"
                )
        );

        mockMvc.perform(post("/signup")
                        .param("name", "Jane Doe")
                        .param("email", "jane@example.com")
                        .param("role", "Developer")
                        .param("companySize", "11-50")
                        .param("useCase", "Sending transactional emails from our Node.js app"))
                .andExpect(status().is3xxRedirection());

        ArgumentCaptor<Map<String, Object>> variablesCaptor = ArgumentCaptor.forClass(Map.class);
        verify(welcomeEmailSender).send(org.mockito.ArgumentMatchers.eq("jane@example.com"), variablesCaptor.capture());

        assertThat(variablesCaptor.getValue()).containsEntry("cta_text", "Explore the API");
    }

    @Test
    void signupFallsBackToGenericContentWhenAiFails() throws Exception {
        when(personalizer.personalize(any(UserProfile.class))).thenThrow(new RuntimeException("Anthropic unavailable"));
        when(personalizer.genericWelcome("Jane Doe")).thenReturn(
                new WelcomeEmailContent(
                        "Welcome aboard, Jane Doe",
                        "We are glad to have you here.",
                        "Get started"
                )
        );

        mockMvc.perform(post("/signup")
                        .param("name", "Jane Doe")
                        .param("email", "jane@example.com")
                        .param("role", "Developer")
                        .param("companySize", "11-50")
                        .param("useCase", "Sending transactional emails from our Node.js app"))
                .andExpect(status().is3xxRedirection());

        ArgumentCaptor<Map<String, Object>> variablesCaptor = ArgumentCaptor.forClass(Map.class);
        verify(welcomeEmailSender).send(org.mockito.ArgumentMatchers.eq("jane@example.com"), variablesCaptor.capture());

        assertThat(variablesCaptor.getValue()).containsEntry("headline", "Welcome aboard, Jane Doe");
    }
}
