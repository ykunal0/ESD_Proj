package com.iiitb.erp.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionException;

import java.util.List;

/** After Google confirms who the user is, look the email up in the ERP and attach exactly one role. */
@Slf4j
@Service
public class ErpOidcUserService extends OidcUserService {
    public static final String UNREGISTERED = "unregistered";
    public static final String DB_UNAVAILABLE = "db_unavailable";

    private final UserRoleResolver roleResolver;

    public ErpOidcUserService(UserRoleResolver roleResolver) {
        this.roleResolver = roleResolver;
    }

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        OidcUser googleUser = super.loadUser(userRequest);
        String email = googleUser.getEmail();

        String role;
        try {
            role = roleResolver.resolveRole(email)
                    .orElseThrow(() -> new OAuth2AuthenticationException(
                            new OAuth2Error(UNREGISTERED), "Email " + email + " is not registered in the ERP"));
        } catch (DataAccessException | TransactionException ex) {
            log.error("Database error while resolving the role of {}", email, ex);
            throw new OAuth2AuthenticationException(new OAuth2Error(DB_UNAVAILABLE), "Database unavailable", ex);
        }

        return new DefaultOidcUser(List.of(new SimpleGrantedAuthority(role)),
                googleUser.getIdToken(), googleUser.getUserInfo(), "email");
    }
}
