package sac.itsd.qpr.login;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import sac.itsd.qpr.repository.DivisionCoordinatorRepository;
@Controller
@RequestMapping("/users/superadmin")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DivisionCoordinatorRepository divisionCoordinatorRepository;

    @Autowired
    private UserProfileRepository userProfileRepository;

    @Autowired
    private AuthorityRepository authorityRepository;

    @Autowired
    private FunctionalDesignationAuthorityRepository functionalDesignationAuthorityRepository;

    @Autowired
    private DesignationAuthorityRepository designationAuthorityRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @GetMapping("/list-users")
    public String listUsers(Model model) {
        List<User> users = userRepository.findAll();
        model.addAttribute("users", users);
        return "login/list-users";
    }

    // ── Shared helper to populate form model ──────────────────────────────────
    private void populateFormModel(Model model, User user, java.util.Set<String> selectedAuthorityNames,
            boolean isEdit) {
        List<String> egdList = userProfileRepository.findDistinctEgdBy();
        model.addAttribute("egdList", egdList);
        model.addAttribute("user", user);
        model.addAttribute("allAuthorities", authorityRepository.findAll());
        model.addAttribute("selectedAuthorityNames", selectedAuthorityNames);
        model.addAttribute("isEdit", isEdit);
    }

    @GetMapping("/add-user")
    public String addUserForm(Authentication authentication, Model model) {
        populateFormModel(model, new User(), new java.util.HashSet<>(), false);
        return "login/add-user";
    }

    @GetMapping("/edit-user")
    public String editUserForm(@RequestParam String username, Model model,
            RedirectAttributes redirectAttributes) {
        User user = userRepository.findByUsername(username).orElse(null);
        if (user == null) {
            redirectAttributes.addFlashAttribute("alertDanger", "User '" + username + "' not found.");
            return "redirect:/users/superadmin/list-users";
        }
        // Collect existing authority names for checkbox pre-selection
        java.util.Set<String> selectedNames = new java.util.HashSet<>();
        for (Authority a : user.getAuthorities()) {
            selectedNames.add(a.getName());
        }
        // Clear the hashed password — never expose it in the form
        user.setPassword("");
        populateFormModel(model, user, selectedNames, true);
        return "login/add-user";
    }

    @PostMapping("/add-user")
    public String addUser(Authentication authentication,
            @ModelAttribute User formUser,
            @RequestParam(name = "authorities", required = false) List<String> authorityNames,
            RedirectAttributes redirectAttributes) {

        String username = formUser == null ? null : formUser.getUsername();
        if (username == null || username.isBlank()) {
            redirectAttributes.addFlashAttribute("alertDanger", "Invalid user data submitted.");
            return "redirect:/users/superadmin/add-user";
        }

        boolean isUpdate = userRepository.existsById(username);
        User user;

        if (isUpdate) {
            // Load the persisted record so we don't lose fields not on the form
            user = userRepository.findByUsername(username).orElse(new User());
            user.setEnabled(formUser.isEnabled());

            // Only change password if a new one was explicitly provided
            String rawPassword = formUser.getPassword();
            if (rawPassword != null && !rawPassword.isBlank()) {
                user.setPassword(passwordEncoder.encode(rawPassword));
            }

            // Update profile fields from form
            UserProfile fp = formUser.getUserProfile();
            if (fp != null) {
                UserProfile profile = user.getUserProfile() != null ? user.getUserProfile() : new UserProfile();
                profile.setUsername(username);
                profile.setSalutation(fp.getSalutation());
                profile.setFullName(fp.getFullName());
                profile.setHindiName(fp.getHindiName());
                profile.setEmployeeCode(fp.getEmployeeCode());
                profile.setGender(fp.getGender());
                profile.setEmail(fp.getEmail());
                profile.setPhoneNumber(fp.getPhoneNumber());
                profile.setDesignation(fp.getDesignation());
                profile.setFunctionalDesignation(fp.getFunctionalDesignation());
                profile.setCentre(fp.getCentre());
                profile.setEgd(fp.getEgd());
                profile.setDivision(fp.getDivision());
                profile.setDivisionGroup(fp.getDivisionGroup());
                profile.setDivisionArea(fp.getDivisionArea());
                profile.setAllEmailAddress(fp.getAllEmailAddress());
                profile.setHead(fp.isHead());
                profile.setRetired(fp.isRetired());
                user.setUserProfile(profile);
            }
        } else {
            // New user — password required
            if (formUser.getPassword() == null || formUser.getPassword().isBlank()) {
                redirectAttributes.addFlashAttribute("alertDanger", "Password is required for new users.");
                return "redirect:/users/superadmin/add-user";
            }
            user = formUser;
            if (user.getUserProfile() != null) {
                user.getUserProfile().setUsername(username);
            }
            user.setPassword(passwordEncoder.encode(formUser.getPassword()));
        }

        // Resolve checked authorities
        user.getAuthorities().clear();
        if (authorityNames != null) {
            for (String name : authorityNames) {
                if (name != null && !name.isBlank()) {
                    Authority authority = authorityRepository.findByName(name);
                    if (authority != null) {
                        user.getAuthorities().add(authority);
                /* if(authority.getName().equals("COORDINATOR")){
                            DivisionCoordinator dc = new DivisionCoordinator();
                            dc.setUser(user);
                            dc.setDivisionName(user.getUserProfile().getDivision());
                            dc.setDivisionEgd(user.getUserProfile().getEgd());
                            divisionCoordinatorRepository.save(dc);
                        } */
                    }
                }
            }
        }

        userRepository.save(user);
        String action = isUpdate ? "updated" : "added";
        redirectAttributes.addFlashAttribute("alertSuccess",
                "User '" + username + "' successfully " + action + ".");

        return "redirect:/users/superadmin/list-users";
    }


    // ── Designation Authority Management ──────────────────────────────────────

    @GetMapping("/designation-authority")
    public String designationAuthorityForm(Model model) {
        List<String> functionalDesignations = userProfileRepository.findFunctionalDesignations();
        List<String> designations = userProfileRepository.findDesignations();
        List<Authority> allAuthorities = authorityRepository.findAll();
        List<FunctionalDesignationAuthority> existingMappings = functionalDesignationAuthorityRepository.findAll();
        List<DesignationAuthority> designationMappings = designationAuthorityRepository.findAll();

        model.addAttribute("functionalDesignations", functionalDesignations);
        model.addAttribute("designations", designations);
        model.addAttribute("allAuthorities", allAuthorities);
        model.addAttribute("existingMappings", existingMappings);
        model.addAttribute("designationMappings", designationMappings);
        return "login/designation-authority";
    }

    @PostMapping("/designation-authority/assign")
    public String assignFunctionalAuthority(@RequestParam String designation,
            @RequestParam String authorityName,
            RedirectAttributes redirectAttributes) {

        Authority authority = authorityRepository.findByName(authorityName);
        if (authority == null) {
            redirectAttributes.addFlashAttribute("alertDanger", "Authority not found: " + authorityName);
            return "redirect:/users/superadmin/designation-authority";
        }

        FunctionalDesignationAuthorityId id = new FunctionalDesignationAuthorityId(designation, authorityName);
        if (functionalDesignationAuthorityRepository.existsById(id)) {
            redirectAttributes.addFlashAttribute("alertWarning",
                    "This functional designation already has the '" + authorityName + "' authority assigned.");
            return "redirect:/users/superadmin/designation-authority";
        }

        FunctionalDesignationAuthority da = new FunctionalDesignationAuthority(designation, authority);
        functionalDesignationAuthorityRepository.save(da);
        redirectAttributes.addFlashAttribute("alertSuccess",
                "Authority '" + authorityName + "' assigned to functional designation '" + designation + "' successfully.");
        return "redirect:/users/superadmin/designation-authority";
    }

    @PostMapping("/designation-authority/remove")
    public String removeFunctionalAuthority(@RequestParam String designation,
            @RequestParam String authorityName,
            RedirectAttributes redirectAttributes) {

        FunctionalDesignationAuthorityId id = new FunctionalDesignationAuthorityId(designation, authorityName);
        if (functionalDesignationAuthorityRepository.existsById(id)) {
            functionalDesignationAuthorityRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("alertSuccess",
                    "Authority '" + authorityName + "' removed from functional designation '" + designation + "'.");
        } else {
            redirectAttributes.addFlashAttribute("alertDanger", "Mapping not found.");
        }
        return "redirect:/users/superadmin/designation-authority";
    }

    // ── Designation Authority Management ──────────────────────────────────────

    @PostMapping("/designation-authority/assign-desg")
    public String assignDesignationAuthority(@RequestParam String designation,
            @RequestParam String authorityName,
            RedirectAttributes redirectAttributes) {

        Authority authority = authorityRepository.findByName(authorityName);
        if (authority == null) {
            redirectAttributes.addFlashAttribute("alertDanger", "Authority not found: " + authorityName);
            return "redirect:/users/superadmin/designation-authority";
        }

        DesignationAuthorityId id = new DesignationAuthorityId(designation, authorityName);
        if (designationAuthorityRepository.existsById(id)) {
            redirectAttributes.addFlashAttribute("alertWarning",
                    "Designation '" + designation + "' already has the '" + authorityName + "' authority assigned.");
            return "redirect:/users/superadmin/designation-authority";
        }

        DesignationAuthority da = new DesignationAuthority(designation, authority);
        designationAuthorityRepository.save(da);
        redirectAttributes.addFlashAttribute("alertSuccess",
                "Authority '" + authorityName + "' assigned to designation '" + designation + "' successfully.");
        return "redirect:/users/superadmin/designation-authority";
    }

    @PostMapping("/designation-authority/remove-desg")
    public String removeDesignationAuthority(@RequestParam String designation,
            @RequestParam String authorityName,
            RedirectAttributes redirectAttributes) {

        DesignationAuthorityId id = new DesignationAuthorityId(designation, authorityName);
        if (designationAuthorityRepository.existsById(id)) {
            designationAuthorityRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("alertSuccess",
                    "Authority '" + authorityName + "' removed from designation '" + designation + "'.");
        } else {
            redirectAttributes.addFlashAttribute("alertDanger", "Mapping not found.");
        }
        return "redirect:/users/superadmin/designation-authority";
    }

    @GetMapping("/update-user-profile-from-cowwa")
    public String updateUserProfileFromCowwa(Authentication authentication, Model model) {
        userService.updateUserProfileFromCowaa();
        return "redirect:/";
    }

    // ── Authority Management ──────────────────────────────────────────────────

    @GetMapping("/authorities")
    public String listAuthorities(Model model) {
        model.addAttribute("authorities", authorityRepository.findAll());
        model.addAttribute("newAuthority", new Authority());
        return "login/manage-authorities";
    }

    @PostMapping("/authorities/add")
    public String addAuthority(@RequestParam String name,
            @RequestParam(required = false) String description,
            RedirectAttributes redirectAttributes) {

        if (name == null || name.isBlank()) {
            redirectAttributes.addFlashAttribute("alertDanger", "Authority name cannot be empty.");
            return "redirect:/users/superadmin/authorities";
        }
        name = name.trim();
        if (authorityRepository.existsById(name)) {
            redirectAttributes.addFlashAttribute("alertWarning",
                    "Authority '" + name + "' already exists.");
            return "redirect:/users/superadmin/authorities";
        }
        Authority authority = new Authority(name, description != null ? description.trim() : null);
        authorityRepository.save(authority);
        redirectAttributes.addFlashAttribute("alertSuccess",
                "Authority '" + name + "' added successfully.");
        return "redirect:/users/superadmin/authorities";
    }

    @PostMapping("/authorities/remove")
    public String removeAuthority(@RequestParam String name,
            RedirectAttributes redirectAttributes) {

        if (!authorityRepository.existsById(name)) {
            redirectAttributes.addFlashAttribute("alertDanger", "Authority '" + name + "' not found.");
            return "redirect:/users/superadmin/authorities";
        }
        authorityRepository.deleteById(name);
        redirectAttributes.addFlashAttribute("alertSuccess",
                "Authority '" + name + "' removed successfully.");
        return "redirect:/users/superadmin/authorities";
    }

    @PostMapping("/authorities/edit")
    public String editAuthority(@RequestParam String name,
            @RequestParam(required = false) String description,
            RedirectAttributes redirectAttributes) {

        Authority authority = authorityRepository.findByName(name);
        if (authority == null) {
            redirectAttributes.addFlashAttribute("alertDanger", "Authority '" + name + "' not found.");
            return "redirect:/users/superadmin/authorities";
        }
        authority.setDescription(description != null ? description.trim() : null);
        authorityRepository.save(authority);
        redirectAttributes.addFlashAttribute("alertSuccess",
                "Authority '" + name + "' updated successfully.");
        return "redirect:/users/superadmin/authorities";
    }

}
