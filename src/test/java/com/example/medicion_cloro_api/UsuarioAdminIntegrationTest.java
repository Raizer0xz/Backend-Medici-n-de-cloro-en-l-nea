package com.example.medicion_cloro_api;

import com.example.medicion_cloro_api.empresa.Empresa;
import com.example.medicion_cloro_api.empresa.EmpresaRepository;
import com.example.medicion_cloro_api.alerta.AccionRepository;
import com.example.medicion_cloro_api.alerta.AlertaRepository;
import com.example.medicion_cloro_api.granja.Granja;
import com.example.medicion_cloro_api.granja.GranjaRepository;
import com.example.medicion_cloro_api.medicion.MedicionRepository;
import com.example.medicion_cloro_api.punto.PuntoRepository;
import com.example.medicion_cloro_api.usuario.LoginRequest;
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
import org.springframework.security.crypto.password.PasswordEncoder;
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
class UsuarioAdminIntegrationTest {
	private static final String PASSWORD = UUID.randomUUID() + "Aa1!";
	@Autowired MockMvc mockMvc;
	@Autowired EmpresaRepository empresaRepository;
	@Autowired GranjaRepository granjaRepository;
	@Autowired UsuarioRepository usuarioRepository;
	@Autowired AccionRepository accionRepository;
	@Autowired AlertaRepository alertaRepository;
	@Autowired MedicionRepository medicionRepository;
	@Autowired PuntoRepository puntoRepository;
	@Autowired PasswordEncoder passwordEncoder;
	private final JsonMapper json = JsonMapper.builder().build();
	private Empresa empresaA;
	private Empresa empresaB;
	private Granja granjaA1;
	private Granja granjaA2;
	private Granja granjaB1;
	private Long trabajadorId;
	private String adminAToken;
	private String adminBToken;
	private String platformToken;

	@BeforeEach
	void preparar() throws Exception {
		accionRepository.deleteAll();
		alertaRepository.deleteAll();
		medicionRepository.deleteAll();
		puntoRepository.deleteAll();
		usuarioRepository.deleteAll();
		granjaRepository.deleteAll();
		empresaRepository.deleteAll();
		empresaA = empresaRepository.saveAndFlush(new Empresa("QA Tenant A"));
		empresaB = empresaRepository.saveAndFlush(new Empresa("QA Tenant B"));
		granjaA1 = granjaRepository.saveAndFlush(new Granja("QA A Norte", empresaA));
		granjaA2 = granjaRepository.saveAndFlush(new Granja("QA A Sur", empresaA));
		granjaB1 = granjaRepository.saveAndFlush(new Granja("QA B Centro", empresaB));
		Usuario adminA = usuario("admin-a@example.test", RolUsuario.ADMINISTRADOR, Set.of(empresaA), Set.of(granjaA1, granjaA2));
		Usuario adminB = usuario("admin-b@example.test", RolUsuario.ADMINISTRADOR, Set.of(empresaB), Set.of(granjaB1));
		Usuario trabajador = usuario("operario-a@example.test", RolUsuario.OPERARIO, Set.of(empresaA), Set.of(granjaA1));
		trabajadorId = trabajador.getId();
		Usuario plataforma = usuario("platform@example.test", RolUsuario.ADMINISTRADOR_PLATAFORMA, Set.of(), Set.of());
		adminAToken = iniciar("admin-a@example.test");
		adminBToken = iniciar("admin-b@example.test");
		platformToken = iniciar("platform@example.test");
	}

	@Test
	void listaYActualizaAsignacionesSinCruzarEmpresasNiEscalarRoles() throws Exception {
		mockMvc.perform(get("/api/v1/usuarios").param("empresaId", String.valueOf(empresaA.getId()))
				.header("Authorization", bearer(adminAToken)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[?(@.correo == 'operario-a@example.test')].granjas.length()").value(1))
			.andExpect(jsonPath("$[?(@.correo == 'admin-b@example.test')]").isEmpty());

		mockMvc.perform(put("/api/v1/usuarios/{id}/granjas", trabajadorId)
				.header("Authorization", bearer(adminAToken)).contentType(MediaType.APPLICATION_JSON)
				.content("{\"empresaId\":" + empresaA.getId() + ",\"granjasIds\":[" + granjaA1.getId() + "," + granjaA2.getId() + "]}"))
			.andExpect(status().isOk()).andExpect(jsonPath("$.granjas.length()").value(2));

		mockMvc.perform(put("/api/v1/usuarios/{id}/granjas", trabajadorId)
				.header("Authorization", bearer(adminAToken)).contentType(MediaType.APPLICATION_JSON)
				.content("{\"empresaId\":" + empresaA.getId() + ",\"granjasIds\":[" + granjaB1.getId() + "]}"))
			.andExpect(status().isForbidden());

		mockMvc.perform(put("/api/v1/usuarios/{id}/rol", trabajadorId)
				.header("Authorization", bearer(adminAToken)).contentType(MediaType.APPLICATION_JSON)
				.content("{\"empresaId\":" + empresaA.getId() + ",\"rol\":\"ADMINISTRADOR\"}"))
			.andExpect(status().isForbidden());

		mockMvc.perform(get("/api/v1/usuarios").param("empresaId", String.valueOf(empresaA.getId()))
				.header("Authorization", bearer(adminBToken)))
			.andExpect(status().isForbidden());
	}

	@Test
	void administradorDeUnaEmpresaNoCambiaElRolGlobalDeUsuarioCompartido() throws Exception {
		Usuario compartido = usuario("compartido@example.test", RolUsuario.OPERARIO,
				Set.of(empresaA, empresaB), Set.of(granjaA1, granjaB1));

		mockMvc.perform(put("/api/v1/usuarios/{id}/rol", compartido.getId())
				.header("Authorization", bearer(adminAToken)).contentType(MediaType.APPLICATION_JSON)
				.content("{\"empresaId\":" + empresaA.getId() + ",\"rol\":\"SUPERVISOR\"}"))
			.andExpect(status().isForbidden());

		mockMvc.perform(get("/api/v1/usuarios").param("empresaId", String.valueOf(empresaB.getId()))
				.header("Authorization", bearer(adminBToken)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[?(@.correo == 'compartido@example.test')].rol")
					.value(org.hamcrest.Matchers.contains("OPERARIO")));

		mockMvc.perform(put("/api/v1/usuarios/{id}/rol", compartido.getId())
				.header("Authorization", bearer(platformToken)).contentType(MediaType.APPLICATION_JSON)
				.content("{\"empresaId\":" + empresaA.getId() + ",\"rol\":\"SUPERVISOR\"}"))
			.andExpect(status().isOk());
	}

	@Test
	void administradorNoPuedeAsignarGranjasAUsuarioDeOtraEmpresa() throws Exception {
		Usuario externo = usuario("operario-b@example.test", RolUsuario.OPERARIO,
				Set.of(empresaB), Set.of(granjaB1));

		mockMvc.perform(put("/api/v1/usuarios/{id}/granjas", externo.getId())
				.header("Authorization", bearer(adminAToken)).contentType(MediaType.APPLICATION_JSON)
				.content("{\"empresaId\":" + empresaA.getId() + ",\"granjasIds\":[" + granjaA1.getId() + "]}"))
			.andExpect(status().isForbidden());

		mockMvc.perform(get("/api/v1/usuarios").param("empresaId", String.valueOf(empresaB.getId()))
				.header("Authorization", bearer(adminBToken)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[?(@.correo == 'operario-b@example.test')].granjas.length()").value(1));
		mockMvc.perform(get("/api/v1/usuarios").param("empresaId", String.valueOf(empresaA.getId()))
				.header("Authorization", bearer(adminAToken)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[?(@.correo == 'operario-b@example.test')]").isEmpty());
	}

	@Test
	void administradorPrincipalVeEmpresasYPuedeCrearlasPeroElAdministradorEmpresaNo() throws Exception {
		mockMvc.perform(get("/api/v1/empresas").header("Authorization", bearer(platformToken)))
			.andExpect(status().isOk()).andExpect(jsonPath("$[?(@.nombre == 'QA Tenant A')]").exists())
			.andExpect(jsonPath("$[?(@.nombre == 'QA Tenant B')]").exists());
		mockMvc.perform(get("/api/v1/granjas").header("Authorization", bearer(platformToken)))
			.andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(3));
		mockMvc.perform(post("/api/v1/empresas").header("Authorization", bearer(adminAToken))
				.contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"No autorizada\"}"))
			.andExpect(status().isForbidden());
		mockMvc.perform(post("/api/v1/empresas").header("Authorization", bearer(platformToken))
				.contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"QA Tenant C\"}"))
			.andExpect(status().isCreated());
		mockMvc.perform(post("/api/v1/auth/registro").header("Authorization", bearer(platformToken))
				.contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"Elevated\",\"correo\":\"elevated@example.test\",\"direccion\":\"QA\",\"clave\":\"" + PASSWORD + "\",\"rol\":\"ADMINISTRADOR_PLATAFORMA\",\"granjasIds\":[" + granjaA1.getId() + "]}"))
			.andExpect(status().isForbidden());
	}

	private Usuario usuario(String correo, RolUsuario rol, Set<Empresa> empresas, Set<Granja> granjas) {
		Usuario usuario;
		try {
			var constructor = Usuario.class.getDeclaredConstructor();
			constructor.setAccessible(true);
			usuario = constructor.newInstance();
		} catch (ReflectiveOperationException error) {
			throw new IllegalStateException("No se pudo crear usuario de prueba", error);
		}
		usuario.setNombre(correo);
		usuario.setCorreo(correo);
		usuario.setDireccion("Entorno QA");
		usuario.setClaveHash(passwordEncoder.encode(PASSWORD));
		usuario.setRol(rol);
		usuario.asignarGranjas(granjas);
		usuario.reemplazarEmpresas(empresas);
		return usuarioRepository.saveAndFlush(usuario);
	}

	private String iniciar(String correo) throws Exception {
		MvcResult result = mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content(json.writeValueAsString(new LoginRequest(correo, PASSWORD))))
			.andExpect(status().isOk()).andReturn();
		JsonNode response = json.readTree(result.getResponse().getContentAsString());
		return response.get("token").asText();
	}
	private String bearer(String token) { return "Bearer " + token; }
}
