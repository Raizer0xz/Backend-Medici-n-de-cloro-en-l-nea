package com.example.medicion_cloro_api.punto;

import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface PuntoRepository extends JpaRepository<Punto, Long> {

	Optional<Punto> findFirstByGranja_IdAndCodigo(Long granjaId, String codigo);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	Optional<Punto> findLockedById(Long id);
}
