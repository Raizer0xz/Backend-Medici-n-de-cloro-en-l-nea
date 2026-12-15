package com.example.medicion_cloro_api.config;

import com.example.medicion_cloro_api.granja.Granja;
import com.example.medicion_cloro_api.granja.GranjaRepository;
import com.example.medicion_cloro_api.punto.Punto;
import com.example.medicion_cloro_api.punto.PuntoRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("dev")
@RequiredArgsConstructor
public class DatosDemostracionSeeder {

	private final GranjaRepository granjaRepository;
	private final PuntoRepository puntoRepository;

	@Bean
	@org.springframework.core.annotation.Order(10)
	ApplicationRunner cargarDatosDemostracion() {
		return args -> {
			List<String> nombresGranjas = List.of(
					"Granja Los Aromos",
					"Granja El Roble",
					"Granja Santa Rosa");
			List<SeedPunto> puntos = List.of(
					new SeedPunto(1, "Galpón 1 - Bebederos", "4.12"),
					new SeedPunto(1, "Galpón 2 - Bebederos", "2.71"),
					new SeedPunto(1, "Estanque principal", "6.24"),
					new SeedPunto(1, "Sala de proceso", "3.86"),
					new SeedPunto(2, "Galpón 1 - Bebederos", "4.83"),
					new SeedPunto(2, "Galpón 2 - Bebederos", "5.54"),
					new SeedPunto(2, "Estanque principal", "1.76"),
					new SeedPunto(2, "Sala de proceso", "3.28"),
					new SeedPunto(3, "Galpón 1 - Bebederos", "5.23"),
					new SeedPunto(3, "Galpón 2 - Bebederos", "2.84"),
					new SeedPunto(3, "Estanque principal", "6.11"),
					new SeedPunto(3, "Sala de proceso", "4.37"));

			List<Granja> granjas = nombresGranjas.stream()
					.map(nombre -> granjaRepository.findByNombreIgnoreCase(nombre)
							.orElseGet(() -> granjaRepository.save(new Granja(nombre))))
					.toList();

			for (int index = 0; index < puntos.size(); index++) {
				SeedPunto seed = puntos.get(index);
				Granja granja = granjas.get(seed.granjaIndex() - 1);
				String codigo = "P-%02d".formatted(index + 1);
				if (puntoRepository.findFirstByGranja_IdAndCodigo(granja.getId(), codigo).isPresent()) {
					continue;
				}
				Punto punto = new Punto();
				punto.setGranja(granja);
				punto.setNombre(seed.nombre());
				punto.setCodigo(codigo);
				punto.setGalpon(seed.nombre().split(" - ")[0]);
				punto.setTipo(seed.nombre().contains("Estanque") ? "Estanque" : "Bebedero");
				punto.setDensidad("Media");
				punto.setNivelActual(new BigDecimal(seed.nivel()));
				punto.setActualizadoEn(LocalDateTime.now());
				puntoRepository.save(punto);
			}
		};
	}

	private record SeedPunto(int granjaIndex, String nombre, String nivel) {
	}
}
