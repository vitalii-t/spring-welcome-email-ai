package com.welcome.email.web;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class SignupForm {

    private static final String ROLE_PATTERN = "Developer|Engineering Manager|Product Manager|DevOps / SRE|QA Engineer|Founder / CTO|Other";
    private static final String COMPANY_SIZE_PATTERN = "1-10|11-50|51-200|201-1000|1000\\+";

    @NotBlank
    @Size(max = 255)
    private String name;

    @NotBlank
    @Email
    @Size(max = 255)
    private String email;

    @NotBlank
    @Pattern(regexp = ROLE_PATTERN)
    private String role;

    @NotBlank
    @Pattern(regexp = COMPANY_SIZE_PATTERN)
    private String companySize;

    @NotBlank
    @Size(max = 1000)
    private String useCase;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getCompanySize() {
        return companySize;
    }

    public void setCompanySize(String companySize) {
        this.companySize = companySize;
    }

    public String getUseCase() {
        return useCase;
    }

    public void setUseCase(String useCase) {
        this.useCase = useCase;
    }
}
