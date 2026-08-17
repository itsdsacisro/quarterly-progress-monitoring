package sac.itsd.qpr.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import sac.itsd.qpr.entity.QPRStatus;
import sac.itsd.qpr.entity.QuarterlyProgress;
import sac.itsd.qpr.login.User;

@Repository
public interface QuarterlyProgressRepository extends JpaRepository<QuarterlyProgress, Long> {

        Long countByQuarterStartDate(LocalDate quarterStartDate);

        Long countByStatusAndQuarterStartDate(QPRStatus status, LocalDate quarterStartDate);

        Long countByQuarterStartDateAndStatusIn(LocalDate quarterStartDate, List<QPRStatus> statuses);

        Long countBySubmitter(User submitter);

        Long countByStatusAndSubmitter(QPRStatus status, User submitter);

        Long countByApprover(User approver);

        Long countByStatusAndApprover(QPRStatus status, User approver);

        Long countByAcceptor(User acceptor);

        Long countByStatusAndAcceptor(QPRStatus status, User acceptor);

        // Count reports by status
        @Query("SELECT COUNT(q) FROM QuarterlyProgress q WHERE q.status = ?1")
        Long countByStatus(QPRStatus status);

        // Count all reports
        @Query("SELECT COUNT(q) FROM QuarterlyProgress q")
        Long countAllReports();

        // Reports per quarter (quarter -> count)
        @Query("SELECT q.quarter, COUNT(q) FROM QuarterlyProgress q GROUP BY q.quarter ORDER BY q.quarter")
        List<Object[]> countReportsPerQuarter();

        // Count reports by status for current quarter
        @Query("SELECT COUNT(q) FROM QuarterlyProgress q WHERE q.status = :status AND q.quarterStartDate = :quarterStartDate")
        Long countByStatusAndQuarter(@Param("status") QPRStatus status,
                        @Param("quarterStartDate") LocalDate quarterStartDate);

        List<QuarterlyProgress> findBySubmitter(User user);

        QuarterlyProgress findByIdAndSubmitter(Long id, User user);

        QuarterlyProgress findByIdAndSubmitterAndStatusIn(Long id, User user, List<QPRStatus> of);

        QuarterlyProgress findByIdAndSubmitterAndStatus(Long id, User user, QPRStatus draft);

        List<QuarterlyProgress> findByApproverAndStatus(User user, QPRStatus qprStatus);

        List<QuarterlyProgress> findByApprover(User user);

        QuarterlyProgress findByIdAndApprover(Long id, User user);

        QuarterlyProgress findByIdAndApproverAndStatus(Long id, User user, QPRStatus submitted);

        List<QuarterlyProgress> findByAcceptorAndStatus(User user, QPRStatus qprStatus);

        List<QuarterlyProgress> findByAcceptor(User user);

        List<QuarterlyProgress> findByAcceptorAndStatusAndQuarterNo(User user, QPRStatus status, Long quarterNo);

        List<QuarterlyProgress> findByStatusAndQuarterNo(QPRStatus status, Long quarterNo);

        // Find by acceptor and quarterNo
        List<QuarterlyProgress> findByAcceptorAndQuarterNo(User user, Long quarterNo);

        QuarterlyProgress findByIdAndAcceptorAndStatus(Long id, User user, QPRStatus status);

        QuarterlyProgress findByIdAndStatus(Long id, QPRStatus status);

        List<QuarterlyProgress> findByQuarterStartDateAndStatusIn(LocalDate quarterStartDate, List<QPRStatus> statuses);

        List<QuarterlyProgress> findByQuarterStartDate(LocalDate currentQuarter);

        List<QuarterlyProgress> findAllBySubmitter(User user);
        List<QuarterlyProgress> findAllByEgd(String divisionEgd);
        boolean existsByQuarterStartDateAndEgd(LocalDate quarterStartDate, String divisionEgd);

        List<QuarterlyProgress> findAllBySubmitterAndStatus(User user, QPRStatus status);
        List<QuarterlyProgress> findAllByEgdAndStatus(String egd, QPRStatus status);
        List<QuarterlyProgress>findAllByApproverAndSubmitter(User approver, User submitter);

        List<QuarterlyProgress> findByQuarterNoAndQuarterYear(Long quarterNo, Long quarterYear);

        @Query("SELECT q.status, COUNT(q) FROM QuarterlyProgress q WHERE q.quarterStartDate = :quarterStartDate GROUP BY q.status")
        public List<Object[]> countQuarterReportsStatus(@Param("quarterStartDate") LocalDate quarterStartDate);

        @Query("SELECT DISTINCT quarterStartDate FROM QuarterlyProgress ORDER BY quarterStartDate DESC")
        List<LocalDate> findQuarterStartDate();

        
        @Query("SELECT DISTINCT quarterStartDate FROM QuarterlyProgress WHERE MONTH(quarterStartDate) IN :months ORDER BY quarterStartDate DESC")
        List<LocalDate> findQuarterStartDateByMonthsIn(@Param("months") List<Integer> months);

        @Query(value = "SELECT " +
                        "CONCAT(" +
                        "  UPPER(DATE_FORMAT(:startDate, '%b')), '-', " +
                        "  UPPER(DATE_FORMAT(DATE_ADD(:startDate, INTERVAL 2 MONTH), '%b')), '-', " +
                        "  YEAR(:startDate), '-', " +
                        "  UPPER(DATE_FORMAT(:endDate, '%b')), '-', " +
                        "  UPPER(DATE_FORMAT(DATE_ADD(:endDate, INTERVAL 2 MONTH), '%b')), '-', " +
                        "  YEAR(:endDate)" +
                        ") AS report_id_range, " +
                        "SUM(central_correspondence_in_english_for_regiona) AS total_central_correspondence_in_english_for_regiona, "
                        +
                        "SUM(central_correspondence_in_english_for_regionb) AS total_central_correspondence_in_english_for_regionb, "
                        +
                        "SUM(central_correspondence_in_english_for_regionc) AS total_central_correspondence_in_english_for_regionc, "
                        +
                        "SUM(central_correspondence_in_hindi_for_regiona) AS total_central_correspondence_in_hindi_for_regiona, "
                        +
                        "SUM(central_correspondence_in_hindi_for_regionb) AS total_central_correspondence_in_hindi_for_regionb, "
                        +
                        "SUM(central_correspondence_in_hindi_for_regionc) AS total_central_correspondence_in_hindi_for_regionc, "
                        +
                        "AVG(central_correspondence_in_hindi_per_cent_for_regiona) AS avg_central_correspondence_in_hindi_per_cent_for_regiona, "
                        +
                        "AVG(central_correspondence_in_hindi_per_cent_for_regionb) AS avg_central_correspondence_in_hindi_per_cent_for_regionb, "
                        +
                        "AVG(central_correspondence_in_hindi_per_cent_for_regionc) AS avg_central_correspondence_in_hindi_per_cent_for_regionc, "
                        +
                        "SUM(central_correspondence_total_for_regiona) AS total_central_correspondence_total_for_regiona, "
                        +
                        "SUM(central_correspondence_total_for_regionb) AS total_central_correspondence_total_for_regionb, "
                        +
                        "SUM(central_correspondence_total_for_regionc) AS total_central_correspondence_total_for_regionc, "
                        +
                        "SUM(english_letter_received_from_regiona) AS total_english_letter_received_from_regiona, " +
                        "SUM(english_letter_received_from_regionb) AS total_english_letter_received_from_regionb, " +
                        "SUM(english_letter_replied_in_hindi_for_regiona) AS total_english_letter_replied_in_hindi_for_regiona, "
                        +
                        "SUM(english_letter_replied_in_hindi_for_regionb) AS total_english_letter_replied_in_hindi_for_regionb, "
                        +
                        "SUM(hindi_letter_received) AS total_hindi_letter_received, " +
                        "SUM(hindi_letter_replied_in_english) AS total_hindi_letter_replied_in_english, " +
                        "SUM(hindi_letter_replied_in_hindi) AS total_hindi_letter_replied_in_hindi, " +
                        "SUM(hindi_letter_reply_was_not_required) AS total_hindi_letter_reply_was_not_required, " +
                        "SUM(english_noting) AS total_english_noting, " +
                        "SUM(hindi_noting) AS total_hindi_noting, " +
                        "SUM(total_noting) AS total_total_noting, " +
                        "AVG(percent_hindi_noting) AS avg_percent_hindi_noting, " +
                        "SUM(expenditure_in_english_news_paper_in_regiona) AS total_expenditure_in_english_news_paper_in_regiona, "
                        +
                        "SUM(expenditure_in_english_news_paper_in_regionb) AS total_expenditure_in_english_news_paper_in_regionb, "
                        +
                        "SUM(expenditure_in_english_news_paper_in_regionc) AS total_expenditure_in_english_news_paper_in_regionc, "
                        +
                        "SUM(expenditure_in_hindi_news_paper_in_regiona) AS total_expenditure_in_hindi_news_paper_in_regiona, "
                        +
                        "SUM(expenditure_in_hindi_news_paper_in_regionb) AS total_expenditure_in_hindi_news_paper_in_regionb, "
                        +
                        "SUM(expenditure_in_hindi_news_paper_in_regionc) AS total_expenditure_in_hindi_news_paper_in_regionc, "
                        +
                        "SUM(expenditure_in_news_paper_total) AS total_expenditure_in_news_paper_total, " +
                        "SUM(expenditure_in_other_news_paper_in_regiona) AS total_expenditure_in_other_news_paper_in_regiona, "
                        +
                        "SUM(expenditure_in_other_news_paper_in_regionb) AS total_expenditure_in_other_news_paper_in_regionb, "
                        +
                        "SUM(expenditure_in_other_news_paper_in_regionc) AS total_expenditure_in_other_news_paper_in_regionc, "
                        +
                        "SUM(high_level_admin_meeting_held) AS total_high_level_admin_meeting_held, " +
                        "SUM(high_level_admin_meeting_held_in_hindi) AS total_high_level_admin_meeting_held_in_hindi, "
                        +
                        "SUM(issued_english_doc) AS total_issued_english_doc, " +
                        "SUM(issued_hindi_doc) AS total_issued_hindi_doc, " +
                        "SUM(issued_total_doc) AS total_issued_total_doc, " +
                        "SUM(state_correspondence_in_english_for_regiona) AS total_state_correspondence_in_english_for_regiona, "
                        +
                        "SUM(state_correspondence_in_english_for_regionb) AS total_state_correspondence_in_english_for_regionb, "
                        +
                        "SUM(state_correspondence_in_hindi_for_regiona) AS total_state_correspondence_in_hindi_for_regiona, "
                        +
                        "SUM(state_correspondence_in_hindi_for_regionb) AS total_state_correspondence_in_hindi_for_regionb, "
                        +
                        "AVG(state_correspondence_in_hindi_per_cent_for_regiona) AS avg_state_correspondence_in_hindi_per_cent_for_regiona, "
                        +
                        "AVG(state_correspondence_in_hindi_per_cent_for_regionb) AS avg_state_correspondence_in_hindi_per_cent_for_regionb, "
                        +
                        "SUM(state_correspondence_total_for_regiona) AS total_state_correspondence_total_for_regiona, "
                        +
                        "SUM(state_correspondence_total_for_regionb) AS total_state_correspondence_total_for_regionb " +
                        "FROM quarterly_progress " +
                        "WHERE quarter_start_date BETWEEN :startDate AND :endDate " +
                        "AND status = 'ACCEPTED'", nativeQuery = true)
        Map<String, Object> getAcceptedQuarterlySummary(@Param("startDate") LocalDate startDate,
                        @Param("endDate") LocalDate endDate);

        List<QuarterlyProgress> findByStatusAndQuarterStartDate(QPRStatus qprStatus,
                LocalDate previousQuarterStartDate);

		QuarterlyProgress findByIdAndEgd(Long id, String divisionEgd);

		QuarterlyProgress findByIdAndEgdAndStatusIn(Long id, String divisionEgd, List<QPRStatus> of);

}
