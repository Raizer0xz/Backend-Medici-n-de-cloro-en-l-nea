package com.example.medicion_cloro_api.medicion;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface MedicionRepository extends JpaRepository<Medicion, Long> {

	boolean existsByPunto_Id(Long puntoId);

	List<Medicion> findAllByPunto_IdOrderByFechaHoraDesc(Long puntoId);

	boolean existsByIdAndPunto_Granja_Id(Long id, Long granjaId);

	Optional<Medicion> findFirstByPunto_IdOrderByFechaHoraDesc(Long puntoId);
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	Optional<Medicion> findFirstByPunto_IdOrderByFechaHoraDescIdDesc(Long puntoId);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	Optional<Medicion> findByPunto_IdAndRegistradaPorAndSolicitudId(Long puntoId, String correo, String solicitudId);
}
