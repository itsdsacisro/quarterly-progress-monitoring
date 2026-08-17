package sac.itsd.qpr.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sac.itsd.qpr.entity.DavaReport;

@Repository
public interface DavaReportRepository extends JpaRepository<DavaReport, String> {
}