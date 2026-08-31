package com.securedocs.security;

import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsChecker;
import org.springframework.stereotype.Component;

@Component
public class CustomUserDetailsChecker implements UserDetailsChecker {
    @Override
    public void check(UserDetails user) {
        if (!user.isEnabled()) {
            throw new DisabledException("User account is disabled");
        }
    }
}
