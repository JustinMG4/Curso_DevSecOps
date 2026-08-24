package com.devsecops.apisecuritylab.admin;

import com.devsecops.apisecuritylab.security.UserPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    /* INTENTIONALLY VULNERABLE: any authenticated user can reach this administrative function. */
    @DeleteMapping("/users/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUserVulnerable(@PathVariable Long userId, Authentication authentication) {
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        // Simulated destructive operation for lab safety; the authorization flaw is the relevant behavior.
        System.out.printf("AUTHENTICATED_USER=%s TARGET_USER=%s FUNCTION=DELETE_USER AUTHORIZATION_RESULT=NOT_CHECKED%n", principal.userId(), userId);
    }

    @DeleteMapping("/secure/users/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUserSecure(@PathVariable Long userId) {
        System.out.printf("TARGET_USER=%s FUNCTION=DELETE_USER AUTHORIZATION_RESULT=ROLE_ADMIN_ALLOWED%n", userId);
    }
}
