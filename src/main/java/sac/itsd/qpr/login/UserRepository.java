package sac.itsd.qpr.login;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, String> {

	Optional<User> findByUsername(String username);

	// Find all users where userProfile.isHead = true and userProfile.egd starts
	// with divisionEgd prefix
	List<User> findAllByUserProfileIsHeadTrueAndUserProfileEgdStartingWith(String divisionEgdPrefix);

	// Find all users where userProfile.isHead = true and userProfile.egd equals
	// exact value
	List<User> findAllByUserProfileIsHeadTrueAndUserProfileEgd(String egd);

	// Find users by userProfile.egd
	List<User> findByUserProfileEgd(String egd);

	boolean existsByUsername(String username);

	List<User> findAllByUserProfileIsHeadFalse();

	List<User> findAllByUserProfileEgd(String egd);

	List<User> findAllByUserProfileIsHeadFalseAndUserProfileEgdStartingWith(String egd);

	@Query("SELECT u FROM User u JOIN u.userProfile up WHERE up.egd LIKE :egd%")
	List<User> findUsersByEgdPrefix(@Param("egd") String egd);

	// ── User statistics ──────────────────────────────────────────────────────────
	long countByEnabledTrue();

	long countByEnabledFalse();

	@Query("SELECT COUNT(u) FROM User u JOIN u.authorities a WHERE a.name = :authorityName")
	long countByAuthorityName(@Param("authorityName") String authorityName);

	@Query("SELECT COUNT(u) FROM User u WHERE u.userProfile IS NOT NULL AND u.userProfile.isRetired = false")
	long countActiveProfileUsers();

}

