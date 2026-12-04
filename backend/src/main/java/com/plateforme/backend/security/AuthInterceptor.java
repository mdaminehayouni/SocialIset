package com.plateforme.backend.security;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.plateforme.backend.exception.ApiException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * "Garde a l'entree" : Spring l'appelle AVANT chaque controleur protege (voir WebConfig).
 *
 *  1. Lit l'en-tete  Authorization: Bearer eyJhbGciOi...
 *  2. Verifie le token avec JwtService (signature + expiration)
 *  3. Range l'utilisateur connecte dans la requete, pour que les controleurs le recuperent
 *  4. Pour /api/v1/admin/** : exige en plus le role ADMIN
 *
 * Si quelque chose ne va pas, on lance une ApiException : GlobalExceptionHandler
 * la transforme en JSON { "error": { "code", "message" } } comme d'habitude.
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

	/** Nom sous lequel on range l'utilisateur connecte dans la requete. */
	public static final String AUTH_USER_ATTRIBUTE = "authUser";
	private static final String BEARER_PREFIX = "Bearer ";

	private final JwtService jwtService;

	public AuthInterceptor(JwtService jwtService) {
		this.jwtService = jwtService;
	}

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
		// Les requetes OPTIONS (pre-verification CORS des navigateurs) n'ont jamais de token.
		if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
			return true;
		}

		String header = request.getHeader("Authorization");
		if (header == null || !header.startsWith(BEARER_PREFIX)) {
			throw new ApiException(HttpStatus.UNAUTHORIZED, "AUTH_REQUIRED",
					"Vous devez être connecté pour accéder à cette ressource.");
		}

		AuthUser authUser = jwtService.verify(header.substring(BEARER_PREFIX.length()).trim());

		if (request.getRequestURI().startsWith("/api/v1/admin/") && !authUser.isAdmin()) {
			throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN",
					"Cette action est réservée aux administrateurs.");
		}

		request.setAttribute(AUTH_USER_ATTRIBUTE, authUser);
		return true; // true = on laisse passer vers le controleur
	}
}
