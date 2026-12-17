package com.example.medicion_cloro_api.usuario;

import static org.junit.jupiter.api.Assertions.*;

import io.jsonwebtoken.JwtException;
import java.util.Base64;
import org.junit.jupiter.api.Test;

class JwtServiceTest {
    private static String clave(int longitud) {
        byte[] bytes = new byte[longitud];
        java.util.Arrays.fill(bytes, (byte) longitud);
        return Base64.getEncoder().encodeToString(bytes);
    }

    @Test
    void tokenIncluyeIdentidadRolVersionYVigencia() {
        var servicio = new JwtService(clave(32));
        var usuario = new Usuario();
        usuario.setCorreo("prueba@example.com");
        usuario.setRol(RolUsuario.SUPERVISOR);
        usuario.actualizarCredenciales(null, null);
        var claims = servicio.validar(servicio.crearToken(usuario));
        assertEquals("prueba@example.com", claims.getSubject());
        assertEquals("SUPERVISOR", claims.get("rol", String.class));
        assertEquals(1L, ((Number) claims.get("cv")).longValue());
        assertEquals(8 * 60 * 60, servicio.expiraEnSegundos());
        assertTrue(claims.getExpiration().after(claims.getIssuedAt()));
    }

    @Test
    void rechazaFirmaAlteradaYClaveDeOtroServidor() {
        var servicio = new JwtService(clave(32));
        var usuario = new Usuario();
        usuario.setCorreo("prueba@example.com");
        usuario.setRol(RolUsuario.OPERARIO);
        String token = servicio.crearToken(usuario);
        String[] partes = token.split("\\.");
        partes[2] = (partes[2].charAt(0) == 'A' ? "B" : "A") + partes[2].substring(1);
        assertThrows(JwtException.class, () -> servicio.validar(String.join(".", partes)));
        assertThrows(JwtException.class, () -> new JwtService(clave(48)).validar(token));
    }

    @Test
    void exigeClaveConfiguradaDeAlMenos256Bits() {
        assertThrows(IllegalArgumentException.class, () -> new JwtService(clave(16)));
        assertDoesNotThrow(() -> new JwtService(clave(32)));
    }

    @Test
    void claveTemporalSirveParaLaInstanciaQueLaGenero() {
        var servicio = new JwtService("");
        var usuario = new Usuario();
        usuario.setCorreo("temporal@example.com");
        usuario.setRol(RolUsuario.AUDITOR);
        String token = servicio.crearToken(usuario);
        assertEquals("temporal@example.com", servicio.validar(token).getSubject());
        assertThrows(JwtException.class, () -> new JwtService("").validar(token));
    }
}
