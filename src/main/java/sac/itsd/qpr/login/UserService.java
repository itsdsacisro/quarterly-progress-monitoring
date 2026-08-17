package sac.itsd.qpr.login;

import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import isro.cowaa.EmployeeInformation.Person;
import isro.cowaa.EmployeeInformation.PersonList;
import sac.itsd.qpr.entity.DivisionCoordinator;
import sac.itsd.qpr.repository.DivisionCoordinatorRepository;

@Service
public class UserService {

    @Value("${app.cowaa.enabled}")
    private boolean cowaaEnabled;

    @Value("${app.center-codes}")
    private List<String> centerCodes;

    @Value("${app.email-domain}")
    private String emailDomain;
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired(required = false)
    PersonList personList;
    
    @Autowired
    UserRepository userRepository;

    @Autowired
    UserProfileRepository userProfileRepository;
    @Autowired
    AuthorityRepository authorityRepository;
    @Autowired
    FunctionalDesignationAuthorityRepository functionalDesignationAuthorityRepository;
    @Autowired
    DesignationAuthorityRepository designationAuthorityRepository;
    @Autowired
    DivisionCoordinatorRepository divisionCoordinatorRepository;

    public void addUser(User user) {
        userRepository.save(user);
    }

    public User addUserFromProfile(UserProfile userProfile) {
        User user = new User();
        user.setUsername(userProfile.getUsername());
        user.setPassword(passwordEncoder.encode("sac@123"));
        user.getAuthorities().clear();
        user.setUserProfile(userProfile);
        user.setEnabled(true);
        user = userRepository.save(user);
        return user;
    }

    public UserProfile getUserProfileByUsername(String username) {
        return userProfileRepository.findByUsername(username);
    }

    public void addUserProfile(UserProfile userProfile) {
        if (userProfile == null) {
            return;
        }
        userProfileRepository.save(userProfile);
    }

    public Set<Authority> getAdditionalAuthoritiesForUser(User user) {
        Set<Authority> additionalAuthorities = new HashSet<>();

        Optional<DivisionCoordinator> divisionCoordinator = divisionCoordinatorRepository
                .findByUsername(user.getUsername());
        if (divisionCoordinator.isPresent()) {
            // User is a coordinator, add COORDINATOR authority
            additionalAuthorities.add(authorityRepository.findByName("COORDINATOR"));
        }

        UserProfile userProfile = user.getUserProfile();
        if (userProfile != null) {
            List<DesignationAuthority> designationAuthorities = designationAuthorityRepository
                    .findByDesignation(user.getUserProfile().getDesignation());
            for (DesignationAuthority designationAuthority : designationAuthorities) {
                additionalAuthorities.add(designationAuthority.getAuthority());
            }
            System.out.println("Functional Designation: " + extractFunctionalDisignations(user.getUserProfile().getFunctionalDesignation(), user.getUserProfile().getEgd()));

            List<FunctionalDesignationAuthority> functionalDesignationAuthorities = functionalDesignationAuthorityRepository
                    .findByDesignationIn(extractFunctionalDisignations(user.getUserProfile().getFunctionalDesignation(), user.getUserProfile().getEgd()));
            System.out.println("Functional Designation Authorities: " + functionalDesignationAuthorities.toString());
            for (FunctionalDesignationAuthority designationAuthority : functionalDesignationAuthorities) {
                additionalAuthorities.add(designationAuthority.getAuthority());
            }
        }
        return additionalAuthorities;
    }

    public static List<String> extractFunctionalDisignations(String functionalDisignations, String egd) {

        if (functionalDisignations == null || functionalDisignations.isEmpty()) {
            return Collections.emptyList();
        }

        Set<String> unique = new LinkedHashSet<>();

        String[] parts = functionalDisignations.split(",");

        for (String part : parts) {
            part = part.trim();
            if (part.contains(egd)) {
                part = part.replace(egd, "");
                part = part.trim();
                unique.add(part);
            }
        }

        return new ArrayList<>(unique);
    }

    public User getUserByUsername(String username) {

        User user = null;

        Optional<User> userOpt = userRepository.findByUsername(username);
        user = userOpt.orElse(null);
        return user;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public List<User> getApprovers(String divisionEgd) {
        if (divisionEgd == null || divisionEgd.isEmpty()) {
            return new ArrayList<>();
        }

        int lastSlashIndex = divisionEgd.lastIndexOf('/');
        if (lastSlashIndex == -1) {
            // No slash found, use the entire string
            return userRepository.findAllByUserProfileIsHeadTrueAndUserProfileEgdStartingWith(divisionEgd);
        }

        String divisionPrefix = divisionEgd.substring(0, lastSlashIndex);
        List<UserProfile> profilesInDivision = userProfileRepository.findAllByIsHeadTrueAndIsRetiredFalseAndEgdStartingWith(divisionPrefix);
        String[] parts = divisionPrefix.split("/");

        List<String> resultEgds = new ArrayList<>();
        String current = "";
        for (String part : parts) {
            current = current.isEmpty() ? part : current + "/" + part;
            resultEgds.add(current);
        }
        List<UserProfile> profiles = userProfileRepository.findAllByIsHeadTrueAndIsRetiredFalseAndEgdIn(resultEgds);
        profiles.addAll(profilesInDivision);

        for (UserProfile profile : profiles) {
            User user = userRepository.findByUsername(profile.getUsername()).orElse(null);
            if (user == null) {
                addUserFromProfile(profile);
            }
        }
        List<User> approvers = userRepository
                .findAllByUserProfileIsHeadTrueAndUserProfileEgdStartingWith(divisionPrefix);

        approvers.sort(java.util.Comparator.comparing(
                u -> (u.getUserProfile() != null && u.getUserProfile().getFullName() != null)
                ? u.getUserProfile().getFullName()
                : ""));
        return approvers;
    }

    public User getHead(String divisionEgd) {
        if (divisionEgd == null || divisionEgd.isEmpty()) {
            return null;
        }
        List<User> users = userRepository.findAllByUserProfileIsHeadTrueAndUserProfileEgd(divisionEgd);
        return users.isEmpty() ? null : users.get(0);
    }

    /**
     * Get head by exact EGD match
     *
     * @param egd Exact EGD value (e.g., "SAC/ADMIN/P & GA/PGA")
     * @return User who is head with exact EGD match, or null if not found
     */
    public User getHeadByExactEgd(String egd) {
        if (egd == null || egd.isEmpty()) {
            return null;
        }
        List<User> users = userRepository.findAllByUserProfileIsHeadTrueAndUserProfileEgd(egd);
        return users.isEmpty() ? null : users.get(0);
    }

    /**
     * Get all heads by exact EGD match
     *
     * @param egd Exact EGD value (e.g., "SAC/ADMIN/P & GA/PGA")
     * @return List of users who are heads with exact EGD match
     */
    public List<User> getAllHeadsByExactEgd(String egd) {
        if (egd == null || egd.isEmpty()) {
            return new ArrayList<>();
        }
        return userRepository.findAllByUserProfileIsHeadTrueAndUserProfileEgd(egd);
    }

    public void updateUserProfileFromCowaa() {

        if (!cowaaEnabled) {
            return;
        }

        System.out.println("Updating User profile from Cowwa @: " + System.currentTimeMillis());
        
		String username = "ratan_l@sac.isro.gov.in";

		Person cowauser = personList.getPersonbyEmail(username);

		List<Person> persons = personList.getAllPersons();

		System.out.println("persons.size() : " + persons.size());

		List<UserProfile> profiles = new ArrayList<>();

		cowauser = persons.get(0);

		System.out.println(cowauser);

		for (Person person : persons) {
			if(!centerCodes.contains(person.getCentre()))
				continue;
			UserProfile profile = new UserProfile();
			if(person.getEmailAddress()==null || person.getEmailAddress().isBlank() || person.getEmailAddress().isEmpty())
				continue;
			try {
				profile.setUsername(person.getEmailAddress().replace("@"+emailDomain, ""));
				profile.setFullName(person.getPersonName());
				profile.setEmail(person.getEmailAddress());
				profile.setEmployeeCode(person.getEmployeeCode());
				profile.setSalutation(person.getSalutation());
				profile.setHindiName(person.getPersonNameHindi());
				profile.setGender(person.getGender());
				profile.setPhoneNumber(person.getPrimaryTelephoneNo());
				profile.setMobileNumber(person.getMobileNo());
				profile.setDesignation(person.getDesignation());
				profile.setFunctionalDesignation(
						person.getFuctionalDesignation() != null ? String.join(",", person.getFuctionalDesignation())
								: null);
				profile.setDivision(person.getDivision());
				profile.setDivisionArea(person.getArea());
				profile.setDivisionGroup(person.getGroup());
				profile.setCentre(person.getCentre());
				profile.setEgd(person.getEgd().trim());
				profile.setHead(person.IsHead());
				profile.setRetired(person.isRetired());
				profile.setInService(person.inService());
				profile.setAllEmailAddress(person.getAllEmailAddresses());
				profile.setJoinDate(person.getJoinDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());
				profile.setRetirementDate(person.getSupAnnDate() != null ?
						person.getSupAnnDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime() : null);
				profile.setScaleDate(person.getScaleDate() != null
						? person.getScaleDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime()
						: null);
				profile.setEmployeeType(person.getEmptype());
				profiles.add(profile);
			} catch (Exception e) {
				System.out.println(e.getMessage());
				System.out.println("Failed to update user from cowwa: " + profile.getUsername());
			}
		}
		userProfileRepository.saveAll(profiles);
        System.out.println("Updated User profile from Cowwa: " + System.currentTimeMillis());
    }

}
