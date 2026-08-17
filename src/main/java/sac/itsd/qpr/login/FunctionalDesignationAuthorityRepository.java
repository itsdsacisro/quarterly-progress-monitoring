package sac.itsd.qpr.login;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FunctionalDesignationAuthorityRepository extends JpaRepository<FunctionalDesignationAuthority, FunctionalDesignationAuthorityId> {
    List<FunctionalDesignationAuthority> findByDesignation(String designation);

    List<FunctionalDesignationAuthority> findByDesignationIn(List<String> designations);
}
