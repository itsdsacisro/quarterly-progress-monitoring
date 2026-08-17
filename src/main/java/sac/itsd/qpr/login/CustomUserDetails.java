package sac.itsd.qpr.login;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public class CustomUserDetails implements UserDetails {

	private static final long serialVersionUID = 1L;

	private User user;

	public CustomUserDetails(User user) {
		this.user = user;
	}

	public User getUser() {
		return user;
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		Set<Authority> authorities = user.getAuthorities();

		List<SimpleGrantedAuthority> simpleGrantedAuthorities = new ArrayList<>();

		for (Authority authority : authorities) {
			simpleGrantedAuthorities.add(new SimpleGrantedAuthority(authority.getName()));
		}
		return simpleGrantedAuthorities;
	}

	@Override
	public String getPassword() {

		return user.getPassword();
	}

	@Override
	public String getUsername() {
		return user.getUsername();
	}

	@Override
	public boolean isAccountNonExpired() {

		return true;
	}

	@Override
	public boolean isAccountNonLocked() {

		return true;
	}

	@Override
	public boolean isCredentialsNonExpired() {

		return true;
	}

	@Override
	public boolean isEnabled() {

		return this.user.isEnabled();
	}

	public String getFullName() {
		if (user.getUserProfile() == null)
			return "";
		else
			return this.user.getUserProfile().getFullName();
	}

	public String getEmail() {
		if (user.getUserProfile() == null)
			return "";
		else
			return this.user.getUserProfile().getEmail();
	}

	public String getPhoneNumber() {
		if (user.getUserProfile() == null)
			return "";
		else
			return this.user.getUserProfile().getPhoneNumber();
	}

	public String getAuthoritiesDescription() {
		List<String> authorities = new ArrayList<>();
		for (Authority authority : this.user.getAuthorities())
			authorities.add(authority.getDescription());
		return String.join(",", authorities);
	}

	public String getDivision() {
		if (user.getUserProfile() == null)
			return null;
		else
			return this.user.getUserProfile().getDivision();
	}

	public String getEmpCode() {
		if (user.getUserProfile() == null)
			return null;
		else
			return this.user.getUserProfile().getEmployeeCode();
	}

	public String getFunctionalDegignation() {
		if (user.getUserProfile() == null)
			return null;
		else
			return this.user.getUserProfile().getFunctionalDesignation();
	}

	public String getDegignation() {
		if (user.getUserProfile() == null)
			return null;
		else
			return this.user.getUserProfile().getDesignation();
	}

	@Override
	public boolean equals(Object obj) {
		if (obj instanceof CustomUserDetails) {
			return getUsername().equals(((CustomUserDetails) obj).getUsername());
		}
		return false;
	}

	@Override
	public int hashCode() {
		return getUsername() != null ? getUsername().hashCode() : 0;
	}
}
