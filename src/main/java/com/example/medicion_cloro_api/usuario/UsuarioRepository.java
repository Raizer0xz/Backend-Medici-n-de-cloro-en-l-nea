package com.example.medicion_cloro_api.usuario;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

	Optional<Usuario> findByCorreoIgnoreCase(String correo);

	boolean existsByCorreoIgnoreCase(String correo);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	Optional<Usuario> findLockedByCorreoIgnoreCase(String correo);
}
