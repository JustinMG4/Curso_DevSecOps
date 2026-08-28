package com.securetel.support.security;

import org.springframework.security.authentication.AccountExpiredException;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsChecker;
import org.springframework.stereotype.Component;

@Component
public class  CustomUserDetailsChecker implements UserDetailsChecker {
    @Override
    public void check(UserDetails user) {
        if (!user.isEnabled()) {
            throw new DisabledException("User account is disabled");
        }
        if (!user.isAccountNonLocked()) {
            throw new LockedException("User account is locked");
        }
        if (!user.isAccountNonExpired()) {
            throw new AccountExpiredException("User account is expired");
        }
        if (!user.isCredentialsNonExpired()) {
            throw new CredentialsExpiredException("User credentials are expired");
        }
    }
}
