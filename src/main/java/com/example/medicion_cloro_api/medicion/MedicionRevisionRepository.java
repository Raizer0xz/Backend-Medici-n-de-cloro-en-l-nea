package com.example.medicion_cloro_api.medicion;

import java.util.List;
import org.springframework.data.repository.Repository;

public interface MedicionRevisionRepository extends Repository<MedicionRevision, Long> {
    MedicionRevision save(MedicionRevision revision);
    List<MedicionRevision> findAllByMedicionIdOrderByIdDesc(Long medicionId);
    boolean existsByPuntoAnteriorIdOrPuntoPosteriorId(Long anterior, Long posterior);
}
