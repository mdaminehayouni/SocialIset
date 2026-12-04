package com.plateforme.backend.security;

import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import com.plateforme.backend.exception.ApiException;

/**
 * Permet d'ecrire simplement dans un controleur :
 *
 *     @GetMapping("/me")
 *     public UserResponse me(AuthUser authUser) { ... }
 *
 * Spring voit un parametre de type AuthUser et appelle ce resolver, qui va chercher
 * l'utilisateur range dans la requete par AuthInterceptor.
 */
@Component
public class AuthUserArgumentResolver implements HandlerMethodArgumentResolver {

	@Override
	public boolean supportsParameter(MethodParameter parameter) {
		return parameter.getParameterType().equals(AuthUser.class);
	}

	@Override
	public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
			NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {
		Object authUser = webRequest.getAttribute(AuthInterceptor.AUTH_USER_ATTRIBUTE,
				RequestAttributes.SCOPE_REQUEST);
		if (authUser == null) {
			// Arrive seulement si la route n'est pas protegee par l'intercepteur (oubli dans WebConfig).
			throw new ApiException(HttpStatus.UNAUTHORIZED, "AUTH_REQUIRED",
					"Vous devez être connecté pour accéder à cette ressource.");
		}
		return authUser;
	}
}
