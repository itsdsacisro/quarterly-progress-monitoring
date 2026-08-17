package sac.itsd.qpr.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import sac.itsd.qpr.entity.DivisionCoordinator;
import sac.itsd.qpr.entity.QPRStatus;
import sac.itsd.qpr.login.User;

@Repository
public interface DivisionCoordinatorRepository extends JpaRepository<DivisionCoordinator, String> {

    // Find by username (primary key)
    Optional<DivisionCoordinator> findByUsername(String username);

    // Find by user
    Optional<DivisionCoordinator> findByUser(User user);

    // Find by division EGD
    DivisionCoordinator findByDivisionEgd(String divisionEgd);

    //DivisionCoordinator findByDivisionEgdAndEmployeeTypeAndInServiceTrue(String divisionEgd, String employeeType);

    @Query("SELECT d FROM DivisionCoordinator d WHERE d.divisionEgd NOT IN (SELECT q.egd FROM QuarterlyProgress q WHERE q.quarterStartDate = :quarterStartDate)")
    List<DivisionCoordinator> findCoordinatorsWithNoReportForQuarter(@Param("quarterStartDate") LocalDate quarterStartDate);
    
    @Query("SELECT d FROM DivisionCoordinator d WHERE d.divisionEgd IN (SELECT q.egd FROM QuarterlyProgress q WHERE q.status = :status AND q.quarterStartDate = :quarterStartDate)")
    List<DivisionCoordinator> findCoordinatorsWithStatusForQuarter(@Param("status") QPRStatus status, @Param("quarterStartDate") LocalDate quarterStartDate);


    public DivisionCoordinator findByHeadOfDivisionUsername(String username);

    DivisionCoordinator findByHeadOfDivision(User user);
}
