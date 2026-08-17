package sac.itsd.qpr.login;

import java.util.ArrayList;
import java.util.List;

import org.apereo.cas.client.validation.Cas30ServiceTicketValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.cas.ServiceProperties;
import org.springframework.security.cas.authentication.CasAuthenticationProvider;
import org.springframework.security.cas.web.CasAuthenticationEntryPoint;
import org.springframework.security.cas.web.CasAuthenticationFilter;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;



@Configuration
@EnableWebSecurity
public class WebSecurityConfig {

	private static final Logger log = LoggerFactory.getLogger(WebSecurityConfig.class);

	@Value("${cas.server-url}")
	private String casServerUrl;

	@Value("${cas.login-url}")
	private String casLoginUrl;

	@Value("${cas.logout-url}")
	private String casLogoutUrl;

	@Value("${app.service-url}")
	private String appServiceUrl;

	@Value("${cas.login-enabled}")
	private boolean casLoginEnabled;

	@Value("${form.login-enabled}")
	private boolean formLoginEnabled;

	@Autowired
	private CustomUserDetailsService userDetailsService;

	@Autowired
	private CustomAuthenticationSuccessHandler customAuthenticationSuccessHandler;

	@Autowired
	BCryptPasswordEncoder passwordEncoder;

	@Bean
	public AuthenticationManager authenticationManager() {
		// Only wire providers for the login modes that are actually enabled.
		// This prevents CAS connection errors when cas.login-enabled=false,
		// and avoids unnecessary DAO overhead when form.login-enabled=false.
		List<AuthenticationProvider> providers = new ArrayList<>();
		if (casLoginEnabled) {
			providers.add(casAuthenticationProvider());
		}
		if (formLoginEnabled) {
			providers.add(daoAuthenticationProvider());
		}
		if (providers.isEmpty()) {
			log.warn("No authentication provider is enabled! " +
					"Set cas.login-enabled=true and/or form.login-enabled=true in application.properties.");
		}
		return new ProviderManager(providers);
	}

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

		http.sessionManagement(session -> session.sessionFixation(sessionFixation -> sessionFixation.newSession())
				.maximumSessions(1).maxSessionsPreventsLogin(false).sessionRegistry(sessionRegistry())
				.expiredUrl("/login?sessionExpired"))

				.authorizeHttpRequests(auth -> auth
						.requestMatchers("/login", "/assets/**", "/files/**", "/cas/login", "/login/cas",
								"/logout-page", "/local-logout")
						.permitAll()
						.requestMatchers("/admin/**").hasAuthority("ADMIN")
						.requestMatchers("/users/superadmin/**").hasAuthority("SUPERADMIN")
						.requestMatchers("/head/**").hasAnyAuthority("ADMIN", "HEAD")
						.requestMatchers("/coordinator/**").hasAnyAuthority("ADMIN", "HEAD", "COORDINATOR")
						.anyRequest().authenticated());

		if (casLoginEnabled) {
			// Create and configure CAS filter
			CasAuthenticationFilter casFilter = new CasAuthenticationFilter();
			casFilter.setAuthenticationManager(authenticationManager());
			casFilter.setServiceProperties(serviceProperties());
			casFilter.setFilterProcessesUrl("/login/cas");
			casFilter.setAuthenticationSuccessHandler(customAuthenticationSuccessHandler);

			http.addFilterBefore(casFilter, UsernamePasswordAuthenticationFilter.class);

			// Only set the CAS entry point when form login is NOT active.
			// If form login is also enabled, it takes priority as the entry point
			// (unauthenticated users go to /login, not the CAS server).
			if (!formLoginEnabled) {
				http.exceptionHandling(ex -> ex.authenticationEntryPoint(casAuthenticationEntryPoint()));
			}

			log.info("CAS login is ENABLED (cas.login-enabled=true).");
		}

		if (formLoginEnabled) {
			http.formLogin(
					form -> form.loginPage("/login").successHandler(customAuthenticationSuccessHandler).permitAll());
			log.info("Form login is ENABLED (form.login-enabled=true).");
		}

		if (!casLoginEnabled && !formLoginEnabled) {
			log.warn("Both cas.login-enabled and form.login-enabled are false — all requests will be blocked!");
		}

		http.logout(logout -> logout.logoutUrl("/logout").logoutSuccessHandler(logoutSuccessHandler())
				.invalidateHttpSession(true).clearAuthentication(true)
				.deleteCookies("JSESSIONID", "CASTGC", "remember-me").permitAll());

		return http.build();
	}

	@Bean
	public ServiceProperties serviceProperties() {
		ServiceProperties sp = new ServiceProperties();
		sp.setService(appServiceUrl + "login/cas");
		sp.setSendRenew(true);
		return sp;
	}

	@Bean
	public CasAuthenticationEntryPoint casAuthenticationEntryPoint() {
		CasAuthenticationEntryPoint ep = new CasAuthenticationEntryPoint();
		ep.setLoginUrl(casLoginUrl);
		ep.setServiceProperties(serviceProperties());
		return ep;
	}

	@Bean
	public CasAuthenticationProvider casAuthenticationProvider() {
		CasAuthenticationProvider provider = new CasAuthenticationProvider();
		provider.setServiceProperties(serviceProperties());
		provider.setTicketValidator(ticketValidator());
		provider.setUserDetailsService(userDetailsService);
		provider.setKey("casAuthProviderKey");
		return provider;
	}

	@Bean
	public Cas30ServiceTicketValidator ticketValidator() {
		return new Cas30ServiceTicketValidator(casServerUrl);
	}

	@Bean
	public DaoAuthenticationProvider daoAuthenticationProvider() {
		DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
		// provider.setUserDetailsService(userDetailsService);
		provider.setPasswordEncoder(passwordEncoder);
		return provider;
	}

	@Bean
	public LogoutSuccessHandler logoutSuccessHandler() {
		return (request, response, authentication) -> {
			// Redirect to intermediate logout page instead of directly to CAS
			// This page will handle the CAS logout with client-side redirect and fallback
			String ctx = request.getContextPath();
			if (casLoginEnabled && !formLoginEnabled) {
				response.sendRedirect(ctx + "/logout-page");
			} else if (casLoginEnabled) {
				response.sendRedirect(ctx + "/cas/logout");
			} else if (formLoginEnabled) {
				response.sendRedirect(ctx + "/local-logout");
			} else {
				response.sendRedirect(ctx + "/login?logout");
			}
		};
	}

	@Bean
	public SessionRegistry sessionRegistry() {
		return new SessionRegistryImpl();
	}
}
