package Cocky_Camel.hospital;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Pide «Authorization: Bearer token» en todo menos en lo marcado con @NoSession. */
@Component
public class SessionInterceptor implements HandlerInterceptor {

	/** Marca lo que se puede usar sin haber iniciado sesión. */
	@Target(ElementType.METHOD)
	@Retention(RetentionPolicy.RUNTIME)
	@interface NoSession {}

	static final String NURSE_ID = "nurseId";
	static final String TOKEN = "token";

	private final SessionService sessions;

	public SessionInterceptor(SessionService sessions) {
		this.sessions = sessions;
	}

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
		if (!(handler instanceof HandlerMethod method) || method.hasMethodAnnotation(NoSession.class)) {
			return true;
		}
		String header = request.getHeader("Authorization");
		String token = header != null && header.startsWith("Bearer ") ? header.substring(7) : "";
		int nurseId = sessions.nurseId(token)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Inicia sesión para continuar."));
		request.setAttribute(NURSE_ID, nurseId);
		request.setAttribute(TOKEN, token);
		return true;
	}

	@Configuration
	static class Config implements WebMvcConfigurer {
		private final SessionInterceptor interceptor;

		Config(SessionInterceptor interceptor) {
			this.interceptor = interceptor;
		}

		@Override
		public void addInterceptors(InterceptorRegistry registry) {
			registry.addInterceptor(interceptor);
		}
	}
}
