package com.example.medicion_cloro_api.medicion;

import java.time.LocalDateTime;

public record MedicionRevisionResponse(Long id, MedicionRevision.Tipo tipo, String actor,
        LocalDateTime fechaUtc, MedicionResponse anterior, MedicionResponse posterior) {}
