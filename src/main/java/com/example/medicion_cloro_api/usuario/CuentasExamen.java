package com.example.medicion_cloro_api.usuario;

import com.example.medicion_cloro_api.empresa.Empresa;
import com.example.medicion_cloro_api.empresa.EmpresaRepository;
import com.example.medicion_cloro_api.granja.GranjaRepository;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("dev & examen")
@Order(100)
@RequiredArgsConstructor
public class CuentasExamen implements ApplicationRunner {
    private final UsuarioRepository usuarios;
    private final GranjaRepository granjas;
    private final EmpresaRepository empresas;
    private final PasswordEncoder encoder;

    @Value("${EXAMEN_CLAVE:}")
    private String clave;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (usuarios.count() != 0 || empresas.count() != 0) return;
        var fincas = granjas.findAll();
        if (fincas.size() != 3 || !fincas.stream().map(g -> g.getNombre()).collect(
                java.util.stream.Collectors.toSet()).equals(java.util.Set.of(
                "Granja Los Aromos", "Granja El Roble", "Granja Santa Rosa"))) {
            throw new IllegalStateException("Usa una base nueva y aislada para el examen.");
        }
        if (clave.isBlank() || clave.length() < 12 || clave.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new IllegalStateException("Define EXAMEN_CLAVE de al menos 12 caracteres y hasta 72 bytes.");
        }
        var empresa = empresas.save(new Empresa("Empresa de evaluación"));
        fincas.forEach(g -> g.setEmpresa(empresa));
        for (var rol : List.of(RolUsuario.OPERARIO, RolUsuario.AUDITOR,
                RolUsuario.SUPERVISOR, RolUsuario.JEFATURA)) {
            var persona = new Usuario();
            persona.setNombre("Demo " + rol.name());
            persona.setDireccion("Granja ficticia");
            persona.setCorreo(rol.name().toLowerCase(Locale.ROOT) + "@example.com");
            persona.setClaveHash(encoder.encode(clave));
            persona.setRol(rol);
            fincas.forEach(persona::agregarGranja);
            if (rol == RolUsuario.JEFATURA) persona.agregarEmpresa(empresa);
            usuarios.save(persona);
        }
    }
}
