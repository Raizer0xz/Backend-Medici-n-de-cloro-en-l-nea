package com.example.medicion_cloro_api;

import com.example.medicion_cloro_api.alerta.AccionRepository;
import com.example.medicion_cloro_api.alerta.AlertaRepository;
import com.example.medicion_cloro_api.granja.Granja;
import com.example.medicion_cloro_api.granja.GranjaRepository;
import com.example.medicion_cloro_api.empresa.Empresa;
import com.example.medicion_cloro_api.empresa.EmpresaRepository;
import com.example.medicion_cloro_api.empresa.EmpresaRequest;
import com.example.medicion_cloro_api.empresa.EmpresaService;
import com.example.medicion_cloro_api.granja.GranjaRequest;
import com.example.medicion_cloro_api.granja.GranjaService;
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
import org.springframework.mock.web.MockMultipartFile;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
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
	private EmpresaRepository empresaRepository;

	@Autowired
	private EmpresaService empresaService;

	@Autowired
	private GranjaService granjaService;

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
		empresaRepository.deleteAll();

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
		var empresa = empresaService.crear(new EmpresaRequest("Empresa de roles", null, null, null, null), "jefatura@example.com");
		granjaService.actualizar(granjaId, new GranjaRequest(empresa.id(), "Granja de roles", null, null, null, null), "jefatura@example.com");
		jefaturaToken = tokenPara("jefatura@example.com");
	}

	@Test
	void empresaAdministraGranjasDinamicasYNoPuedeConsultarOtraEmpresa() throws Exception {
		MvcResult companyResult = mockMvc.perform(post("/api/v1/empresas")
					.header("Authorization", bearer(jefaturaToken))
					.contentType(MediaType.APPLICATION_JSON)
					.content("""
						{"nombre":"Empresa QA dinamica","ubicacion":"Zona de pruebas","latitud":-33.45,"longitud":-70.66}
						"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.nombre").value("Empresa QA dinamica"))
				.andReturn();
		long companyId = jsonMapper.readTree(companyResult.getResponse().getContentAsString()).get("id").asLong();
		MvcResult farmResult = mockMvc.perform(post("/api/v1/granjas")
					.header("Authorization", bearer(jefaturaToken))
					.contentType(MediaType.APPLICATION_JSON)
					.content("""
						{"empresaId":%d,"nombre":"Granja QA dinamica","ubicacion":"Sector de prueba","latitud":-33.45,"longitud":-70.66}
						""".formatted(companyId)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.empresaNombre").value("Empresa QA dinamica"))
				.andReturn();
		long farmId = jsonMapper.readTree(farmResult.getResponse().getContentAsString()).get("id").asLong();
		mockMvc.perform(get("/api/v1/granjas").header("Authorization", bearer(jefaturaToken)))
				.andExpect(status().isOk()).andExpect(jsonPath("$[?(@.id == %d)]".formatted(farmId)).exists());

		Empresa unrelated = empresaRepository.saveAndFlush(new Empresa("Empresa QA aislada"));
		mockMvc.perform(get("/api/v1/empresas").header("Authorization", bearer(jefaturaToken)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[?(@.id == %d)]".formatted(unrelated.getId())).doesNotExist());
		mockMvc.perform(post("/api/v1/granjas")
					.header("Authorization", bearer(jefaturaToken))
					.contentType(MediaType.APPLICATION_JSON)
					.content("""
						{"empresaId":%d,"nombre":"Granja no autorizada"}
						""".formatted(unrelated.getId())))
				.andExpect(status().isForbidden());
	}

	@Test
	void administracionDeEmpresaListaTodasSusGranjasYNoLasDeOtraEmpresa() throws Exception {
		Empresa propia = empresaRepository.findDistinctByAdministradores_CorreoIgnoreCase("jefatura@example.com")
				.stream().findFirst().orElseThrow();
		Granja segunda = granjaRepository.saveAndFlush(new Granja("Segunda granja autorizada", propia));
		Empresa ajena = empresaRepository.saveAndFlush(new Empresa("Empresa ajena de prueba"));
		granjaRepository.saveAndFlush(new Granja("Granja ajena de prueba", ajena));

		mockMvc.perform(get("/api/v1/granjas").header("Authorization", bearer(jefaturaToken)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[?(@.id == %d)]".formatted(granjaId)).exists())
				.andExpect(jsonPath("$[?(@.id == %d)]".formatted(segunda.getId())).exists())
				.andExpect(jsonPath("$[?(@.nombre == 'Granja ajena de prueba')]").doesNotExist());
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
	void reintentoConPrecisionGpsDelDispositivoNoDuplicaLaMedicion() throws Exception {
		String clave = UUID.randomUUID().toString();
		String datos = """
				{"puntoId":%d,"nivelCloroMgL":4.0,"latitud":-33.456789123,"longitud":-70.123456789,
				 "precisionGpsMetros":5.125,"fechaHora":"2026-12-12T13:01:10.123456789","temperaturaAguaC":19.8}
				""".formatted(crearPunto());
		for (int intento = 0; intento < 2; intento++) {
			mockMvc.perform(post("/api/v1/mediciones")
							.header("Authorization", bearer(jefaturaToken)).header("Idempotency-Key", clave)
							.contentType(MediaType.APPLICATION_JSON).content(datos))
					.andExpect(status().isCreated())
					.andExpect(jsonPath("$.latitud").value(-33.4567891))
					.andExpect(jsonPath("$.longitud").value(-70.1234568))
					.andExpect(jsonPath("$.precisionGpsMetros").value(5.13));
		}
		mockMvc.perform(post("/api/v1/mediciones")
						.header("Authorization", bearer(jefaturaToken)).header("Idempotency-Key", clave)
						.contentType(MediaType.APPLICATION_JSON).content(datos.replace("5.125", "6.125")))
				.andExpect(status().isConflict());
		mockMvc.perform(get("/api/v1/mediciones").header("Authorization", bearer(jefaturaToken)))
				.andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
	}

	@Test
	void conservaRevisionesDeEdicionYEliminacionConAccesoPorGranja() throws Exception {
		long puntoId = crearPunto();
		long medicionId = crearMedicion(puntoId, 4.0);
		mockMvc.perform(get("/api/v1/mediciones/{id}/revisiones", medicionId)
						.header("Authorization", bearer(jefaturaToken)))
				.andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
		mockMvc.perform(put("/api/v1/mediciones/{id}", medicionId)
						.header("Authorization", bearer(jefaturaToken)).contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"puntoId":%d,"nivelCloroMgL":4.5,"observaciones":"Corrección de prueba"}
								""".formatted(puntoId)))
				.andExpect(status().isOk());
		mockMvc.perform(delete("/api/v1/mediciones/{id}", medicionId)
						.header("Authorization", bearer(jefaturaToken)))
				.andExpect(status().isNoContent());
		mockMvc.perform(get("/api/v1/mediciones/{id}/revisiones", medicionId)
						.header("Authorization", bearer(jefaturaToken)))
				.andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2))
				.andExpect(jsonPath("$[0].tipo").value("ELIMINACION"))
				.andExpect(jsonPath("$[0].anterior.nivelCloroMgL").value(4.5))
				.andExpect(jsonPath("$[1].tipo").value("EDICION"))
				.andExpect(jsonPath("$[1].actor").value("jefatura@example.com"))
				.andExpect(jsonPath("$[1].anterior.nivelCloroMgL").value(4.0))
				.andExpect(jsonPath("$[1].posterior.nivelCloroMgL").value(4.5));
		Granja otra = granjaRepository.saveAndFlush(new Granja("Granja sin acceso"));
		authService.registrar(new RegistroRequest("Operario aislado", "aislado@example.com", "Dirección",
				"ClaveSegura123", RolUsuario.OPERARIO, Set.of(otra.getId())));
		mockMvc.perform(get("/api/v1/mediciones/{id}/revisiones", medicionId)
						.header("Authorization", bearer(tokenPara("aislado@example.com"))))
				.andExpect(status().isForbidden());
		mockMvc.perform(get("/api/v1/mediciones/{id}/revisiones", medicionId))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(delete("/api/v1/puntos/{id}", puntoId)
						.header("Authorization", bearer(jefaturaToken)))
				.andExpect(status().isConflict());
	}

	@Test
	void editarUnaMedicionAntiguaYEliminarLaUltimaRecalculaElNivelDelPunto() throws Exception {
		long puntoId = crearPunto();
		Long anterior = null;
		Long ultima = null;
		for (int dia = 1; dia <= 2; dia++) {
			var respuesta = mockMvc.perform(post("/api/v1/mediciones")
							.header("Authorization", bearer(jefaturaToken)).contentType(MediaType.APPLICATION_JSON)
							.content("""
									{"puntoId":%d,"nivelCloroMgL":%s,"fechaHora":"2026-12-0%dT12:00:00"}
									""".formatted(puntoId, dia == 1 ? "3.5" : "4.5", dia)))
					.andExpect(status().isCreated()).andReturn();
			long id = jsonMapper.readTree(respuesta.getResponse().getContentAsString()).get("id").asLong();
			if (dia == 1) anterior = id;
			else ultima = id;
		}
		mockMvc.perform(put("/api/v1/mediciones/{id}", anterior)
						.header("Authorization", bearer(jefaturaToken)).contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"puntoId":%d,"nivelCloroMgL":4.0}
								""".formatted(puntoId)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nivelCloroMgL").value(4.0));
		mockMvc.perform(get("/api/v1/puntos/{id}", puntoId).header("Authorization", bearer(jefaturaToken)))
				.andExpect(jsonPath("$.nivelActual").value(4.5));
		mockMvc.perform(delete("/api/v1/mediciones/{id}", ultima).header("Authorization", bearer(jefaturaToken)))
				.andExpect(status().isNoContent());
		mockMvc.perform(get("/api/v1/puntos/{id}", puntoId).header("Authorization", bearer(jefaturaToken)))
				.andExpect(jsonPath("$.nivelActual").value(4.0));
	}

	@Test
	void codigoDeRecuperacionEsDeUnSoloUsoYRevocaLaSesionAnterior() throws Exception {
		String rutaCodigo = "/api/v1/usuarios/perfil/codigo-recuperacion";
		mockMvc.perform(post(rutaCodigo).header("Authorization", bearer(jefaturaToken))
						.contentType(MediaType.APPLICATION_JSON).content("{\"clave\":\"Incorrecta123\"}"))
				.andExpect(status().isUnauthorized());
		MvcResult creado = mockMvc.perform(post(rutaCodigo).header("Authorization", bearer(jefaturaToken))
						.contentType(MediaType.APPLICATION_JSON).content("{\"clave\":\"ClaveSegura123\"}"))
				.andExpect(status().isOk()).andReturn();
		String codigo = jsonMapper.readTree(creado.getResponse().getContentAsString()).get("codigo").asText();
		String cambio = """
				{"correo":"jefatura@example.com","codigo":"%s","claveNueva":"NuevaClave123"}
				""".formatted(codigo);
		mockMvc.perform(post("/api/v1/auth/recuperar-clave")
						.contentType(MediaType.APPLICATION_JSON).content(cambio))
				.andExpect(status().isNoContent());
		mockMvc.perform(post("/api/v1/auth/recuperar-clave")
						.contentType(MediaType.APPLICATION_JSON).content(cambio))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(get("/api/v1/usuarios/perfil").header("Authorization", bearer(jefaturaToken)))
				.andExpect(status().isUnauthorized());
		var sesion = authService.iniciarSesion(new LoginRequest("jefatura@example.com", "NuevaClave123"));
		mockMvc.perform(get("/api/v1/usuarios/perfil").header("Authorization", bearer(sesion.token())))
				.andExpect(status().isOk());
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
							{"nombre":"Nuevo nombre","direccion":"Nueva direccion","telefono":"+56912345678"}
								"""))
				.andExpect(status().isOk());
		mockMvc.perform(get(perfil).header("Authorization", bearer(jefaturaToken)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nombre").value("Nuevo nombre"))
				.andExpect(jsonPath("$.direccion").value("Nueva direccion"))
				.andExpect(jsonPath("$.telefono").value("+56912345678"))
				.andExpect(jsonPath("$.rol").value("JEFATURA"));
	}

	@Test
	void fotoDePerfilSePuedeActualizarConsultarYEliminarSoloDesdeLaSesionPropia() throws Exception {
		byte[] png = java.util.Base64.getDecoder().decode("iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+jZ8sAAAAASUVORK5CYII=");
		MockMultipartFile image = new MockMultipartFile("archivo", "perfil.png", "image/png", png);
		mockMvc.perform(multipart("/api/v1/usuarios/perfil/foto").file(image)
					.with(request -> { request.setMethod("PUT"); return request; })
					.header("Authorization", bearer(jefaturaToken)))
				.andExpect(status().isNoContent());
		mockMvc.perform(get("/api/v1/usuarios/perfil/foto").header("Authorization", bearer(jefaturaToken)))
				.andExpect(status().isOk())
				.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content().contentType("image/png"));
		mockMvc.perform(delete("/api/v1/usuarios/perfil/foto").header("Authorization", bearer(jefaturaToken)))
				.andExpect(status().isNoContent());
		mockMvc.perform(get("/api/v1/usuarios/perfil/foto").header("Authorization", bearer(jefaturaToken)))
				.andExpect(status().isNotFound());
	}

	@Test
	void destinatariosSonPrivadosPorCuentaYValidanCanales() throws Exception {
		MvcResult creado = mockMvc.perform(post("/api/v1/usuarios/perfil/destinatarios")
					.header("Authorization", bearer(jefaturaToken)).contentType(MediaType.APPLICATION_JSON)
					.content("""
							{"nombre":"Supervisora QA","correo":"supervision@example.com","whatsapp":"+56912345678",
							 "recibeMediciones":true,"recibeInformes":true,"recibeAlertas":true,
							 "correoHabilitado":true,"whatsappHabilitado":true}
							"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.nombre").value("Supervisora QA"))
				.andReturn();
		long id = jsonMapper.readTree(creado.getResponse().getContentAsString()).get("id").asLong();
		mockMvc.perform(get("/api/v1/usuarios/perfil/destinatarios").header("Authorization", bearer(jefaturaToken)))
				.andExpect(status().isOk()).andExpect(jsonPath("$[0].correo").value("supervision@example.com"));
		mockMvc.perform(post("/api/v1/usuarios/perfil/destinatarios")
					.header("Authorization", bearer(jefaturaToken)).contentType(MediaType.APPLICATION_JSON)
					.content("""
							{"nombre":"Sin contacto","correo":null,"whatsapp":null,
							 "recibeMediciones":true,"recibeInformes":false,"recibeAlertas":false,
							 "correoHabilitado":false,"whatsappHabilitado":false}
							"""))
				.andExpect(status().isBadRequest());

		var otraCuenta = authService.registrar(new RegistroRequest("Otro operario", "otro@example.com", "Dirección",
				"ClaveSegura123", RolUsuario.OPERARIO, Set.of(granjaId)));
		mockMvc.perform(get("/api/v1/usuarios/perfil/destinatarios").header("Authorization", bearer(otraCuenta.token())))
				.andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
		mockMvc.perform(delete("/api/v1/usuarios/perfil/destinatarios/{id}", id)
					.header("Authorization", bearer(otraCuenta.token())))
				.andExpect(status().isNotFound());
		mockMvc.perform(delete("/api/v1/usuarios/perfil/destinatarios/{id}", id)
					.header("Authorization", bearer(jefaturaToken)))
				.andExpect(status().isNoContent());
	}

	@Test
	void cambioDeCorreoYClaveVerificaLaClaveActualYEntregaUnaSesionRenovada() throws Exception {
		String ruta = "/api/v1/usuarios/perfil/credenciales";
		mockMvc.perform(put(ruta).header("Authorization", bearer(jefaturaToken))
					.contentType(MediaType.APPLICATION_JSON)
					.content("""
							{"claveActual":"incorrecta","correoNuevo":"jefatura-nueva@example.com","claveNueva":"NuevaClaveSegura123"}
							"""))
				.andExpect(status().isUnauthorized());

		MvcResult changed = mockMvc.perform(put(ruta).header("Authorization", bearer(jefaturaToken))
					.contentType(MediaType.APPLICATION_JSON)
					.content("""
							{"claveActual":"ClaveSegura123","correoNuevo":"Jefatura-Nueva@Example.com","claveNueva":"NuevaClaveSegura123"}
							"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.usuario.correo").value("jefatura-nueva@example.com"))
				.andExpect(jsonPath("$.usuario.rol").value("JEFATURA"))
				.andReturn();

		String tokenNuevo = jsonMapper.readTree(changed.getResponse().getContentAsString()).get("token").asText();
		mockMvc.perform(get("/api/v1/usuarios/perfil").header("Authorization", bearer(jefaturaToken)))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(get("/api/v1/usuarios/perfil").header("Authorization", bearer(tokenNuevo)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.correo").value("jefatura-nueva@example.com"));
		mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
					.content("""
							{"correo":"jefatura@example.com","clave":"NuevaClaveSegura123"}
							"""))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
					.content("""
							{"correo":"jefatura-nueva@example.com","clave":"NuevaClaveSegura123"}
							"""))
				.andExpect(status().isOk());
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
						.header("Authorization", bearer(jefaturaToken))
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
								{"granjaId":%d,"nombre":"Punto de roles","ubicacion":"Sector de prueba","densidad":"Media","codigo":"P-TEST","galpon":"Galpon 1","tipo":"Bebedero"}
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
