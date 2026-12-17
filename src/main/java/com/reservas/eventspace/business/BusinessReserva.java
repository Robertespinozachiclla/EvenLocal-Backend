package com.reservas.eventspace.business;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.reservas.eventspace.dto.ServicioReservado;
import com.reservas.eventspace.dto.request.RequestReserva;
import com.reservas.eventspace.dto.response.HorarioOcupado;
import com.reservas.eventspace.dto.response.ResponseReserva;
import com.reservas.eventspace.dto.response.ResponseServicio;
import com.reservas.eventspace.entity.EntityLocal;
import com.reservas.eventspace.entity.EntityPago;
import com.reservas.eventspace.entity.EntityReserva;
import com.reservas.eventspace.entity.EntityUsuario;
import com.reservas.eventspace.repository.RepositoryBloqueoHorario;
import com.reservas.eventspace.repository.RepositoryLocal;
import com.reservas.eventspace.repository.RepositoryPago;
import com.reservas.eventspace.repository.RepositoryReserva;
import com.reservas.eventspace.repository.RepositoryUsuario;
import com.reservas.eventspace.staticdata.EnumEstadoLocal;
import com.reservas.eventspace.staticdata.EnumEstadoPago;
import com.reservas.eventspace.staticdata.EnumEstadoReserva;
import com.reservas.eventspace.staticdata.EnumPoliticaCancelacion;
import com.reservas.eventspace.staticdata.EnumTipoReserva;
import com.reservas.eventspace.staticdata.UnidadCobroServicio;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.context.ApplicationEventPublisher;

@Service
public class BusinessReserva {
    private static final ZoneId ZONA_LOCAL = ZoneId.of("America/Lima");
    private static final BigDecimal MONTO_MAXIMO = new BigDecimal("99999999.99");
    /** Estados que mantienen ocupado un horario. */
    static final List<String> ESTADOS_VIGENTES = List.of(
            EnumEstadoReserva.PENDIENTE.name(),
            EnumEstadoReserva.ACEPTADA.name(),
            EnumEstadoReserva.CONFIRMADA.name());

    private final RepositoryReserva repoReserva;
    private final RepositoryLocal repoLocal;
    private final RepositoryUsuario repoUsuario;
    private final RepositoryBloqueoHorario repoBloqueoHorario;
    private final RepositoryPago repoPago;
    private final BusinessLocal businessLocal;
    private final ApplicationEventPublisher eventos;

    public BusinessReserva(RepositoryReserva repoReserva, RepositoryLocal repoLocal, RepositoryUsuario repoUsuario,
            RepositoryBloqueoHorario repoBloqueoHorario, RepositoryPago repoPago, BusinessLocal businessLocal,
            ApplicationEventPublisher eventos) {
        this.repoReserva = repoReserva;
        this.repoLocal = repoLocal;
        this.repoUsuario = repoUsuario;
        this.repoBloqueoHorario = repoBloqueoHorario;
        this.repoPago = repoPago;
        this.businessLocal = businessLocal;
        this.eventos = eventos;
    }

    @Transactional(readOnly = true)
    public List<HorarioOcupado> consultarDisponibilidad(String idLocal, LocalDate desde, LocalDate hasta) {
        long dias = ChronoUnit.DAYS.between(desde, hasta);
        if (dias <= 0 || dias > 62) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Indica un rango de 1 a 62 días");
        }
        if (!EnumEstadoLocal.ACTIVO.name().equals(buscarLocal(idLocal).getEstado())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Local no encontrado");
        }
        LocalDateTime inicio = desde.atStartOfDay();
        LocalDateTime fin = hasta.atStartOfDay();
        return Stream.concat(repoReserva.listarHorariosOcupados(idLocal, inicio, fin, ESTADOS_VIGENTES).stream(),
                repoBloqueoHorario.listarHorariosOcupados(idLocal, inicio, fin).stream())
                .map(horario -> new HorarioOcupado(
                        horario.fechaInicio().isBefore(inicio) ? inicio : horario.fechaInicio(),
                        horario.fechaFin().isAfter(fin) ? fin : horario.fechaFin()))
                .sorted(Comparator.comparing(HorarioOcupado::fechaInicio))
                .toList();
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ResponseReserva reservar(String idUsuario, RequestReserva request) {
        // Bloquea el local para que dos personas no reserven el mismo horario
        EntityLocal local = repoLocal.buscarParaReservar(request.getIdLocal())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Local no encontrado"));
        EntityUsuario usuario = repoUsuario.findById(idUsuario)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        LocalDateTime inicio = request.getFechaInicio();
        LocalDateTime fin = request.getFechaFin();
        LocalDateTime ahora = LocalDateTime.now(ZONA_LOCAL);

        if (!Boolean.TRUE.equals(usuario.getEstado())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "La cuenta está desactivada");
        }
        if (!EnumEstadoLocal.ACTIVO.name().equals(local.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El local no está disponible");
        }
        if (local.getIdUsuario().equals(idUsuario)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No puede reservar su propio local");
        }
        if (!inicio.isAfter(ahora) || !fin.isAfter(inicio)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El rango de fechas no es válido");
        }
        if (inicio.getMinute() != 0 || inicio.getSecond() != 0 || inicio.getNano() != 0
                || fin.getMinute() != 0 || fin.getSecond() != 0 || fin.getNano() != 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Las horas de reserva deben estar en punto");
        }

        ZonedDateTime inicioZonificado = inicio.atZone(ZONA_LOCAL);
        ZonedDateTime finZonificado = fin.atZone(ZONA_LOCAL);
        long duracionHoras = ChronoUnit.HOURS.between(inicioZonificado, finZonificado);

        if (duracionHoras <= 0 || ChronoUnit.MINUTES.between(inicioZonificado, finZonificado) % 60 != 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Solo se reserva por horas completas");
        }
        if (request.getCantidadPersonas() > local.getCapacidad()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Se supera la capacidad del local");
        }
        if (repoReserva.existeCruce(local.getIdLocal(), inicio, fin, ESTADOS_VIGENTES)
                || repoBloqueoHorario.existeCruce(local.getIdLocal(), inicio, fin)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El horario ya está ocupado");
        }

        boolean inmediata = EnumTipoReserva.INMEDIATA.name().equals(local.getTipoReserva());
        List<ServicioReservado> extras = calcularServicios(request);
        BigDecimal costoServicios = extras.stream().map(ServicioReservado::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal total = local.getPrecioPorHora().multiply(BigDecimal.valueOf(duracionHoras)).add(costoServicios);
        if (total.compareTo(MONTO_MAXIMO) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El total supera el monto permitido por reserva");
        }
        if (request.getMontoEsperado() != null && total.compareTo(request.getMontoEsperado()) != 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El precio cambió. Revisa el nuevo total antes de reservar");
        }

        EntityReserva entity = new EntityReserva();
        entity.setIdReserva(UUID.randomUUID().toString());
        entity.setIdUsuario(idUsuario);
        entity.setIdLocal(local.getIdLocal());
        entity.setFechaInicio(inicio);
        entity.setFechaFin(fin);
        entity.setCantidadPersonas(request.getCantidadPersonas());
        entity.setPrecioPorHora(local.getPrecioPorHora());
        entity.setMontoTotal(total);
        entity.setServiciosReservados(extras);
        entity.setEstado(inmediata ? EnumEstadoReserva.ACEPTADA.name() : EnumEstadoReserva.PENDIENTE.name());
        entity.setFechaExpiracion(calcularExpiracion(inicio));
        entity.setFechaCreacion(ahora);
        entity.setFechaActualizacion(ahora);

        repoReserva.save(entity);

        repoUsuario.findById(local.getIdUsuario()).map(EntityUsuario::getCorreo).filter(correo -> !correo.isBlank())
                .ifPresent(correo -> eventos.publishEvent(new CorreoNuevaReserva.Solicitud(correo, local.getNombre(),
                        inicio, fin, request.getCantidadPersonas(), entity.getIdReserva())));
        return convertirParaCliente(entity, local);
    }

    private List<ServicioReservado> calcularServicios(RequestReserva request) {
        List<String> ids = request.getIdServicios();
        if (ids == null || ids.isEmpty()) return List.of();
        if (new LinkedHashSet<>(ids).size() != ids.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecciona cada servicio una sola vez");
        }
        if (request.getMontoEsperado() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Confirma el monto total de la reserva");
        }

        Map<String, ResponseServicio> disponibles = businessLocal.listarServicios(request.getIdLocal()).stream()
                .collect(Collectors.toMap(ResponseServicio::getIdServicio, Function.identity()));
        return ids.stream().map(id -> {
            ResponseServicio servicio = disponibles.get(id);
            if (servicio == null || servicio.getPrecioAdicional() == null || servicio.getPrecioAdicional().signum() <= 0) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Uno de los servicios seleccionados ya no está disponible como adicional");
            }
            UnidadCobroServicio unidad = servicio.getUnidadCobro() == UnidadCobroServicio.POR_PERSONA
                    ? UnidadCobroServicio.POR_PERSONA : UnidadCobroServicio.POR_RESERVA;
            BigDecimal precio = servicio.getPrecioAdicional();
            BigDecimal subtotal = unidad == UnidadCobroServicio.POR_PERSONA
                    ? precio.multiply(BigDecimal.valueOf(request.getCantidadPersonas())) : precio;
            return new ServicioReservado(id, servicio.getNombre(), unidad, precio, subtotal);
        }).toList();
    }

    /** Propietario. */
    @Transactional
    public ResponseReserva aceptar(String idPropietario, String idReserva) {
        EntityReserva entity = buscarPendienteDelPropietario(idPropietario, idReserva);
        entity.setFechaExpiracion(calcularExpiracion(entity.getFechaInicio()));
        return cambiarEstado(entity, EnumEstadoReserva.ACEPTADA);
    }

    /** Propietario. */
    @Transactional
    public ResponseReserva rechazar(String idPropietario, String idReserva) {
        EntityReserva entity = buscarPendienteDelPropietario(idPropietario, idReserva);
        return cambiarEstado(entity, EnumEstadoReserva.RECHAZADA);
    }

    /** Puede cancelar el cliente o el propietario del local. */
    @Transactional
    public ResponseReserva cancelar(String idUsuario, String idReserva) {
        EntityReserva entity = buscar(idReserva);
        EntityLocal local = buscarLocal(entity.getIdLocal());
        boolean esCliente = entity.getIdUsuario().equals(idUsuario);
        boolean esPropietario = local.getIdUsuario().equals(idUsuario);

        if (!esCliente && !esPropietario) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No puede cancelar esta reserva");
        }
        if (!ESTADOS_VIGENTES.contains(entity.getEstado()) || !entity.getFechaInicio().isAfter(LocalDateTime.now(ZONA_LOCAL))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La reserva ya no se puede cancelar");
        }

        boolean reembolsa = esPropietario || dentroDelPlazo(local.getPoliticaCancelacion(), entity.getFechaInicio());

        for (EntityPago pago : repoPago.findByIdReserva(idReserva)) {
            if (EnumEstadoPago.APROBADO.name().equals(pago.getEstado()) && reembolsa) {
                pago.setEstado(EnumEstadoPago.REEMBOLSADO.name());
            } else if (EnumEstadoPago.PENDIENTE.name().equals(pago.getEstado())) {
                pago.setEstado(EnumEstadoPago.RECHAZADO.name());
            } else {
                continue;
            }
            pago.setFechaActualizacion(LocalDateTime.now(ZONA_LOCAL));
            repoPago.save(pago);
        }

        return cambiarEstado(entity, EnumEstadoReserva.CANCELADA);
    }

    @Transactional(readOnly = true)
    public List<ResponseReserva> listarDelCliente(String idUsuario) {
        return repoReserva.findByIdUsuario(idUsuario).stream()
                .map(reserva -> convertirParaCliente(reserva, reserva.getParentLocal())).toList();
    }

    @Transactional(readOnly = true)
    public List<ResponseReserva> listarDelPropietario(String idPropietario) {
        return repoReserva.findByParentLocalIdUsuario(idPropietario).stream().map(this::convertir).toList();
    }

    /** Cada minuto expira las reservas vencidas y completa las ya realizadas. */
    @Scheduled(fixedRate = 60000)
    @Transactional
    public void actualizarVencidas() {
        LocalDateTime ahora = LocalDateTime.now(ZONA_LOCAL);

        for (EnumEstadoReserva estado : List.of(EnumEstadoReserva.PENDIENTE, EnumEstadoReserva.ACEPTADA)) {
            for (EntityReserva entity : repoReserva.findByEstadoAndFechaExpiracionBefore(estado.name(), ahora)) {
                for (EntityPago pago : repoPago.findByIdReserva(entity.getIdReserva())) {
                    if (EnumEstadoPago.PENDIENTE.name().equals(pago.getEstado())) {
                        pago.setEstado(EnumEstadoPago.RECHAZADO.name());
                        pago.setFechaActualizacion(ahora);
                        repoPago.save(pago);
                    }
                }
                cambiarEstado(entity, EnumEstadoReserva.EXPIRADA);
            }
        }

        for (EntityReserva entity : repoReserva.findByEstadoAndFechaFinBefore(EnumEstadoReserva.CONFIRMADA.name(), ahora)) {
            cambiarEstado(entity, EnumEstadoReserva.COMPLETADA);
        }
    }

    EntityReserva buscar(String idReserva) {
        return repoReserva.findById(idReserva)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva no encontrada"));
    }

    EntityLocal buscarLocal(String idLocal) {
        return repoLocal.findById(idLocal)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Local no encontrado"));
    }

    /** Plazo de 24 horas, sin pasar del inicio del evento. */
    LocalDateTime calcularExpiracion(LocalDateTime inicio) {
        LocalDateTime limite = LocalDateTime.now(ZONA_LOCAL).plusHours(24);
        return limite.isBefore(inicio) ? limite : inicio;
    }

    ResponseReserva cambiarEstado(EntityReserva entity, EnumEstadoReserva estado) {
        entity.setEstado(estado.name());
        entity.setFechaActualizacion(LocalDateTime.now(ZONA_LOCAL));
        repoReserva.save(entity);
        return convertir(entity);
    }

    private EntityReserva buscarPendienteDelPropietario(String idPropietario, String idReserva) {
        EntityReserva entity = buscar(idReserva);

        if (!buscarLocal(entity.getIdLocal()).getIdUsuario().equals(idPropietario)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "La reserva no es de su local");
        }
        if (!EnumEstadoReserva.PENDIENTE.name().equals(entity.getEstado())
                || !entity.getFechaExpiracion().isAfter(LocalDateTime.now(ZONA_LOCAL))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La reserva ya no está pendiente");
        }

        return entity;
    }

    /** Horas de anticipación para recibir reembolso según la política. */
    private boolean dentroDelPlazo(String politica, LocalDateTime inicio) {
        long horas = switch (EnumPoliticaCancelacion.valueOf(politica)) {
            case FLEXIBLE -> 48;
            case MODERADA -> 5 * 24;
            case ESTRICTA -> 14 * 24;
        };
        return inicio.isAfter(LocalDateTime.now(ZONA_LOCAL).plusHours(horas));
    }

    private ResponseReserva convertirParaCliente(EntityReserva reserva, EntityLocal local) {
        ResponseReserva response = convertir(reserva);
        if (local != null) {
            response.setNombreLocal(local.getNombre());
            response.setWhatsappPropietario(local.getWhatsappReservas());
        }
        return response;
    }

    private ResponseReserva convertir(EntityReserva entity) {
        ResponseReserva response = new ResponseReserva();
        response.setIdReserva(entity.getIdReserva());
        response.setIdUsuario(entity.getIdUsuario());
        response.setIdLocal(entity.getIdLocal());
        response.setFechaInicio(entity.getFechaInicio());
        response.setFechaFin(entity.getFechaFin());
        response.setCantidadPersonas(entity.getCantidadPersonas());
        response.setPrecioPorHora(entity.getPrecioPorHora());
        response.setMontoTotal(entity.getMontoTotal());
        response.setServiciosReservados(entity.getServiciosReservados() == null ? List.of() : entity.getServiciosReservados());
        response.setFechaExpiracion(entity.getFechaExpiracion());
        response.setEstado(entity.getEstado());
        return response;
    }
}
