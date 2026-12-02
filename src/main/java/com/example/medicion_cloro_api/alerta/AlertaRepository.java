package com.example.medicion_cloro_api.alerta;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlertaRepository extends JpaRepository<Alerta, Long> {

	Optional<Alerta> findFirstByPunto_IdAndAtendidaFalseOrderByFechaHoraDesc(Long puntoId);

	List<Alerta> findAllByOrderByFechaHoraDesc();

	boolean existsByMedicion_Id(Long medicionId);
}
