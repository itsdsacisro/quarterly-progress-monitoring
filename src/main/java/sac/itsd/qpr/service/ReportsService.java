package sac.itsd.qpr.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import sac.itsd.qpr.entity.AnnualMulyankanReport;
import sac.itsd.qpr.entity.DavaReport;
import sac.itsd.qpr.entity.OrganizationDetails;
import sac.itsd.qpr.entity.QuarterlyReport;
import sac.itsd.qpr.entity.TolicReport;
import sac.itsd.qpr.repository.AnnualMulyankanReportRepository;
import sac.itsd.qpr.repository.DavaReportRepository;
import sac.itsd.qpr.repository.QuarterlyReportRepository;
import sac.itsd.qpr.repository.QuarterlyProgressRepository;
import sac.itsd.qpr.repository.TolicReportRepository;

@Service
public class ReportsService {

        @Autowired
        private QuarterlyProgressRepository quarterlyProgressRepository;
        @Autowired
        private QuarterlyReportRepository quarterlyReportRepository;
        @Autowired
        private AnnualMulyankanReportRepository annualMulyankanReportRepository;
        @Autowired
        private TolicReportRepository tolicReportRepository;
        @Autowired
        private DavaReportRepository davaReportRepository;

        public QuarterlyReport getQuarterlyReport(LocalDate startQuarterStartDate,
                        LocalDate endQuarterStartDate, OrganizationDetails organizationDetails) {
                System.out.println("startQuarterStartDate: " + startQuarterStartDate);
                System.out.println("endQuarterStartDate: " + endQuarterStartDate);

                Map<String, Object> summary = quarterlyProgressRepository.getAcceptedQuarterlySummary(
                                startQuarterStartDate,
                                endQuarterStartDate);

                QuarterlyReport report = new QuarterlyReport();

                if (summary != null) {
                        QuarterlyReport existingReport = quarterlyReportRepository.findById(
                                        (String) summary.get("report_id_range")).orElse(null);
                        if (existingReport != null) {
                                return existingReport;
                        }
                        report.setId((String) summary.get("report_id_range"));
                        LocalDate quarterEndDate = endQuarterStartDate.plusMonths(3).minusDays(1);
                        System.out.println("Quarter End Date: " + quarterEndDate);
                        report.setQuarterEndDate(quarterEndDate);
                        report.setOfficeNameAndAddressHindi(organizationDetails.getOfficeNameAndAddressHindi());
                        report.setOfficeNameAndAddressEnglish(organizationDetails.getOfficeNameAndAddressEnglish());
                        report.setRajbhashaOfficerPhoneNumber(organizationDetails.getRajbhashaOfficerPhoneNumber());
                        report.setRajbhashaOfficerEmail(organizationDetails.getRajbhashaOfficerEmail());
                        report.setRegion(organizationDetails.getRegionHindi());

                        // Section 1: High Level Admin Meetings
                        report.setFilesSentToMinister(0L);
                        report.setFilesSentToMinisterHindi(0L);

                        // Section 2: High Level Admin Meetings
                        report.setHighLevelAdminMeetingHeld(toLong(summary.get("total_high_level_admin_meeting_held")));
                        report.setHighLevelAdminMeetingHeldInHindi(toLong(summary
                                        .get("total_high_level_admin_meeting_held_in_hindi")));

                        // Section 3: Documents
                        report.setIssuedTotalDoc(toLong(summary.get("total_issued_total_doc")));
                        report.setIssuedBilingualDoc(0L); // Not in summary
                        report.setIssuedEnglishOnlyDoc(toLong(summary.get("total_issued_english_doc")));
                        report.setIssuedHindiOnlyDoc(toLong(summary.get("total_issued_hindi_doc")));

                        // Section 4: Letters Received in Hindi
                        report.setHindiLetterReceived(toLong(summary.get("total_hindi_letter_received")));
                        report.setHindiLetterRepliedInHindi(toLong(summary.get("total_hindi_letter_replied_in_hindi")));
                        report.setHindiLetterRepliedInEnglish(
                                        toLong(summary.get("total_hindi_letter_replied_in_english")));
                        report.setHindiLetterReplyWasNotRequired(toLong(summary
                                        .get("total_hindi_letter_reply_was_not_required")));

                        // Section 5: Letters in English
                        report.setEnglishLetterReceivedFromRegionA(
                                        toLong(summary.get("total_english_letter_received_from_regiona")));
                        report.setEnglishLetterReceivedFromRegionB(
                                        toLong(summary.get("total_english_letter_received_from_regionb")));
                        report.setEnglishLetterRepliedInHindiForRegionA(toLong(summary
                                        .get("total_english_letter_replied_in_hindi_for_regiona")));
                        report.setEnglishLetterRepliedInHindiForRegionB(toLong(summary
                                        .get("total_english_letter_replied_in_hindi_for_regionb")));
                        report.setEnglishLetterRepliedInEnglishForRegionA(toLong(summary
                                        .get("total_english_letter_replied_in_english_for_regiona")));
                        report.setEnglishLetterRepliedInEnglishForRegionB(toLong(summary
                                        .get("total_english_letter_replied_in_english_for_regionb")));
                        report.setEnglishLetterReplyWasNotRequiredForRegionA(toLong(summary
                                        .get("total_english_letter_reply_was_not_required_for_regiona")));
                        report.setEnglishLetterReplyWasNotRequiredForRegionB(toLong(summary
                                        .get("total_english_letter_reply_was_not_required_for_regionb")));

                        // Section 6: Correspondence
                        report.setCorrespondenceInHindiForRegionA(toLong(summary
                                        .get("total_central_correspondence_in_hindi_for_regiona")));
                        report.setCorrespondenceInHindiForRegionB(toLong(summary
                                        .get("total_central_correspondence_in_hindi_for_regionb")));
                        report.setCorrespondenceInHindiForRegionC(toLong(summary
                                        .get("total_central_correspondence_in_hindi_for_regionc")));
                        report.setCorrespondenceInEnglishForRegionA(toLong(summary
                                        .get("total_central_correspondence_in_english_for_regiona")));
                        report.setCorrespondenceInEnglishForRegionB(toLong(summary
                                        .get("total_central_correspondence_in_english_for_regionb")));
                        report.setCorrespondenceInEnglishForRegionC(toLong(summary
                                        .get("total_central_correspondence_in_english_for_regionc")));
                        report.setCorrespondenceTotalForRegionA(toLong(summary
                                        .get("total_central_correspondence_total_for_regiona")));
                        report.setCorrespondenceTotalForRegionB(toLong(summary
                                        .get("total_central_correspondence_total_for_regionb")));
                        report.setCorrespondenceTotalForRegionC(toLong(summary
                                        .get("total_central_correspondence_total_for_regionc")));
                        report.setCorrespondenceInHindiPerCentForRegionA(toDouble(summary.get(
                                        "avg_central_correspondence_in_hindi_per_cent_for_regiona")));
                        report.setCorrespondenceInHindiPerCentForRegionB(toDouble(summary.get(
                                        "avg_central_correspondence_in_hindi_per_cent_for_regionb")));
                        report.setCorrespondenceInHindiPerCentForRegionC(toDouble(summary.get(
                                        "avg_central_correspondence_in_hindi_per_cent_for_regionc")));

                        // Section 7: Noting
                        report.setHindiNoting(toLong(summary.get("total_hindi_noting")));
                        report.setEnglishNoting(toLong(summary.get("total_english_noting")));
                        report.setTotalNoting(toLong(summary.get("total_total_noting")));
                        report.setEOfficeNoting(0L);
                        report.setPercentHindiNoting(Math.round(toDouble(summary.get("avg_percent_hindi_noting")) * 100.0) / 100.0);

                        // Section 8: Hindi Workshops
                        report.setWorkshopsHeld(0L);
                        report.setOfficersTrained(0L);
                        report.setEmployeesTrained(0L);

                        // Section 9: OLIC Meeting
                        report.setOlicMeetingDate(null);
                        report.setOlicSubCommittees(0L);
                        report.setOlicSubMeetings(0L);
                        report.setOlicAgendaHindi(0L);

                        // Section 10: HAC Meeting
                        report.setHacMeetingDate(null);

                        // Section 11: Notable Works
                        report.setInnovativeWorks("");
                        report.setSpecialEvents("");
                        report.setOtherEvents("");

                        // Section 12: Committee Chairman Details
                        report.setChairmanNameHindi(organizationDetails.getChairmanNameHindi());
                        report.setChairmanNameEnglish(organizationDetails.getChairmanNameEnglish());
                        report.setChairmanDesignationHindi(organizationDetails.getChairmanDesignationHindi());
                        report.setChairmanDesignationEnglish(organizationDetails.getChairmanDesignationEnglish());
                        report.setChairmanPhoneNumber(organizationDetails.getChairmanPhoneNumber());
                        report.setChairmanFaxNumber(organizationDetails.getChairmanFaxNumber());
                        report.setChairmanEmail(organizationDetails.getChairmanEmail());
                }
                return report;
        }
        public TolicReport getTolicReport(LocalDate startQuarterStartDate,
                        LocalDate endQuarterStartDate, OrganizationDetails organizationDetails) {
                System.out.println("startQuarterStartDate: " + startQuarterStartDate);
                System.out.println("endQuarterStartDate: " + endQuarterStartDate);
                TolicReport report = new TolicReport();
                Map<String, Object> summary = quarterlyProgressRepository.getAcceptedQuarterlySummary(
                                startQuarterStartDate,
                                endQuarterStartDate);

                if (summary != null) {
                        TolicReport existingReport = tolicReportRepository.findById(
                                        (String) summary.get("report_id_range")).orElse(null);
                        if (existingReport != null) {
                                return existingReport;
                        }
                        report.setId((String) summary.get("report_id_range"));

                        // Reporting Period (e.g., अक्तूबर 2025-मार्च 2026 (06 महीने की समेकित रिपोर्ट))
                        DateTimeFormatter hindiFormatter = DateTimeFormatter.ofPattern("MMMM, yyyy", new Locale("hi", "IN"));
                        String period = startQuarterStartDate.format(hindiFormatter) + " - "
                                        + endQuarterStartDate.format(hindiFormatter)
                                        + " (06 महीने की समेकित रिपोर्ट)";
                        System.out.println(period);
                        report.setReportingPeriod(period);

                        // Office Details
                        report.setOfficeNameAndAddress(organizationDetails.getOfficeNameAndAddressHindi());
                        report.setOfficeHeadName(organizationDetails.getChairmanNameHindi());
                        report.setOfficeHeadDesignation(organizationDetails.getChairmanDesignationHindi());
                        report.setOfficeHeadPhone(organizationDetails.getChairmanPhoneNumber());
                        report.setHindiOfficerPhone(organizationDetails.getRajbhashaOfficerPhoneNumber());
                        report.setOfficeEmail(organizationDetails.getRajbhashaOfficerEmail());
                        report.setRegion(organizationDetails.getRegionHindi());

                        // Set Additional Chairman Details
                        report.setChairmanNameHindi(organizationDetails.getChairmanNameHindi());
                        report.setChairmanDesignationHindi(organizationDetails.getChairmanDesignationHindi());
                        report.setChairmanNameEnglish(organizationDetails.getChairmanNameEnglish());
                        report.setChairmanDesignationEnglish(organizationDetails.getChairmanDesignationEnglish());
                        report.setChairmanPhoneNumber(organizationDetails.getChairmanPhoneNumber());
                        report.setChairmanFaxNumber(organizationDetails.getChairmanFaxNumber());
                        report.setChairmanEmail(organizationDetails.getChairmanEmail());

                        // Section 1: Documents
                        report.setIssuedTotalDoc(toLong(summary.get("total_issued_total_doc")));
                        report.setIssuedEnglishOnlyDoc(toLong(summary.get("total_issued_english_doc")));
                        report.setIssuedHindiOnlyDoc(toLong(summary.get("total_issued_hindi_doc")));
                        report.setIssuedBilingualDoc(0L);

                        // Section 2: Letters Received in Hindi
                        report.setHindiLetterReceived(toLong(summary.get("total_hindi_letter_received")));
                        report.setHindiLetterRepliedInHindi(toLong(summary.get("total_hindi_letter_replied_in_hindi")));
                        report.setHindiLetterRepliedInEnglish(toLong(summary.get("total_hindi_letter_replied_in_english")));
                        report.setHindiLetterNotRequiredToReply(toLong(summary.get("total_hindi_letter_reply_was_not_required")));

                        // Section 3: Letters Received in English
                        report.setEnglishLetterReceivedRegA(toLong(summary.get("total_english_letter_received_from_regiona")));
                        report.setEnglishLetterRepliedInHindiRegA(toLong(summary.get("total_english_letter_replied_in_hindi_for_regiona")));
                        report.setEnglishLetterRepliedInEnglishRegA(toLong(summary.get("total_english_letter_replied_in_english_for_regiona")));
                        report.setEnglishLetterNotReqToReplyRegA(toLong(summary.get("total_english_letter_reply_was_not_required_for_regiona")));

                        report.setEnglishLetterReceivedRegB(toLong(summary.get("total_english_letter_received_from_regionb")));
                        report.setEnglishLetterRepliedInHindiRegB(toLong(summary.get("total_english_letter_replied_in_hindi_for_regionb")));
                        report.setEnglishLetterRepliedInEnglishRegB(toLong(summary.get("total_english_letter_replied_in_english_for_regionb")));
                        report.setEnglishLetterNotReqToReplyRegB(toLong(summary.get("total_english_letter_reply_was_not_required_for_regionb")));

                        // Section 4: Correspondence Sent
                        report.setSentHindiBilingualRegA(toLong(summary.get("total_central_correspondence_in_hindi_for_regiona")));
                        report.setSentEnglishOnlyRegA(toLong(summary.get("total_central_correspondence_in_english_for_regiona")));
                        report.setSentTotalRegA(toLong(summary.get("total_central_correspondence_total_for_regiona")));
                        report.setSentHindiPercentageRegA(toDouble(summary.get("avg_central_correspondence_in_hindi_per_cent_for_regiona")));

                        report.setSentHindiBilingualRegB(toLong(summary.get("total_central_correspondence_in_hindi_for_regionb")));
                        report.setSentEnglishOnlyRegB(toLong(summary.get("total_central_correspondence_in_english_for_regionb")));
                        report.setSentTotalRegB(toLong(summary.get("total_central_correspondence_total_for_regionb")));
                        report.setSentHindiPercentageRegB(toDouble(summary.get("avg_central_correspondence_in_hindi_per_cent_for_regionb")));

                        report.setSentHindiBilingualRegC(toLong(summary.get("total_central_correspondence_in_hindi_for_regionc")));
                        report.setSentEnglishOnlyRegC(toLong(summary.get("total_central_correspondence_in_english_for_regionc")));
                        report.setSentTotalRegC(toLong(summary.get("total_central_correspondence_total_for_regionc")));
                        report.setSentHindiPercentageRegC(toDouble(summary.get("avg_central_correspondence_in_hindi_per_cent_for_regionc")));

                        // Section 5: Noting
                        report.setTotalNoting(toLong(summary.get("total_total_noting")));
                        report.setHindiNoting(toLong(summary.get("total_hindi_noting")));
                        report.setEnglishNoting(toLong(summary.get("total_english_noting")));
                        report.setHindiNotingPercentage(Math.round(toDouble(summary.get("avg_percent_hindi_noting")) * 100.0) / 100.0);

                        // Section 6: Workshops
                        report.setTotalWorkshopsOrganized(0L);
                        report.setTotalPersonnelTrainedInWorkshops(0L);

                        // Section 7: OLIC Meeting Dates
                        report.setOlicMeetingDates("");

                        // Section 8: Computers
                        report.setComputersTotal(0L);
                        report.setComputersUnicode(0L);
                        report.setComputersEnglishOnly(0L);

                        // Section 9: TOLIC Meeting Attendance
                        report.setTolicMeeting1Date(null);
                        report.setTolicMeeting1Attended(false);
                        report.setTolicMeeting2Date(null);
                        report.setTolicMeeting2Attended(false);

                        // Staff and Training Details
                        report.setTotalOfficers(0L);
                        report.setTotalEmployees(0L);
                        report.setTrainedOfficers(0L);
                        report.setTrainedEmployees(0L);
                        report.setRemainingPrabodh(0L);
                        report.setRemainingPraveen(0L);
                        report.setRemainingPragya(0L);
                        report.setRemainingParangat(0L);
                        report.setRemainingTranslation(0L);
                        report.setRemainingHindiSteno(0L);
                        report.setRemainingHindiTyping(0L);
                }
                return report;
        }
        public AnnualMulyankanReport getAnnualMulyankanReport(LocalDate startQuarterStartDate,
                        LocalDate endQuarterStartDate, OrganizationDetails organizationDetails) {
                System.out.println("startQuarterStartDate: " + startQuarterStartDate);
                System.out.println("endQuarterStartDate: " + endQuarterStartDate);
                AnnualMulyankanReport report = new AnnualMulyankanReport();
                Map<String, Object> summary = quarterlyProgressRepository.getAcceptedQuarterlySummary(
                                startQuarterStartDate,
                                endQuarterStartDate);

                if (summary != null) {

                        AnnualMulyankanReport existingReport = annualMulyankanReportRepository.findById(
                                (String) summary.get("report_id_range")).orElse(null);
                        if (existingReport != null) {
                                return existingReport;
                        }
                        report.setId((String) summary.get("report_id_range"));

                        // Set Evaluation Year (e.g., 2024-25)
                        int startYear = startQuarterStartDate.getYear();
                        String evaluationYear = "वर्ष: " + startYear + "-" + String.format("%02d", (startYear + 1) % 100) + " (वित्तीय वर्ष)";
                        report.setEvaluationYear(evaluationYear);

                        // Section 0: Header
                        report.setMinistryDepartmentNameHindi(organizationDetails.getMinistryDepartmentNameHindi()+": "+evaluationYear);
                        report.setMinistryDepartmentNameEnglish(organizationDetails.getMinistryDepartmentNameEnglish());
                        report.setOfficeNameAndAddressHindi(organizationDetails.getOfficeNameAndAddressHindi());
                        report.setOfficeNameAndAddressEnglish(organizationDetails.getOfficeNameAndAddressEnglish());
                        report.setRajbhashaOfficerPhoneNumber(organizationDetails.getRajbhashaOfficerPhoneNumber());
                        report.setRajbhashaOfficerEmail(organizationDetails.getRajbhashaOfficerEmail());
                        report.setRegionHindi(organizationDetails.getRegionHindi());
                        report.setRegionEnglish(organizationDetails.getRegionEnglish());


                        // Section 1: Documents
                        report.setIssuedTotalDoc(toLong(summary.get("total_issued_total_doc")));
                        report.setIssuedEnglishOnlyDoc(toLong(summary.get("total_issued_english_doc")));

                        // Section 2: Correspondence
                        report.setHindiLetterReceived(toLong(summary.get("total_hindi_letter_received")));
                        report.setHindiLetterRepliedInHindi(toLong(summary.get("total_hindi_letter_replied_in_hindi")));
                        report.setHindiLetterRepliedInEnglish(
                                        toLong(summary.get("total_hindi_letter_replied_in_english")));

                        // Section 3: Original Correspondence
                        report.setCorrespondenceInHindi(
                                        toLong(summary
                                                        .get("total_central_correspondence_in_hindi_for_regiona"))
                                                        + toLong(summary
                                                                        .get("total_central_correspondence_in_hindi_for_regionb"))
                                                        + toLong(summary
                                                                        .get("total_central_correspondence_in_hindi_for_regionc")));
                        report.setCorrespondenceInEnglish(
                                        toLong(summary
                                                        .get("total_central_correspondence_in_english_for_regiona"))
                                                        + toLong(summary
                                                                        .get("total_central_correspondence_in_english_for_regionb"))
                                                        + toLong(summary
                                                                        .get("total_central_correspondence_in_english_for_regionc")));
                        report.setCorrespondenceInBilingual(
                                        toLong(summary
                                                        .get("total_central_correspondence_in_bilingual_for_regiona"))
                                                        + toLong(summary
                                                                        .get("total_central_correspondence_in_bilingual_for_regionb"))
                                                        + toLong(summary
                                                                        .get("total_central_correspondence_in_bilingual_for_regionc")));

                        // Section 4: Noting
                        report.setHindiNoting(toLong(summary.get("total_hindi_noting")));
                        report.setEnglishNoting(toLong(summary.get("total_english_noting")));
                        report.setTotalNoting(toLong(summary.get("total_total_noting")));

                        // Section 5: Staff
                        report.setStaffTotal(0L);
                        report.setStaffHindiKnowledge(0L);
                        report.setStaffHindiProficiency(0L);
                        report.setStaffHindiTraining(0L);
                        report.setStaffHindiRemaining(0L);

                        // Section 6: Typists/Stenos
                        report.setTypistsTotal(0L);
                        report.setStenosTotal(0L);
                        report.setTypistsBothLanguage(0L);
                        report.setStenosBothLanguage(0L);
                        report.setTypistsEnglish(0L);
                        report.setStenosEnglish(0L);
                        report.setTypistsHindiPercent(0.0);
                        report.setStenosHindiPercent(0.0);

                        // Section 7: Computers
                        report.setComputersTotal(0L);
                        report.setComputersHindi(0L);
                        report.setComputersUnicode(0L);
                        report.setComputersEnglish(0L);
                        report.setCompEmployeesTotal(0L);
                        report.setCompEmployeesTrained(0L);

                        // Section 8: Website
                        report.setWebsiteStatus("");

                        // Section 9: Sections
                        report.setTotalSections(0L);
                        report.setHindiSections(0L);

                        // Section 10: Literature/Forms
                        report.setActsTotal(0L);
                        report.setActsBilingual(0L);
                        report.setActsEnglish(0L);
                        report.setActsHindi(0L);
                        report.setActsReasonForNotInHindi("");

                        report.setManualsTotal(0L);
                        report.setManualsBilingual(0L);
                        report.setManualsEnglish(0L);
                        report.setManualsHindi(0L);
                        report.setManualsReasonForNotInHindi("");

                        report.setFormsTotal(0L);
                        report.setFormsBilingual(0L);
                        report.setFormsEnglish(0L);
                        report.setFormsHindi(0L);
                        report.setFormsReasonForNotInHindi("");

                        report.setTechLitTotal(0L);
                        report.setTechLitBilingual(0L);
                        report.setTechLitEnglish(0L);
                        report.setTechLitHindi(0L);
                        report.setTechLitReasonForNotInHindi("");

                        report.setTrainLitTotal(0L);
                        report.setTrainLitBilingual(0L);
                        report.setTrainLitEnglish(0L);
                        report.setTrainLitHindi(0L);
                        report.setTrainLitReasonForNotInHindi("");

                        report.setOtherPubTotal(0L);
                        report.setOtherPubBilingual(0L);
                        report.setOtherPubEnglish(0L);
                        report.setOtherPubHindi(0L);
                        report.setOtherPubReasonForNotInHindi("");

                        // Section 11: Top Admin Meetings
                        report.setHighLevelAdminMeetingHeld(toLong(summary.get("total_high_level_admin_meeting_held")));
                        report.setHighLevelAdminMeetingHeldInHindi(
                                        toLong(summary.get("total_high_level_admin_meeting_held_in_hindi")));

                        // Section 12: OLIC
                        report.setEvalOlicMeetings(0L);

                        // Section 13: Appendix
                        report.setSpecificActivities("");

                        // Section 14: Committee Chairman Details
                        report.setChairmanNameHindi(organizationDetails.getChairmanNameHindi());
                        report.setChairmanNameEnglish(organizationDetails.getChairmanNameEnglish());
                        report.setChairmanDesignationHindi(organizationDetails.getChairmanDesignationHindi());
                        report.setChairmanDesignationEnglish(organizationDetails.getChairmanDesignationEnglish());
                        report.setChairmanPhoneNumber(organizationDetails.getChairmanPhoneNumber());
                        report.setChairmanFaxNumber(organizationDetails.getChairmanFaxNumber());
                        report.setChairmanEmail(organizationDetails.getChairmanEmail());
                }
                return report;
        }



        public DavaReport getDavaReport(LocalDate startQuarterStartDate,
                        LocalDate endQuarterStartDate, OrganizationDetails organizationDetails) {
                System.out.println("startQuarterStartDate: " + startQuarterStartDate);
                System.out.println("endQuarterStartDate: " + endQuarterStartDate);
                DavaReport report = new DavaReport();
                Map<String, Object> summary = quarterlyProgressRepository.getAcceptedQuarterlySummary(
                                startQuarterStartDate,
                                endQuarterStartDate);

                if (summary != null) {
                        DavaReport existingReport = davaReportRepository.findById(
                                        (String) summary.get("report_id_range")).orElse(null);
                        if (existingReport != null) {
                                return existingReport;
                        }
                        report.setId((String) summary.get("report_id_range"));

                        // Set Evaluation Year (startQuarterStartDate)
                        report.setEvaluationYear(startQuarterStartDate);

                        // Office Details
                        report.setOfficeName(organizationDetails.getOfficeNameAndAddressHindi());
                        report.setOfficeAddress(organizationDetails.getOfficeNameAndAddressHindi());
                        report.setOfficePhone(organizationDetails.getChairmanPhoneNumber());
                        report.setOfficeFax(organizationDetails.getChairmanFaxNumber());
                        report.setOfficeEmail(organizationDetails.getChairmanEmail());

                        // Section 3: Training
                        report.setLanguageTotal(0L);
                        report.setLanguageTrained(0L);
                        report.setLanguageRemaining(0L);

                        report.setStenoTotal(0L);
                        report.setStenoTrained(0L);
                        report.setStenoRemaining(0L);

                        report.setTypingTotal(0L);
                        report.setTypingTrained(0L);
                        report.setTypingRemaining(0L);

                        // Section 4: Documents under 3(3)
                        report.setIssuedTotalDoc(toLong(summary.get("total_issued_total_doc")));
                        report.setIssuedEnglishOnlyDoc(toLong(summary.get("total_issued_english_doc")));

                        // Section 5: Letters Received in Hindi (Rule 5)
                        report.setHindiLetterReceived(toLong(summary.get("total_hindi_letter_received")));
                        report.setHindiLetterRepliedInHindi(toLong(summary.get("total_hindi_letter_replied_in_hindi")));
                        report.setHindiLetterRepliedInEnglish(
                                        toLong(summary.get("total_hindi_letter_replied_in_english")));
                        report.setHindiLetterNotRequiredToReply(
                                        toLong(summary.get("total_hindi_letter_reply_was_not_required")));

                        // Section 6: Letters Received in English
                        report.setEnglishLetterReceivedRegA(
                                        toLong(summary.get("total_english_letter_received_from_regiona")));
                        report.setEnglishLetterRepliedInHindiRegA(
                                        toLong(summary.get("total_english_letter_replied_in_hindi_for_regiona")));
                        report.setEnglishLetterRepliedInEnglishRegA(
                                        toLong(summary.get("total_english_letter_replied_in_english_for_regiona")));
                        report.setEnglishLetterNotReqToReplyRegA(
                                        toLong(summary.get("total_english_letter_reply_was_not_required_for_regiona")));

                        report.setEnglishLetterReceivedRegB(
                                        toLong(summary.get("total_english_letter_received_from_regionb")));
                        report.setEnglishLetterRepliedInHindiRegB(
                                        toLong(summary.get("total_english_letter_replied_in_hindi_for_regionb")));
                        report.setEnglishLetterRepliedInEnglishRegB(
                                        toLong(summary.get("total_english_letter_replied_in_english_for_regionb")));
                        report.setEnglishLetterNotReqToReplyRegB(
                                        toLong(summary.get("total_english_letter_reply_was_not_required_for_regionb")));

                        // Section 7: Correspondence Originally Sent
                        report.setSentHindiBilingualRegA(
                                        toLong(summary.get("total_central_correspondence_in_hindi_for_regiona")));
                        report.setSentEnglishOnlyRegA(
                                        toLong(summary.get("total_central_correspondence_in_english_for_regiona")));
                        report.setSentTotalRegA(toLong(summary.get("total_central_correspondence_total_for_regiona")));
                        report.setSentHindiPercentageRegA(
                                        toDouble(summary.get("avg_central_correspondence_in_hindi_per_cent_for_regiona")));

                        report.setSentHindiBilingualRegB(
                                        toLong(summary.get("total_central_correspondence_in_hindi_for_regionb")));
                        report.setSentEnglishOnlyRegB(
                                        toLong(summary.get("total_central_correspondence_in_english_for_regionb")));
                        report.setSentTotalRegB(toLong(summary.get("total_central_correspondence_total_for_regionb")));
                        report.setSentHindiPercentageRegB(
                                        toDouble(summary.get("avg_central_correspondence_in_hindi_per_cent_for_regionb")));

                        report.setSentHindiBilingualRegC(
                                        toLong(summary.get("total_central_correspondence_in_hindi_for_regionc")));
                        report.setSentEnglishOnlyRegC(
                                        toLong(summary.get("total_central_correspondence_in_english_for_regionc")));
                        report.setSentTotalRegC(toLong(summary.get("total_central_correspondence_total_for_regionc")));
                        report.setSentHindiPercentageRegC(
                                        toDouble(summary.get("avg_central_correspondence_in_hindi_per_cent_for_regionc")));

                        // Section 8: Files Noting
                        report.setTotalNoting(toLong(summary.get("total_total_noting")));
                        report.setHindiNoting(toLong(summary.get("total_hindi_noting")));
                        report.setEnglishNoting(toLong(summary.get("total_english_noting")));
                        report.setHindiNotingPercentage(Math.round(toDouble(summary.get("avg_percent_hindi_noting")) * 100.0) / 100.0);

                        // Point 1: Rule 10(4)
                        report.setIsNotifiedUnderRule10_4("No");
                        report.setNotificationDetails("");

                        // Point 2: Rule 8(4)
                        report.setAreOrdersIssuedUnderRule8_4("No");

                        // Point 9: OLIC Meetings
                        report.setTotalOlicMeetingsHeld(4L);
                        report.setOlicMeetingDates("");

                        // Point 10: Workshops
                        report.setTotalWorkshopsOrganized(0L);
                        report.setWorkshopTrainedOfficers(0L);
                        report.setWorkshopTrainedEmployees(0L);

                        // Point 11: Computers
                        report.setComputersTotal(0L);
                        report.setComputersBilingual(0L);
                        report.setComputersEnglishOnly(0L);
                        report.setComputersUnicode(0L);

                        // Point 12: Library
                        report.setHasHindiLibrary("No");
                        report.setTotalBookExpenditure(0.0);
                        report.setHindiBookExpenditure(0.0);

                        // Point 13: Hindi Diwas / Week
                        report.setTotalCompetitionsOrganized(0L);
                        report.setTotalParticipants(0L);
                        report.setPrizeExpenditure(0.0);

                        // Point 14: Magazine
                        report.setIsHindiMagazinePublished("No");
                        report.setMagazineName("");

                        // Point 15: TOLIC Meeting Attendance
                        report.setTolicMeeting1Date(null);
                        report.setTolicMeeting1Attended(false);
                        report.setTolicMeeting2Date(null);
                        report.setTolicMeeting2Attended(false);

                        // Point 16: Checkpoints
                        report.setAreCheckpointsEstablished("No");
                        report.setCheckpointDetails("");

                        // Point 17: Special Achievements
                        report.setSpecialAchievements("");

                        // Meta/Signatures
                        report.setSubmissionPlace("अहमदाबाद");
                        report.setSubmissionDate(LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));

                        // Additional fields from entity
                        report.setTotalPersonnel(0L);
                        report.setTotalOfficers(0L);
                        report.setTotalEmployees(0L);
                }
                return report;
        }

        private Double toDouble(Object value) {
                if (value instanceof Number num) {
                        return num.doubleValue();
                }
                return 0.0;
        }

        private Long toLong(Object value) {
                if (value instanceof Number num) {
                        return num.longValue();
                }
                return 0L;
        }
}