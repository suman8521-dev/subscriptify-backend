package com.suman.backend.mfa.context;

import java.util.List;
import com.suman.backend.entity.UserDetailsImpl;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

@Component
public class SpringSecurityUserContext{

    public Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    public void setCurrentUser(Authentication authentication) {
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    public UserDetailsImpl getCurrentUser() {
        Object user = getCurrentUserObj();
        if (user == null) {
            return null;
        }
        if (!(user instanceof UserDetailsImpl)) {
            throw new RuntimeException(
                    "Don't have a user, maybe you are logged out or want to call getCurrentPortalUser method");
        }

        return (UserDetailsImpl) user;
    }

    public Object getCurrentUserObj() {
        SecurityContext context = SecurityContextHolder.getContext();
        Authentication authentication = context.getAuthentication();
        if (authentication == null) {
            return null;
        }
        return authentication.getPrincipal();
    }

    public List<? extends GrantedAuthority> getLoggedinUserAuthotities() {
        UserDetails user = getCurrentUser();
        return (List<? extends GrantedAuthority>) user.getAuthorities();
    }
}

