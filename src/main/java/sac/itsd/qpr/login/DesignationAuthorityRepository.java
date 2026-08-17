package sac.itsd.qpr.login;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DesignationAuthorityRepository extends JpaRepository<DesignationAuthority, DesignationAuthorityId> {
    List<DesignationAuthority> findByDesignation(String designation);
}

