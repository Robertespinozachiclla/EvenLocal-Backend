package com.reservas.eventspace.config;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;

import com.reservas.eventspace.dto.FichaServicio;
import com.reservas.eventspace.entity.EntityServicio;
import com.reservas.eventspace.repository.RepositoryServicio;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@Component
public class CatalogoServiciosBootstrap implements ApplicationRunner {
    private final RepositoryServicio servicios;
    private final ObjectMapper mapper;

    public CatalogoServiciosBootstrap(RepositoryServicio servicios, ObjectMapper mapper) {
        this.servicios = servicios;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws Exception {
        try (var datos = new ClassPathResource("catalogo-servicios.json").getInputStream()) {
            for (ServicioInicial entrada : mapper.readValue(datos, ServicioInicial[].class)) {
                String id = UUID.nameUUIDFromBytes(("evenloc:servicio:" + entrada.clave())
                        .getBytes(StandardCharsets.UTF_8)).toString();
                if (servicios.existsById(id) || servicios.existsByNombreIgnoreCase(entrada.nombre())) {
                    continue;
                }
                LocalDateTime ahora = LocalDateTime.now(ZoneId.of("America/Lima"));
                EntityServicio servicio = new EntityServicio();
                servicio.setIdServicio(id);
                servicio.setNombre(entrada.nombre());
                servicio.setDescripcion(entrada.descripcion());
                servicio.setFicha(entrada.ficha());
                servicio.setCreatedAt(ahora);
                servicio.setUpdatedAt(ahora);
                servicios.save(servicio);
            }
        }
    }

    private record ServicioInicial(String clave, String nombre, String descripcion, FichaServicio ficha) {
    }
}
