package com.plateforme.backend.exception;

import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Intercepte les exceptions lancees par les controleurs et les services,
 * et les transforme toutes au meme format JSON (ErrorResponse).
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

	/** Erreurs metier lancees volontairement (email deja utilise, identifiants invalides...). */
	@ExceptionHandler(ApiException.class)
	public ResponseEntity<ErrorResponse> handleApiException(ApiException e) {
		return ResponseEntity.status(e.getStatus()).body(ErrorResponse.of(e.getCode(), e.getMessage()));
	}

	/** Echec de @Valid : on liste chaque champ invalide, ex. "password : doit contenir au moins 8 caractères". */
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException e) {
		String message = e.getBindingResult().getFieldErrors().stream()
				.map(fieldError -> fieldError.getField() + " : " + fieldError.getDefaultMessage())
				.sorted()
				.collect(Collectors.joining(", "));
		return ResponseEntity.badRequest().body(ErrorResponse.of("VALIDATION_ERROR", message));
	}

	/** JSON illisible ou valeur inconnue (ex. "role": "CHEF"). */
	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ErrorResponse> handleUnreadableBody(HttpMessageNotReadableException e) {
		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
				.body(ErrorResponse.of("VALIDATION_ERROR", "Le corps de la requête est invalide."));
	}
}
