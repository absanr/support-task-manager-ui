package com.soporti.app.taskmanager.security;

import com.soporti.app.taskmanager.model.Usuario;
import com.soporti.app.taskmanager.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio personalizado para cargar usuarios desde la base de datos.
 * Implementa UserDetailsService de Spring Security.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CustomUserDetailsService implements UserDetailsService {
    
    private final UsuarioRepository usuarioRepository;
    
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.debug("Intentando autenticar usuario: {}", username);
        
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.warn("Usuario no encontrado: {}", username);
                    return new UsernameNotFoundException("Usuario no encontrado: " + username);
                });
        
        // Verificar si la cuenta está activa
        if (!usuario.isActivo()) {
            log.warn("Intento de login con cuenta inactiva: {}", username);
            throw new UsernameNotFoundException("La cuenta está desactivada");
        }
        
        // Verificar si la cuenta está bloqueada
        if (usuario.isCuentaBloqueada()) {
            log.warn("Intento de login con cuenta bloqueada: {}", username);
            throw new UsernameNotFoundException("La cuenta está bloqueada por múltiples intentos fallidos");
        }
        
        log.info("Usuario autenticado correctamente: {}", username);
        return new CustomUserDetails(usuario);
    }
    
    /**
     * Cargar usuario por email (alternativa al username)
     */
    @Transactional(readOnly = true)
    public UserDetails loadUserByEmail(String email) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado con email: " + email));
        
        return new CustomUserDetails(usuario);
    }
}
