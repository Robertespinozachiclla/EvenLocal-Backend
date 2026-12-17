package com.reservas.eventspace.business;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.LinkedHashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.reservas.eventspace.dto.request.ConfiguracionServicioLocal;
import com.reservas.eventspace.dto.request.RequestLocal;
import com.reservas.eventspace.dto.response.LocalPopular;
import com.reservas.eventspace.dto.response.ResponseImagenLocal;
import com.reservas.eventspace.dto.response.ResponseLocal;
import com.reservas.eventspace.dto.response.ResponseServicio;
import com.reservas.eventspace.entity.EntityImagenLocal;
import com.reservas.eventspace.entity.EntityLocal;
import com.reservas.eventspace.entity.EntityLocalServicio;
import com.reservas.eventspace.repository.RepositoryImagenLocal;
import com.reservas.eventspace.repository.RepositoryLocal;
import com.reservas.eventspace.repository.RepositoryLocalServicio;
import com.reservas.eventspace.repository.RepositoryServicio;
import com.reservas.eventspace.staticdata.EnumEstadoLocal;
import com.reservas.eventspace.staticdata.EnumEstadoReserva;
import com.reservas.eventspace.staticdata.EnumPoliticaCancelacion;
import com.reservas.eventspace.staticdata.EnumTipoReserva;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BusinessLocal {
    private static final ZoneId ZONA_LOCAL = ZoneId.of("America/Lima");

    private final RepositoryLocal repoLocal;
    private final RepositoryLocalServicio repoLocalServicio;
    private final RepositoryServicio repoServicio;
    private final RepositoryImagenLocal repoImagenLocal;
    private final BusinessUsuario businessUsuario;
    private final BusinessServicio businessServicio;

    public BusinessLocal(RepositoryLocal repoLocal, RepositoryLocalServicio repoLocalServicio, RepositoryServicio repoServicio,
            RepositoryImagenLocal repoImagenLocal, BusinessUsuario businessUsuario, BusinessServicio businessServicio) {
        this.repoLocal = repoLocal;
        this.repoLocalServicio = repoLocalServicio;
        this.repoServicio = repoServicio;
        this.repoImagenLocal = repoImagenLocal;
        this.businessUsuario = businessUsuario;
        this.businessServicio = businessServicio;
    }

    /** El local queda pendiente de revisión. */
    @Transactional
    public ResponseLocal publicar(String idUsuario, RequestLocal request) {
        businessUsuario.exigirPropietario(idUsuario);

        EntityLocal entity = new EntityLocal();
        entity.setIdLocal(UUID.randomUUID().toString());
        entity.setIdUsuario(idUsuario);
        entity.setEstado(EnumEstadoLocal.PENDIENTE.name());
        entity.setCreatedAt(LocalDateTime.now(ZONA_LOCAL));
        copiarDatos(request, entity);

        repoLocal.save(entity);
        guardarServicios(entity.getIdLocal(), request);

        return convertirParaPropietario(entity);
    }

    @Transactional
    public ResponseLocal actualizar(String idUsuario, String idLocal, RequestLocal request) {
        EntityLocal entity = bloquearDelPropietario(idUsuario, idLocal);

        boolean cambiaDireccion = !entity.getDireccion().equals(request.getDireccion().trim())
                || !entity.getDistrito().equals(request.getDistrito().trim())
                || !entity.getCiudad().equals(request.getCiudad().trim());
        boolean rechazado = EnumEstadoLocal.RECHAZADO.name().equals(entity.getEstado());

        copiarDatos(request, entity);
        if (cambiaDireccion && !request.isCoordenadasEnviadas()) {
            entity.setLatitud(null);
            entity.setLongitud(null);
        }

        // Cambiar la dirección o corregir un rechazo exige nueva aprobación
        if (cambiaDireccion || rechazado) {
            entity.setEstado(EnumEstadoLocal.PENDIENTE.name());
            entity.setMotivoRechazo(null);
        }

        repoLocal.save(entity);
        guardarServicios(idLocal, request);

        return convertirParaPropietario(entity);
    }

    @Transactional
    public ResponseLocal pausar(String idUsuario, String idLocal) {
        EntityLocal entity = buscarDelPropietario(idUsuario, idLocal);
        return cambiarEstado(entity, EnumEstadoLocal.ACTIVO, EnumEstadoLocal.INACTIVO);
    }

    @Transactional
    public ResponseLocal reactivar(String idUsuario, String idLocal) {
        EntityLocal entity = buscarDelPropietario(idUsuario, idLocal);
        return cambiarEstado(entity, EnumEstadoLocal.INACTIVO, EnumEstadoLocal.ACTIVO);
    }

    /** Administrador. */
    @Transactional
    public ResponseLocal aprobar(String idLocal) {
        return cambiarEstado(buscar(idLocal), EnumEstadoLocal.PENDIENTE, EnumEstadoLocal.ACTIVO);
    }

    /** Administrador. */
    @Transactional
    public ResponseLocal rechazar(String idLocal, String motivo) {
        if (motivo == null || motivo.isBlank() || motivo.length() > 500) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Indique un motivo de hasta 500 caracteres");
        }

        EntityLocal entity = buscar(idLocal);
        entity.setMotivoRechazo(motivo.trim());

        return cambiarEstado(entity, EnumEstadoLocal.PENDIENTE, EnumEstadoLocal.RECHAZADO);
    }

    /** Búsqueda pública. Los filtros que lleguen vacíos se ignoran. */
    @Transactional(readOnly = true)
    public List<ResponseLocal> buscarPublicos(
            String texto, String ciudad, String distrito, Integer personas, BigDecimal precioMaximo) {
        List<String> terminos = texto == null || texto.isBlank()
                ? List.of()
                : List.of(normalizar(texto).split("\\s+"));
        return repoLocal.findByEstado(EnumEstadoLocal.ACTIVO.name()).stream()
                .filter(l -> terminos.isEmpty() || coincideBusqueda(l, terminos))
                .filter(l -> ciudad == null || ciudad.isBlank() || l.getCiudad().equalsIgnoreCase(ciudad.trim()))
                .filter(l -> distrito == null || distrito.isBlank() || l.getDistrito().equalsIgnoreCase(distrito.trim()))
                .filter(l -> personas == null || l.getCapacidad() >= personas)
                .filter(l -> precioMaximo == null || l.getPrecioPorHora().compareTo(precioMaximo) <= 0)
                .map(this::convertir)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LocalPopular> listarMasReservados() {
        return repoLocal.listarMasReservados(EnumEstadoLocal.ACTIVO.name(),
                List.of(EnumEstadoReserva.CONFIRMADA.name(), EnumEstadoReserva.COMPLETADA.name()), PageRequest.of(0, 6))
                .stream().map(item -> new LocalPopular(convertir(item.getLocal()), item.getReservas())).toList();
    }

    private boolean coincideBusqueda(EntityLocal local, List<String> terminos) {
        String datos = normalizar(String.join(" ",
                local.getNombre(), local.getDireccion(), local.getDistrito(), local.getCiudad()));
        return terminos.stream().allMatch(datos::contains);
    }

    private String normalizar(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT)
                .trim();
    }

    @Transactional(readOnly = true)
    public ResponseLocal obtenerPublico(String idLocal) {
        EntityLocal entity = buscar(idLocal);

        if (!EnumEstadoLocal.ACTIVO.name().equals(entity.getEstado())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Local no encontrado");
        }

        return convertir(entity);
    }

    @Transactional(readOnly = true)
    public List<ResponseLocal> listarDelPropietario(String idUsuario) {
        return repoLocal.findByIdUsuario(idUsuario).stream().map(this::convertirParaPropietario).toList();
    }

    /** Administrador. */
    @Transactional(readOnly = true)
    public List<ResponseLocal> listarPendientes() {
        return repoLocal.findByEstado(EnumEstadoLocal.PENDIENTE.name()).stream().map(this::convertir).toList();
    }

    EntityLocal buscar(String idLocal) {
        return repoLocal.findById(idLocal)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Local no encontrado"));
    }

    EntityLocal buscarDelPropietario(String idUsuario, String idLocal) {
        return validarPropietario(idUsuario, buscar(idLocal));
    }

    EntityLocal bloquearDelPropietario(String idUsuario, String idLocal) {
        EntityLocal entity = repoLocal.buscarParaReservar(idLocal)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Local no encontrado"));
        return validarPropietario(idUsuario, entity);
    }

    private EntityLocal validarPropietario(String idUsuario, EntityLocal entity) {

        if (!entity.getIdUsuario().equals(idUsuario)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "El local no le pertenece");
        }

        return entity;
    }

    private ResponseLocal cambiarEstado(EntityLocal entity, EnumEstadoLocal actual, EnumEstadoLocal nuevo) {
        if (!actual.name().equals(entity.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El estado del local no permite esta acción");
        }

        entity.setEstado(nuevo.name());
        entity.setUpdatedAt(LocalDateTime.now(ZONA_LOCAL));
        repoLocal.save(entity);

        return convertir(entity);
    }

    private void copiarDatos(RequestLocal request, EntityLocal entity) {
        EnumTipoReserva tipo = EnumTipoReserva.fromValue(request.getTipoReserva());
        EnumPoliticaCancelacion politica = EnumPoliticaCancelacion.fromValue(request.getPoliticaCancelacion());

        if (tipo == null || politica == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tipo de reserva o política no válidos");
        }

        entity.setNombre(request.getNombre().trim());
        entity.setDescripcion(request.getDescripcion());
        entity.setDireccion(request.getDireccion().trim());
        if (request.getWhatsappReservas() != null) {
            String telefono = request.getWhatsappReservas().replace("+", "");
            entity.setWhatsappReservas(telefono.isEmpty() ? null : telefono);
        }
        entity.setDistrito(request.getDistrito().trim());
        entity.setCiudad(request.getCiudad().trim());
        if (request.isCoordenadasEnviadas()) {
            if ((request.getLatitud() == null) != (request.getLongitud() == null)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Indique latitud y longitud juntas");
            }
            entity.setLatitud(request.getLatitud());
            entity.setLongitud(request.getLongitud());
        }
        entity.setCapacidad(request.getCapacidad());
        entity.setPrecioPorHora(request.getPrecioPorHora());
        entity.setTipoReserva(tipo.name());
        entity.setPoliticasCancelacion(politica.name());
        entity.setUpdatedAt(LocalDateTime.now(ZONA_LOCAL));
    }

    /** Reemplaza los servicios del local. Si la lista no llega, no los modifica. */
    private void guardarServicios(String idLocal, RequestLocal request) {
        if (request.getIdServicios() == null && request.getServiciosConfigurados() == null) {
            return;
        }

        Map<String, ConfiguracionServicioLocal> configuraciones = new LinkedHashMap<>();
        if (request.getServiciosConfigurados() != null) {
            for (ConfiguracionServicioLocal config : request.getServiciosConfigurados()) {
                if (configuraciones.putIfAbsent(config.idServicio(), config) != null) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Configura cada servicio una sola vez");
                }
            }
        }
        Set<String> ids = request.getServiciosConfigurados() != null
                ? configuraciones.keySet() : new LinkedHashSet<>(request.getIdServicios());
        Map<String, EntityLocalServicio> actuales = repoLocalServicio.findByIdLocal(idLocal).stream()
                .collect(Collectors.toMap(EntityLocalServicio::getIdServicio, Function.identity(), (a, b) -> a));
        repoLocalServicio.deleteAll(actuales.values().stream().filter(item -> !ids.contains(item.getIdServicio())).toList());

        LocalDateTime ahora = LocalDateTime.now(ZONA_LOCAL);
        for (String idServicio : ids) {
            EntityLocalServicio entity = actuales.get(idServicio);
            if (entity == null) {
                if (idServicio == null || !repoServicio.existsById(idServicio)) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Uno de los servicios no existe");
                }
                entity = new EntityLocalServicio();
                entity.setIdLocalServicio(UUID.randomUUID().toString());
                entity.setIdLocal(idLocal);
                entity.setIdServicio(idServicio);
                entity.setCreatedAt(ahora);
            }
            ConfiguracionServicioLocal config = configuraciones.get(idServicio);
            if (config != null) {
                entity.setNombrePersonalizado(textoOpcional(config.nombre()));
                entity.setDescripcionPersonalizada(textoOpcional(config.descripcion()));
                entity.setPrecioAdicional(config.precioAdicional());
                entity.setUnidadCobro(config.unidadCobro());
            }
            entity.setUpdatedAt(ahora);
            repoLocalServicio.save(entity);
        }
    }

    private String textoOpcional(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }

    private ResponseLocal convertirParaPropietario(EntityLocal entity) {
        ResponseLocal response = convertir(entity);
        response.setWhatsappReservas(entity.getWhatsappReservas());
        return response;
    }

    private ResponseLocal convertir(EntityLocal entity) {
        ResponseLocal response = new ResponseLocal();
        response.setIdLocal(entity.getIdLocal());
        response.setIdUsuario(entity.getIdUsuario());
        response.setNombre(entity.getNombre());
        response.setDescripcion(entity.getDescripcion());
        response.setDireccion(entity.getDireccion());
        response.setDistrito(entity.getDistrito());
        response.setCiudad(entity.getCiudad());
        response.setLatitud(entity.getLatitud());
        response.setLongitud(entity.getLongitud());
        response.setCapacidad(entity.getCapacidad());
        response.setPrecioPorHora(entity.getPrecioPorHora());
        response.setTipoReserva(entity.getTipoReserva());
        response.setPoliticaCancelacion(entity.getPoliticasCancelacion());
        response.setMotivoRechazo(entity.getMotivoRechazo());
        response.setEstado(entity.getEstado());

        response.setServicios(listarServicios(entity.getIdLocal()));
        response.setImagenes(repoImagenLocal.findByIdLocalOrderByOrdenAsc(entity.getIdLocal()).stream()
                .map(this::convertirImagen).toList());
        return response;
    }

    List<ResponseServicio> listarServicios(String idLocal) {
        Map<String, EntityLocalServicio> configurados = repoLocalServicio.findByIdLocal(idLocal).stream()
                .collect(Collectors.toMap(EntityLocalServicio::getIdServicio, Function.identity(), (a, b) -> a));
        return repoServicio.findAllById(configurados.keySet()).stream().map(servicio -> {
            ResponseServicio detalle = businessServicio.convertir(servicio);
            EntityLocalServicio config = configurados.get(servicio.getIdServicio());
            if (config.getNombrePersonalizado() != null) detalle.setNombre(config.getNombrePersonalizado());
            if (config.getDescripcionPersonalizada() != null) detalle.setDescripcion(config.getDescripcionPersonalizada());
            detalle.setPrecioAdicional(config.getPrecioAdicional());
            detalle.setUnidadCobro(config.getUnidadCobro());
            return detalle;
        }).toList();
    }

    ResponseImagenLocal convertirImagen(EntityImagenLocal entity) {
        ResponseImagenLocal response = new ResponseImagenLocal();
        response.setIdImagenLocal(entity.getIdImagenLocal());
        response.setIdLocal(entity.getIdLocal());
        response.setUrlImagen(entity.getUrlImagen());
        response.setOrden(entity.getOrden());
        return response;
    }
}
