package com.example.medicion_cloro_api.usuario;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.medicion_cloro_api.common.ConflictException;
import com.example.medicion_cloro_api.common.ResourceNotFoundException;
import com.example.medicion_cloro_api.empresa.Empresa;
import com.example.medicion_cloro_api.granja.Granja;
import com.example.medicion_cloro_api.granja.GranjaRepository;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

class AuthServiceTest {
    private final UsuarioRepository usuarios = mock(UsuarioRepository.class);
    private final GranjaRepository granjas = mock(GranjaRepository.class);
    private final BCryptPasswordEncoder claves = new BCryptPasswordEncoder(4);
    private final JwtService jwt = new JwtService(Base64.getEncoder().encodeToString(
            "clave-ficticia-exclusiva-de-pruebas-123456".getBytes(StandardCharsets.UTF_8)));
    private final AuthService servicio = new AuthService(usuarios, granjas, claves, jwt);
    private final Usuario usuario = new Usuario();
    private final Empresa empresa = new Empresa("Empresa de prueba");
    private final Granja granja = new Granja("Granja de prueba", empresa);

    @BeforeEach
    void preparar() {
        ReflectionTestUtils.setField(empresa, "id", 1L);
        granja.setId(2L);
        usuario.setCorreo("operario@example.com");
        usuario.setNombre("Operario");
        usuario.setDireccion("Sur");
        usuario.setRol(RolUsuario.OPERARIO);
        usuario.setClaveHash(claves.encode("ClaveAnterior123"));
        usuario.agregarGranja(granja);
        when(usuarios.findByCorreoIgnoreCase("operario@example.com")).thenReturn(Optional.of(usuario));
        when(usuarios.findLockedByCorreoIgnoreCase("operario@example.com")).thenReturn(Optional.of(usuario));
    }

    @Test
    void iniciaSesionConCredencialesValidasYRechazaLasIncorrectas() {
        var respuesta = servicio.iniciarSesion(new LoginRequest(" operario@example.com ", "ClaveAnterior123"));
        assertEquals("Bearer", respuesta.tipo());
        assertEquals(List.of(2L), respuesta.usuario().granjasIds());
        assertEquals("operario@example.com", jwt.validar(respuesta.token()).getSubject());
        assertThrows(InvalidCredentialsException.class, () ->
                servicio.iniciarSesion(new LoginRequest("operario@example.com", "Incorrecta123")));
        assertThrows(InvalidCredentialsException.class, () ->
                servicio.iniciarSesion(new LoginRequest("ausente@example.com", "Incorrecta123")));
    }

    @Test
    void rechazaRegistroPublicoDeRolesAdministrativos() {
        var solicitud = registro(RolUsuario.ADMINISTRADOR);
        assertThrows(RolRegistroNoPermitidoException.class, () -> servicio.registrar(solicitud));
        verify(usuarios, never()).save(any());
    }

    @Test
    void rechazaCorreoDuplicadoYGranjasInexistentes() {
        when(usuarios.existsByCorreoIgnoreCase("nuevo@example.com")).thenReturn(true);
        assertThrows(ConflictException.class, () -> servicio.registrar(registro(RolUsuario.OPERARIO)));
        when(usuarios.existsByCorreoIgnoreCase("nuevo@example.com")).thenReturn(false);
        when(granjas.findAllById(Set.of(2L))).thenReturn(List.of());
        assertThrows(ResourceNotFoundException.class, () -> servicio.registrar(registro(RolUsuario.OPERARIO)));
        verify(usuarios, never()).save(any());
    }

    @Test
    void registroPermitidoNormalizaCorreoYGuardaHash() {
        when(granjas.findAllById(Set.of(2L))).thenReturn(List.of(granja));
        when(usuarios.save(any(Usuario.class))).thenAnswer(call -> call.getArgument(0));
        var respuesta = servicio.registrar(registro(RolUsuario.OPERARIO));
        assertEquals("nuevo@example.com", respuesta.usuario().correo());
        assertEquals(List.of(2L), respuesta.usuario().granjasIds());
        var captor = org.mockito.ArgumentCaptor.forClass(Usuario.class);
        verify(usuarios).save(captor.capture());
        assertTrue(claves.matches("ClaveNueva123", captor.getValue().getClaveHash()));
        assertNotEquals("ClaveNueva123", captor.getValue().getClaveHash());
    }

    @Test
    void operarioNoPuedeRegistrarCuentasEnUnaEmpresa() {
        assertThrows(AccessDeniedException.class, () ->
                servicio.registrarEnEmpresa(registro(RolUsuario.AUDITOR), usuario.getCorreo()));
        verify(usuarios, never()).save(any());
    }

    @Test
    void administradorDeEmpresaNoPuedeAsignarGranjasAjenasNiRolesSuperiores() {
        usuario.setRol(RolUsuario.ADMINISTRADOR);
        usuario.agregarEmpresa(empresa);
        var ajena = new Granja("Otra", new Empresa("Empresa ajena"));
        ajena.setId(2L);
        when(granjas.findAllById(Set.of(2L))).thenReturn(List.of(ajena));
        assertThrows(AccessDeniedException.class, () ->
                servicio.registrarEnEmpresa(registro(RolUsuario.OPERARIO), usuario.getCorreo()));
        when(granjas.findAllById(Set.of(2L))).thenReturn(List.of(granja));
        assertThrows(AccessDeniedException.class, () ->
                servicio.registrarEnEmpresa(registro(RolUsuario.ADMINISTRADOR), usuario.getCorreo()));
        assertThrows(AccessDeniedException.class, () ->
                servicio.registrarEnEmpresa(registro(RolUsuario.JEFATURA), usuario.getCorreo()));
        verify(usuarios, never()).save(any());
    }

    @Test
    void recuperacionExigeClaveActualYElCodigoSoloSeUsaUnaVez() {
        assertThrows(InvalidCredentialsException.class, () ->
                servicio.crearCodigoRecuperacion(usuario.getCorreo(), "Incorrecta123"));
        String codigo = servicio.crearCodigoRecuperacion(usuario.getCorreo(), "ClaveAnterior123");
        assertEquals(32, codigo.length());
        assertNotEquals(codigo, usuario.getCodigoRecuperacionHash());
        var solicitud = new RecuperarClaveRequest(usuario.getCorreo(), codigo, "ClaveRecuperada123");
        servicio.recuperarClave(solicitud);
        assertTrue(claves.matches("ClaveRecuperada123", usuario.getClaveHash()));
        assertNull(usuario.getCodigoRecuperacionHash());
        assertEquals(1, usuario.versionCredenciales());
        assertThrows(InvalidCredentialsException.class, () -> servicio.recuperarClave(solicitud));
    }

    @Test
    void cambioDeCredencialesValidaIdentidadConflictosYBytes() {
        assertThrows(InvalidCredentialsException.class, () -> servicio.actualizarCredenciales(
                usuario.getCorreo(), new CambiarCredencialesRequest("Incorrecta123", null, "NuevaClave123")));
        assertThrows(ConflictException.class, () -> servicio.actualizarCredenciales(
                usuario.getCorreo(), new CambiarCredencialesRequest("ClaveAnterior123", null, null)));
        when(usuarios.existsByCorreoIgnoreCase("ocupado@example.com")).thenReturn(true);
        assertThrows(ConflictException.class, () -> servicio.actualizarCredenciales(
                usuario.getCorreo(), new CambiarCredencialesRequest("ClaveAnterior123", "ocupado@example.com", null)));
        assertThrows(ConflictException.class, () -> servicio.actualizarCredenciales(
                usuario.getCorreo(), new CambiarCredencialesRequest("ClaveAnterior123", null, "ñ".repeat(37))));
        var respuesta = servicio.actualizarCredenciales(usuario.getCorreo(),
                new CambiarCredencialesRequest("ClaveAnterior123", " NUEVO@example.com ", "NuevaClave123"));
        assertEquals("nuevo@example.com", respuesta.usuario().correo());
        assertEquals(1, usuario.versionCredenciales());
        assertTrue(claves.matches("NuevaClave123", usuario.getClaveHash()));
    }

    @Test
    void perfilYFotoSeActualizanSinExponerLaReferenciaDelArreglo() {
        var perfil = servicio.actualizarPerfil(usuario.getCorreo(), new PerfilRequest(" Ana ", " Sur ", " 123 "));
        assertEquals("Ana", perfil.nombre());
        assertEquals("123", perfil.telefono());
        assertThrows(ResourceNotFoundException.class, () -> servicio.obtenerFotoPerfil(usuario.getCorreo()));
        byte[] foto = {1, 2, 3};
        servicio.actualizarFotoPerfil(usuario.getCorreo(), foto, "image/png");
        foto[0] = 9;
        var recuperada = servicio.obtenerFotoPerfil(usuario.getCorreo());
        assertArrayEquals(new byte[]{1, 2, 3}, recuperada.contenido());
        recuperada.contenido()[0] = 8;
        assertArrayEquals(new byte[]{1, 2, 3}, servicio.obtenerFotoPerfil(usuario.getCorreo()).contenido());
        servicio.eliminarFotoPerfil(usuario.getCorreo());
        assertThrows(ResourceNotFoundException.class, () -> servicio.obtenerFotoPerfil(usuario.getCorreo()));
    }

    private RegistroRequest registro(RolUsuario rol) {
        return new RegistroRequest(" Nuevo ", " NUEVO@example.com ", " Sur ", "ClaveNueva123", rol, Set.of(2L));
    }
}
