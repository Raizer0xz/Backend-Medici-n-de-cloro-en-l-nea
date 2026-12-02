package com.example.medicion_cloro_api.punto;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PuntoRepository extends JpaRepository<Punto, Long> {

	Optional<Punto> findFirstByGranja_IdAndCodigo(Long granjaId, String codigo);
}
