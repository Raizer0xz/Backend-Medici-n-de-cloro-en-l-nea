package com.example.medicion_cloro_api.granja;

import java.util.Optional;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GranjaRepository extends JpaRepository<Granja, Long> {

	Optional<Granja> findByNombreIgnoreCase(String nombre);

	List<Granja> findDistinctByEmpresa_IdIn(Collection<Long> empresaIds);
}
