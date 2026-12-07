package com.iiitb.erp.security;

import com.iiitb.erp.dto.MeDto;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

/** Who is calling, read from the Spring Security context (filled from the session cookie). */
@Service
public class CurrentUserService {

    public MeDto me() {
        Authentication auth = authentication();
        String email = email(auth);
        return new MeDto(email, displayName(auth, email), isAdmin(auth) ? Roles.ADMIN : Roles.USER);
    }

    public String currentEmail() {
        return email(authentication());
    }

    public boolean isAdmin() {
        return isAdmin(authentication());
    }

    private static Authentication authentication() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            throw new AuthenticationCredentialsNotFoundException("Not logged in");
        }
        return auth;
    }

    private static boolean isAdmin(Authentication auth) {
        return auth.getAuthorities().stream().anyMatch(a -> Roles.ROLE_ADMIN.equals(a.getAuthority()));
    }

    private static String email(Authentication auth) {
        if (auth.getPrincipal() instanceof OidcUser oidc && oidc.getEmail() != null) {
            return oidc.getEmail();
        }
        return auth.getName();
    }

    private static String displayName(Authentication auth, String fallback) {
        if (auth.getPrincipal() instanceof OidcUser oidc && oidc.getFullName() != null) {
            return oidc.getFullName();
        }
        return fallback;
    }
}
