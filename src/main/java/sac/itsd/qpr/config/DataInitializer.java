package sac.itsd.qpr.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import sac.itsd.qpr.login.Authority;
import sac.itsd.qpr.login.AuthorityRepository;
import sac.itsd.qpr.login.FunctionalDesignationAuthority;
import sac.itsd.qpr.login.FunctionalDesignationAuthorityRepository;
import sac.itsd.qpr.login.User;
import sac.itsd.qpr.login.UserProfile;
import sac.itsd.qpr.login.UserRepository;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

	@Value("${app.email-domain}")
	private String emailDomain;

	@Autowired
	AuthorityRepository authorityRepository;

	@Autowired
	UserRepository userRepository;


	@Autowired
	BCryptPasswordEncoder passwordEncoder;

	@Autowired
	FunctionalDesignationAuthorityRepository functionalDesignationAuthorityRepository;

	@Override
	public void run(String... args) throws Exception {

		try {
			if (authorityRepository.count() == 0) {
				Authority admin = new Authority();
				admin.setName("ADMIN");
				authorityRepository.save(admin);

				Authority coordinator = new Authority();
				coordinator.setName("COORDINATOR");
				authorityRepository.save(coordinator);

				Authority approver = new Authority();
				approver.setName("APPROVER");
				authorityRepository.save(approver);

				Authority user = new Authority();
				user.setName("USER");
				authorityRepository.save(user);

				log.info("Authorities initialized");
			}
		} catch (Exception e) {
			log.error("Error initializing authorities", e);
			throw e;
		}

		if (functionalDesignationAuthorityRepository.count() == 0) {
			Authority approverAuthority = authorityRepository.findByName("APPROVER");

			if (approverAuthority != null) {
				FunctionalDesignationAuthority designationAuthority1 = new FunctionalDesignationAuthority();
				designationAuthority1.setDesignation("GD");
				designationAuthority1.setAuthority(approverAuthority);
				functionalDesignationAuthorityRepository.save(designationAuthority1);

				FunctionalDesignationAuthority designationAuthority2 = new FunctionalDesignationAuthority();
				designationAuthority2.setDesignation("HEAD");
				designationAuthority2.setAuthority(approverAuthority);
				functionalDesignationAuthorityRepository.save(designationAuthority2);

				log.info("FunctionalDesignationAuthority table initialized");
			} else {
				log.error("APPROVER authority not found. Cannot initialize FunctionalDesignationAuthority table.");
			}
		}

		try {
			// Create users only if they do not already exist
			createUserIfNotExists("admin", "admin@123", "Administrator", "admin@"+emailDomain, null, null, "00000000", "ADMIN");
		} catch (Exception e) {
			log.error("Error initializing users. Tables might not be created yet. Please restart the application.", e);
		}

	}

	@Transactional
	private void createUserIfNotExists(String username, String password, String fullName, String email, String designation,
			String functionalDesignation, String payrollNumber, String authorityName) {
		User existingUser = userRepository.findByUsername(username).orElse(null);
		if (existingUser == null) {
			User user = new User();
			user.setUsername(username);
			user.setPassword(passwordEncoder.encode(password));
			user.setEnabled(true);

			// Add authority if specified
			if (authorityName != null) {
				Authority authority = authorityRepository.findByName(authorityName);
				if (authority != null) {
					user.getAuthorities().add(authority);
				}
			}

			// Create and set UserProfile
			UserProfile profile = new UserProfile();
			profile.setUsername(username);
			profile.setFullName(fullName);
			profile.setEmail(email);
			profile.setDesignation(designation);
			profile.setFunctionalDesignation(functionalDesignation);
			profile.setEmployeeCode(payrollNumber);

			// Set the relationship - cascade will handle the save
			user.setUserProfile(profile);

			userRepository.save(user);
			log.info("User '{}' initialized with profile", username);
		} else {
			log.info("User '{}' already exists, skipping initialization", username);
		}
	}
}
