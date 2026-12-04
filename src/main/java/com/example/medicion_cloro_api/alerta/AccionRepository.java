package com.example.medicion_cloro_api.alerta;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccionRepository extends JpaRepository<Accion, Long> {

	List<Accion> findAllByAlerta_IdOrderByFechaHoraDesc(Long alertaId);

	boolean existsByAlerta_Id(Long alertaId);

	Optional<Accion> findByClientRequestId(String clientRequestId);
}
