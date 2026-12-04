package com.plateforme.backend.exception;

import org.springframework.http.HttpStatus;

/**
 * Erreur metier : porte le statut HTTP, le code (ex. EMAIL_ALREADY_USED)
 * et le message a renvoyer au client. Interceptee par GlobalExceptionHandler.
 */
public class ApiException extends RuntimeException {

	private final HttpStatus status;
	private final String code;

	public ApiException(HttpStatus status, String code, String message) {
		super(message);
		this.status = status;
		this.code = code;
	}

	public HttpStatus getStatus() {
		return status;
	}

	public String getCode() {
		return code;
	}
}
