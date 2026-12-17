package com.example.medicion_cloro_api.medicion;

import com.example.medicion_cloro_api.common.ResourceNotFoundException;
import com.example.medicion_cloro_api.punto.PuntoService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

@Service
@RequiredArgsConstructor
public class MedicionRevisionService {
    private final MedicionRevisionRepository repository;
    private final PuntoService puntoService;
    private final MedicionRepository medicionRepository;
    private final JsonMapper json;

    void registrar(MedicionRevision.Tipo tipo, String actor, MedicionResponse anterior, MedicionResponse posterior) {
        repository.save(new MedicionRevision(anterior.id(), anterior.puntoId(),
                posterior == null ? null : posterior.puntoId(), tipo, actor,
                json.writeValueAsString(anterior), posterior == null ? null : json.writeValueAsString(posterior)));
    }

    @Transactional(readOnly = true)
    public List<MedicionRevisionResponse> listar(Long id, String correo) {
        var revisiones = repository.findAllByMedicionIdOrderByIdDesc(id);
        if (revisiones.isEmpty()) {
            var medicion = medicionRepository.findById(id).orElseThrow(
                    () -> new ResourceNotFoundException("No existe la medición con id " + id + "."));
            puntoService.buscarParaMedicion(medicion.getPunto().getId(), correo);
        }
        return revisiones.stream().map(revision -> {
            puntoService.buscarParaMedicion(revision.getPuntoAnteriorId(), correo);
            if (revision.getPuntoPosteriorId() != null) {
                puntoService.buscarParaMedicion(revision.getPuntoPosteriorId(), correo);
            }
            return new MedicionRevisionResponse(revision.getId(), revision.getTipo(), revision.getActor(),
                    revision.getFechaUtc(), json.readValue(revision.getAnteriorJson(), MedicionResponse.class),
                    revision.getPosteriorJson() == null ? null :
                            json.readValue(revision.getPosteriorJson(), MedicionResponse.class));
        }).toList();
    }
}
