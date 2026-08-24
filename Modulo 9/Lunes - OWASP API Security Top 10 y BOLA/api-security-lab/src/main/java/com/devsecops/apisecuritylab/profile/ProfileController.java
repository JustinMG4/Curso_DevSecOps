package com.devsecops.apisecuritylab.profile;

import com.devsecops.apisecuritylab.security.UserPrincipal;
import com.devsecops.apisecuritylab.user.LabUser;
import com.devsecops.apisecuritylab.user.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {
    private final UserService userService;

    public ProfileController(UserService userService) {
        this.userService = userService;
    }

    /* INTENTIONALLY VULNERABLE: serializes the internal entity and exposes properties the client does not need. */
    @GetMapping("/{userId}")
    public LabUser getProfileVulnerable(@PathVariable Long userId) {
        return userService.findById(userId);
    }

    @GetMapping("/secure/{userId}")
    public PublicProfileDTO getProfileSecure(@PathVariable Long userId, Authentication authentication) {
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        Long profileId = principal.role().equals("ADMIN") ? userId : principal.userId();
        LabUser user = userService.findById(profileId);
        return new PublicProfileDTO(user.getId(), user.getUsername());
    }
}
