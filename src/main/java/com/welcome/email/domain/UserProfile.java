package com.welcome.email.domain;

public record UserProfile(
    String name,
    String email,
    String role,
    String companySize,
    String useCase
) {
}
