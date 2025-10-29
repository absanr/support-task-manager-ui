package com.soporti.app.taskmanager.repository;

import com.soporti.app.taskmanager.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio para gestionar usuarios del sistema.
 */
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    
    /**
     * Buscar usuario por username (para login)
     */
    Optional<Usuario> findByUsername(String username);
    
    /**
     * Buscar usuario por email
     */
    Optional<Usuario> findByEmail(String email);
    
    /**
     * Verificar si existe un username
     */
    boolean existsByUsername(String username);
    
    /**
     * Verificar si existe un email
     */
    boolean existsByEmail(String email);
    
    /**
     * Listar usuarios activos
     */
    List<Usuario> findByActivoTrue();
    
    /**
     * Listar usuarios por rol
     */
    List<Usuario> findByRol(String rol);
    
    /**
     * Listar usuarios activos por rol
     */
    List<Usuario> findByActivoTrueAndRol(String rol);
    
    /**
     * Buscar usuarios con cuentas bloqueadas
     */
    List<Usuario> findByCuentaBloqueadaTrue();
    
    /**
     * Buscar usuario por token de recuperación
     */
    Optional<Usuario> findByTokenRecuperacion(String token);
    
    /**
     * Buscar usuarios por nombre completo (búsqueda parcial)
     */
    List<Usuario> findByNombreCompletoContainingIgnoreCase(String nombre);
    
    /**
     * Contar usuarios activos
     */
    long countByActivoTrue();
    
    /**
     * Contar usuarios por rol
     */
    long countByRol(String rol);
    
    /**
     * Obtener usuarios con más intentos fallidos
     */
    @Query("SELECT u FROM Usuario u WHERE u.intentosFallidos >= :intentos ORDER BY u.intentosFallidos DESC")
    List<Usuario> findUsuariosConIntentosFallidos(int intentos);
}
