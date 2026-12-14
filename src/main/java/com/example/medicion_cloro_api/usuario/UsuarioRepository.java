package com.example.medicion_cloro_api.usuario;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.List;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

	Optional<Usuario> findByCorreoIgnoreCase(String correo);

	boolean existsByCorreoIgnoreCase(String correo);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	Optional<Usuario> findLockedByCorreoIgnoreCase(String correo);

	@Query("select distinct u from Usuario u left join u.granjas g left join u.empresas e where g.empresa.id = :empresaId or e.id = :empresaId order by u.nombre")
	List<Usuario> findAllGestionablesByEmpresa(@Param("empresaId") Long empresaId);
}
