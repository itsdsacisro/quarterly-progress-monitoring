package sac.itsd.qpr.login;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, String> {

    UserProfile findByUsername(String username);

    List<UserProfile> findAllByIsHeadTrueAndIsRetiredFalseAndEgdStartingWith(String divisionEgd);

    List<UserProfile> findAllByIsHeadTrueAndIsRetiredFalseAndEgd(String divisionEgd);

    @Query("SELECT DISTINCT up.egd FROM UserProfile up WHERE up.egd IS NOT NULL AND up.egd <> '' AND up.isRetired = false AND employeeType = 'EMP' ORDER BY up.egd ASC")
    List<String> findDistinctEgdBy();

    @Query(value = "SELECT TRIM(SUBSTRING_INDEX(functional_designation, 'SAC/', 1)) AS functional_desg FROM qpr.user_profile WHERE is_head = true GROUP BY functional_desg ORDER BY functional_desg ASC", nativeQuery = true)
    List<String> findFunctionalDesignations();

    List<UserProfile> findByEgdStartingWith(String egd);

    List<UserProfile> findAllByIsHeadFalseAndEgdStartingWith(String egd);

    List<UserProfile> findAllByEgdOrderByFullNameAsc(String egd);

    List<UserProfile> findAllByEgdAndIsRetiredFalseOrderByFullNameAsc(String egd);

    List<UserProfile> findAllByEgdAndEmployeeTypeAndIsRetiredFalseOrderByFullNameAsc(String egd, String employeeType);

    // Only return profiles that have a corresponding User account
    @Query("SELECT up FROM UserProfile up WHERE EXISTS (SELECT u FROM User u WHERE u.username = up.username) AND up.egd = :egd AND up.employeeType = :employeeType AND up.isRetired = false ORDER BY up.fullName ASC")
    List<UserProfile> findAllByEgdAndEmployeeTypeAndIsRetiredFalseAndHasUserOrderByFullNameAsc(@Param("egd") String egd, @Param("employeeType") String employeeType);

    @Query("SELECT up FROM UserProfile up WHERE EXISTS (SELECT u FROM User u WHERE u.username = up.username) AND up.isHead = true AND up.isRetired = false AND up.egd = :egd ORDER BY up.fullName ASC")
    List<UserProfile> findAllByIsHeadTrueAndIsRetiredFalseAndEgdAndHasUser(@Param("egd") String egd);

    List<UserProfile> findAllByIsHeadTrueAndIsRetiredFalseAndEgdIn(List<String> resultEgds);

    @Query(value = "SELECT designation FROM qpr.user_profile where designation is not null and designation != '' group by designation  order by designation ASC", nativeQuery = true)
    public List<String> findDesignations();

    public List<UserProfile> findAllByIsHeadTrueAndEgdStartingWith(String divisionPrefix);

    List<UserProfile> findByEgd(String egd);

    List<UserProfile> findByEgdAndEmployeeTypeAndInServiceTrue(String egd, String string);

    public List<UserProfile> findAllByEgdAndEmployeeTypeAndIsRetiredFalseAndInServiceTrueOrderByFullNameAsc(String egd, String emp);
}
