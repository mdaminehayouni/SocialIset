package com.plateforme.backend.config;

import java.util.List;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.plateforme.backend.security.AuthInterceptor;
import com.plateforme.backend.security.AuthUserArgumentResolver;

/**
 * Branche la securite dans Spring MVC :
 *  - toutes les routes /api/v1/** demandent un token...
 *  - ...sauf les routes publiques : inscription, connexion et /health.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

	private final AuthInterceptor authInterceptor;
	private final AuthUserArgumentResolver authUserArgumentResolver;

	public WebConfig(AuthInterceptor authInterceptor, AuthUserArgumentResolver authUserArgumentResolver) {
		this.authInterceptor = authInterceptor;
		this.authUserArgumentResolver = authUserArgumentResolver;
	}

	@Override
	public void addInterceptors(InterceptorRegistry registry) {
		registry.addInterceptor(authInterceptor)
				.addPathPatterns("/api/v1/**")
				.excludePathPatterns("/api/v1/auth/register", "/api/v1/auth/login", "/api/v1/health");
	}

	@Override
	public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
		resolvers.add(authUserArgumentResolver);
	}
}
