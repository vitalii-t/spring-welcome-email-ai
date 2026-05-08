package com.welcome.email.web;

import com.welcome.email.config.MailtrapProperties;
import com.welcome.email.domain.UserProfile;
import com.welcome.email.domain.WelcomeEmailContent;
import com.welcome.email.service.WelcomeEmailPersonalizer;
import com.welcome.email.service.WelcomeEmailSender;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
public class SignupController {

    private static final Logger log = LoggerFactory.getLogger(SignupController.class);

    private static final List<String> ROLE_OPTIONS = List.of(
        "Developer",
        "Engineering Manager",
        "Product Manager",
        "DevOps / SRE",
        "QA Engineer",
        "Founder / CTO",
        "Other"
    );

    private static final List<String> COMPANY_SIZE_OPTIONS = List.of(
        "1-10",
        "11-50",
        "51-200",
        "201-1000",
        "1000+"
    );

    private final WelcomeEmailPersonalizer personalizer;
    private final WelcomeEmailSender welcomeEmailSender;
    private final MailtrapProperties mailtrapProperties;

    public SignupController(
        WelcomeEmailPersonalizer personalizer,
        WelcomeEmailSender welcomeEmailSender,
        MailtrapProperties mailtrapProperties
    ) {
        this.personalizer = personalizer;
        this.welcomeEmailSender = welcomeEmailSender;
        this.mailtrapProperties = mailtrapProperties;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/signup";
    }

    @GetMapping("/signup")
    public String showSignupForm(Model model) {
        if (!model.containsAttribute("signupForm")) {
            model.addAttribute("signupForm", new SignupForm());
        }

        model.addAttribute("roleOptions", ROLE_OPTIONS);
        model.addAttribute("companySizeOptions", COMPANY_SIZE_OPTIONS);
        model.addAttribute("sandboxMode", mailtrapProperties.sandbox());

        return "signup";
    }

    @PostMapping("/signup")
    public String submitSignup(
        @Valid @ModelAttribute("signupForm") SignupForm signupForm,
        BindingResult bindingResult,
        RedirectAttributes redirectAttributes,
        Model model
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("roleOptions", ROLE_OPTIONS);
            model.addAttribute("companySizeOptions", COMPANY_SIZE_OPTIONS);
            model.addAttribute("sandboxMode", mailtrapProperties.sandbox());
            return "signup";
        }

        UserProfile profile = new UserProfile(
            signupForm.getName(),
            signupForm.getEmail(),
            signupForm.getRole(),
            signupForm.getCompanySize(),
            signupForm.getUseCase()
        );

        WelcomeEmailContent content;
        try {
            content = personalizer.personalize(profile);
        } catch (Exception ex) {
            log.warn("AI personalization failed for {}. Falling back to generic content.", profile.email(), ex);
            content = personalizer.genericWelcome(profile.name());
        }

        Map<String, Object> templateVariables = Map.of(
            "user_name", profile.name(),
            "headline", content.headline(),
            "body", content.body(),
            "cta_text", content.ctaText()
        );

        try {
            welcomeEmailSender.send(profile.email(), templateVariables);
        } catch (Exception ex) {
            log.error("Failed to send welcome email to {}", profile.email(), ex);
        }

        redirectAttributes.addFlashAttribute(
            "success",
            "Welcome email sent (" + mailtrapProperties.modeLabel() + " mode)! Check your inbox."
        );

        return "redirect:/signup";
    }
}
