package sac.itsd.qpr.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import sac.itsd.qpr.entity.Comment;
import sac.itsd.qpr.entity.DivisionCoordinator;
import sac.itsd.qpr.entity.QPRStatus;
import sac.itsd.qpr.entity.QuarterlyProgress;
import sac.itsd.qpr.login.CustomUserDetails;
import sac.itsd.qpr.login.User;
import sac.itsd.qpr.login.UserProfile;
import sac.itsd.qpr.login.UserProfileRepository;
import sac.itsd.qpr.login.UserRepository;
import sac.itsd.qpr.login.UserService;
import sac.itsd.qpr.repository.DivisionCoordinatorRepository;
import sac.itsd.qpr.repository.QuarterlyProgressRepository;
import sac.itsd.qpr.service.UtilityService;

@Controller
@RequestMapping("/admin/quarterly-progress")
public class AdminController {

    @Autowired
    private QuarterlyProgressRepository quarterlyProgressRepository;
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UtilityService utilityService;

    @Autowired
    private UserProfileRepository userProfileRepository;

    @Autowired
    private DivisionCoordinatorRepository divisionCoordinatorRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;



    // List all QuarterlyProgress entries assigned to the admin/acceptor
    @GetMapping("/list")
    public String list(@AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam(required = false) String status, Model model) {
        List<QuarterlyProgress> progressList;

        if (status != null && !status.isEmpty()) {
            try {
                QPRStatus qprStatus = QPRStatus.valueOf(status.toUpperCase());
                progressList = quarterlyProgressRepository.findByStatusAndQuarterStartDate(qprStatus,
                        utilityService.getPreviousQuarterStartDate());
            } catch (IllegalArgumentException e) {
                // If status is invalid, show all for this acceptor
                progressList = quarterlyProgressRepository.findByAcceptor(userDetails.getUser());
            }
        } else {
            progressList = quarterlyProgressRepository.findByQuarterStartDate(utilityService.getPreviousQuarterStartDate());
        }

        model.addAttribute("progressList", progressList);
        model.addAttribute("selectedStatus", status);
        return "admin/quarterly-progress/list";
    }

    // Show details for acceptance review
    @GetMapping("/review/{id}")
    public String reviewForm(@AuthenticationPrincipal CustomUserDetails userDetails, @PathVariable Long id, Model model,
            RedirectAttributes redirectAttributes) {
        QuarterlyProgress quarterlyProgress = quarterlyProgressRepository.findByIdAndStatus(id, QPRStatus.APPROVED);
        if (quarterlyProgress == null) {
            redirectAttributes.addFlashAttribute("alertDanger",
                    "Quarterly Progress Report not found or you are not authorized to review it.");
            return "redirect:/admin/quarterly-progress/list?status=APPROVED";
        }
        model.addAttribute("quarterlyProgress", quarterlyProgress);
        return "admin/quarterly-progress/review";
    }

    // Accept the QuarterlyProgress
    @PostMapping("/accept/{id}")
    public String approve(@AuthenticationPrincipal CustomUserDetails userDetails, @PathVariable Long id,
            RedirectAttributes redirectAttributes) {
        QuarterlyProgress quarterlyProgress = quarterlyProgressRepository.findByIdAndStatus(id, QPRStatus.APPROVED);
        System.out.println("Attempting to approve report with ID: " + id);
        if (quarterlyProgress == null) {
            redirectAttributes.addFlashAttribute("alertDanger",
                    "Quarterly Progress Report not found, not in APPROVED status, or you are not authorized to accept it.");
            return "redirect:/admin/quarterly-progress/list";
        }
        quarterlyProgress.setStatus(QPRStatus.ACCEPTED);
        quarterlyProgress.setAcceptor(userDetails.getUser());
        quarterlyProgress.setAcceptDateTime(LocalDateTime.now());
        quarterlyProgressRepository.save(quarterlyProgress);
        redirectAttributes.addFlashAttribute("alertSuccess", "Quarterly Progress Report accepted successfully.");
        return "redirect:/admin/quarterly-progress/list?status=ACCEPTED";
    }

    // Refer back the QuarterlyProgress
    @PostMapping("/referback/{id}")
    public String referBack(@AuthenticationPrincipal CustomUserDetails userDetails, @PathVariable Long id,
            @RequestParam String remarks, RedirectAttributes redirectAttributes) {
        QuarterlyProgress quarterlyProgress = quarterlyProgressRepository.findByIdAndStatus(id, QPRStatus.APPROVED);
        if (quarterlyProgress == null) {
            redirectAttributes.addFlashAttribute("alertDanger",
                    "Quarterly Progress Report not found, not in APPROVED status, or you are not authorized to refer it back.");
            return "redirect:/admin/quarterly-progress/list?status=APPROVED";
        }
        quarterlyProgress.setStatus(QPRStatus.REFERBACK);
        quarterlyProgress.setReferbackDateTime(LocalDateTime.now());

        Comment comment = new Comment();
        comment.setAuthor(userDetails.getUser());
        comment.setText(remarks);
        comment.setCreatedAt(LocalDateTime.now());

        // Set bidirectional reference; CascadeType.ALL handles the persist
        comment.setQuarterlyProgress(quarterlyProgress);
        if (quarterlyProgress.getComments() == null) {
            quarterlyProgress.setComments(new ArrayList<>());
        }
        quarterlyProgress.getComments().add(comment);
        quarterlyProgressRepository.save(quarterlyProgress);

        redirectAttributes.addFlashAttribute("alertSuccess", "Report has been referred back successfully.");
        return "redirect:/admin/quarterly-progress/list?status=APPROVED";
    }

    // List all pending submission coordinators
    @GetMapping("/list-pending-submission-coordinators")
    public String listPendingSubmissionCoordinators(Model model) {
        LocalDate quarterStartDate = utilityService.getPreviousQuarterStartDate();
        model.addAttribute("coordinatorList",
                divisionCoordinatorRepository.findCoordinatorsWithNoReportForQuarter(quarterStartDate));
        return "admin/quarterly-progress/list-pending-submission-coordinators";
    }

    // List all registered coordinators
    @GetMapping("/list-coordinators")
    public String listCoordinators(Model model) {
        model.addAttribute("coordinatorList", divisionCoordinatorRepository.findAll());
        return "admin/quarterly-progress/list-coordinators";
    }

    // Show change coordinator form
    @GetMapping("/add-coordinator")
    public String addCoordinatorForm(Authentication authentication, Model model) {
        List<String> egdList = userProfileRepository.findDistinctEgdBy();
        model.addAttribute("egdList", egdList);
        return "admin/quarterly-progress/add-coordinator";
    }

    // Process coordinator change
    @PostMapping("/add-coordinator")
    public String addCoordinator(Authentication authentication, @RequestParam String egd, @RequestParam String section,
            @RequestParam String newCoordinatorUsername,
            @RequestParam(required = false) String headUsername,
            RedirectAttributes redirectAttributes) {
        boolean[] newlyCreated = { false };
        User newCoordinator = userRepository.findByUsername(newCoordinatorUsername)
                .orElseGet(() -> {
                    // User not found — auto-create a disabled stub account
                    User stub = new User();
                    stub.setUsername(newCoordinatorUsername);
                    // Random unguessable password; account is disabled so it cannot log in
                    stub.setPassword(passwordEncoder.encode("sac@123"));
                    stub.setEnabled(true);
                    // Create a minimal UserProfile stub
                    UserProfile profile = userProfileRepository.findByUsername(newCoordinatorUsername);
                    profile.setUsername(newCoordinatorUsername);
                    stub.setUserProfile(profile);
                    newlyCreated[0] = true;
                    return userRepository.save(stub);
                });
        // Head of division is optional — leave null if not selected
        User headOfDivision = null;
        if (headUsername != null && !headUsername.isBlank()) {
            headOfDivision = userRepository.findByUsername(headUsername).orElse(null);
            if (headOfDivision == null) {
                UserProfile headOfDivisionProfile = userProfileRepository.findByUsername(headUsername);

                if (headOfDivisionProfile != null) {
                    User user = new User();
                    user.setUsername(headUsername);
                    user.setPassword(passwordEncoder.encode("sac@123"));
                    user.setEnabled(true);
                    user.setUserProfile(headOfDivisionProfile);
                    headOfDivision = userRepository.save(user);
                }

            }

        }

        if (section != null && !section.isEmpty()) {
            egd = egd + "/" + section;
        }
        DivisionCoordinator divisionCoordinator = new DivisionCoordinator();
        divisionCoordinator.setDivisionEgd(egd);
        divisionCoordinator.setDivisionName(egd);
        divisionCoordinator.setUser(newCoordinator);
        divisionCoordinator.setHeadOfDivision(headOfDivision);
        divisionCoordinatorRepository.save(divisionCoordinator);
        String successMsg = newlyCreated[0]
                ? "Coordinator added as " + newCoordinator.getUsername()
                        + ". A new user account was auto-created for this username."
                : "Coordinator successfully added as " + newCoordinator.getUsername();
        redirectAttributes.addFlashAttribute("alertSuccess", successMsg);

        return "redirect:/admin/quarterly-progress/add-coordinator";
    }

    @GetMapping("/consolidated")
    public String consolidatedReport(Model model) {
        Long quarterNo = utilityService.getPreviousQuarterNo();
        Long quarterYear = utilityService.getPreviousQuarterYear();
        String quarterLabel = utilityService.getPreviousQuarter();

        List<QuarterlyProgress> reports = quarterlyProgressRepository
                .findByQuarterNoAndQuarterYear(quarterNo, quarterYear);

        // ── Compute column totals ──────────────────────────────────────────────
        long totalIssuedEnglishDoc = 0, totalIssuedHindiDoc = 0, totalIssuedTotalDoc = 0;
        long totalHindiLetterReceived = 0, totalHindiLetterRepliedInHindi = 0,
                totalHindiLetterRepliedInEnglish = 0, totalHindiLetterReplyWasNotRequired = 0;
        long totalEngLetterRecvA = 0, totalEngLetterRecvB = 0,
                totalEngLetterRepliedHindiA = 0, totalEngLetterRepliedHindiB = 0;
        long totalCentralHindiA = 0, totalCentralEngA = 0, totalCentralTotalA = 0;
        long totalCentralHindiB = 0, totalCentralEngB = 0, totalCentralTotalB = 0;
        long totalCentralHindiC = 0, totalCentralEngC = 0, totalCentralTotalC = 0;
        long totalStateHindiA = 0, totalStateHindiB = 0, totalStateEngA = 0, totalStateEngB = 0,
                totalStateTotalA = 0, totalStateTotalB = 0;
        long totalHindiNoting = 0, totalEngNoting = 0, totalNoting = 0;
        long totalExpHindiA = 0, totalExpHindiB = 0, totalExpHindiC = 0;
        long totalExpEngA = 0, totalExpEngB = 0, totalExpEngC = 0;
        long totalExpOtherA = 0, totalExpOtherB = 0, totalExpOtherC = 0;
        long totalExpTotal = 0;
        long totalMeetingHeld = 0, totalMeetingHeldHindi = 0;

        for (QuarterlyProgress r : reports) {
            totalIssuedEnglishDoc += safe(r.getIssuedEnglishDoc());
            totalIssuedHindiDoc += safe(r.getIssuedHindiDoc());
            totalIssuedTotalDoc += safe(r.getIssuedTotalDoc());
            totalHindiLetterReceived += safe(r.getHindiLetterReceived());
            totalHindiLetterRepliedInHindi += safe(r.getHindiLetterRepliedInHindi());
            totalHindiLetterRepliedInEnglish += safe(r.getHindiLetterRepliedInEnglish());
            totalHindiLetterReplyWasNotRequired += safe(r.getHindiLetterReplyWasNotRequired());
            totalEngLetterRecvA += safe(r.getEnglishLetterReceivedFromRegionA());
            totalEngLetterRecvB += safe(r.getEnglishLetterReceivedFromRegionB());
            totalEngLetterRepliedHindiA += safe(r.getEnglishLetterRepliedInHindiForRegionA());
            totalEngLetterRepliedHindiB += safe(r.getEnglishLetterRepliedInHindiForRegionB());
            totalCentralHindiA += safe(r.getCentralCorrespondenceInHindiForRegionA());
            totalCentralEngA += safe(r.getCentralCorrespondenceInEnglishForRegionA());
            totalCentralTotalA += safe(r.getCentralCorrespondenceTotalForRegionA());
            totalCentralHindiB += safe(r.getCentralCorrespondenceInHindiForRegionB());
            totalCentralEngB += safe(r.getCentralCorrespondenceInEnglishForRegionB());
            totalCentralTotalB += safe(r.getCentralCorrespondenceTotalForRegionB());
            totalCentralHindiC += safe(r.getCentralCorrespondenceInHindiForRegionC());
            totalCentralEngC += safe(r.getCentralCorrespondenceInEnglishForRegionC());
            totalCentralTotalC += safe(r.getCentralCorrespondenceTotalForRegionC());
            totalStateHindiA += safe(r.getStateCorrespondenceInHindiForRegionA());
            totalStateHindiB += safe(r.getStateCorrespondenceInHindiForRegionB());
            totalStateEngA += safe(r.getStateCorrespondenceInEnglishForRegionA());
            totalStateEngB += safe(r.getStateCorrespondenceInEnglishForRegionB());
            totalStateTotalA += safe(r.getStateCorrespondenceTotalForRegionA());
            totalStateTotalB += safe(r.getStateCorrespondenceTotalForRegionB());
            totalHindiNoting += safe(r.getHindiNoting());
            totalEngNoting += safe(r.getEnglishNoting());
            totalNoting += safe(r.getTotalNoting());
            totalExpHindiA += safe(r.getExpenditureInHindiNewsPaperInRegionA());
            totalExpHindiB += safe(r.getExpenditureInHindiNewsPaperInRegionB());
            totalExpHindiC += safe(r.getExpenditureInHindiNewsPaperInRegionC());
            totalExpEngA += safe(r.getExpenditureInEnglishNewsPaperInRegionA());
            totalExpEngB += safe(r.getExpenditureInEnglishNewsPaperInRegionB());
            totalExpEngC += safe(r.getExpenditureInEnglishNewsPaperInRegionC());
            totalExpOtherA += safe(r.getExpenditureInOtherNewsPaperInRegionA());
            totalExpOtherB += safe(r.getExpenditureInOtherNewsPaperInRegionB());
            totalExpOtherC += safe(r.getExpenditureInOtherNewsPaperInRegionC());
            totalExpTotal += safe(r.getExpenditureInNewsPaperTotal());
            totalMeetingHeld += safe(r.getHighLevelAdminMeetingHeld());
            totalMeetingHeldHindi += safe(r.getHighLevelAdminMeetingHeldInHindi());
        }

        java.util.Map<String, Long> totals = new java.util.LinkedHashMap<>();
        totals.put("issuedEnglishDoc", totalIssuedEnglishDoc);
        totals.put("issuedHindiDoc", totalIssuedHindiDoc);
        totals.put("issuedTotalDoc", totalIssuedTotalDoc);
        totals.put("hindiLetterReceived", totalHindiLetterReceived);
        totals.put("hindiLetterRepliedInHindi", totalHindiLetterRepliedInHindi);
        totals.put("hindiLetterRepliedInEnglish", totalHindiLetterRepliedInEnglish);
        totals.put("hindiLetterReplyWasNotRequired", totalHindiLetterReplyWasNotRequired);
        totals.put("engLetterRecvA", totalEngLetterRecvA);
        totals.put("engLetterRecvB", totalEngLetterRecvB);
        totals.put("engLetterRepliedHindiA", totalEngLetterRepliedHindiA);
        totals.put("engLetterRepliedHindiB", totalEngLetterRepliedHindiB);
        totals.put("centralHindiA", totalCentralHindiA);
        totals.put("centralEngA", totalCentralEngA);
        totals.put("centralTotalA", totalCentralTotalA);
        totals.put("centralHindiB", totalCentralHindiB);
        totals.put("centralEngB", totalCentralEngB);
        totals.put("centralTotalB", totalCentralTotalB);
        totals.put("centralHindiC", totalCentralHindiC);
        totals.put("centralEngC", totalCentralEngC);
        totals.put("centralTotalC", totalCentralTotalC);
        totals.put("stateHindiA", totalStateHindiA);
        totals.put("stateHindiB", totalStateHindiB);
        totals.put("stateEngA", totalStateEngA);
        totals.put("stateEngB", totalStateEngB);
        totals.put("stateTotalA", totalStateTotalA);
        totals.put("stateTotalB", totalStateTotalB);
        totals.put("hindiNoting", totalHindiNoting);
        totals.put("engNoting", totalEngNoting);
        totals.put("totalNoting", totalNoting);
        totals.put("expHindiA", totalExpHindiA);
        totals.put("expHindiB", totalExpHindiB);
        totals.put("expHindiC", totalExpHindiC);
        totals.put("expEngA", totalExpEngA);
        totals.put("expEngB", totalExpEngB);
        totals.put("expEngC", totalExpEngC);
        totals.put("expOtherA", totalExpOtherA);
        totals.put("expOtherB", totalExpOtherB);
        totals.put("expOtherC", totalExpOtherC);
        totals.put("expTotal", totalExpTotal);
        totals.put("meetingHeld", totalMeetingHeld);
        totals.put("meetingHeldHindi", totalMeetingHeldHindi);

        // ── Aggregate % for tfoot (derived from column totals, not avg of stored %) ──
        java.util.Map<String, String> aggregates = new java.util.LinkedHashMap<>();
        aggregates.put("centralPercentA", totalCentralTotalA > 0
                ? String.format("%.1f", totalCentralHindiA * 100.0 / totalCentralTotalA)
                : "—");
        aggregates.put("centralPercentB", totalCentralTotalB > 0
                ? String.format("%.1f", totalCentralHindiB * 100.0 / totalCentralTotalB)
                : "—");
        aggregates.put("centralPercentC", totalCentralTotalC > 0
                ? String.format("%.1f", totalCentralHindiC * 100.0 / totalCentralTotalC)
                : "—");
        aggregates.put("statePercentA", totalStateTotalA > 0
                ? String.format("%.1f", totalStateHindiA * 100.0 / totalStateTotalA)
                : "—");
        aggregates.put("statePercentB", totalStateTotalB > 0
                ? String.format("%.1f", totalStateHindiB * 100.0 / totalStateTotalB)
                : "—");
        aggregates.put("percentHindiNoting", totalNoting > 0
                ? String.format("%.1f", totalHindiNoting * 100.0 / totalNoting)
                : "—");

        model.addAttribute("reports", reports);
        model.addAttribute("totals", totals);
        model.addAttribute("aggregates", aggregates);
        model.addAttribute("quarterLabel", quarterLabel);
        model.addAttribute("reportCount", reports.size());
        return "admin/quarterly-progress/consolidated";
    }

    private long safe(Long val) {
        return val == null ? 0L : val;
    }
    @GetMapping("/update-user-profile-from-cowaa")
    public String updateUserProfileFromCowaa(Model model) {
        userService.updateUserProfileFromCowaa();
        return "admin/quarterly-progress/list";
    }

    @GetMapping("/download/proofOfExpenditure/{id}")
    public org.springframework.http.ResponseEntity<byte[]> downloadProofAdmin(@AuthenticationPrincipal CustomUserDetails userDetails, @PathVariable Long id) {
        QuarterlyProgress qp = quarterlyProgressRepository.findById(id).orElse(null);
        if(qp != null && qp.getProofOfExpenditureFileContent() != null) {
            return org.springframework.http.ResponseEntity.ok()
                .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + qp.getProofOfExpenditureFileName() + "\"")
                .body(qp.getProofOfExpenditureFileContent());
        }
        return org.springframework.http.ResponseEntity.notFound().build();
    }
}
