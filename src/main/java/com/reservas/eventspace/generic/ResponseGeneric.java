package com.reservas.eventspace.generic;
 
import java.util.List;
 
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import lombok.Getter;
import lombok.Setter;
 
/** Convierte cualquier error en un ResponseGeneric para que el frontend reciba siempre el mismo formato. */
@RestControllerAdvice
@Getter
@Setter
public class ResponseGeneric {
 
    private static final Logger LOGGER = LoggerFactory.getLogger(ResponseGeneric.class);

    private String type;
    private String status;
    private List<String> listMessage;

    public static ResponseGeneric error(HttpStatus status, String message) {
        return error(status, List.of(message));
    }

    public static ResponseGeneric error(HttpStatus status, List<String> messages) {
        ResponseGeneric response = new ResponseGeneric();
        response.type = "error";
        response.status = String.valueOf(status.value());
        response.listMessage = List.copyOf(messages);
        return response;
    }
 
    /** Los errores que lanzan los Business (404, 409, 403, etc.), con su mensaje. */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ResponseGeneric> manejarStatus(ResponseStatusException exception) {
        HttpStatus status = HttpStatus.resolve(exception.getStatusCode().value());
        if (status == null) {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        String mensaje = exception.getReason() != null ? exception.getReason() : status.getReasonPhrase();
        return responder(status, mensaje);
    }
 
    /** Errores de @Valid en el cuerpo de la petición: un mensaje por campo. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ResponseGeneric> manejarValidacion(MethodArgumentNotValidException exception) {
        List<String> mensajes = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .distinct()
                .toList();
        if (mensajes.isEmpty()) {
            mensajes = List.of("Los datos enviados no son válidos");
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ResponseGeneric.error(HttpStatus.BAD_REQUEST, mensajes));
    }
 
    /** JSON mal formado, fechas con formato incorrecto, enums inválidos, etc. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ResponseGeneric> manejarCuerpoInvalido(HttpMessageNotReadableException exception) {
        return responder(HttpStatus.BAD_REQUEST, "El cuerpo de la petición no es válido o tiene un formato incorrecto");
    }
 
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ResponseGeneric> manejarParametroFaltante(MissingServletRequestParameterException exception) {
        return responder(HttpStatus.BAD_REQUEST, "Falta el parámetro '" + exception.getParameterName() + "'");
    }
 
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ResponseGeneric> manejarTipoIncorrecto(MethodArgumentTypeMismatchException exception) {
        return responder(HttpStatus.BAD_REQUEST, "El valor del parámetro '" + exception.getName() + "' no es válido");
    }
 
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ResponseGeneric> manejarMetodo(HttpRequestMethodNotSupportedException exception) {
        return responder(HttpStatus.METHOD_NOT_ALLOWED, "Método no permitido para esta ruta");
    }
 
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ResponseGeneric> manejarRutaInexistente(NoResourceFoundException exception) {
        return responder(HttpStatus.NOT_FOUND, "Recurso no encontrado");
    }
 
    /** Dos personas modificaron la misma reserva a la vez (@Version). */
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ResponseGeneric> manejarConcurrencia(ObjectOptimisticLockingFailureException exception) {
        return responder(HttpStatus.CONFLICT, "El registro fue modificado por otra persona. Vuelva a intentarlo");
    }
 
    /** Violaciones de unicidad o llaves foráneas que no se validaron antes. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ResponseGeneric> manejarIntegridad(DataIntegrityViolationException exception) {
        LOGGER.warn("Violación de integridad de datos", exception);
        return responder(HttpStatus.CONFLICT, "La operación entra en conflicto con datos existentes");
    }
 
    // Sin estos dos, el handler de Exception los convertiría en 500.
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ResponseGeneric> manejarAccesoDenegado(AccessDeniedException exception) {
        return responder(HttpStatus.FORBIDDEN, "No cuenta con permisos para acceder a este recurso.");
    }
 
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ResponseGeneric> manejarNoAutenticado(AuthenticationException exception) {
        return responder(HttpStatus.UNAUTHORIZED, "Sesión no iniciada o token inválido.");
    }
 
    /** Cualquier error inesperado: se registra en el log y no se expone el detalle al cliente. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ResponseGeneric> manejarInesperado(Exception exception) {
        LOGGER.error("Error inesperado", exception);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "Ocurrió un error interno. Inténtelo más tarde");
    }
 
    private ResponseEntity<ResponseGeneric> responder(HttpStatus status, String mensaje) {
        return ResponseEntity.status(status).body(ResponseGeneric.error(status, mensaje));
    }
}
