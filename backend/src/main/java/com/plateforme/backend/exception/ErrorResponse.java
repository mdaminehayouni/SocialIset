package com.plateforme.backend.exception;

/**
 * Format unique des erreurs de l'API :
 * { "error": { "code": "EMAIL_ALREADY_USED", "message": "Cet email est déjà utilisé." } }
 */
public record ErrorResponse(ErrorBody error) {

	public record ErrorBody(String code, String message) {
	}

	public static ErrorResponse of(String code, String message) {
		return new ErrorResponse(new ErrorBody(code, message));
	}
}
