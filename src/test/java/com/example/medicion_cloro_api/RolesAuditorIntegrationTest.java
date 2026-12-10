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
import java.util.UUID;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"test", "dev"})
class RolesAuditorIntegrationTest {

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
	private String jefaturaToken;
	private Long granjaId;

	@BeforeEach
	void prepararDatos() {
		accionRepository.deleteAll();
		alertaRepository.deleteAll();
		medicionRepository.deleteAll();
		puntoRepository.deleteAll();
		usuarioRepository.deleteAll();
		granjaRepository.deleteAll();

		Granja granja = granjaRepository.saveAndFlush(new Granja("Granja de roles"));
		granjaId = granja.getId();
		authService.registrar(new RegistroRequest(
				"Jefatura de prueba",
				"jefatura@example.com",
				"Dirección",
				"ClaveSegura123",
				RolUsuario.OPERARIO,
				Set.of(granjaId)));
		Usuario jefatura = usuarioRepository.findByCorreoIgnoreCase("jefatura@example.com").orElseThrow();
		jefatura.setRol(RolUsuario.JEFATURA);
		usuarioRepository.saveAndFlush(jefatura);
		jefaturaToken = tokenPara("jefatura@example.com");
	}

	@Test
	void reintentoDeMedicionDevuelveElMismoRegistroYNoRecreaLaAlerta() throws Exception {
		long puntoId = crearPunto();
		String clave = UUID.randomUUID().toString();
		String contenido = """
				{"puntoId":%d,"nivelCloroMgL":1.25}
				""".formatted(puntoId);
		var primera = mockMvc.perform(post("/api/v1/mediciones")
						.header("Authorization", bearer(jefaturaToken))
						.header("Idempotency-Key", clave)
						.contentType(MediaType.APPLICATION_JSON).content(contenido))
				.andExpect(status().isCreated())
				.andReturn();
		long id = jsonMapper.readTree(primera.getResponse().getContentAsString()).get("id").asLong();

		mockMvc.perform(post("/api/v1/mediciones")
						.header("Authorization", bearer(jefaturaToken))
						.header("Idempotency-Key", clave)
						.contentType(MediaType.APPLICATION_JSON).content(contenido))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(id));
		mockMvc.perform(post("/api/v1/mediciones")
						.header("Authorization", bearer(jefaturaToken))
						.header("Idempotency-Key", clave)
						.contentType(MediaType.APPLICATION_JSON).content(contenido.replace("1.25", "2.25")))
				.andExpect(status().isConflict());
		mockMvc.perform(get("/api/v1/mediciones").param("puntoId", String.valueOf(puntoId))
						.header("Authorization", bearer(jefaturaToken)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].id").value(id));
		mockMvc.perform(get("/api/v1/alertas").header("Authorization", bearer(jefaturaToken)))
				.andExpect(jsonPath("$.length()").value(1));
	}

	@Test
	void perfilRequiereSesionYLosCambiosSeGuardanEnLaCuentaAutenticada() throws Exception {
		String perfil = "/api/v1/usuarios/perfil";
		mockMvc.perform(get(perfil)).andExpect(status().isUnauthorized());
		mockMvc.perform(put(perfil).header("Authorization", bearer(jefaturaToken))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"nombre":" ","direccion":"Nueva direccion"}
								"""))
				.andExpect(status().isBadRequest());
		mockMvc.perform(put(perfil).header("Authorization", bearer(jefaturaToken))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"nombre":"Nuevo nombre","direccion":"Nueva direccion"}
								"""))
				.andExpect(status().isOk());
		mockMvc.perform(get(perfil).header("Authorization", bearer(jefaturaToken)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nombre").value("Nuevo nombre"))
				.andExpect(jsonPath("$.direccion").value("Nueva direccion"))
				.andExpect(jsonPath("$.rol").value("JEFATURA"));
	}

	@Test
	void auditorPuedeConsultarPeroNoModificarMedicionesNiAlertas() throws Exception {
		long puntoId = crearPunto();
		long medicionId = crearMedicion(puntoId, 1.0);
		MvcResult alertResult = mockMvc.perform(get("/api/v1/alertas").header("Authorization", bearer(jefaturaToken)))
				.andExpect(status().isOk())
				.andReturn();
		long alertaId = jsonMapper.readTree(alertResult.getResponse().getContentAsString()).get(0).get("id").asLong();

		MvcResult registroResult = mockMvc.perform(post("/api/v1/auth/registro")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"nombre":"Auditor","correo":"auditor@example.com","direccion":"Dirección",
								 "clave":"ClaveSegura123","rol":"AUDITOR","granjasIds":[%d]}
								""".formatted(granjaId)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.usuario.rol").value("AUDITOR"))
				.andReturn();
		String auditorToken = jsonMapper.readTree(registroResult.getResponse().getContentAsString())
				.get("token").asText();

		mockMvc.perform(get("/api/v1/puntos").header("Authorization", bearer(auditorToken)))
				.andExpect(status().isOk());
		mockMvc.perform(get("/api/v1/mediciones").header("Authorization", bearer(auditorToken)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].id").value(medicionId));
		mockMvc.perform(get("/api/v1/alertas").header("Authorization", bearer(auditorToken)))
				.andExpect(status().isOk());

		mockMvc.perform(post("/api/v1/mediciones")
						.header("Authorization", bearer(auditorToken))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"puntoId":%d,"nivelCloroMgL":4.0}
								""".formatted(puntoId)))
				.andExpect(status().isForbidden());
		mockMvc.perform(put("/api/v1/mediciones/{id}", medicionId)
						.header("Authorization", bearer(auditorToken))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"puntoId":%d,"nivelCloroMgL":4.0}
								""".formatted(puntoId)))
				.andExpect(status().isForbidden());
		mockMvc.perform(post("/api/v1/alertas/{id}/acciones", alertaId)
						.header("Authorization", bearer(auditorToken))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"descripcion":"Acción no permitida"}
								"""))
				.andExpect(status().isForbidden());
		mockMvc.perform(put("/api/v1/alertas/{id}/cerrar", alertaId)
						.header("Authorization", bearer(auditorToken)))
				.andExpect(status().isForbidden());
	}

	@Test
	void operarioPuedeEditarMedicionesDeUnaGranjaAsignada() throws Exception {
		long puntoId = crearPunto();
		long medicionId = crearMedicion(puntoId, 4.0);
		authService.registrar(new RegistroRequest(
				"Operario de prueba",
				"operario@example.com",
				"Dirección",
				"ClaveSegura123",
				RolUsuario.OPERARIO,
				Set.of(granjaId)));
		String operarioToken = tokenPara("operario@example.com");

		mockMvc.perform(put("/api/v1/mediciones/{id}", medicionId)
						.header("Authorization", bearer(operarioToken))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"puntoId":%d,"nivelCloroMgL":4.5}
								""".formatted(puntoId)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nivelCloroMgL").value(4.5));
	}

	private long crearPunto() throws Exception {
		MvcResult result = mockMvc.perform(post("/api/v1/puntos")
						.header("Authorization", bearer(jefaturaToken))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"granjaId":%d,"nombre":"Punto de roles","ubicacion":"Sector de prueba","densidad":"Media"}
								""".formatted(granjaId)))
				.andExpect(status().isCreated())
				.andReturn();
		return jsonMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
	}

	private long crearMedicion(long puntoId, double nivel) throws Exception {
		MvcResult result = mockMvc.perform(post("/api/v1/mediciones")
						.header("Authorization", bearer(jefaturaToken))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"puntoId":%d,"nivelCloroMgL":%s}
								""".formatted(puntoId, nivel)))
				.andExpect(status().isCreated())
				.andReturn();
		return jsonMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
	}

	private String tokenPara(String correo) {
		return authService.iniciarSesion(new LoginRequest(correo, "ClaveSegura123")).token();
	}

	private String bearer(String token) {
		return "Bearer " + token;
	}
}
