package sac.itsd.qpr.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;

@Data
@Entity
public class TolicReport {

    @Id
    private String id;

    private String reportingPeriod; // e.g., "Oct-Mar", "Apr-Sep"

    // --- Office Details ---
    @Column(columnDefinition = "TEXT")
    private String officeNameAndAddress;

    private String officeHeadName;
    private String officeHeadDesignation;
    private String officeHeadPhone;
    private String hindiOfficerPhone;
    private String officeEmail;
    private String region;

    private String chairmanNameHindi;
    private String chairmanDesignationHindi;
    private String chairmanNameEnglish;
    private String chairmanDesignationEnglish;
    private String chairmanPhoneNumber;
    private String chairmanFaxNumber;
    private String chairmanEmail;

    // --- Staff Details ---
    private Long totalOfficers;
    private Long totalEmployees;
    private Long trainedOfficers;
    private Long trainedEmployees;

    // --- Training Remaining ---
    private Long remainingPrabodh;
    private Long remainingPraveen;
    private Long remainingPragya;
    private Long remainingParangat;
    private Long remainingTranslation;
    private Long remainingHindiSteno;
    private Long remainingHindiTyping;

    // --- Section 1: Documents under 3(3) ---
    private Long issuedTotalDoc;
    private Long issuedEnglishOnlyDoc = 0L;
    private Long issuedHindiOnlyDoc;
    private Long issuedBilingualDoc;

    // --- Section 2: Letters Received in Hindi (Rule 5) ---
    private Long hindiLetterReceived;
    private Long hindiLetterRepliedInEnglish = 0L;
    private Long hindiLetterRepliedInHindi;
    private Long hindiLetterNotRequiredToReply;

    // --- Section 3: Letters Received in English ---
    // Region A
    private Long englishLetterReceivedRegA;
    private Long englishLetterRepliedInHindiRegA;
    private Long englishLetterRepliedInEnglishRegA;
    private Long englishLetterNotReqToReplyRegA;

    // Region B
    private Long englishLetterReceivedRegB;
    private Long englishLetterRepliedInHindiRegB;
    private Long englishLetterRepliedInEnglishRegB;
    private Long englishLetterNotReqToReplyRegB;

    // --- Section 4: Correspondence Originally Sent ---
    // Region A
    private Long sentHindiBilingualRegA;
    private Long sentEnglishOnlyRegA;
    private Long sentTotalRegA;
    private Double sentHindiPercentageRegA;

    // Region B
    private Long sentHindiBilingualRegB;
    private Long sentEnglishOnlyRegB;
    private Long sentTotalRegB;
    private Double sentHindiPercentageRegB;

    // Region C
    private Long sentHindiBilingualRegC;
    private Long sentEnglishOnlyRegC;
    private Long sentTotalRegC;
    private Double sentHindiPercentageRegC;

    // --- Section 5: Files Noting ---
    private Long totalNoting;
    private Long hindiNoting;
    private Long englishNoting;
    private Double hindiNotingPercentage;

    // --- Section 6: Workshops ---
    private Long totalWorkshopsOrganized;
    private Long totalPersonnelTrainedInWorkshops;

    // --- Section 7: OLIC Meeting Dates ---
    private String olicMeetingDates;

    // --- Section 8: Computers ---
    private Long computersTotal;
    private Long computersUnicode;
    private Long computersEnglishOnly;

    // --- Section 9: TOLIC Meeting Attendance ---
    private LocalDate tolicMeeting1Date;
    private Boolean tolicMeeting1Attended;

    private LocalDate tolicMeeting2Date;
    private Boolean tolicMeeting2Attended;

}
