package com.example.medicion_cloro_api.granja;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GranjaRepository extends JpaRepository<Granja, Long> {

	Optional<Granja> findByNombreIgnoreCase(String nombre);
}
