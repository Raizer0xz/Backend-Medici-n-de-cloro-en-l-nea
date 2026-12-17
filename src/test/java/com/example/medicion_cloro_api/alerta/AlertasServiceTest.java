package com.example.medicion_cloro_api.alerta;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.medicion_cloro_api.common.ConflictException;
import com.example.medicion_cloro_api.common.ResourceNotFoundException;
import com.example.medicion_cloro_api.granja.Granja;
import com.example.medicion_cloro_api.medicion.EstadoCloro;
import com.example.medicion_cloro_api.medicion.Medicion;
import com.example.medicion_cloro_api.medicion.MedicionRepository;
import com.example.medicion_cloro_api.punto.Punto;
import com.example.medicion_cloro_api.punto.PuntoService;
import com.example.medicion_cloro_api.usuario.RolUsuario;
import com.example.medicion_cloro_api.usuario.Usuario;
import com.example.medicion_cloro_api.usuario.UsuarioRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.BeanUtils;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;

class AlertasServiceTest {
    private final AlertaRepository alertas = mock(AlertaRepository.class);
    private final AccionRepository acciones = mock(AccionRepository.class);
    private final MedicionRepository mediciones = mock(MedicionRepository.class);
    private final UsuarioRepository usuarios = mock(UsuarioRepository.class);
    private final PuntoService puntos = mock(PuntoService.class);
    private final AlertaService servicio = new AlertaService(alertas, acciones, mediciones, usuarios, puntos);
    private final AccionService accionesServicio = new AccionService(acciones, servicio, mediciones);
    private final Punto punto = new Punto();
    private final Medicion medicion = BeanUtils.instantiateClass(Medicion.class);
    private Alerta alerta;
    private final Usuario supervisor = BeanUtils.instantiateClass(Usuario.class);
    private final String correo = "supervisor@example.com";

    @BeforeEach
    void preparar() {
        var granja = new Granja("Granja de prueba");
        granja.setId(11L);
        punto.setGranja(granja);
        ReflectionTestUtils.setField(punto, "id", 10L);
        ReflectionTestUtils.setField(medicion, "id", 20L);
        medicion.setPunto(punto);
        medicion.setNivelCloroMgL(new BigDecimal("1.5"));
        medicion.setFechaHora(LocalDateTime.of(2026, 12, 17, 10, 0));
        medicion.setEstado(EstadoCloro.CRITICO);
        alerta = new Alerta(punto, medicion);
        ReflectionTestUtils.setField(alerta, "id", 30L);
        supervisor.setCorreo(correo);
        supervisor.setRol(RolUsuario.SUPERVISOR);
        when(alertas.findById(30L)).thenReturn(Optional.of(alerta));
        when(puntos.buscarParaMedicion(10L, correo)).thenReturn(punto);
        when(usuarios.findByCorreoIgnoreCase(correo)).thenReturn(Optional.of(supervisor));
    }

    @Test
    void noCierraSinPermisoNiAccionNiMedicionNormal() {
        supervisor.setRol(RolUsuario.OPERARIO);
        assertThrows(AccessDeniedException.class, () -> servicio.cerrar(30L, correo));
        supervisor.setRol(RolUsuario.SUPERVISOR);
        assertThrows(ConflictException.class, () -> servicio.cerrar(30L, correo));
        when(acciones.existsByAlerta_Id(30L)).thenReturn(true);
        assertThrows(ConflictException.class, () -> servicio.cerrar(30L, correo));
        when(mediciones.findFirstByPunto_IdOrderByFechaHoraDesc(10L)).thenReturn(Optional.of(medicion));
        assertThrows(ConflictException.class, () -> servicio.cerrar(30L, correo));
        assertFalse(alerta.isAtendida());
        verify(alertas, never()).save(any());
    }

    @Test
    void cierraConMedicionNormalYMarcaAcciones() {
        var normal = BeanUtils.instantiateClass(Medicion.class);
        normal.setEstado(EstadoCloro.NORMAL);
        var accion = new Accion(alerta, medicion, "Revisar", correo, "req-1");
        when(acciones.existsByAlerta_Id(30L)).thenReturn(true);
        when(mediciones.findFirstByPunto_IdOrderByFechaHoraDesc(10L)).thenReturn(Optional.of(normal));
        when(acciones.findAllByAlerta_IdOrderByFechaHoraDesc(30L)).thenReturn(List.of(accion));
        when(alertas.save(alerta)).thenReturn(alerta);
        servicio.cerrar(30L, correo);
        assertTrue(alerta.isAtendida());
        assertEquals(correo, alerta.getCerradaPor());
        assertSame(normal, alerta.getMedicionVerificada());
        assertEquals("CERRADA", accion.getEstado());
        assertThrows(ConflictException.class, () -> servicio.cerrar(30L, correo));
    }

    @Test
    void rechazaAccionesEnAlertasCerradasOInexistentes() {
        alerta.setAtendida(true);
        assertThrows(ConflictException.class, () -> servicio.buscarParaAccion(30L, correo));
        assertThrows(ResourceNotFoundException.class, () -> servicio.buscarParaConsulta(99L, correo));
    }

    @Test
    void creaAccionUnaVezYReutilizaLaSolicitudIdentica() {
        var request = new AccionRequest(" Revisar punto ", "dispositivo:1");
        when(acciones.findByClientRequestId("dispositivo:1")).thenReturn(Optional.empty());
        when(mediciones.findFirstByPunto_IdOrderByFechaHoraDesc(10L)).thenReturn(Optional.of(medicion));
        when(acciones.save(any(Accion.class))).thenAnswer(call -> call.getArgument(0));
        var creada = accionesServicio.crear(30L, request, correo);
        assertEquals("Revisar punto", creada.descripcion());
        var existente = new Accion(alerta, medicion, "Revisar punto", correo, "dispositivo:1");
        when(acciones.findByClientRequestId("dispositivo:1")).thenReturn(Optional.of(existente));
        var repetida = accionesServicio.crear(30L, request, correo);
        assertEquals(creada.descripcion(), repetida.descripcion());
        verify(acciones, times(1)).save(any());
    }

    @Test
    void rechazaReutilizacionDeClaveConContenidoOActorDiferente() {
        var existente = new Accion(alerta, medicion, "Revisar", correo, "req");
        when(acciones.findByClientRequestId("req")).thenReturn(Optional.of(existente));
        assertThrows(ConflictException.class, () ->
                accionesServicio.crear(30L, new AccionRequest("Otro contenido", "req"), correo));
        existente = new Accion(alerta, medicion, "Revisar", "otro@example.com", "req");
        when(acciones.findByClientRequestId("req")).thenReturn(Optional.of(existente));
        assertThrows(ConflictException.class, () ->
                accionesServicio.crear(30L, new AccionRequest("Revisar", "req"), correo));
        verify(acciones, never()).save(any());
    }

    @Test
    void noCreaAccionSinMedicionDeReferencia() {
        assertThrows(ConflictException.class, () ->
                accionesServicio.crear(30L, new AccionRequest("Revisar", null), correo));
        verify(acciones, never()).save(any());
    }
}
