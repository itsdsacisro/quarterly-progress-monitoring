package sac.itsd.qpr.login;

import java.io.IOException;
import java.net.URLEncoder;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;


@Controller
public class LoginController {

    @Value("${cas.login-url}")
    private String casLoginUrl;

    @Value("${app.service-url}")
    private String appServiceUrl;
	
    @Value("${cas.logout-url}")
    private String casLogoutUrl;
    
    @Value("${cas.login-enabled}")
    private boolean casLoginEnabled;
    
    @Value("${form.login-enabled}")
    private boolean formLoginEnabled;
	
	@GetMapping("/login")
	String login(Model model) {
		model.addAttribute("casLoginEnabled", casLoginEnabled);
		model.addAttribute("formLoginEnabled", formLoginEnabled);
		model.addAttribute("casLoginUrl", casLoginUrl);
		model.addAttribute("appServiceUrl", appServiceUrl);
		return "login/login";
	}
	
    @GetMapping("/cas/login")
    public void casLogin(HttpServletResponse response) throws IOException {
        // Build the service URL that CAS will redirect back to after authentication
        String serviceUrl = appServiceUrl + "login/cas";

        // renew=true forces CAS to always prompt for credentials,
        // even when a TGT (SSO session) already exists on the CAS server.
        // This ensures a clean login after logout.
        String casLoginWithService = casLoginUrl + "?renew=true&service=" + URLEncoder.encode(serviceUrl, "UTF-8");

        response.sendRedirect(casLoginWithService);
    }
	@GetMapping("/logout")
	String logout(Model model, HttpServletRequest request, HttpServletResponse response) {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		new SecurityContextLogoutHandler().logout(request, response, auth);
		return "redirect:/login?logout";
	}
	@GetMapping("/unauthorized")
    public String unauthorized(Model model, HttpServletRequest request, HttpServletResponse response) {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		new SecurityContextLogoutHandler().logout(request, response, auth);
        System.out.println("User has no roles assigned. Logging out.");
        return "unauthorized";
    }
	
    @GetMapping("/logout-page")
    public String logoutPage(HttpServletRequest request, Authentication authentication, Model model) {
        // Clear Spring Security context
        if (authentication != null) {
            new SecurityContextLogoutHandler().logout(request, null, authentication);
        }

        // Invalidate session
        if (request.getSession(false) != null) {
            request.getSession().invalidate();
        }

        // Pass CAS logout URL and return URL to the template
        String returnUrl = appServiceUrl + "login?logout";
        model.addAttribute("casLogoutUrl", casLogoutUrl);
        model.addAttribute("returnUrl", returnUrl);
        
        return "login/logout";
    }

    /**
     * Alternative logout endpoint that explicitly clears all authentication
     * and redirects to CAS logout
     */
    @GetMapping("/cas/logout")
    public void casLogout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException {
        // Clear Spring Security context
        if (authentication != null) {
            new SecurityContextLogoutHandler().logout(request, response, authentication);
        }

        // Invalidate session
        if (request.getSession(false) != null) {
            request.getSession().invalidate();
        }

        // Redirect to CAS logout with service parameter
        String returnUrl = appServiceUrl + "login?logout";
        String casLogoutWithService = casLogoutUrl + "?service=" + URLEncoder.encode(returnUrl, "UTF-8");
        
        response.sendRedirect(casLogoutWithService);
    }

    /**
     * Local logout only (doesn't logout from CAS)
     */
    @GetMapping("/local-logout")
    public String localLogout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
        // Clear Spring Security context
        if (authentication != null) {
            new SecurityContextLogoutHandler().logout(request, response, authentication);
        }

        // Invalidate session
        if (request.getSession(false) != null) {
            request.getSession().invalidate();
        }

        return "redirect:/login?logout";
    }
	
	
	
}

