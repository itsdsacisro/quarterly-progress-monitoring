package sac.itsd.qpr.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import sac.itsd.qpr.login.User;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class QuarterlyProgress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String egd;
    private String division;
    private Long quarterNo;
    private Long quarterYear;
    private String quarter;
    private LocalDate quarterStartDate;

    // DocumentIssuedUnderSection3_3
    @Min(0)
    private Long issuedEnglishDoc = 0L;
    @Min(0)
    private Long issuedHindiDoc = 0L;
    @Min(0)
    private Long issuedBilingualDoc = 0L;
    @Min(0)
    private Long issuedTotalDoc = 0L;
    private String justificationOnlyEnglishDoc = "";

    // LettersReceivedInHindi
    @Min(0)
    private Long hindiLetterReceived = 0L;
    @Min(0)
    private Long hindiLetterRepliedInHindi = 0L;
    @Min(0)
    private Long hindiLetterRepliedInEnglish = 0L;
    @Min(0)
    private Long hindiLetterReplyWasNotRequired = 0L;
    private Long justificationHindiLetterRepliedInEnglish = 0L;

    // LettersReceivedInEnglish
    @Min(0)
    private Long englishLetterReceivedFromRegionA = 0L;
    @Min(0)
    private Long englishLetterReceivedFromRegionB = 0L;
    @Min(0)
    private Long englishLetterRepliedInHindiForRegionA = 0L;
    @Min(0)
    private Long englishLetterRepliedInHindiForRegionB = 0L;
    @Min(0)
    private Long englishLetterRepliedInEnglishForRegionA = 0L;
    @Min(0)
    private Long englishLetterRepliedInEnglishForRegionB = 0L;
    @Min(0)
    private Long englishLetterReplyWasNotRequiredForRegionA = 0L;
    @Min(0)
    private Long englishLetterReplyWasNotRequiredForRegionB = 0L;

    // OriginalCorrespondence
    //// Central Correspondence
    @Min(0)
    private Long centralCorrespondenceInHindiForRegionA = 0L;
    @Min(0)
    private Long centralCorrespondenceInEnglishForRegionA = 0L;
    @Min(0)
    private Long centralCorrespondenceInBilingualForRegionA = 0L;
    @Min(0)
    private Long centralCorrespondenceTotalForRegionA = 0L;
    @Min(0)
    @Max(100)
    private Double centralCorrespondenceInHindiPerCentForRegionA = 100.0;
    @Min(0)
    @Max(100)
    private Double centralCorrespondenceTargetForRegionA = 90.0;

    @Min(0)
    private Long centralCorrespondenceInHindiForRegionB = 0L;
    @Min(0)
    private Long centralCorrespondenceInEnglishForRegionB = 0L;
    @Min(0)
    private Long centralCorrespondenceInBilingualForRegionB = 0L;
    @Min(0)
    private Long centralCorrespondenceTotalForRegionB = 0L;
    @Min(0)
    @Max(100)
    private Double centralCorrespondenceInHindiPerCentForRegionB = 100.0;
    @Min(0)
    @Max(100)
    private Double centralCorrespondenceTargetForRegionB = 90.0;

    @Min(0)
    private Long centralCorrespondenceInHindiForRegionC = 0L;
    @Min(0)
    private Long centralCorrespondenceInEnglishForRegionC = 0L;
    @Min(0)
    private Long centralCorrespondenceInBilingualForRegionC = 0L;
    @Min(0)
    private Long centralCorrespondenceTotalForRegionC = 0L;
    @Min(0)
    @Max(100)
    private Double centralCorrespondenceInHindiPerCentForRegionC = 100.0;
    @Min(0)
    @Max(100)
    private Double centralCorrespondenceTargetForRegionC = 55.0;

    //// State Correspondence
    @Min(0)
    private Long stateCorrespondenceInHindiForRegionA = 0L;
    @Min(0)
    private Long stateCorrespondenceInEnglishForRegionA = 0L;
    @Min(0)
    private Long stateCorrespondenceTotalForRegionA = 0L;
    private Double stateCorrespondenceInHindiPerCentForRegionA = 100.0;
    private Double stateCorrespondenceInHindiTargetForRegionA = 100.0;
    
    @Min(0)
    private Long stateCorrespondenceInHindiForRegionB = 0L;
    @Min(0)
    private Long stateCorrespondenceInEnglishForRegionB = 0L;
    @Min(0)
    private Long stateCorrespondenceTotalForRegionB = 0L;
    private Double stateCorrespondenceInHindiPerCentForRegionB = 100.0;
    private Double stateCorrespondenceInHindiTargetForRegionB = 100.0;

    // NotingsWritten
    @Min(0)
    private Long hindiNoting = 0L;
    @Min(0)
    private Long englishNoting = 0L;
    @Min(0)
    private Long totalNoting = 0L;

    private Double percentHindiNoting = 100.0;

    private Double percentHindiNotingTarget = 55.0;

    // ExpenditureOnAdvertisement
    @Min(0)
    private Long expenditureInHindiNewsPaperInRegionA = 0L;
    @Min(0)
    private Long expenditureInHindiNewsPaperInRegionB = 0L;
    @Min(0)
    private Long expenditureInHindiNewsPaperInRegionC = 0L;
    @Min(0)
    private Long expenditureInEnglishNewsPaperInRegionA = 0L;
    @Min(0)
    private Long expenditureInEnglishNewsPaperInRegionB = 0L;
    @Min(0)
    private Long expenditureInEnglishNewsPaperInRegionC = 0L;
    @Min(0)
    private Long expenditureInOtherNewsPaperInRegionA = 0L;
    @Min(0)
    private Long expenditureInOtherNewsPaperInRegionB = 0L;
    @Min(0)
    private Long expenditureInOtherNewsPaperInRegionC = 0L;
    @Min(0)
    private Long expenditureInNewsPaperTotal = 0L;
    private String proofOfExpenditureFileName;
    @jakarta.persistence.Lob
    @Column(columnDefinition="LONGBLOB")
    private byte[] proofOfExpenditureFileContent;

    // HighLevelAdminMeeting highLevelAdminMeeting;
    @Min(0)
    private Long highLevelAdminMeetingHeld = 0L;
    @Min(0)
    private Long highLevelAdminMeetingHeldInHindi = 0L;

    @Column(columnDefinition = "LONGTEXT")
    private String specificActivities;
    @ManyToOne
    @JoinColumn(name = "submitter_username", referencedColumnName = "username")
    private User submitter;
    @ManyToOne
    @JoinColumn(name = "approver_username", referencedColumnName = "username")
    private User approver;
    @ManyToOne
    @JoinColumn(name = "acceptor_username", referencedColumnName = "username")
    private User acceptor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private QPRStatus status = QPRStatus.SAVED;
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime submitDateTime;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime approveDateTime;
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime acceptDateTime;
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime referbackDateTime;
    private String referbackRemark;
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime correctedDateTime;

    @OneToMany(mappedBy = "quarterlyProgress", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("createdAt ASC")
    private List<Comment> comments = new ArrayList<>();

}
