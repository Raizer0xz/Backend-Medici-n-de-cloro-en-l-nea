package com.example.medicion_cloro_api.medicion;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicionRepository extends JpaRepository<Medicion, Long> {

	boolean existsByPunto_Id(Long puntoId);

	List<Medicion> findAllByPunto_IdOrderByFechaHoraDesc(Long puntoId);

	boolean existsByIdAndPunto_Granja_Id(Long id, Long granjaId);

	Optional<Medicion> findFirstByPunto_IdOrderByFechaHoraDesc(Long puntoId);
}
