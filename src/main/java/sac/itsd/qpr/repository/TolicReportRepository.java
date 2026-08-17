package sac.itsd.qpr.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sac.itsd.qpr.entity.TolicReport;

public interface TolicReportRepository extends JpaRepository<TolicReport, String> {
}
