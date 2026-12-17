package com.reservas.eventspace.business;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.reservas.eventspace.dto.request.RequestUsuario;
import com.reservas.eventspace.dto.response.ResponseUsuario;
import com.reservas.eventspace.entity.EntityUsuario;
import com.reservas.eventspace.repository.RepositoryUsuario;
import com.reservas.eventspace.staticdata.EnumRole;

@Service 
public class BusinessUsuario {
    private final RepositoryUsuario repoUsuario;
    private final PasswordEncoder passwordEncoder;
    
    public BusinessUsuario(RepositoryUsuario repoUsuario, PasswordEncoder passwordEncoder) {
        this.repoUsuario = repoUsuario;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional 
    public ResponseUsuario registrar(RequestUsuario request) {
        String correo = request.getCorreo().toLowerCase(Locale.ROOT);

        if (repoUsuario.existsByCorreo(correo)) {
            throw new ResponseStatusException (HttpStatus.CONFLICT, "El correo ya está registrado.");
        }

        if (request.getContrasena().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña debe tener al menos 8 caracteres.");
        }

        LocalDateTime ahora = LocalDateTime.now();
        
        EntityUsuario entity = new EntityUsuario();
        entity.setIdUsuario(UUID.randomUUID().toString());
        entity.setNombre(request.getNombre().trim());
        entity.setApellido(request.getApellido().trim());
        entity.setCorreo(correo);
        entity.setContrasena(passwordEncoder.encode(request.getContrasena()));
        entity.setTelefono(request.getTelefono());
        entity.setRol(EnumRole.CLIENTE.getCode());
        entity.setEstado(true);
        entity.setCreatedAt(ahora);
        entity.setUpdatedAt(ahora);

        repoUsuario.save(entity);

        return convertir(entity);
    } 
    
    void exigirPropietario(String idUsuario) {
        EntityUsuario entity = buscar(idUsuario);
        if (!Boolean.TRUE.equals(entity.getEstado()) || !EnumRole.PROPIETARIO.getCode().equals(entity.getRol())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Necesitas una cuenta de propietario aprobada para publicar locales");
        }
    }

    @Transactional(readOnly = true)
    public ResponseUsuario obtener(String idUsuario) {
        return convertir(buscar(idUsuario));
    }

    private EntityUsuario buscar(String idUsuario) {
        return repoUsuario.findById(idUsuario)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    /** Pasa de entidad a respuesta, sin exponer la contraseña. */
    private ResponseUsuario convertir(EntityUsuario entity) {
        ResponseUsuario response = new ResponseUsuario();
        response.setIdUsuario(entity.getIdUsuario());
        response.setNombre(entity.getNombre());
        response.setApellido(entity.getApellido());
        response.setCorreo(entity.getCorreo());
        response.setTelefono(entity.getTelefono());
        response.setRol(entity.getRol());
        response.setActivo(entity.getEstado());
        return response;
    }
}
