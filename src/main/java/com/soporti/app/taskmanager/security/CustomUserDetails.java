package com.soporti.app.taskmanager.security;

import com.soporti.app.taskmanager.model.Usuario;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

/**
 * Implementación de UserDetails para Spring Security.
 * Envuelve la entidad Usuario para proporcionar la información
 * necesaria para la autenticación y autorización.
 */
@Getter
public class CustomUserDetails implements UserDetails {
    
    private final Usuario usuario;
    
    public CustomUserDetails(Usuario usuario) {
        this.usuario = usuario;
    }
    
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Convertir el rol del usuario a GrantedAuthority
        String rol = usuario.getRol();
        // Asegurar que el rol tenga el prefijo ROLE_
        if (!rol.startsWith("ROLE_")) {
            rol = "ROLE_" + rol;
        }
        return Collections.singletonList(new SimpleGrantedAuthority(rol));
    }
    
    @Override
    public String getPassword() {
        return usuario.getPassword();
    }
    
    @Override
    public String getUsername() {
        return usuario.getUsername();
    }
    
    @Override
    public boolean isAccountNonExpired() {
        return true; // Las cuentas no expiran en este sistema
    }
    
    @Override
    public boolean isAccountNonLocked() {
        return !usuario.isCuentaBloqueada();
    }
    
    @Override
    public boolean isCredentialsNonExpired() {
        return true; // Las credenciales no expiran
    }
    
    @Override
    public boolean isEnabled() {
        return usuario.isActivo();
    }
    
    /**
     * Obtener el ID del usuario
     */
    public Long getId() {
        return usuario.getId();
    }
    
    /**
     * Obtener el email del usuario
     */
    public String getEmail() {
        return usuario.getEmail();
    }
    
    /**
     * Obtener el nombre completo del usuario
     */
    public String getNombreCompleto() {
        return usuario.getNombreCompleto();
    }
    
    /**
     * Verificar si el usuario es administrador
     */
    public boolean esAdmin() {
        return usuario.esAdmin();
    }
    
    /**
     * Verificar si el usuario es técnico
     */
    public boolean esTecnico() {
        return usuario.esTecnico();
    }
}
