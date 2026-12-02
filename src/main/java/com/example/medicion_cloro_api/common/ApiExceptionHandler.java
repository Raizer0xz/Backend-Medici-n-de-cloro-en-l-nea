package com.example.medicion_cloro_api.common;

import java.time.Instant;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import com.example.medicion_cloro_api.usuario.InvalidCredentialsException;
import com.example.medicion_cloro_api.usuario.RolRegistroNoPermitidoException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ApiError> notFound(ResourceNotFoundException exception) {
		return error(HttpStatus.NOT_FOUND, exception.getMessage(), Map.of());
	}

	@ExceptionHandler(ConflictException.class)
	public ResponseEntity<ApiError> conflict(ConflictException exception) {
		return error(HttpStatus.CONFLICT, exception.getMessage(), Map.of());
	}

	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<ApiError> forbidden(AccessDeniedException exception) {
		return error(HttpStatus.FORBIDDEN, exception.getMessage(), Map.of());
	}

	@ExceptionHandler(InvalidCredentialsException.class)
	public ResponseEntity<ApiError> invalidCredentials(InvalidCredentialsException exception) {
		return error(HttpStatus.UNAUTHORIZED, exception.getMessage(), Map.of());
	}

	@ExceptionHandler(RolRegistroNoPermitidoException.class)
	public ResponseEntity<ApiError> disallowedRegistrationRole(RolRegistroNoPermitidoException exception) {
		return error(HttpStatus.BAD_REQUEST, exception.getMessage(), Map.of("rol", exception.getMessage()));
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiError> invalidRequest(MethodArgumentNotValidException exception) {
		Map<String, String> fields = exception.getBindingResult().getFieldErrors().stream()
				.collect(Collectors.toMap(
						FieldError::getField,
						fieldError -> fieldError.getDefaultMessage() == null ? "Valor inválido." : fieldError.getDefaultMessage(),
						(first, ignored) -> first));
		return error(HttpStatus.BAD_REQUEST, "La solicitud contiene campos inválidos.", fields);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ApiError> unreadableRequest(HttpMessageNotReadableException exception) {
		return error(HttpStatus.BAD_REQUEST, "El cuerpo de la solicitud no tiene un formato válido.", Map.of());
	}

	private ResponseEntity<ApiError> error(HttpStatus status, String message, Map<String, String> fields) {
		ApiError body = new ApiError(Instant.now(), status.value(), status.getReasonPhrase(), message, fields);
		return ResponseEntity.status(status).body(body);
	}
}
