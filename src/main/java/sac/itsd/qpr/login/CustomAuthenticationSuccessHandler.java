package sac.itsd.qpr.login;

import java.io.IOException;
import java.util.Collection;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

	@Override
	public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
			Authentication authentication) throws IOException, ServletException {

		Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();

		System.out.println("User authorities: " + authorities); // Debugging line
		// Check if user has no roles or only has empty role
		if (authorities == null || authorities.isEmpty()
				|| authorities.stream().allMatch(auth -> auth.getAuthority().isEmpty())) {

			// Redirect to unauthorized page
			response.sendRedirect(request.getContextPath() + "/unauthorized");
			return;
		}

		String redirectUrl = "/";
		new DefaultRedirectStrategy().sendRedirect(request, response, redirectUrl);
	}
}

