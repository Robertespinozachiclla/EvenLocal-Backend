package com.reservas.eventspace.config;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.reservas.eventspace.entity.EntityLocal;
import com.reservas.eventspace.entity.EntityUsuario;
import com.reservas.eventspace.repository.RepositoryLocal;
import com.reservas.eventspace.repository.RepositoryUsuario;
import com.reservas.eventspace.staticdata.EnumEstadoLocal;
import com.reservas.eventspace.staticdata.EnumPoliticaCancelacion;
import com.reservas.eventspace.staticdata.EnumRole;
import com.reservas.eventspace.staticdata.EnumTipoReserva;

@Component
@ConditionalOnProperty(name = "app.demo-data.enabled", havingValue = "true")
public class DemoDataBootstrap implements ApplicationRunner {

    private static final ZoneId LIMA = ZoneId.of("America/Lima");
    private static final List<DemoLocal> DEMO_LOCALES = List.of(
            new DemoLocal("d13d105c-2d13-4ad8-bff1-9281842e6a10", "Salón Demo Miraflores",
                    "Av. Larco 1234", "Miraflores", 120, "150.00", EnumTipoReserva.INMEDIATA),
            new DemoLocal("4e29111e-8ee8-48dd-a20c-46803d87ac42", "Jardín Demo Barranco",
                    "Av. Grau 456", "Barranco", 80, "95.00", EnumTipoReserva.POR_HORA),
            new DemoLocal("8763c8a9-9b26-42a4-85a8-9194e6247a30", "Terraza Demo San Isidro",
                    "Av. Arequipa 789", "San Isidro", 60, "110.00", EnumTipoReserva.POR_HORA));

    private final RepositoryUsuario repositoryUsuario;
    private final RepositoryLocal repositoryLocal;
    private final PasswordEncoder passwordEncoder;
    private final String ownerEmail;
    private final String ownerPassword;

    public DemoDataBootstrap(
            RepositoryUsuario repositoryUsuario,
            RepositoryLocal repositoryLocal,
            PasswordEncoder passwordEncoder,
            @Value("${app.demo-data.owner-email:}") String ownerEmail,
            @Value("${app.demo-data.owner-password:}") String ownerPassword) {
        this.repositoryUsuario = repositoryUsuario;
        this.repositoryLocal = repositoryLocal;
        this.passwordEncoder = passwordEncoder;
        this.ownerEmail = ownerEmail;
        this.ownerPassword = ownerPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        String normalizedEmail = ownerEmail.trim().toLowerCase(Locale.ROOT);
        if (normalizedEmail.isBlank() || ownerPassword.isBlank()) {
            throw new IllegalStateException(
                    "Para habilitar los datos demo, configura EVENLOC_DEMO_OWNER_EMAIL y EVENLOC_DEMO_OWNER_PASSWORD.");
        }
        int passwordLength = ownerPassword.getBytes(StandardCharsets.UTF_8).length;
        if (passwordLength < 8 || passwordLength > 72) {
            throw new IllegalStateException("La contraseña del propietario demo debe tener entre 8 y 72 bytes UTF-8.");
        }

        EntityUsuario owner = repositoryUsuario.findByCorreo(normalizedEmail)
                .orElseGet(() -> createOwner(normalizedEmail));
        if (!EnumRole.PROPIETARIO.getCode().equals(owner.getRol()) || !Boolean.TRUE.equals(owner.getEstado())) {
            throw new IllegalStateException(
                    "El correo configurado para los datos demo ya existe y no pertenece a un propietario activo.");
        }
        if (!passwordEncoder.matches(ownerPassword, owner.getContrasena())) {
            throw new IllegalStateException(
                    "La contraseña configurada no coincide con la cuenta propietaria demo existente.");
        }

        LocalDateTime now = LocalDateTime.now(LIMA);
        for (DemoLocal demo : DEMO_LOCALES) {
            ensureLocal(owner.getIdUsuario(), demo, now);
        }
    }

    private EntityUsuario createOwner(String email) {
        LocalDateTime now = LocalDateTime.now(LIMA);
        EntityUsuario owner = new EntityUsuario();
        owner.setIdUsuario(UUID.randomUUID().toString());
        owner.setNombre("Propietario");
        owner.setApellido("Demostración");
        owner.setCorreo(email);
        owner.setContrasena(passwordEncoder.encode(ownerPassword));
        owner.setRol(EnumRole.PROPIETARIO.getCode());
        owner.setEstado(true);
        owner.setCreatedAt(now);
        owner.setUpdatedAt(now);
        return repositoryUsuario.save(owner);
    }

    private void ensureLocal(String ownerId, DemoLocal demo, LocalDateTime now) {
        EntityLocal local = repositoryLocal.findById(demo.id()).orElse(null);
        if (local != null) {
            if (!ownerId.equals(local.getIdUsuario())) {
                throw new IllegalStateException("El identificador reservado para un local demo ya está en uso.");
            }
            return;
        }

        local = new EntityLocal();
        local.setIdLocal(demo.id());
        local.setIdUsuario(ownerId);
        local.setNombre(demo.name());
        local.setDescripcion("Espacio de demostración para probar búsqueda y reservas en EvenLoc.");
        local.setDireccion(demo.address());
        local.setDistrito(demo.district());
        local.setCiudad("Lima");
        local.setCapacidad(demo.capacity());
        local.setPrecioPorHora(new BigDecimal(demo.hourlyPrice()));
        local.setTipoReserva(demo.reservationType().name());
        local.setPoliticasCancelacion(EnumPoliticaCancelacion.FLEXIBLE.name());
        local.setEstado(EnumEstadoLocal.ACTIVO.name());
        local.setCreatedAt(now);
        local.setUpdatedAt(now);
        repositoryLocal.save(local);
    }

    private record DemoLocal(
            String id,
            String name,
            String address,
            String district,
            int capacity,
            String hourlyPrice,
            EnumTipoReserva reservationType) {
    }
}
