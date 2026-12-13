package com.example.medicion_cloro_api;

import com.example.medicion_cloro_api.alerta.AccionRepository;
import com.example.medicion_cloro_api.alerta.AlertaRepository;
import com.example.medicion_cloro_api.granja.Granja;
import com.example.medicion_cloro_api.granja.GranjaRepository;
import com.example.medicion_cloro_api.medicion.MedicionRepository;
import com.example.medicion_cloro_api.punto.PuntoRepository;
import com.example.medicion_cloro_api.usuario.AuthService;
import com.example.medicion_cloro_api.usuario.LoginRequest;
import com.example.medicion_cloro_api.usuario.RegistroRequest;
import com.example.medicion_cloro_api.usuario.RolUsuario;
import com.example.medicion_cloro_api.usuario.Usuario;
import com.example.medicion_cloro_api.usuario.UsuarioRepository;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"test", "dev"})
class MedicionCloroApiApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private PuntoRepository puntoRepository;

	@Autowired
	private MedicionRepository medicionRepository;

	@Autowired
	private AlertaRepository alertaRepository;

	@Autowired
	private AccionRepository accionRepository;

	@Autowired
	private GranjaRepository granjaRepository;

	@Autowired
	private UsuarioRepository usuarioRepository;

	@Autowired
	private AuthService authService;

	private final JsonMapper jsonMapper = JsonMapper.builder().build();
	private String token;
	private Long granjaId;

	@BeforeEach
	void prepararDatos() {
		accionRepository.deleteAll();
		alertaRepository.deleteAll();
		medicionRepository.deleteAll();
		puntoRepository.deleteAll();
		usuarioRepository.deleteAll();
		granjaRepository.deleteAll();

		Granja granja = granjaRepository.saveAndFlush(new Granja("Granja de pruebas"));
		granjaId = granja.getId();
		authService.registrar(new RegistroRequest(
				"Usuario de prueba",
				"prueba@example.com",
				"Dirección de prueba",
				"ClaveSegura123",
				RolUsuario.OPERARIO,
				Set.of(granjaId)));
		Usuario usuario = usuarioRepository.findByCorreoIgnoreCase("prueba@example.com").orElseThrow();
		usuario.setRol(RolUsuario.JEFATURA);
		usuarioRepository.saveAndFlush(usuario);
		token = authService.iniciarSesion(new LoginRequest("prueba@example.com", "ClaveSegura123")).token();
	}

	@Test
	void permiteCrearListarActualizarYEliminarPuntos() throws Exception {
		MvcResult createResult = mockMvc.perform(post("/api/v1/puntos")
						.header("Authorization", bearer())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"granjaId":%d,"nombre":"Punto norte","ubicacion":"Sector 1","densidad":"Alta","codigo":"P-TEST","galpon":"Galpon 1","tipo":"Bebedero"}
								""".formatted(granjaId)))
				.andExpect(status().isCreated())
				.andReturn();
		long pointId = jsonMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asLong();

		mockMvc.perform(get("/api/v1/puntos").header("Authorization", bearer()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].nombre").value("Punto norte"));

		mockMvc.perform(put("/api/v1/puntos/{id}", pointId)
						.header("Authorization", bearer())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"granjaId":%d,"nombre":"Punto actualizado","ubicacion":"Sector 2","densidad":"Media","codigo":"P-TEST","galpon":"Galpon 1","tipo":"Bebedero"}
								""".formatted(granjaId)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nombre").value("Punto actualizado"));

		mockMvc.perform(delete("/api/v1/puntos/{id}", pointId).header("Authorization", bearer()))
				.andExpect(status().isNoContent());
	}

	@Test
	void medicionesGeneranAlertaYAccionQuePuedeCerrarseConLecturaNormal() throws Exception {
		long pointId = crearPunto("Punto sur");
		mockMvc.perform(post("/api/v1/mediciones")
						.header("Authorization", bearer())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"puntoId":%d,"nivelCloroMgL":1.25}
								""".formatted(pointId)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.estado").value("CRITICO"))
				.andExpect(jsonPath("$.direccion").value("INSUFICIENTE"));

		MvcResult alertResult = mockMvc.perform(get("/api/v1/alertas")
						.header("Authorization", bearer()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].atendida").value(false))
				.andReturn();
		long alertId = jsonMapper.readTree(alertResult.getResponse().getContentAsString()).get(0).get("id").asLong();

		MvcResult actionResult = mockMvc.perform(post("/api/v1/alertas/{id}/acciones", alertId)
						.header("Authorization", bearer())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"descripcion":"Se ajustó la dosificación de cloro.",
								 "clientRequestId":"device-prueba:accion-1"}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.estado").value("ABIERTA"))
				.andReturn();
		long actionId = jsonMapper.readTree(actionResult.getResponse().getContentAsString())
				.get("id").asLong();

		mockMvc.perform(post("/api/v1/alertas/{id}/acciones", alertId)
						.header("Authorization", bearer())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"descripcion":"Se ajustó la dosificación de cloro.",
								 "clientRequestId":"device-prueba:accion-1"}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(actionId));

		mockMvc.perform(post("/api/v1/mediciones")
						.header("Authorization", bearer())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"puntoId":%d,"nivelCloroMgL":4.0}
								""".formatted(pointId)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.estado").value("NORMAL"));

		mockMvc.perform(put("/api/v1/alertas/{id}/cerrar", alertId)
						.header("Authorization", bearer()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.atendida").value(true))
				.andExpect(jsonPath("$.medicionVerificadaId").isNumber());
	}

	@Test
	void rechazaCerrarAlertaSinAccionCorrectiva() throws Exception {
		long pointId = crearPunto("Punto este");
		mockMvc.perform(post("/api/v1/mediciones")
						.header("Authorization", bearer())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"puntoId":%d,"nivelCloroMgL":1.0}
								""".formatted(pointId)))
				.andExpect(status().isCreated());

		MvcResult result = mockMvc.perform(get("/api/v1/alertas")
						.header("Authorization", bearer()))
				.andExpect(status().isOk())
				.andReturn();
		long alertId = jsonMapper.readTree(result.getResponse().getContentAsString()).get(0).get("id").asLong();

		mockMvc.perform(put("/api/v1/alertas/{id}/cerrar", alertId)
						.header("Authorization", bearer()))
				.andExpect(status().isConflict());
	}

	@Test
	void permiteConsultarActualizarYEliminarMedicionNormal() throws Exception {
		long pointId = crearPunto("Punto oeste");
		MvcResult createdResult = mockMvc.perform(post("/api/v1/mediciones")
						.header("Authorization", bearer())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"puntoId":%d,"nivelCloroMgL":4.0}
								""".formatted(pointId)))
				.andExpect(status().isCreated())
				.andReturn();
		long measurementId = jsonMapper.readTree(createdResult.getResponse().getContentAsString())
				.get("id").asLong();

		mockMvc.perform(get("/api/v1/mediciones/{id}", measurementId)
						.header("Authorization", bearer()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.estado").value("NORMAL"));
		mockMvc.perform(get("/api/v1/mediciones").header("Authorization", bearer()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].id").value(measurementId));

		mockMvc.perform(put("/api/v1/mediciones/{id}", measurementId)
						.header("Authorization", bearer())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"puntoId":%d,"nivelCloroMgL":4.5}
								""".formatted(pointId)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nivelCloroMgL").value(4.5));

		mockMvc.perform(delete("/api/v1/mediciones/{id}", measurementId)
						.header("Authorization", bearer()))
				.andExpect(status().isNoContent());
		mockMvc.perform(get("/api/v1/mediciones/{id}", measurementId)
						.header("Authorization", bearer()))
				.andExpect(status().isNotFound());
	}

	@Test
	void rechazaAccesoSinTokenYAMedicionesDeOtraGranja() throws Exception {
		mockMvc.perform(get("/api/v1/puntos"))
				.andExpect(status().isUnauthorized());
		Granja otraGranja = granjaRepository.saveAndFlush(new Granja("Granja ajena"));
		authService.registrar(new RegistroRequest(
				"Otro usuario",
				"otro@example.com",
				"Otra dirección",
				"ClaveSegura123",
				RolUsuario.OPERARIO,
				Set.of(otraGranja.getId())));
		Usuario otroUsuario = usuarioRepository.findByCorreoIgnoreCase("otro@example.com").orElseThrow();
		otroUsuario.setRol(RolUsuario.JEFATURA);
		usuarioRepository.saveAndFlush(otroUsuario);
		String tokenOtraGranja = authService.iniciarSesion(
				new LoginRequest("otro@example.com", "ClaveSegura123")).token();
		long otroPuntoId = jsonMapper.readTree(
				mockMvc.perform(post("/api/v1/puntos")
								.header("Authorization", "Bearer " + tokenOtraGranja)
								.contentType(MediaType.APPLICATION_JSON)
								.content("""
										{"granjaId":%d,"nombre":"Punto aislado","densidad":"Baja","codigo":"P-TEST","galpon":"Galpon 1","tipo":"Bebedero"}
										""".formatted(otraGranja.getId())))
						.andExpect(status().isCreated())
						.andReturn().getResponse().getContentAsString()).get("id").asLong();
		mockMvc.perform(get("/api/v1/puntos/{id}", otroPuntoId)
						.header("Authorization", bearer()))
				.andExpect(status().isForbidden());
	}

	@Test
	void loginInvalidoDevuelve401() throws Exception {
		mockMvc.perform(post("/api/v1/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"correo":"prueba@example.com","clave":"incorrecta"}
								"""))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void documentacionOpenApiDeclaraJwtYDejaPublicoElLogin() throws Exception {
		mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
				.andExpect(jsonPath("$.paths['/api/v1/auth/login'].post.security").doesNotExist())
				.andExpect(jsonPath("$.security[0].bearerAuth").isEmpty());
	}

	@Test
	void rechazaRangoDeCloroDesordenado() throws Exception {
		mockMvc.perform(post("/api/v1/puntos")
						.header("Authorization", bearer())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"granjaId":%d,"nombre":"Rango inválido","densidad":"Media","codigo":"P-TEST","galpon":"Galpon 1","tipo":"Bebedero",
								 "criticoBajo":4,"normalBajo":3,"normalAlto":5,"criticoAlto":6}
								""".formatted(granjaId)))
				.andExpect(status().isConflict());
	}

	@Test
	void rechazaPuntosConNombreVacio() throws Exception {
		mockMvc.perform(post("/api/v1/puntos")
						.header("Authorization", bearer())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"granjaId":%d,"nombre":" ","ubicacion":"Sector 1","densidad":"Alta","codigo":"P-TEST","galpon":"Galpon 1","tipo":"Bebedero"}
								""".formatted(granjaId)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.fields.nombre").exists());
	}

	@Test
	void registroPublicoNoPermiteAsignarseRolPrivilegiado() throws Exception {
		String payload = """
				{"nombre":"Nuevo usuario","correo":"nuevo@example.com","direccion":"Dirección",
				 "clave":"ClaveSegura123","rol":"JEFATURA","granjasIds":[%d]}
				""".formatted(granjaId);
		mockMvc.perform(post("/api/v1/auth/registro")
						.contentType(MediaType.APPLICATION_JSON)
						.content(payload))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.fields.rol").exists());
	}

	private long crearPunto(String nombre) throws Exception {
		MvcResult result = mockMvc.perform(post("/api/v1/puntos")
						.header("Authorization", bearer())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"granjaId":%d,"nombre":"%s","ubicacion":"Sector de prueba","densidad":"Media","codigo":"P-TEST","galpon":"Galpon 1","tipo":"Bebedero"}
								""".formatted(granjaId, nombre)))
				.andExpect(status().isCreated())
				.andReturn();
		return jsonMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
	}

	private String bearer() {
		return "Bearer " + token;
	}
}
