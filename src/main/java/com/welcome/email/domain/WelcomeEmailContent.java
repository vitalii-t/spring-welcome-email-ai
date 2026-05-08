package com.welcome.email.domain;

import com.fasterxml.jackson.annotation.JsonProperty;

public record WelcomeEmailContent(
    @JsonProperty("headline") String headline,
    @JsonProperty("body") String body,
    @JsonProperty("cta_text") String ctaText
) {
}
