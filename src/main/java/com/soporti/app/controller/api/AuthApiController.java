package com.soporti.app.controller.api;

import com.soporti.app.taskmanager.model.Usuario;
import com.soporti.app.taskmanager.repository.UsuarioRepository;
import com.soporti.app.taskmanager.security.CustomUserDetails;
import com.soporti.app.taskmanager.security.jwt.JwtTokenProvider;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Controlador REST para autenticación con JWT.
 * Endpoints para login, registro y refresh de tokens.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthApiController {

    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private JwtTokenProvider jwtTokenProvider;
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Login con credenciales. Retorna tokens JWT.
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            // Autenticar al usuario
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    loginRequest.getUsername(),
                    loginRequest.getPassword()
                )
            );
            
            SecurityContextHolder.getContext().setAuthentication(authentication);
            
            // Obtener usuario de la BD
            Usuario usuario = usuarioRepository.findByUsername(loginRequest.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
            
            // Actualizar último acceso
            usuario.setUltimoAcceso(LocalDateTime.now());
            usuarioRepository.save(usuario);
            
            // Generar tokens
            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            String accessToken = jwtTokenProvider.generateToken(userDetails);
            String refreshToken = jwtTokenProvider.generateRefreshToken(userDetails.getUsername());
            
            // Construir respuesta
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Login exitoso");
            response.put("accessToken", accessToken);
            response.put("refreshToken", refreshToken);
            response.put("tokenType", "Bearer");
            response.put("expiresIn", 86400); // 24 horas en segundos
            response.put("user", buildUserInfo(usuario));
            
            return ResponseEntity.ok(response);
            
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(errorResponse("Credenciales inválidas"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(errorResponse("Error en el servidor: " + e.getMessage()));
        }
    }
    
    /**
     * Registro de nuevo usuario.
     */
    @PostMapping("/registro")
    public ResponseEntity<?> registro(@Valid @RequestBody RegistroRequest registroRequest) {
        try {
            // Validar que las contraseñas coinciden
            if (!registroRequest.getPassword().equals(registroRequest.getConfirmarPassword())) {
                return ResponseEntity.badRequest()
                    .body(errorResponse("Las contraseñas no coinciden"));
            }
            
            // Verificar username único
            if (usuarioRepository.existsByUsername(registroRequest.getUsername())) {
                return ResponseEntity.badRequest()
                    .body(errorResponse("El nombre de usuario ya está en uso"));
            }
            
            // Verificar email único
            if (usuarioRepository.existsByEmail(registroRequest.getEmail())) {
                return ResponseEntity.badRequest()
                    .body(errorResponse("El email ya está registrado"));
            }
            
            // Crear nuevo usuario
            Usuario usuario = new Usuario();
            usuario.setUsername(registroRequest.getUsername());
            usuario.setEmail(registroRequest.getEmail());
            usuario.setNombreCompleto(registroRequest.getNombreCompleto());
            usuario.setPassword(passwordEncoder.encode(registroRequest.getPassword()));
            usuario.setRol("USER"); // Rol por defecto
            usuario.setActivo(true);
            usuario.setCuentaBloqueada(false);
            usuario.setFechaCreacion(LocalDateTime.now());
            
            usuarioRepository.save(usuario);
            
            // Respuesta exitosa
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Usuario registrado exitosamente");
            response.put("user", buildUserInfo(usuario));
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(errorResponse("Error al registrar usuario: " + e.getMessage()));
        }
    }
    
    /**
     * Refresh del access token usando el refresh token.
     */
    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@RequestBody RefreshTokenRequest request) {
        try {
            String refreshToken = request.getRefreshToken();
            
            // Validar refresh token
            if (!jwtTokenProvider.validateToken(refreshToken)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(errorResponse("Refresh token inválido o expirado"));
            }
            
            // Obtener username del token
            String username = jwtTokenProvider.getUsernameFromToken(refreshToken);
            
            // Obtener usuario
            Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
            
            // Verificar que usuario esté activo
            if (!usuario.isActivo() || usuario.isCuentaBloqueada()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(errorResponse("Usuario inactivo o bloqueado"));
            }
            
            // Crear CustomUserDetails y generar nuevo access token
            CustomUserDetails userDetails = new CustomUserDetails(usuario);
            String newAccessToken = jwtTokenProvider.generateToken(userDetails);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("accessToken", newAccessToken);
            response.put("tokenType", "Bearer");
            response.put("expiresIn", 86400);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(errorResponse("Error al refrescar token: " + e.getMessage()));
        }
    }
    
    /**
     * Validar un token JWT.
     */
    @PostMapping("/validate")
    public ResponseEntity<?> validateToken(@RequestBody ValidateTokenRequest request) {
        try {
            boolean isValid = jwtTokenProvider.validateToken(request.getToken());
            
            Map<String, Object> response = new HashMap<>();
            response.put("valid", isValid);
            
            if (isValid) {
                String username = jwtTokenProvider.getUsernameFromToken(request.getToken());
                Usuario usuario = usuarioRepository.findByUsername(username).orElse(null);
                if (usuario != null) {
                    response.put("user", buildUserInfo(usuario));
                }
            }
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("valid", false);
            response.put("error", e.getMessage());
            return ResponseEntity.ok(response);
        }
    }
    
    /**
     * Obtener información del usuario actual (requiere token válido).
     */
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(errorResponse("No autenticado"));
        }
        
        String username = authentication.getName();
        Usuario usuario = usuarioRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("user", buildUserInfo(usuario));
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Logout - invalidar token (informativo, el cliente debe eliminar el token).
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        SecurityContextHolder.clearContext();
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Logout exitoso. Por favor elimine el token del cliente.");
        
        return ResponseEntity.ok(response);
    }
    
    // ========== Métodos auxiliares ==========
    
    private Map<String, Object> buildUserInfo(Usuario usuario) {
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", usuario.getId());
        userInfo.put("username", usuario.getUsername());
        userInfo.put("email", usuario.getEmail());
        userInfo.put("nombreCompleto", usuario.getNombreCompleto());
        userInfo.put("rol", usuario.getRol());
        userInfo.put("activo", usuario.isActivo());
        return userInfo;
    }
    
    private Map<String, Object> errorResponse(String message) {
        Map<String, Object> error = new HashMap<>();
        error.put("success", false);
        error.put("error", message);
        return error;
    }
    
    // ========== DTOs internos ==========
    
    public static class LoginRequest {
        @NotBlank(message = "El usuario es requerido")
        private String username;
        
        @NotBlank(message = "La contraseña es requerida")
        private String password;
        
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }
    
    public static class RegistroRequest {
        @NotBlank(message = "El usuario es requerido")
        @Size(min = 3, max = 50, message = "El usuario debe tener entre 3 y 50 caracteres")
        private String username;
        
        @NotBlank(message = "El email es requerido")
        @Email(message = "Formato de email inválido")
        private String email;
        
        @NotBlank(message = "El nombre completo es requerido")
        @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres")
        private String nombreCompleto;
        
        @NotBlank(message = "La contraseña es requerida")
        @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres")
        private String password;
        
        @NotBlank(message = "Confirme la contraseña")
        private String confirmarPassword;
        
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getNombreCompleto() { return nombreCompleto; }
        public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getConfirmarPassword() { return confirmarPassword; }
        public void setConfirmarPassword(String confirmarPassword) { this.confirmarPassword = confirmarPassword; }
    }
    
    public static class RefreshTokenRequest {
        @NotBlank(message = "El refresh token es requerido")
        private String refreshToken;
        
        public String getRefreshToken() { return refreshToken; }
        public void setRefreshToken(String refreshToken) { this.refreshToken = refreshToken; }
    }
    
    public static class ValidateTokenRequest {
        @NotBlank(message = "El token es requerido")
        private String token;
        
        public String getToken() { return token; }
        public void setToken(String token) { this.token = token; }
    }
}
