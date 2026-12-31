package sh.andrews.smartpark.exception;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import jakarta.servlet.http.HttpServletRequest;
import sh.andrews.smartpark.model.VehicleType;
import tools.jackson.databind.exc.InvalidFormatException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<StandardError> notFound(
            ResourceNotFoundException ex,
            HttpServletRequest request) {
        return response(HttpStatus.NOT_FOUND, "Não encontrado", ex.getMessage(), request);
    }

    @ExceptionHandler(LicensePlateAlreadyRegisteredException.class)
    public ResponseEntity<StandardError> licensePlateAlreadyRegistered(
            LicensePlateAlreadyRegisteredException ex,
            HttpServletRequest request) {
        return response(HttpStatus.CONFLICT, "Placa já cadastrada", ex.getMessage(), request);
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<StandardError> duplicate(
            DuplicateResourceException ex,
            HttpServletRequest request) {
        return response(HttpStatus.CONFLICT, "Recurso duplicado", ex.getMessage(), request);
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<StandardError> conflict(
            ConflictException ex,
            HttpServletRequest request) {
        return response(HttpStatus.CONFLICT, "Conflito", ex.getMessage(), request);
    }

    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<StandardError> businessRule(
            BusinessRuleException ex,
            HttpServletRequest request) {
        return response(HttpStatus.UNPROCESSABLE_ENTITY, "Regra de negócio", ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<StandardError> invalidRequest(
            InvalidRequestException ex,
            HttpServletRequest request) {
        return response(HttpStatus.BAD_REQUEST, "Requisição inválida", ex.getMessage(), request);
    }

    @ExceptionHandler(ResourceGoneException.class)
    public ResponseEntity<StandardError> gone(
            ResourceGoneException ex,
            HttpServletRequest request) {
        return response(HttpStatus.GONE, "Recurso expirado", ex.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<StandardError> typeMismatch(
            MethodArgumentTypeMismatchException ex,
            HttpServletRequest request) {
        return response(HttpStatus.BAD_REQUEST, "Parâmetro inválido",
                "O parâmetro '" + ex.getName() + "' possui um valor inválido.", request);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<StandardError> missingParameter(
            MissingServletRequestParameterException ex,
            HttpServletRequest request) {
        return response(HttpStatus.BAD_REQUEST, "Parâmetro obrigatório",
                "O parâmetro '" + ex.getParameterName() + "' é obrigatório.", request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationError> validation(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {
        ValidationError error = new ValidationError(
                HttpStatus.BAD_REQUEST.value(), "Erro de validação",
                "Um ou mais campos estão inválidos.", request.getRequestURI());

        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            error.addError(fieldError.getField(), fieldError.getDefaultMessage());
        }
        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<StandardError> invalidJson(
            HttpMessageNotReadableException ex,
            HttpServletRequest request) {
        String message = "Verifique a sintaxe e os dados do JSON enviado.";
        Throwable cause = ex;

        while (cause != null) {
            if (cause instanceof InvalidFormatException error
                    && error.getTargetType() == VehicleType.class) {
                message = "Tipo de veículo inválido. "
                        + "Valores permitidos: CARRO, MOTO, CAMINHAO e ONIBUS.";
                break;
            }
            cause = cause.getCause();
        }

        return response(HttpStatus.BAD_REQUEST, "Erro de leitura JSON", message, request);
    }

    private ResponseEntity<StandardError> response(
            HttpStatus status, String error, String message, HttpServletRequest request) {
        StandardError standardError = new StandardError(LocalDateTime.now(),
                status.value(), error, message, request.getRequestURI());
        return ResponseEntity.status(status).body(standardError);
    }
}
