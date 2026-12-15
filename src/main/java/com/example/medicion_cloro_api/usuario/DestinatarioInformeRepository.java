package com.example.medicion_cloro_api.usuario;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DestinatarioInformeRepository extends JpaRepository<DestinatarioInforme, Long> {
	List<DestinatarioInforme> findAllByUsuarioIdOrderByNombreAsc(Long usuarioId);
	Optional<DestinatarioInforme> findByIdAndUsuarioId(Long id, Long usuarioId);
}
