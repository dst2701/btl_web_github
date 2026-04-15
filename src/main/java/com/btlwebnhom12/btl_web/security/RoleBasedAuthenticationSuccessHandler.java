package com.btlwebnhom12.btl_web.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class RoleBasedAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {

        boolean isAdmin = hasAuthority(authentication, "ROLE_ADMIN");
        boolean isCustomer = hasAuthority(authentication, "ROLE_CUSTOMER");

        if (isAdmin) {
            response.sendRedirect(request.getContextPath() + "/admin/home");
            return;
        }

        if (isCustomer) {
            response.sendRedirect(request.getContextPath() + "/customer/home");
            return;
        }

        response.sendRedirect(request.getContextPath() + "/login?error");
    }

    private boolean hasAuthority(Authentication authentication, String authority) {
        for (GrantedAuthority ga : authentication.getAuthorities()) {
            if (authority.equals(ga.getAuthority())) {
                return true;
            }
        }
        return false;
    }
}

