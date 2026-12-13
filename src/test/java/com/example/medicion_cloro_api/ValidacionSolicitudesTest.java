package com.example.medicion_cloro_api;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.medicion_cloro_api.medicion.MedicionRequest;
import com.example.medicion_cloro_api.punto.PuntoRequest;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class ValidacionSolicitudesTest {

	private static Validator validator;

	@BeforeAll
	static void crearValidador() {
		validator = Validation.buildDefaultValidatorFactory().getValidator();
	}

	@Test
	void rechazaMedicionesFueraDelRangoAdmitido() {
		var negativa = new MedicionRequest(1L, new BigDecimal("-0.001"), null);
		var superior = new MedicionRequest(1L, new BigDecimal("20.001"), null);
		var valida = new MedicionRequest(1L, new BigDecimal("20.000"), null);

		assertFalse(validator.validate(negativa).isEmpty());
		assertFalse(validator.validate(superior).isEmpty());
		assertTrue(validator.validate(valida).isEmpty());
	}

	@Test
	void requiereLosDatosMinimosDelPunto() {
		var invalida = new PuntoRequest(1L, "", null, "", "", "", "", null, null, null, null);
		var valida = new PuntoRequest(1L, "Punto 1", null, "Agua", "P-1", "Galpón 1", "Bebedero",
				new BigDecimal("2"), new BigDecimal("3"), new BigDecimal("5"), new BigDecimal("6"));

		assertFalse(validator.validate(invalida).isEmpty());
		assertTrue(validator.validate(valida).isEmpty());
	}
}
