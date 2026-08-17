package sac.itsd.qpr.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
public class DavaReport {

    @Id
    private String id;

    private java.time.LocalDate evaluationYear;

    // --- Office Details ---
    @Column(columnDefinition = "TEXT")
    private String officeName;
    @Column(columnDefinition = "TEXT")
    private String officeAddress;
    private String officePhone;
    private String officeFax;
    private String officeEmail;

    // --- Staff Details ---
    private Long totalPersonnel;
    private Long totalOfficers;
    private Long totalEmployees;

    // --- Point 1: Rule 10(4) ---
    private String isNotifiedUnderRule10_4;
    @Column(columnDefinition = "TEXT")
    private String notificationDetails;

    // --- Point 2: Rule 8(4) ---
    private String areOrdersIssuedUnderRule8_4;
    private String orderAttachmentPath; // Store file path if uploaded

    // --- Point 3: Training ---
    private Long languageTotal;
    private Long languageTrained;
    private Long languageRemaining;

    private Long stenoTotal;
    private Long stenoTrained;
    private Long stenoRemaining;

    private Long typingTotal;
    private Long typingTrained;
    private Long typingRemaining;

    // --- Point 4: Section 3(3) ---
    private Long issuedTotalDoc;
    private Long issuedEnglishOnlyDoc;

    // --- Point 5: Letters Received in Hindi (Rule 5) ---
    private Long hindiLetterReceived;
    private Long hindiLetterRepliedInHindi;
    private Long hindiLetterRepliedInEnglish;
    private Long hindiLetterNotRequiredToReply;

    // --- Point 6: Letters Received in English ---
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

    // --- Point 7: Correspondence Originally Sent ---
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

    // --- Point 8: Files Noting ---
    private Long totalNoting;
    private Long hindiNoting;
    private Long englishNoting;
    private Double hindiNotingPercentage;

    // --- Point 9: OLIC Meetings ---
    private Long totalOlicMeetingsHeld = 4L;
    private String olicMeetingDates; // Comma separated dates

    // --- Point 10: Workshops ---
    private Long totalWorkshopsOrganized;
    private Long workshopTrainedOfficers;
    private Long workshopTrainedEmployees;

    // --- Point 11: Computers ---
    private Long computersTotal;
    private Long computersBilingual;
    private Long computersEnglishOnly;
    private Long computersUnicode;

    // --- Point 12: Library ---
    private String hasHindiLibrary;
    private Double totalBookExpenditure;
    private Double hindiBookExpenditure;

    // --- Point 13: Hindi Diwas / Week ---
    private Long totalCompetitionsOrganized;
    private Long totalParticipants;
    private Double prizeExpenditure;

    // --- Point 14: Magazine ---
    private String isHindiMagazinePublished;
    private String magazineName;

    // --- Point 15: TOLIC Meeting Attendance ---
    private String tolicMeeting1Date;
    private Boolean tolicMeeting1Attended;
    private String tolicMeeting2Date;
    private Boolean tolicMeeting2Attended;

    // --- Point 16: Checkpoints ---
    private String areCheckpointsEstablished;
    @Column(columnDefinition = "TEXT")
    private String checkpointDetails;

    // --- Point 17: Special Achievements ---
    @Column(columnDefinition = "TEXT")
    private String specialAchievements;

    // --- Meta/Signatures ---
    private String submissionDate;
    private String submissionPlace;
}