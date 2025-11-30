package com.soporti.app.taskmanager.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Set;

/**
 * Handler personalizado para redirigir usuarios según su rol después del login.
 * - ADMIN/TECNICO → Dashboard (/)
 * - USER → Mis Tickets (/tickets)
 */
@Component
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {
    
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, 
                                        HttpServletResponse response, 
                                        Authentication authentication) throws IOException, ServletException {
        
        Set<String> roles = AuthorityUtils.authorityListToSet(authentication.getAuthorities());
        
        String targetUrl;
        
        if (roles.contains("ROLE_ADMIN") || roles.contains("ROLE_TECNICO")) {
            // ADMIN y TECNICO van al dashboard
            targetUrl = "/";
        } else {
            // USER va directamente a sus tickets
            targetUrl = "/tickets";
        }
        
        response.sendRedirect(request.getContextPath() + targetUrl);
    }
}
