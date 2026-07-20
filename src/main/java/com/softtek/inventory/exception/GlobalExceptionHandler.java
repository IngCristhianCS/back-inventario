package com.softtek.inventory.exception;

import com.softtek.inventory.dto.response.ApiError;
import com.softtek.inventory.dto.response.ApiError.FieldValidationError;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Manejo centralizado de excepciones. Traduce las distintas condiciones de
 * error a un formato uniforme {@link ApiError}.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(ResourceNotFoundException ex, HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request, null);
    }

   /**
     * Maneja excepciones de reglas de negocio (serie duplicada, transiciones, etc.).
     *
     * @param ex la excepcion de negocio
     * @param request la peticion HTTP original
     * @return respuesta de error con estado 409
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiError> handleBusiness(BusinessException ex, HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), request, null);
    }

   /**
     * Maneja excepciones de transiciones de estado invalidas.
     *
     * @param ex la excepcion de transicion de estado
     * @param request la peticion HTTP original
     * @return respuesta de error con estado 409
     */
    @ExceptionHandler(InvalidStateTransitionException.class)
    public ResponseEntity<ApiError> handleTransition(InvalidStateTransitionException ex, HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), request, null);
    }

   /**
     * Maneja excepciones de validacion de campos (@Valid).
     *
     * @param ex la excepcion de validacion
     * @param request la peticion HTTP original
     * @return respuesta de error con estado 400
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<FieldValidationError> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
                .map(this::toFieldError)
                .toList();
        String message = fieldErrors.isEmpty()
                ? "Datos invalidos"
                : fieldErrors.get(0).message();
        return build(HttpStatus.BAD_REQUEST, message, request, fieldErrors);
    }

   /**
     * Maneja solicitudes mal formadas o tipos de parametro invalidos.
     *
     * @param ex la excepcion de parseo o mapeo de parametros
     * @param request la peticion HTTP original
     * @return respuesta de error con detalles de la solicitud
     */
    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ApiError> handleBadRequest(Exception ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, "Solicitud mal formada o con datos invalidos", request, null);
    }

   /**
     * Maneja excepciones de violaciones de integridad de datos.
     *
     * @param ex la excepcion de violacion de integridad
     * @param request la peticion HTTP original
     * @return respuesta de error con estado 409
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleIntegrity(DataIntegrityViolationException ex, HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, "Violacion de integridad de datos", request, null);
    }

    /**
     * Maneja fallos de autenticacion y errores de credenciales.
     *
     * @param ex la excepcion de autenticacion
     * @param request la peticion HTTP original
     * @return respuesta de error con estado 401
     */
    @ExceptionHandler({BadCredentialsException.class, AuthenticationException.class})
    public ResponseEntity<ApiError> handleAuth(AuthenticationException ex, HttpServletRequest request) {
        return build(HttpStatus.UNAUTHORIZED, "Credenciales invalidas", request, null);
    }

   /**
     * Maneja cualquier otro error no controlado.
     *
     * @param ex la excepcion generica
     * @param request la peticion HTTP original
     * @return respuesta de error con estado 500
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGeneric(Exception ex, HttpServletRequest request) {
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor", request, null);
    }

    private FieldValidationError toFieldError(FieldError error) {
        return new FieldValidationError(error.getField(), error.getDefaultMessage());
    }

    private ResponseEntity<ApiError> build(HttpStatus status, String message,
                                           HttpServletRequest request, List<FieldValidationError> errors) {
        ApiError body = new ApiError(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                request.getRequestURI(),
                errors);
        return ResponseEntity.status(status).body(body);
    }
}
