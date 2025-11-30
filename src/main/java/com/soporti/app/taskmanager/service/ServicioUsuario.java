package com.soporti.app.taskmanager.service;

import com.soporti.app.taskmanager.model.Usuario;
import com.soporti.app.taskmanager.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Servicio para gestionar usuarios del sistema.
 * Integrado con Spring Security para encriptación de contraseñas.
 */
@Service
@RequiredArgsConstructor
public class ServicioUsuario {
    
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    
    /**
     * Listar todos los usuarios
     */
    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }
    
    /**
     * Listar solo usuarios activos
     */
    public List<Usuario> listarActivos() {
        return usuarioRepository.findByActivoTrue();
    }
    
    /**
     * Buscar usuario por ID
     */
    public Optional<Usuario> buscarPorId(Long id) {
        return usuarioRepository.findById(id);
    }
    
    /**
     * Buscar usuario por username (para login)
     */
    public Optional<Usuario> buscarPorUsername(String username) {
        return usuarioRepository.findByUsername(username);
    }
    
    /**
     * Buscar usuario por email
     */
    public Optional<Usuario> buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(email);
    }
    
    /**
     * Crear nuevo usuario
     * La contraseña se encripta automáticamente con BCrypt
     */
    @Transactional
    public Usuario crear(Usuario usuario) {
        // Validar que no exista el username o email
        if (usuarioRepository.existsByUsername(usuario.getUsername())) {
            throw new RuntimeException("El username ya existe: " + usuario.getUsername());
        }
        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            throw new RuntimeException("El email ya está registrado: " + usuario.getEmail());
        }
        
        // Encriptar la contraseña antes de guardar
        if (usuario.getPassword() != null && !usuario.getPassword().isEmpty()) {
            usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        }
        
        return usuarioRepository.save(usuario);
    }
    
    /**
     * Actualizar usuario existente
     * Si se envía nueva contraseña, se encripta automáticamente
     */
    @Transactional
    public Usuario actualizar(Long id, Usuario usuarioActualizado) {
        return usuarioRepository.findById(id)
            .map(usuarioExistente -> {
                // Preservar campos importantes
                usuarioActualizado.setId(usuarioExistente.getId());
                usuarioActualizado.setFechaCreacion(usuarioExistente.getFechaCreacion());
                
                // Si no se envía nueva contraseña, mantener la actual
                if (usuarioActualizado.getPassword() == null || usuarioActualizado.getPassword().isEmpty()) {
                    usuarioActualizado.setPassword(usuarioExistente.getPassword());
                } else {
                    // Encriptar la nueva contraseña si no está ya encriptada
                    String newPassword = usuarioActualizado.getPassword();
                    if (!newPassword.startsWith("$2a$")) {
                        usuarioActualizado.setPassword(passwordEncoder.encode(newPassword));
                        usuarioActualizado.setUltimoCambioPassword(LocalDateTime.now());
                    }
                }
                
                return usuarioRepository.save(usuarioActualizado);
            })
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado: " + id));
    }
    
    /**
     * Cambiar contraseña de usuario
     * La nueva contraseña se encripta automáticamente
     */
    @Transactional
    public void cambiarPassword(Long id, String nuevaPassword) {
        usuarioRepository.findById(id)
            .ifPresent(usuario -> {
                usuario.setPassword(passwordEncoder.encode(nuevaPassword));
                usuario.setUltimoCambioPassword(LocalDateTime.now());
                usuarioRepository.save(usuario);
            });
    }
    
    /**
     * Cambiar contraseña verificando la contraseña actual
     */
    @Transactional
    public boolean cambiarPasswordConVerificacion(Long id, String passwordActual, String nuevaPassword) {
        return usuarioRepository.findById(id)
            .map(usuario -> {
                // Verificar que la contraseña actual sea correcta
                if (!passwordEncoder.matches(passwordActual, usuario.getPassword())) {
                    return false;
                }
                usuario.setPassword(passwordEncoder.encode(nuevaPassword));
                usuario.setUltimoCambioPassword(LocalDateTime.now());
                usuarioRepository.save(usuario);
                return true;
            })
            .orElse(false);
    }
    
    /**
     * Activar/desactivar usuario
     */
    @Transactional
    public void cambiarEstado(Long id, boolean activo) {
        usuarioRepository.findById(id)
            .ifPresent(usuario -> {
                usuario.setActivo(activo);
                usuarioRepository.save(usuario);
            });
    }
    
    /**
     * Bloquear/desbloquear cuenta
     */
    @Transactional
    public void cambiarBloqueo(Long id, boolean bloqueado) {
        usuarioRepository.findById(id)
            .ifPresent(usuario -> {
                usuario.setCuentaBloqueada(bloqueado);
                if (!bloqueado) {
                    usuario.resetearIntentosFallidos();
                }
                usuarioRepository.save(usuario);
            });
    }
    
    /**
     * Registrar intento de login fallido
     */
    @Transactional
    public void registrarIntentoFallido(String username) {
        usuarioRepository.findByUsername(username)
            .ifPresent(usuario -> {
                usuario.incrementarIntentosFallidos();
                usuarioRepository.save(usuario);
            });
    }
    
    /**
     * Registrar login exitoso
     */
    @Transactional
    public void registrarLoginExitoso(String username) {
        usuarioRepository.findByUsername(username)
            .ifPresent(usuario -> {
                usuario.resetearIntentosFallidos();
                usuario.actualizarUltimoAcceso();
                usuarioRepository.save(usuario);
            });
    }
    
    /**
     * Generar token de recuperación de contraseña
     */
    @Transactional
    public String generarTokenRecuperacion(String email) {
        return usuarioRepository.findByEmail(email)
            .map(usuario -> {
                String token = UUID.randomUUID().toString();
                usuario.setTokenRecuperacion(token);
                usuario.setTokenExpiracion(LocalDateTime.now().plusHours(24)); // Válido por 24 horas
                usuarioRepository.save(usuario);
                return token;
            })
            .orElseThrow(() -> new RuntimeException("Email no encontrado: " + email));
    }
    
    /**
     * Validar token de recuperación
     */
    public boolean validarTokenRecuperacion(String token) {
        return usuarioRepository.findByTokenRecuperacion(token)
            .map(usuario -> {
                LocalDateTime ahora = LocalDateTime.now();
                return usuario.getTokenExpiracion() != null && 
                       ahora.isBefore(usuario.getTokenExpiracion());
            })
            .orElse(false);
    }
    
    /**
     * Recuperar contraseña con token
     * La nueva contraseña se encripta automáticamente
     */
    @Transactional
    public void recuperarPassword(String token, String nuevaPassword) {
        usuarioRepository.findByTokenRecuperacion(token)
            .ifPresentOrElse(usuario -> {
                if (validarTokenRecuperacion(token)) {
                    usuario.setPassword(passwordEncoder.encode(nuevaPassword));
                    usuario.setUltimoCambioPassword(LocalDateTime.now());
                    usuario.setTokenRecuperacion(null);
                    usuario.setTokenExpiracion(null);
                    usuarioRepository.save(usuario);
                } else {
                    throw new RuntimeException("Token expirado");
                }
            }, () -> {
                throw new RuntimeException("Token inválido");
            });
    }
    
    /**
     * Eliminar usuario permanentemente
     */
    @Transactional
    public void eliminar(Long id) {
        usuarioRepository.deleteById(id);
    }
    
    /**
     * Listar usuarios por rol
     */
    public List<Usuario> listarPorRol(String rol) {
        return usuarioRepository.findByRol(rol);
    }
    
    /**
     * Listar usuarios activos por rol
     */
    public List<Usuario> listarActivosPorRol(String rol) {
        return usuarioRepository.findByActivoTrueAndRol(rol);
    }
    
    /**
     * Buscar por nombre completo
     */
    public List<Usuario> buscarPorNombre(String nombre) {
        return usuarioRepository.findByNombreCompletoContainingIgnoreCase(nombre);
    }
    
    /**
     * Contar usuarios activos
     */
    public long contarActivos() {
        return usuarioRepository.countByActivoTrue();
    }
    
    /**
     * Verificar si existe username
     */
    public boolean existeUsername(String username) {
        return usuarioRepository.existsByUsername(username);
    }
    
    /**
     * Verificar si existe email
     */
    public boolean existeEmail(String email) {
        return usuarioRepository.existsByEmail(email);
    }
}
