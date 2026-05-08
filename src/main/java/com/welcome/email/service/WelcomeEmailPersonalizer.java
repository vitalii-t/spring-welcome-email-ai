package com.welcome.email.service;

import com.welcome.email.domain.UserProfile;
import com.welcome.email.domain.WelcomeEmailContent;

public interface WelcomeEmailPersonalizer {

    WelcomeEmailContent personalize(UserProfile profile);

    WelcomeEmailContent genericWelcome(String name);
}
