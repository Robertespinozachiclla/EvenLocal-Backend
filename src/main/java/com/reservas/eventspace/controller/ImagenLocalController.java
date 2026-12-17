package com.reservas.eventspace.controller;

import java.security.Principal;
import java.util.List;

import com.reservas.eventspace.business.BusinessImagenLocal;
import com.reservas.eventspace.dto.request.RequestImagenLocal;
import com.reservas.eventspace.dto.response.ResponseImagenLocal;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class ImagenLocalController {
    private final BusinessImagenLocal business;

    public ImagenLocalController(BusinessImagenLocal business) {
        this.business = business;
    }

    @PostMapping("/propietario/imagen")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseImagenLocal agregar(
            Principal principal,
            @Valid @RequestBody RequestImagenLocal request) {
        return business.agregar(principal.getName(), request);
    }

    @PostMapping(value = "/propietario/imagen/archivos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public List<ResponseImagenLocal> subir(Principal principal, @RequestPart("idLocal") String idLocal,
            @RequestPart("archivos") List<MultipartFile> archivos) {
        return business.subir(principal.getName(), idLocal, archivos);
    }

    @GetMapping(value = "/local/publico/imagen/{idImagenLocal}",
            produces = {"image/jpeg", "image/png", "image/gif", "image/webp"})
    @ApiResponse(responseCode = "200", description = "Archivo de imagen", content = {
            @Content(mediaType = "image/jpeg", schema = @Schema(type = "string", format = "binary")),
            @Content(mediaType = "image/png", schema = @Schema(type = "string", format = "binary")),
            @Content(mediaType = "image/gif", schema = @Schema(type = "string", format = "binary")),
            @Content(mediaType = "image/webp", schema = @Schema(type = "string", format = "binary"))
    })
    public ResponseEntity<byte[]> ver(@PathVariable("idImagenLocal") String idImagenLocal, HttpServletRequest request) {
        Principal principal = request.getUserPrincipal();
        var archivo = business.obtenerArchivo(idImagenLocal, principal == null ? null : principal.getName(),
                request.isUserInRole("ADMINISTRADOR"));
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(archivo.tipo()))
                .cacheControl(CacheControl.noStore()).body(archivo.contenido());
    }

    @DeleteMapping("/propietario/imagen/{idImagenLocal}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(
            Principal principal,
            @PathVariable("idImagenLocal") String idImagenLocal) {
        business.eliminar(principal.getName(), idImagenLocal);
    }
}
