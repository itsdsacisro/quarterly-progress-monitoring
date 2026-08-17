package sac.itsd.qpr.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import sac.itsd.qpr.entity.QuarterlyReport;
 
public interface QuarterlyReportRepository extends JpaRepository<QuarterlyReport, String> {
}
