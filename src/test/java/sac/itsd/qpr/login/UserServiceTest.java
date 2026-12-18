package sac.itsd.qpr.login;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@ExtendWith(MockitoExtension.class)  // Tells JUnit 5 to use Mockito
class UserServiceTest {

    // --- Mocked dependencies ---
    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserProfileRepository userProfileRepository;

    @Mock
    private AuthorityRepository authorityRepository;

    @Mock
    private FunctionalDesignationAuthorityRepository functionalDesignationAuthorityRepository;

    @Mock
    private DesignationAuthorityRepository designationAuthorityRepository;

    @Mock
    private sac.itsd.qpr.repository.DivisionCoordinatorRepository divisionCoordinatorRepository;

    // The class we are actually testing — Mockito injects the @Mocks above into it
    @InjectMocks
    private UserService userService;

    private UserProfile userProfile;

    @BeforeEach
    void setUp() {
        // Build a sample UserProfile to pass into the method
        userProfile = new UserProfile();
        userProfile.setUsername("test_user@sac.isro.gov.in");

        // Real JPA save() returns the saved entity back.
        // Mockito returns null by default, which causes NPE when the production
        // code does: user = userRepository.save(user);  user.toString()
        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    // -----------------------------------------------------------------------
    // Test: addUserFromProfile
    // -----------------------------------------------------------------------
    @Test
    void addUserFromProfile_shouldSaveUserWithCorrectUsernameAndEncodedPassword() {
        // ARRANGE: stub the password encoder (save() is already stubbed in @BeforeEach)
        when(passwordEncoder.encode("sac@123")).thenReturn("$2a$10$encoded_password_hash");

        // ACT: call the method we're testing
        userService.addUserFromProfile(userProfile);

        // ASSERT: verify that userRepository.save() was called once,
        // and the User object passed to it had the right values
        verify(userRepository).save(argThat(savedUser -> {
            // Check username was taken from the UserProfile
            assert savedUser.getUsername().equals("test_user@sac.isro.gov.in") : "Username mismatch";

            // Check that the encoded password was set (not the plain-text one)
            assert savedUser.getPassword().equals("$2a$10$encoded_password_hash") : "Password was not encoded";

            // Check the UserProfile was linked on the User
            assert savedUser.getUserProfile() == userProfile : "UserProfile was not set";

            // Check the account is enabled
            assert savedUser.isEnabled() : "User should be enabled";

            return true;
        }));
    }

    @Test
    void addUserFromProfile_shouldAlwaysEncodeDefaultPassword() {
        // ARRANGE
        when(passwordEncoder.encode("sac@123")).thenReturn("hashed");

        // ACT
        userService.addUserFromProfile(userProfile);

        // ASSERT: passwordEncoder.encode was called exactly once with "sac@123"
        verify(passwordEncoder).encode("sac@123");
    }

    @Test
    void addUserFromProfile_shouldCallRepositorySaveExactlyOnce() {
        // ARRANGE
        when(passwordEncoder.encode(anyString())).thenReturn("hashed");

        // ACT
        userService.addUserFromProfile(userProfile);

        // ASSERT: repository.save() was called once (no duplicates)
        verify(userRepository).save(org.mockito.ArgumentMatchers.any(User.class));
    }
}
