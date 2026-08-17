package sac.itsd.qpr.controller;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
import sac.itsd.qpr.repository.CommentRepository;
import sac.itsd.qpr.repository.DivisionCoordinatorRepository;
import sac.itsd.qpr.repository.QuarterlyProgressRepository;

@Controller
@RequestMapping("/approver/quarterly-progress")
public class ApproverController {

    @Autowired
    private QuarterlyProgressRepository quarterlyProgressRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    CommentRepository commentRepository;
    @Autowired
    DivisionCoordinatorRepository divisionCoordinatorRepository;

    @Autowired
    UserProfileRepository userProfileRepository;
    @Autowired
    UserService userService;

    @GetMapping("/list")
    public String list(@AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam(required = false) String status, Model model) {
        List<QuarterlyProgress> progressList;

        if (status != null && !status.isEmpty()) {
            try {
                QPRStatus qprStatus = QPRStatus.valueOf(status.toUpperCase());
                progressList = quarterlyProgressRepository.findByApproverAndStatus(userDetails.getUser(), qprStatus);
                
               // progressList = quarterlyProgressRepository.findAllByEgdAndStatus(userDetails.getUser(), qprStatus);
                
               // progressList = quarterlyProgressRepository.findAllByApproverAndSubmitter(userDetails.getUser(), userDetails.getUser());
            } catch (IllegalArgumentException e) {
                // If status is invalid, show all
                progressList = new ArrayList<>();
            }
        } else {
            progressList = quarterlyProgressRepository.findByApprover(userDetails.getUser());
        }

        model.addAttribute("progressList", progressList);
        model.addAttribute("selectedStatus", status);
        return "approver/quarterly-progress/list";
    }

    // Show details for approval
    @GetMapping("/review/{id}")
    public String reviewForm(@AuthenticationPrincipal CustomUserDetails userDetails, @PathVariable Long id, Model model,
            RedirectAttributes redirectAttributes) {
        QuarterlyProgress quarterlyProgress = quarterlyProgressRepository.findByIdAndApprover(id,
                userDetails.getUser());
        if (quarterlyProgress == null) {
            redirectAttributes.addFlashAttribute("alertDanger",
                    "Quarterly Progress Report not found or you are not authorized to review it.");
            return "redirect:/approver/quarterly-progress/list";
        }
        model.addAttribute("quarterlyProgress", quarterlyProgress);
        return "approver/quarterly-progress/review";
    }

    // Approve the QuarterlyProgress
    @PostMapping("/approve/{id}")
    public String approve(@AuthenticationPrincipal CustomUserDetails userDetails, @PathVariable Long id,
            RedirectAttributes redirectAttributes) {
        QuarterlyProgress quarterlyProgress = quarterlyProgressRepository.findByIdAndApproverAndStatus(id,
                userDetails.getUser(), QPRStatus.PENDING_APPROVAL);
        if (quarterlyProgress == null) {
            redirectAttributes.addFlashAttribute("alertDanger",
                    "Quarterly Progress Report not found, not in SUBMITTED status, or you are not authorized to approve it.");
            return "redirect:/approver/quarterly-progress/list";
        }
        quarterlyProgress.setStatus(QPRStatus.APPROVED);
        quarterlyProgress.setApproveDateTime(LocalDateTime.now());
        quarterlyProgressRepository.save(quarterlyProgress);
        return "redirect:/approver/quarterly-progress/list";
    }

    // Refer back the QuarterlyProgress
    @PostMapping("/referback/{id}")
    public String referBack(@AuthenticationPrincipal CustomUserDetails userDetails, @PathVariable Long id,
            @RequestParam String remarks, RedirectAttributes redirectAttributes) {
        QuarterlyProgress quarterlyProgress = quarterlyProgressRepository.findByIdAndApproverAndStatus(id,
                userDetails.getUser(), QPRStatus.PENDING_APPROVAL);
        if (quarterlyProgress == null) {
            redirectAttributes.addFlashAttribute("alertDanger",
                    "Quarterly Progress Report not found, not in SUBMITTED status, or you are not authorized to refer it back.");
            return "redirect:/approver/quarterly-progress/list";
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
        return "redirect:/approver/quarterly-progress/list";
    }

    // Show change coordinator form
    @GetMapping("/change-coordinator")
    public String changeCoordinatorForm(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {

        DivisionCoordinator divisionCoordinator = divisionCoordinatorRepository
                .findByDivisionEgd(userDetails.getUser().getUserProfile().getEgd());
        if (divisionCoordinator == null) {
            divisionCoordinator = divisionCoordinatorRepository.findByHeadOfDivision(userDetails.getUser());
        }
        List<UserProfile> userProfiles = userProfileRepository
                .findByEgdAndEmployeeTypeAndInServiceTrue(userDetails.getUser().getUserProfile().getEgd(), "EMP");

        model.addAttribute("currentCoordinator", divisionCoordinator);
        model.addAttribute("userProfiles", userProfiles);
        return "approver/quarterly-progress/change-coordinatorForm";
    }

    // Process coordinator change
    @PostMapping("/change-coordinator")
    public String changeCoordinator(@AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam String newCoordinatorUsername,
            RedirectAttributes redirectAttributes) {

        DivisionCoordinator divisionCoordinator = divisionCoordinatorRepository
                .findByDivisionEgd(userDetails.getUser().getUserProfile().getEgd());
        if (divisionCoordinator == null) {
            divisionCoordinator = divisionCoordinatorRepository.findByHeadOfDivision(userDetails.getUser());
        }

        if (divisionCoordinator == null) {
            divisionCoordinator = new DivisionCoordinator();
            divisionCoordinator.setDivisionEgd(userDetails.getUser().getUserProfile().getEgd());
            divisionCoordinator.setHeadOfDivision(userDetails.getUser());
        }

        // Get the new coordinator user
        User newCoordinator = userRepository.findByUsername(newCoordinatorUsername).orElse(null);

        if (newCoordinator == null) {

            UserProfile userProfile = userProfileRepository.findByUsername(newCoordinatorUsername);
            if (userProfile == null) {
                redirectAttributes.addFlashAttribute("alertDanger", "User not found: " + newCoordinatorUsername);
                return "redirect:/approver/quarterly-progress/change-coordinator";
            }
            userService.addUserFromProfile(userProfile);
            newCoordinator = userRepository.findByUsername(newCoordinatorUsername).get();
        }

        // Store old coordinator info for message
        String oldCoordinatorName = divisionCoordinator.getUsername() != null
                ? divisionCoordinator.getUsername()
                : "None";

        // Use existing coordinator entity if present to avoid unsaved-value mapping
        // issues, else create new
        DivisionCoordinator newDivCoord = divisionCoordinatorRepository.findById(newCoordinator.getUsername())
                .orElse(new DivisionCoordinator());
        newDivCoord.setDivisionEgd(divisionCoordinator.getDivisionEgd() != null ? divisionCoordinator.getDivisionEgd()
                : userDetails.getUser().getUserProfile().getEgd());
        newDivCoord.setDivisionName(divisionCoordinator.getDivisionName());
        newDivCoord.setHeadOfDivision(
                divisionCoordinator.getHeadOfDivision() != null ? divisionCoordinator.getHeadOfDivision()
                        : userDetails.getUser());
        newDivCoord.setUser(newCoordinator);
        // Note: Do NOT set username explicitly for new entities so Spring Data JPA's
        // isNew() returns true

        if (divisionCoordinator.getUsername() != null
                && !divisionCoordinator.getUsername().equals(newCoordinator.getUsername())) {
            divisionCoordinatorRepository.delete(divisionCoordinator);
            divisionCoordinatorRepository.flush();
        }

        divisionCoordinatorRepository.save(newDivCoord);

        // Add success message
        redirectAttributes.addFlashAttribute("alertSuccess",
                "Division coordinator successfully changed from " + oldCoordinatorName + " to "
                        + newCoordinator.getUsername());

        return "redirect:/approver/quarterly-progress/change-coordinator";
    }

    @GetMapping("/download/proofOfExpenditure/{id}")
    public org.springframework.http.ResponseEntity<byte[]> downloadProofApprover(@AuthenticationPrincipal CustomUserDetails userDetails, @PathVariable Long id) {
        QuarterlyProgress qp = quarterlyProgressRepository.findById(id).orElse(null);
        if(qp != null && qp.getProofOfExpenditureFileContent() != null) {
            return org.springframework.http.ResponseEntity.ok()
                .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + qp.getProofOfExpenditureFileName() + "\"")
                .body(qp.getProofOfExpenditureFileContent());
        }
        return org.springframework.http.ResponseEntity.notFound().build();
    }
}
