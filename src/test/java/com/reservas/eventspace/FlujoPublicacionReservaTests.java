package com.reservas.eventspace;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.ZoneId;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import com.jayway.jsonpath.JsonPath;
import com.reservas.eventspace.repository.RepositoryLocal;
import com.reservas.eventspace.repository.RepositoryReserva;
import com.reservas.eventspace.repository.RepositoryServicio;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.data.domain.PageRequest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.mock.web.MockPart;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class FlujoPublicacionReservaTests {
    @Autowired
    private MockMvc mvc;

    @Autowired
    private RepositoryReserva reservas;

    @Autowired
    private RepositoryLocal locales;

    @Autowired
    private RepositoryServicio servicios;

    @Autowired
    private EntityManager entityManager;

    @Test
    void unaFichaDeBarraConservaSuCartaYPreciosTrasEditarLaDescripcion() throws Exception {
        String nombre = "Barra de prueba " + UUID.randomUUID();
        String servicio = mvc.perform(post("/admin/servicio").with(user("admin-prueba").roles("ADMINISTRADOR"))
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"nombre":"%s","ficha":{"categoria":"BARRA","precioPorPersona":95,"duracionHoras":4,
                         "secciones":[{"titulo":"Pisco","detalle":"Quebranta"}],
                         "botellas":[{"nombre":"Pisco Quebranta","precio":110}]}}
                        """.formatted(nombre)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String id = JsonPath.read(servicio, "$.idServicio");
        servicios.flush();
        entityManager.clear();

        mvc.perform(put("/admin/servicio/{id}", id).with(user("admin-prueba").roles("ADMINISTRADOR"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"nombre":"%s","descripcion":"Incluye servicio de barra"}
                        """.formatted(nombre)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ficha.categoria").value("BARRA"))
                .andExpect(jsonPath("$.ficha.precioPorPersona").value(95))
                .andExpect(jsonPath("$.ficha.duracionHoras").value(4))
                .andExpect(jsonPath("$.ficha.secciones[0].detalle").value("Quebranta"))
                .andExpect(jsonPath("$.ficha.botellas[0].precio").value(110));
    }

    @Test
    void unClienteNuevoPuedeReservarUnLocalUnaVezAprobado() throws Exception {
        String propietario = registrarEIniciarSesion();
        String cliente = registrarEIniciarSesion();
        String datosLocal = """
                {"nombre":"Salon de pruebas","direccion":"Calle 100","distrito":"Barranco",
                 "ciudad":"Lima","capacidad":35,"precioPorHora":90,"tipoReserva":"POR_HORA",
                 "politicaCancelacion":"FLEXIBLE","latitud":-12.121106,"longitud":-77.029682,
                 "whatsappReservas":"+51987654321"}
                """;
        mvc.perform(post("/local/publicar").header(HttpHeaders.AUTHORIZATION, propietario)
                .contentType(MediaType.APPLICATION_JSON).content(datosLocal)).andExpect(status().isForbidden());
        habilitarPropietario(propietario);
        String publicado = mvc.perform(post("/local/publicar").header(HttpHeaders.AUTHORIZATION, propietario)
                .contentType(MediaType.APPLICATION_JSON).content(datosLocal))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andReturn().getResponse().getContentAsString();
        String idLocal = JsonPath.read(publicado, "$.idLocal");
        byte[] png = Base64.getDecoder().decode(
                "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+/oZkAAAAASUVORK5CYII=");
        String fotos = mvc.perform(multipart("/propietario/imagen/archivos")
                .file(new MockMultipartFile("archivos", "frente.png", "image/png", png))
                .file(new MockMultipartFile("archivos", "salon.png", "image/png", png))
                .part(new MockPart("idLocal", idLocal.getBytes(StandardCharsets.UTF_8)))
                .header(HttpHeaders.AUTHORIZATION, propietario))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].orden").value(0)).andExpect(jsonPath("$[1].orden").value(1))
                .andReturn().getResponse().getContentAsString();
        String urlFoto = JsonPath.read(fotos, "$[0].urlImagen");
        String idSegundaFoto = JsonPath.read(fotos, "$[1].idImagenLocal");
        String urlSegundaFoto = JsonPath.read(fotos, "$[1].urlImagen");
        mvc.perform(get(urlFoto)).andExpect(status().isNotFound());
        mvc.perform(get(urlFoto).header(HttpHeaders.AUTHORIZATION, propietario))
                .andExpect(status().isOk()).andExpect(content().contentType(MediaType.IMAGE_PNG))
                .andExpect(content().bytes(png));
        mvc.perform(get(urlFoto).with(user("admin-prueba").roles("ADMINISTRADOR")))
                .andExpect(status().isOk());
        LocalDate dia = LocalDate.now(ZoneId.of("America/Lima")).plusDays(3);
        String fecha = dia.toString();
        String disponibilidad = "/local/publico/{id}/disponibilidad";
        String solicitud = """
                {"idLocal":"%s","fechaInicio":"%sT10:00:00","fechaFin":"%sT12:00:00","cantidadPersonas":20}
                """.formatted(idLocal, fecha, fecha);

        mvc.perform(get("/propietario/local").header(HttpHeaders.AUTHORIZATION, propietario))
                .andExpect(status().isOk()).andExpect(jsonPath("$[*].idLocal", hasItem(idLocal)));
        mvc.perform(get("/admin/local/pendientes").with(user("admin-prueba").roles("ADMINISTRADOR")))
                .andExpect(status().isOk()).andExpect(jsonPath("$[*].idLocal", hasItem(idLocal)));
        mvc.perform(get("/local/publico/{id}", idLocal)).andExpect(status().isNotFound());
        mvc.perform(get(disponibilidad, idLocal).param("desde", fecha).param("hasta", dia.plusDays(1).toString()))
                .andExpect(status().isNotFound());
        mvc.perform(post("/reserva").header(HttpHeaders.AUTHORIZATION, cliente)
                .contentType(MediaType.APPLICATION_JSON).content(solicitud))
                .andExpect(status().isConflict());
        mvc.perform(patch("/admin/local/{id}/aprobar", idLocal).header(HttpHeaders.AUTHORIZATION, propietario))
                .andExpect(status().isForbidden());

        mvc.perform(patch("/admin/local/{id}/aprobar", idLocal).with(user("admin-prueba").roles("ADMINISTRADOR")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("ACTIVO"));
        mvc.perform(get("/admin/local/pendientes").with(user("admin-prueba").roles("ADMINISTRADOR")))
                .andExpect(status().isOk()).andExpect(jsonPath("$[*].idLocal", not(hasItem(idLocal))));
        mvc.perform(get("/local/publico/buscar"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[*].idLocal", hasItem(idLocal)));
        mvc.perform(get("/local/publico/{id}", idLocal))
                .andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("ACTIVO"))
                .andExpect(jsonPath("$.latitud").value(-12.121106))
                .andExpect(jsonPath("$.longitud").value(-77.029682))
                .andExpect(jsonPath("$.whatsappReservas").doesNotExist())
                .andExpect(jsonPath("$.imagenes[0].urlImagen").value(urlFoto));
        mvc.perform(get(urlFoto)).andExpect(status().isOk()).andExpect(content().bytes(png));
        mvc.perform(delete("/propietario/imagen/{id}", idSegundaFoto).header(HttpHeaders.AUTHORIZATION, propietario))
                .andExpect(status().isNoContent());
        mvc.perform(get(urlSegundaFoto)).andExpect(status().isNotFound());

        String reserva = mvc.perform(post("/reserva").header(HttpHeaders.AUTHORIZATION, cliente)
                .contentType(MediaType.APPLICATION_JSON).content(solicitud))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andExpect(jsonPath("$.whatsappPropietario").value("51987654321"))
                .andExpect(jsonPath("$.montoTotal").value(180)).andReturn().getResponse().getContentAsString();
        reservas.flush();
        mvc.perform(post("/propietario/bloqueo").header(HttpHeaders.AUTHORIZATION, propietario)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"idLocal":"%s","fechaInicio":"%sT22:00:00","fechaFin":"%sT02:00:00",
                         "motivo":"Mantenimiento privado"}
                        """.formatted(idLocal, fecha, dia.plusDays(1))))
                .andExpect(status().isCreated());
        mvc.perform(get(disponibilidad, idLocal).param("desde", fecha).param("hasta", dia.plusDays(1).toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].fechaInicio").value(fecha + "T10:00:00"))
                .andExpect(jsonPath("$[0].idReserva").doesNotExist())
                .andExpect(jsonPath("$[1].fechaFin").value(dia.plusDays(1) + "T00:00:00"))
                .andExpect(jsonPath("$[1].motivo").doesNotExist());
        mvc.perform(get("/reserva/mis-reservas").header(HttpHeaders.AUTHORIZATION, cliente))
                .andExpect(status().isOk()).andExpect(jsonPath("$[*].idLocal", hasItem(idLocal)));
        mvc.perform(get("/local/publico/mas-reservados")).andExpect(status().isOk())
                .andExpect(jsonPath("$[*].local.idLocal", not(hasItem(idLocal))));
        String idReserva = JsonPath.read(reserva, "$.idReserva");
        mvc.perform(patch("/propietario/reserva/{id}/aceptar", idReserva).header(HttpHeaders.AUTHORIZATION, propietario))
                .andExpect(status().isOk());
        String pago = mvc.perform(post("/pago").header(HttpHeaders.AUTHORIZATION, cliente)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"idReserva":"%s","metodo":"TRANSFERENCIA","referenciaTransaccion":"%s"}
                        """.formatted(idReserva, UUID.randomUUID())))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andExpect(jsonPath("$.monto").value(180)).andReturn().getResponse().getContentAsString();
        String idPago = JsonPath.read(pago, "$.idPago");
        mvc.perform(patch("/admin/pago/{id}/aprobar", idPago).with(user("admin-prueba").roles("ADMINISTRADOR")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("APROBADO"));
        var ranking = locales.listarMasReservados("ACTIVO", List.of("CONFIRMADA", "COMPLETADA"), PageRequest.of(0, 500));
        assertThat(ranking).anySatisfy(item -> {
            assertThat(item.getLocal().getIdLocal()).isEqualTo(idLocal);
            assertThat(item.getReservas()).isEqualTo(1);
        });
        assertThat(ranking.stream().map(RepositoryLocal.Popularidad::getReservas).toList())
                .isSortedAccordingTo(Comparator.reverseOrder());
        mvc.perform(post("/reserva").header(HttpHeaders.AUTHORIZATION, cliente)
                .contentType(MediaType.APPLICATION_JSON).content(solicitud))
                .andExpect(status().isConflict());
    }

    @Test
    void modalidadTodosPermiteReservarPorHorasYRechazaMinutosFueraDePunto() throws Exception {
        String propietario = registrarEIniciarSesion();
        String cliente = registrarEIniciarSesion();
        habilitarPropietario(propietario);
        String datosLocal = """
                {"nombre":"Local flexible %s","direccion":"Calle 100","distrito":"Barranco",
                 "ciudad":"Lima","capacidad":35,"precioPorHora":90,"tipoReserva":"TODOS",
                 "politicaCancelacion":"FLEXIBLE","latitud":-12.121106,"longitud":-77.029682}
                """.formatted(UUID.randomUUID());
        String publicado = mvc.perform(post("/local/publicar").header(HttpHeaders.AUTHORIZATION, propietario)
                .contentType(MediaType.APPLICATION_JSON).content(datosLocal))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipoReserva").value("TODOS"))
                .andReturn().getResponse().getContentAsString();
        String idLocal = JsonPath.read(publicado, "$.idLocal");
        mvc.perform(patch("/admin/local/{id}/aprobar", idLocal).with(user("admin-prueba").roles("ADMINISTRADOR")))
                .andExpect(status().isOk());

        LocalDate dia = LocalDate.now(ZoneId.of("America/Lima")).plusDays(3);
        String fecha = dia.toString();
        mvc.perform(post("/reserva").header(HttpHeaders.AUTHORIZATION, cliente)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"idLocal":"%s","fechaInicio":"%sT10:30:00","fechaFin":"%sT12:30:00","cantidadPersonas":20}
                        """.formatted(idLocal, fecha, fecha)))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/reserva").header(HttpHeaders.AUTHORIZATION, cliente)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"idLocal":"%s","fechaInicio":"%sT10:00:00","fechaFin":"%sT12:00:00","cantidadPersonas":20}
                        """.formatted(idLocal, fecha, fecha)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andExpect(jsonPath("$.montoTotal").value(180));
        mvc.perform(post("/reserva").header(HttpHeaders.AUTHORIZATION, cliente)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"idLocal":"%s","fechaInicio":"%sT19:00:00","fechaFin":"%sT02:00:00","cantidadPersonas":20}
                        """.formatted(idLocal, fecha, dia.plusDays(1))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fechaFin").value(dia.plusDays(1) + "T02:00:00"))
                .andExpect(jsonPath("$.montoTotal").value(630));
    }

    private void habilitarPropietario(String token) throws Exception {
        String ruta = "/usuario/solicitud-propietario";
        String revision = "/admin/solicitudes-propietario/{idUsuario}";
        String datos = """
                {"razonSocial":"Empresa de pruebas SAC","ruc":"20123456789","direccionFiscal":"Av. Ejemplo 100",
                 "representante":"Representante de prueba","correoContacto":"empresa@example.test","telefonoContacto":"987654321"}
                """;
        mvc.perform(get(ruta).header(HttpHeaders.AUTHORIZATION, token)).andExpect(status().isNoContent());
        String enviada = mvc.perform(post(ruta).header(HttpHeaders.AUTHORIZATION, token)
                .contentType(MediaType.APPLICATION_JSON).content(datos))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andReturn().getResponse().getContentAsString();
        String id = JsonPath.read(enviada, "$.idUsuario");
        String fechaEnvio = JsonPath.read(enviada, "$.fechaEnvio");
        mvc.perform(post(ruta).header(HttpHeaders.AUTHORIZATION, token)
                .contentType(MediaType.APPLICATION_JSON).content(datos)).andExpect(status().isConflict());
        mvc.perform(get("/usuario/perfil").header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(jsonPath("$.rol").value("CLIENTE"));
        mvc.perform(get("/admin/solicitudes-propietario").header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(status().isForbidden());
        mvc.perform(patch(revision, id).with(user("admin-prueba").roles("ADMINISTRADOR"))
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"aprobar":false,"motivo":"Corrige la dirección","fechaEnvio":"%s"}
                        """.formatted(fechaEnvio)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("RECHAZADA"));
        String reenviada = mvc.perform(post(ruta).header(HttpHeaders.AUTHORIZATION, token)
                .contentType(MediaType.APPLICATION_JSON).content(datos.replace("Ejemplo 100", "Ejemplo 101")))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andReturn().getResponse().getContentAsString();
        String fechaActual = JsonPath.read(reenviada, "$.fechaEnvio");
        String aprobar = """
                {"aprobar":true,"fechaEnvio":"%s"}
                """;
        mvc.perform(patch(revision, id).with(user("admin-prueba").roles("ADMINISTRADOR"))
                .contentType(MediaType.APPLICATION_JSON).content(aprobar.formatted(fechaEnvio)))
                .andExpect(status().isConflict());
        mvc.perform(patch(revision, id).with(user("admin-prueba").roles("ADMINISTRADOR"))
                .contentType(MediaType.APPLICATION_JSON).content(aprobar.formatted(fechaActual)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("APROBADA"));
        mvc.perform(get("/usuario/perfil").header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(jsonPath("$.rol").value("PROPIETARIO"));
    }

    private String registrarEIniciarSesion() throws Exception {
        String correo = UUID.randomUUID() + "@flujo.local.test";
        String contrasena = UUID.randomUUID().toString();
        mvc.perform(post("/usuario/registrar").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"nombre":"Cuenta","apellido":"Pruebas","correo":"%s","contrasena":"%s"}
                        """.formatted(correo, contrasena)))
                .andExpect(status().isCreated());

        String login = mvc.perform(post("/usuario/login").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"correo":"%s","contrasena":"%s"}
                        """.formatted(correo, contrasena)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.<String>read(login, "$.token");
    }
}
