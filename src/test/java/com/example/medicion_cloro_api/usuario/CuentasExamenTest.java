package com.example.medicion_cloro_api.usuario;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {"EXAMEN_CLAVE=PruebaLocal1234",
        "spring.datasource.url=jdbc:h2:mem:examen;MODE=MySQL;DATABASE_TO_LOWER=TRUE"})
@ActiveProfiles({"test", "dev", "examen"})
class CuentasExamenTest {
    @Autowired CuentasExamen cuentas;
    @Autowired UsuarioRepository usuarios;
    @Autowired AuthService auth;

    @Test void permiteAccesoPorRolSinRecrearUsuarios() {
        assertEquals(4, usuarios.count());
        var antes = usuarios.findByCorreoIgnoreCase("jefatura@example.com").orElseThrow().getClaveHash();
        cuentas.run(null);
        assertEquals(4, usuarios.count());
        assertEquals(antes, usuarios.findByCorreoIgnoreCase("jefatura@example.com").orElseThrow().getClaveHash());
        for (String rol : new String[]{"operario", "auditor", "supervisor", "jefatura"}) {
            String correo = rol + "@example.com";
            assertEquals(rol, usuarios.findByCorreoIgnoreCase(correo).orElseThrow().getRol().name().toLowerCase(java.util.Locale.ROOT));
            assertFalse(auth.iniciarSesion(new LoginRequest(correo, "PruebaLocal1234")).token().isBlank());
            assertEquals(3, auth.granjasDisponibles(correo).size());
        }
    }
}
