package sac.itsd.qpr.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
public class AnnualMulyankanReport {

    @Id
    private String id;

    private String evaluationYear;

    // Section 0: Office Details
    @Column(columnDefinition = "TEXT")
    private String ministryDepartmentNameHindi;

    @Column(columnDefinition = "TEXT")
    private String ministryDepartmentNameEnglish;

    @Column(columnDefinition = "TEXT")
    private String officeNameAndAddressHindi;

    @Column(columnDefinition = "TEXT")
    private String officeNameAndAddressEnglish;

    private String rajbhashaOfficerPhoneNumber;
    private String rajbhashaOfficerEmail;

    private String regionHindi;
    private String regionEnglish;

    // Section 1: Documents under 3(3)
    private Long issuedTotalDoc;
    private Long issuedEnglishOnlyDoc;

    // Section 2: Correspondence (Rule 5)
    private Long hindiLetterReceived;
    private Long hindiLetterRepliedInHindi;
    private Long hindiLetterRepliedInEnglish = 0L;

    // Section 3: Original Correspondence including A, B, C regions
    private Long correspondenceInHindi;
    private Long correspondenceInEnglish;
    private Long correspondenceInBilingual;

    // Section 4: Noting on Files
    private Long totalNoting;
    private Long hindiNoting;
    private Long englishNoting;

    // Section 5: Staff Knowledge
    private Long staffTotal;
    private Long staffHindiKnowledge;
    private Long staffHindiProficiency;
    private Long staffHindiTraining;
    private Long staffHindiRemaining;

    // Section 6: Typists/Stenos
    private Long typistsTotal;
    private Long stenosTotal;
    private Long typistsBothLanguage;
    private Long stenosBothLanguage;
    private Long typistsEnglish;
    private Long stenosEnglish;
    private Double typistsHindiPercent;
    private Double stenosHindiPercent;

    // Section 7: Computers
    private Long computersTotal;
    private Long computersHindi;
    private Long computersUnicode;
    private Long computersEnglish;
    private Long compEmployeesTotal;
    private Long compEmployeesTrained;

    // Section 8: Website
    private String websiteStatus;

    // Section 9: Sections/Units
    private Long totalSections;
    private Long hindiSections;

    // Section 10: Literature/Forms
    private Long actsTotal;
    private Long actsBilingual;
    private Long actsEnglish;
    private Long actsHindi;
    private String actsReasonForNotInHindi;

    private Long manualsTotal;
    private Long manualsBilingual;
    private Long manualsEnglish;
    private Long manualsHindi;
    private String manualsReasonForNotInHindi;

    private Long formsTotal;
    private Long formsBilingual;
    private Long formsEnglish;
    private Long formsHindi;
    private String formsReasonForNotInHindi;

    private Long techLitTotal;
    private Long techLitBilingual;
    private Long techLitEnglish;
    private Long techLitHindi;
    private String techLitReasonForNotInHindi;

    private Long trainLitTotal;
    private Long trainLitBilingual;
    private Long trainLitEnglish;
    private Long trainLitHindi;
    private String trainLitReasonForNotInHindi;

    private Long otherPubTotal;
    private Long otherPubBilingual;
    private Long otherPubEnglish;
    private Long otherPubHindi;
    private String otherPubReasonForNotInHindi;

    // Section 11: Top Admin Meetings
    private Long highLevelAdminMeetingHeld;
    private Long highLevelAdminMeetingHeldInHindi;

    // Section 12: OLIC Meetings
    private Long evalOlicMeetings;

    // Section 13: Appendix
    @Column(length = 2000)
    private String specificActivities;

    // details of chairman of OLIC
    private String chairmanNameHindi;
    private String chairmanNameEnglish;
    private String chairmanDesignationHindi;
    private String chairmanDesignationEnglish;
    private String chairmanPhoneNumber;
    private String chairmanFaxNumber;
    private String chairmanEmail;
}
