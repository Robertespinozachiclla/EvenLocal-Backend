package com.reservas.eventspace.business;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.reservas.eventspace.dto.request.RequestImagenLocal;
import com.reservas.eventspace.dto.response.ResponseImagenLocal;
import com.reservas.eventspace.entity.EntityArchivoImagenLocal;
import com.reservas.eventspace.entity.EntityImagenLocal;
import com.reservas.eventspace.entity.EntityLocal;
import com.reservas.eventspace.repository.RepositoryArchivoImagenLocal;
import com.reservas.eventspace.repository.RepositoryImagenLocal;
import com.reservas.eventspace.staticdata.EnumEstadoLocal;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BusinessImagenLocal {
    private static final long MIB = 1024 * 1024;
    private static final Set<String> FORMATOS = Set.of("image/jpeg", "image/png", "image/gif", "image/webp");

    private final RepositoryImagenLocal repoImagenLocal;
    private final RepositoryArchivoImagenLocal archivos;
    private final BusinessLocal businessLocal;

    public BusinessImagenLocal(RepositoryImagenLocal repoImagenLocal, RepositoryArchivoImagenLocal archivos,
            BusinessLocal businessLocal) {
        this.repoImagenLocal = repoImagenLocal;
        this.archivos = archivos;
        this.businessLocal = businessLocal;
    }

    @Transactional
    public ResponseImagenLocal agregar(String idUsuario, RequestImagenLocal request) {
        businessLocal.bloquearDelPropietario(idUsuario, request.getIdLocal());
        String url = request.getUrlImagen().trim();
        if (!url.startsWith("https://") && !url.startsWith("http://")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La dirección de la imagen no es válida");
        }

        int orden = request.getOrden() == null ? siguienteOrden(request.getIdLocal()) : request.getOrden();
        EntityImagenLocal imagen = guardarImagen(UUID.randomUUID().toString(), request.getIdLocal(), url, orden);
        return businessLocal.convertirImagen(imagen);
    }

    @Transactional
    public List<ResponseImagenLocal> subir(String idUsuario, String idLocal, List<MultipartFile> fotos) {
        businessLocal.bloquearDelPropietario(idUsuario, idLocal);
        long total = fotos.stream().mapToLong(MultipartFile::getSize).sum();
        if (fotos.isEmpty() || fotos.size() > 10 || total > 40 * MIB) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecciona hasta 10 fotos y un máximo de 40 MB en total");
        }

        int orden = siguienteOrden(idLocal);
        List<ResponseImagenLocal> resultado = new ArrayList<>(fotos.size());
        for (MultipartFile foto : fotos) {
            if (foto.isEmpty() || foto.getSize() > 10 * MIB) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cada foto debe tener contenido y pesar hasta 10 MB");
            }

            Archivo archivo = leer(foto);
            String idImagen = UUID.randomUUID().toString();
            EntityImagenLocal imagen = guardarImagen(idImagen, idLocal, "/local/publico/imagen/" + idImagen, orden++);
            EntityArchivoImagenLocal entity = new EntityArchivoImagenLocal();
            entity.setImagen(imagen);
            entity.setTipo(archivo.tipo());
            entity.setContenido(archivo.contenido());
            archivos.save(entity);
            resultado.add(businessLocal.convertirImagen(imagen));
        }
        return resultado;
    }

    @Transactional(readOnly = true)
    public Archivo obtenerArchivo(String idImagen, String idUsuario, boolean administrador) {
        EntityImagenLocal imagen = buscarImagen(idImagen);
        EntityLocal local = businessLocal.buscar(imagen.getIdLocal());
        if (!EnumEstadoLocal.ACTIVO.name().equals(local.getEstado())
                && !administrador && !local.getIdUsuario().equals(idUsuario)) {
            throw imagenNoEncontrada();
        }
        return archivos.findById(idImagen)
                .map(entity -> new Archivo(entity.getTipo(), entity.getContenido()))
                .orElseThrow(this::imagenNoEncontrada);
    }

    @Transactional
    public void eliminar(String idUsuario, String idImagenLocal) {
        EntityImagenLocal entity = buscarImagen(idImagenLocal);
        businessLocal.buscarDelPropietario(idUsuario, entity.getIdLocal());
        archivos.deleteById(idImagenLocal);
        archivos.flush();
        repoImagenLocal.delete(entity);
    }

    private EntityImagenLocal guardarImagen(String idImagen, String idLocal, String url, int orden) {
        LocalDateTime ahora = LocalDateTime.now();
        EntityImagenLocal entity = new EntityImagenLocal();
        entity.setIdImagenLocal(idImagen);
        entity.setIdLocal(idLocal);
        entity.setUrlImagen(url);
        entity.setOrden(orden);
        entity.setCreatedAt(ahora);
        entity.setUpdatedAt(ahora);
        return repoImagenLocal.save(entity);
    }

    private int siguienteOrden(String idLocal) {
        return repoImagenLocal.findFirstByIdLocalOrderByOrdenDesc(idLocal)
                .map(EntityImagenLocal::getOrden).map(orden -> orden + 1).orElse(0);
    }

    private Archivo leer(MultipartFile foto) {
        try {
            byte[] contenido = foto.getBytes();
            String tipo = URLConnection.guessContentTypeFromStream(new ByteArrayInputStream(contenido));
            if (tipo == null && contenido.length >= 20
                    && "RIFF".equals(new String(contenido, 0, 4, StandardCharsets.US_ASCII))
                    && "WEBP".equals(new String(contenido, 8, 4, StandardCharsets.US_ASCII))) {
                tipo = "image/webp";
            }
            if (tipo == null || !FORMATOS.contains(tipo)) {
                throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Usa fotos JPG, PNG, GIF o WebP");
            }
            return new Archivo(tipo, contenido);
        } catch (IOException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se pudo leer una de las fotos", exception);
        }
    }

    private EntityImagenLocal buscarImagen(String idImagenLocal) {
        return repoImagenLocal.findById(idImagenLocal).orElseThrow(this::imagenNoEncontrada);
    }

    private ResponseStatusException imagenNoEncontrada() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Imagen no encontrada");
    }

    public record Archivo(String tipo, byte[] contenido) {
    }
}
