package com.example.medicion_cloro_api.usuario;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.medicion_cloro_api.common.ResourceNotFoundException;
import com.example.medicion_cloro_api.empresa.Empresa;
import com.example.medicion_cloro_api.empresa.EmpresaRepository;
import com.example.medicion_cloro_api.empresa.EmpresaRequest;
import com.example.medicion_cloro_api.empresa.EmpresaService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;

class EmpresaServiceTest {
    private final EmpresaRepository empresas = mock(EmpresaRepository.class);
    private final UsuarioRepository usuarios = mock(UsuarioRepository.class);
    private final EmpresaService servicio = new EmpresaService(empresas, usuarios);
    private final Empresa empresa = new Empresa("Empresa A");
    private final Usuario actor = new Usuario();
    private final EmpresaRequest solicitud = new EmpresaRequest("  Empresa nueva  ", "  ", "  Santiago  ",
            new BigDecimal("-33.45"), new BigDecimal("-70.66"));

    @BeforeEach
    void preparar() {
        ReflectionTestUtils.setField(empresa, "id", 1L);
        actor.setCorreo("actor@example.com");
        actor.setRol(RolUsuario.ADMINISTRADOR);
        actor.agregarEmpresa(empresa);
        when(usuarios.findByCorreoIgnoreCase("actor@example.com")).thenReturn(Optional.of(actor));
    }

    @Test
    void listaSoloEmpresasAsignadasAlAdministradorDeEmpresa() {
        assertEquals(List.of(1L), servicio.listar(actor.getCorreo()).stream().map(e -> e.id()).toList());
        verify(empresas, never()).findAll();
    }

    @Test
    void administradorDePlataformaListaTodasLasEmpresas() {
        actor.setRol(RolUsuario.ADMINISTRADOR_PLATAFORMA);
        when(empresas.findAll()).thenReturn(List.of(empresa, new Empresa("Empresa B")));
        assertEquals(2, servicio.listar(actor.getCorreo()).size());
    }

    @Test
    void administradorDeEmpresaNoPuedeCrearEmpresas() {
        assertThrows(AccessDeniedException.class, () -> servicio.crear(solicitud, actor.getCorreo()));
        verify(empresas, never()).save(any());
    }

    @Test
    void administradorPrincipalCreaEmpresaYObtieneAcceso() {
        actor.setRol(RolUsuario.JEFATURA);
        when(empresas.save(any(Empresa.class))).thenAnswer(call -> call.getArgument(0));
        var respuesta = servicio.crear(solicitud, actor.getCorreo());
        assertEquals("Empresa nueva", respuesta.nombre());
        assertNull(respuesta.logoUrl());
        assertEquals("Santiago", respuesta.ubicacion());
        assertEquals(new BigDecimal("-33.45"), respuesta.latitud());
        assertTrue(actor.getEmpresas().stream().anyMatch(e -> e.getNombre().equals("Empresa nueva")));
    }

    @Test
    void actualizaEmpresaAutorizadaYNormalizaCampos() {
        when(empresas.findById(1L)).thenReturn(Optional.of(empresa));
        when(empresas.save(empresa)).thenReturn(empresa);
        var respuesta = servicio.actualizar(1L, solicitud, actor.getCorreo());
        assertEquals("Empresa nueva", respuesta.nombre());
        assertNull(respuesta.logoUrl());
        assertEquals("Santiago", respuesta.ubicacion());
        assertEquals(new BigDecimal("-70.66"), respuesta.longitud());
    }

    @Test
    void rechazaEmpresaAjenaYUsuarioSinPermiso() {
        var ajena = new Empresa("Ajena");
        when(empresas.findById(2L)).thenReturn(Optional.of(ajena));
        assertThrows(AccessDeniedException.class, () -> servicio.actualizar(2L, solicitud, actor.getCorreo()));
        actor.setRol(RolUsuario.OPERARIO);
        when(empresas.findById(1L)).thenReturn(Optional.of(empresa));
        assertThrows(AccessDeniedException.class, () -> servicio.actualizar(1L, solicitud, actor.getCorreo()));
        verify(empresas, never()).save(any());
    }

    @Test
    void informaUsuarioOEmpresaInexistentes() {
        assertThrows(ResourceNotFoundException.class, () -> servicio.listar("desconocido@example.com"));
        when(empresas.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> servicio.actualizar(99L, solicitud, actor.getCorreo()));
    }
}
