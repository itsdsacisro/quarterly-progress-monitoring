package sac.itsd.qpr.entity;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;

@Data
@Entity
public class QuarterlyReport {

    @Id
    private String id;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate quarterEndDate;

    @Column(columnDefinition = "TEXT")
    private String officeNameAndAddressHindi;

    @Column(columnDefinition = "TEXT")
    private String officeNameAndAddressEnglish;

    private String rajbhashaOfficerPhoneNumber;
    private String rajbhashaOfficerEmail;

    private String region;

    // Section 1: Files sent to Minister
    private Long filesSentToMinister = 0L;
    private Long filesSentToMinisterHindi = 0L;

    // Section 2: Meetings/Files at Secretary level
    private Long highLevelAdminMeetingHeld = 0L;
    private Long highLevelAdminMeetingHeldInHindi = 0L;
    private Long secretaryPapersIssued = 0L;
    private Long secretaryPapersIssuedHindi = 0L;

    // Section 3: Documents issued under Section 3(3)
    private Long issuedTotalDoc;
    private Long issuedBilingualDoc;
    private Long issuedEnglishOnlyDoc;
    private Long issuedHindiOnlyDoc;

    // Section 4: Letters received in Hindi (Rule 5)
    private Long hindiLetterReceived;
    private Long hindiLetterRepliedInHindi;
    private Long hindiLetterRepliedInEnglish;
    private Long hindiLetterReplyWasNotRequired;

    // Section 5: Status of letters received in English (Region A & B)
    private Long englishLetterReceivedFromRegionA;
    private Long englishLetterReceivedFromRegionB;
    private Long englishLetterRepliedInHindiForRegionA;
    private Long englishLetterRepliedInHindiForRegionB;
    private Long englishLetterRepliedInEnglishForRegionA;
    private Long englishLetterRepliedInEnglishForRegionB;
    private Long englishLetterReplyWasNotRequiredForRegionA;
    private Long englishLetterReplyWasNotRequiredForRegionB;

    // Section 6: Correspondence Details
    private Long correspondenceInHindiForRegionA;
    private Long correspondenceInHindiForRegionB;
    private Long correspondenceInHindiForRegionC;
    private Long correspondenceInEnglishForRegionA;
    private Long correspondenceInEnglishForRegionB;
    private Long correspondenceInEnglishForRegionC;
    private Long correspondenceTotalForRegionA;
    private Long correspondenceTotalForRegionB;
    private Long correspondenceTotalForRegionC;
    private Double correspondenceInHindiPerCentForRegionA;
    private Double correspondenceInHindiPerCentForRegionB;
    private Double correspondenceInHindiPerCentForRegionC;

    // Section 7: Noting Statistics
    private Long hindiNoting;
    private Long englishNoting;
    private Long totalNoting;
    private Long eOfficeNoting;
    private Double percentHindiNoting;

    // Section 8: Hindi Workshops
    private Long workshopsHeld;
    private Long officersTrained;
    private Long employeesTrained;

    // Section 9: OLIC Meeting
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate olicMeetingDate;
    private Long olicSubCommittees;
    private Long olicSubMeetings;
    private Long olicAgendaHindi;

    // Section 10: HAC Meeting
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate hacMeetingDate;

    // Section 11: Notable Works
    @Column(length = 2000)
    private String innovativeWorks;
    @Column(length = 2000)
    private String specialEvents;
    @Column(length = 2000)
    private String otherEvents;

    // Section 12: Committee Chairman Details
    private String chairmanNameHindi;
    private String chairmanNameEnglish;

    private String chairmanDesignationHindi;
    private String chairmanDesignationEnglish;

    private String chairmanPhoneNumber;
    private String chairmanFaxNumber;
    private String chairmanEmail;
}
