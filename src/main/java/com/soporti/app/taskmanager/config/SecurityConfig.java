package com.soporti.app.taskmanager.config;

import com.soporti.app.taskmanager.security.CustomAuthenticationSuccessHandler;
import com.soporti.app.taskmanager.security.CustomUserDetailsService;
import com.soporti.app.taskmanager.security.jwt.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
// import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Configuración de Spring Security.
 * Define dos cadenas de seguridad:
 * 1. API REST con JWT (stateless)
 * 2. Aplicación web con sesiones (stateful)
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {
    
    private final CustomUserDetailsService userDetailsService;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final CustomAuthenticationSuccessHandler authenticationSuccessHandler;
    
    /**
     * Encoder de contraseñas BCrypt
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    /**
     * Authentication Manager configurado con UserDetailsService
     */
    @Bean
    public AuthenticationManager authenticationManager(HttpSecurity http) throws Exception {
        AuthenticationManagerBuilder authBuilder = http.getSharedObject(AuthenticationManagerBuilder.class);
        authBuilder
            .userDetailsService(userDetailsService)
            .passwordEncoder(passwordEncoder());
        return authBuilder.build();
    }
    
    /**
     * Configuración de seguridad para API REST (JWT - Stateless)
     * Orden 1: Se aplica primero para rutas /api/**
     */
    @Bean
    @Order(1)
    public SecurityFilterChain apiSecurityFilterChain(HttpSecurity http) throws Exception {
        http
            .securityMatcher("/api/**")
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> 
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .authorizeHttpRequests(auth -> auth
                // Rutas públicas de la API
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/api/public/**").permitAll()
                // Rutas de administración solo para ADMIN
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                // Cualquier otra ruta de API requiere autenticación
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }
    
    /**
     * Configuración de seguridad para aplicación Web (Sesiones - Stateful)
     * Orden 2: Se aplica para el resto de rutas
     */
    @Bean
    @Order(2)
    public SecurityFilterChain webSecurityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf
                .ignoringRequestMatchers("/api/**") // CSRF deshabilitado para API
            )
            .authorizeHttpRequests(auth -> auth
                // ========== RECURSOS ESTÁTICOS (PÚBLICOS) ==========
                .requestMatchers(
                    "/css/**", 
                    "/js/**", 
                    "/images/**", 
                    "/webjars/**",
                    "/favicon.ico"
                ).permitAll()
                
                // ========== RUTAS PÚBLICAS ==========
                .requestMatchers(
                    "/login", 
                    "/registro", 
                    "/error",
                    "/error/**",
                    "/recuperar-password",
                    "/reset-password/**"
                ).permitAll()
                
                // ========== RUTAS DE ADMINISTRACIÓN (SOLO ADMIN) ==========
                .requestMatchers("/admin/**").hasRole("ADMIN")
                
                // ========== GESTIÓN DE USUARIOS (SOLO ADMIN) ==========
                // Excepción: /usuarios/perfil/** es para el usuario autenticado
                .requestMatchers("/usuarios/perfil/**").authenticated()
                .requestMatchers("/usuarios/**").hasRole("ADMIN")
                
                // ========== TICKETS ==========
                // Ver listado y detalles: todos los autenticados (filtrado en controlador)
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/tickets").authenticated()
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/tickets/{id}").authenticated()
                // Kanban: ADMIN y TECNICO solamente
                .requestMatchers("/tickets/kanban").hasAnyRole("ADMIN", "TECNICO")
                // Crear, editar, eliminar: ADMIN y TECNICO
                .requestMatchers("/tickets/crear").hasAnyRole("ADMIN", "TECNICO")
                .requestMatchers("/tickets/*/editar").hasAnyRole("ADMIN", "TECNICO")
                .requestMatchers("/tickets/*/eliminar").hasAnyRole("ADMIN", "TECNICO")
                .requestMatchers("/tickets/transicion").hasAnyRole("ADMIN", "TECNICO")
                .requestMatchers("/tickets/**").authenticated()
                
                // ========== INVENTARIO ==========
                // Solo ADMIN y TECNICO pueden ver inventario
                .requestMatchers("/inventario/**").hasAnyRole("ADMIN", "TECNICO")
                
                // ========== TÉCNICOS ==========
                // Ver: ADMIN y TECNICO
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/tecnicos").hasAnyRole("ADMIN", "TECNICO")
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/tecnicos/{codigo}").hasAnyRole("ADMIN", "TECNICO")
                // Gestionar: SOLO ADMIN
                .requestMatchers("/tecnicos/crear").hasRole("ADMIN")
                .requestMatchers("/tecnicos/*/editar").hasRole("ADMIN")
                .requestMatchers("/tecnicos/*/eliminar").hasRole("ADMIN")
                .requestMatchers("/tecnicos/cambiar-estado/**").hasRole("ADMIN")
                .requestMatchers("/tecnicos/**").hasAnyRole("ADMIN", "TECNICO")
                
                // ========== REPORTES (ADMIN y TECNICO) ==========
                .requestMatchers("/reportes/**").hasAnyRole("ADMIN", "TECNICO")
                
                // ========== MIS TICKETS (SOLO USER - CLIENTES) ==========
                .requestMatchers("/mis-tickets/**").hasRole("USER")
                
                // ========== DASHBOARD - Restringido para USER ==========
                // USER solo ve tickets, no dashboard completo
                .requestMatchers("/", "/inicio").hasAnyRole("ADMIN", "TECNICO")
                
                // ========== PÁGINAS GENERALES (TODOS LOS AUTENTICADOS) ==========
                .requestMatchers("/ayuda", "/perfil").authenticated()
                
                // ========== CUALQUIER OTRA RUTA REQUIERE AUTENTICACIÓN ==========
                .anyRequest().authenticated()
            )
            // ========== CONFIGURACIÓN DE LOGIN ==========
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .successHandler(authenticationSuccessHandler) // Redirigir según rol
                .failureUrl("/login?error=true")
                .usernameParameter("username")
                .passwordParameter("password")
                .permitAll()
            )
            // ========== CONFIGURACIÓN DE LOGOUT ==========
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .clearAuthentication(true)
                .permitAll()
            )
            // ========== MANEJO DE EXCEPCIONES ==========
            .exceptionHandling(ex -> ex
                .accessDeniedPage("/error/403")
            )
            // ========== REMEMBER ME ==========
            .rememberMe(remember -> remember
                .key("soporti-remember-me-key")
                .tokenValiditySeconds(604800) // 7 días
                .userDetailsService(userDetailsService)
            );
        
        return http.build();
    }
}
