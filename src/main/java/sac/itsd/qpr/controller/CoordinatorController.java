package sac.itsd.qpr.controller;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import sac.itsd.qpr.entity.DivisionCoordinator;
import sac.itsd.qpr.entity.QPRStatus;
import sac.itsd.qpr.entity.QuarterlyProgress;
import sac.itsd.qpr.login.CustomUserDetails;
import sac.itsd.qpr.login.User;
import sac.itsd.qpr.login.UserRepository;
import sac.itsd.qpr.login.UserService;
import sac.itsd.qpr.repository.DivisionCoordinatorRepository;
import sac.itsd.qpr.repository.QuarterlyProgressRepository;
import sac.itsd.qpr.service.UtilityService;

@Controller
@RequestMapping("/coordinator/quarterly-progress")
public class CoordinatorController {

    @Autowired
    private QuarterlyProgressRepository quarterlyProgressRepository;
    @Autowired
    UserRepository userRepository;
    @Autowired
    DivisionCoordinatorRepository divisionCoordinatorRepository;
    @Autowired
    UserService userService;

    @Autowired
    UtilityService utilityService;

    public String coordinatorDashboard(Authentication authentication, Model model) {

        return "coordinator/dashboard";
    }

    @GetMapping("/create")
    public String createForm(@AuthenticationPrincipal CustomUserDetails userDetails, Model model,
            RedirectAttributes redirectAttributes) {
        LocalDate quarterStartDate = utilityService.getPreviousQuarterStartDate();
        DivisionCoordinator coordinator = divisionCoordinatorRepository.findByUsername(userDetails.getUsername()).get();
        if (coordinator == null) {
            redirectAttributes.addFlashAttribute("alertDanger",
                    "You are not a coordinator for any division.");
            return "redirect:/";
        }
        System.out.println(quarterStartDate);
        System.out.println(coordinator.getDivisionEgd());
        boolean exists = quarterlyProgressRepository.existsByQuarterStartDateAndEgd(quarterStartDate,
                coordinator.getDivisionEgd());
        System.out.println(exists);
        if (exists) {
            redirectAttributes.addFlashAttribute("alertDanger",
                    "A report for this quarter and division already exists. You cannot create another report for the same quarter.");
            return "redirect:/coordinator/quarterly-progress/list";
        }
        List<User> approvers = userService.getApprovers(coordinator.getDivisionEgd());
        User head = coordinator.getHeadOfDivision();
        if (head == null) {
            head = userService.getHead(coordinator.getDivisionEgd());
        }
        if (head != null && !approvers.contains(head)) {
            approvers.add(0, head);
        }
        System.out.println("Approvers: " + approvers);
        System.out.println("\nHead: " + head);
        System.out.println("\nUser: " + userDetails.getUser());
        System.out.println("\nEgd: " + coordinator.getDivisionEgd());
        System.out.println("\nDivision: " + coordinator.getUser().getUserProfile().getDivision());
        model.addAttribute("user", userDetails.getUser());
        model.addAttribute("egd", coordinator.getDivisionEgd());
        model.addAttribute("division", coordinator.getUser().getUserProfile().getDivision());
        model.addAttribute("coordinatedDivisionHead", head);
        model.addAttribute("approvers", approvers);
        model.addAttribute("quarterlyProgress", new QuarterlyProgress());
        return "coordinator/quarterly-progress/create";
    }

    @PostMapping("/save")
    public String save(@AuthenticationPrincipal CustomUserDetails userDetails,
            @ModelAttribute QuarterlyProgress quarterlyProgress, Model model,
            @RequestParam(value = "proofOfExpenditureFile", required = false) MultipartFile proofFile,
            RedirectAttributes redirectAttributes) {

        User submitter = userDetails.getUser();
        LocalDate quarterStartDate = utilityService.getPreviousQuarterStartDate();
        DivisionCoordinator coordinator = divisionCoordinatorRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException(
                        "Division coordinator not found for username: " + userDetails.getUsername()));
        boolean exists = quarterlyProgressRepository.existsByQuarterStartDateAndEgd(quarterStartDate,
                coordinator.getDivisionEgd());
        if (quarterlyProgress.getId() == null && exists) {
            redirectAttributes.addFlashAttribute("alertDanger",
                    "A report for this quarter and division already exists. You cannot create another report for the same quarter.");
            return "redirect:/coordinator/quarterly-progress/list";
        }

        List<User> approvers = userService.getApprovers(coordinator.getDivisionEgd());
        User head = coordinator.getHeadOfDivision();
        if (head == null) {
            head = userService.getHead(coordinator.getDivisionEgd());
        }
        if (head != null && !approvers.contains(head)) {
            approvers.add(0, head);
        }
        System.out.println("Approvers: " + approvers);
        System.out.println("\nHead: " + head);
        System.out.println("\nUser: " + userDetails.getUser());
        System.out.println("\nEgd: " + coordinator.getDivisionEgd());
        System.out.println("\nDivision: " + coordinator.getUser().getUserProfile().getDivision());
        model.addAttribute("user", userDetails.getUser());
        model.addAttribute("egd", coordinator.getDivisionEgd());
        model.addAttribute("division", coordinator.getUser().getUserProfile().getDivision());
        model.addAttribute("coordinatedDivisionHead", head);
        model.addAttribute("approvers", approvers);
        model.addAttribute("quarterlyProgress", quarterlyProgress);

        boolean validationError = false;

        if (quarterlyProgress.getIssuedEnglishDoc() > 0
                && (quarterlyProgress.getJustificationOnlyEnglishDoc().isBlank() ||
                        quarterlyProgress.getJustificationOnlyEnglishDoc().isEmpty()
                        || quarterlyProgress.getJustificationOnlyEnglishDoc() == null)) {
            model.addAttribute("documentsError",
                    "Only English documents cannot be issued. If issued, provide justification in the Justification field.");
            validationError = true;
        }

        if (quarterlyProgress.getHindiLetterReceived() != (quarterlyProgress.getHindiLetterRepliedInHindi()
                + quarterlyProgress.getHindiLetterRepliedInEnglish()
                + quarterlyProgress.getHindiLetterReplyWasNotRequired())) {
            model.addAttribute("lettersReceivedInHindiError",
                    "The value for 'Hindi Letter Received' must be equal to the sum of 'Hindi Letter Replied in Hindi', 'Hindi Letter Replied in English', and 'Hindi Letter Reply Was Not Required'.");
            validationError = true;
        }

        if (quarterlyProgress.getEnglishLetterReceivedFromRegionA() < quarterlyProgress
                .getEnglishLetterRepliedInHindiForRegionA()) {
            model.addAttribute("englishLetterRepliedInHindiForRegionAError",
                    "The value for 'Letter replied in Hindi' for region A must be less or equal to 'Letter received from region A'.");
            validationError = true;
        }

        if (quarterlyProgress.getEnglishLetterReceivedFromRegionB() < quarterlyProgress
                .getEnglishLetterRepliedInHindiForRegionB()) {
            model.addAttribute("englishLetterRepliedInHindiForRegionBError",
                    "The value for 'Letter replied in Hindi' for region B must be less or equal to 'Letter received from region B'.");
            validationError = true;
        }

       

        Long expenditureTotal = quarterlyProgress.getExpenditureInNewsPaperTotal();
        if (expenditureTotal != null && expenditureTotal > 0) {

            boolean proofFileProvided = proofFile != null && !proofFile.isEmpty();

            if (proofFileProvided) {
                String contentType = proofFile.getContentType();
                boolean isPdf = "application/pdf".equalsIgnoreCase(contentType);
                if (isPdf) {
                    quarterlyProgress.setProofOfExpenditureFileName(proofFile.getOriginalFilename());
                    try {
                        quarterlyProgress.setProofOfExpenditureFileContent(proofFile.getBytes());
                    } catch (IOException e) {
                        redirectAttributes.addFlashAttribute("expenditureFileError",
                                "Error uploading proof file: " + e.getMessage());
                        validationError = true;
                    }
                } else {
                    validationError = true;
                    redirectAttributes.addFlashAttribute("expenditureFileError",
                            "Only PDF files are allowed for Proof of Expenditure. Please upload a valid PDF file.");
                }
            } else {
                validationError = true;
                redirectAttributes.addFlashAttribute("expenditureFileError",
                        "Please upload Proof of Expenditure for this quarter.");
            }
        }

 if (validationError) {
            return "coordinator/quarterly-progress/create";
        }


        Long id = quarterlyProgress.getId();
        if (id != null) {
            QuarterlyProgress existing = quarterlyProgressRepository.findById(id).orElseThrow(
                    () -> new RuntimeException("Quarterly progress not found with ID: " + id));
            quarterlyProgress.setSubmitDateTime(existing.getSubmitDateTime());
            quarterlyProgress.setQuarter(existing.getQuarter());
            quarterlyProgress.setQuarterYear(existing.getQuarterYear());
            quarterlyProgress.setQuarterStartDate(existing.getQuarterStartDate());
            quarterlyProgress.setQuarterNo(existing.getQuarterNo());
            quarterlyProgress.setEgd(existing.getEgd());
            quarterlyProgress.setDivision(existing.getDivision());
            quarterlyProgress.setComments(existing.getComments());
            quarterlyProgress.setProofOfExpenditureFileName(existing.getProofOfExpenditureFileName());
            quarterlyProgress.setProofOfExpenditureFileContent(existing.getProofOfExpenditureFileContent());
            if (existing.getStatus() == QPRStatus.REFERBACK) {
                quarterlyProgress.setCorrectedDateTime(LocalDateTime.now());
            }
        } else {
            quarterlyProgress.setSubmitDateTime(LocalDateTime.now());
            quarterlyProgress.setQuarter(utilityService.getPreviousQuarter());
            quarterlyProgress.setQuarterStartDate(utilityService.getPreviousQuarterStartDate());
            quarterlyProgress.setQuarterNo(utilityService.getPreviousQuarterNo());
            quarterlyProgress.setQuarterYear(utilityService.getPreviousQuarterYear());
            quarterlyProgress.setEgd(coordinator.getDivisionEgd());
            quarterlyProgress.setDivision(coordinator.getDivisionEgd());
        }

        quarterlyProgress.setSubmitter(submitter);
        quarterlyProgress.setStatus(QPRStatus.SAVED);

        quarterlyProgressRepository.save(quarterlyProgress);
        return "redirect:/coordinator/quarterly-progress/list";
    }

    // âœ… List all QuarterlyProgress entries (optionally filter by status)
    @GetMapping("/list")
    public String list(@AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam(required = false) String status, Model model) {

        DivisionCoordinator coordinator = divisionCoordinatorRepository.findByUsername(userDetails.getUsername()).get();
        List<QuarterlyProgress> quarterlyProgressList;

        if (status != null && !status.isBlank()) {
            // quarterlyProgressList =
            // quarterlyProgressRepository.findAllBySubmitterAndStatus(userDetails.getUser(),
            // QPRStatus.valueOf(status.toUpperCase()));
            quarterlyProgressList = quarterlyProgressRepository.findAllByEgdAndStatus(coordinator.getDivisionEgd(),
                    QPRStatus.valueOf(status.toUpperCase()));
        } else {
            quarterlyProgressList = quarterlyProgressRepository.findAllByEgd(coordinator.getDivisionEgd());
        }

        model.addAttribute("progressList", quarterlyProgressList);
        return "coordinator/quarterly-progress/list";
    }

    // Show edit form
    @Transactional(readOnly = true)
    @GetMapping("/edit/{id}")
    public String editForm(@AuthenticationPrincipal CustomUserDetails userDetails, @PathVariable Long id, Model model) {

        DivisionCoordinator coordinator = divisionCoordinatorRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException(
                        "Division coordinator not found for username: " + userDetails.getUsername()));
        QuarterlyProgress quarterlyProgress = quarterlyProgressRepository.findByIdAndEgdAndStatusIn(id,
                coordinator.getDivisionEgd(), List.of(QPRStatus.SAVED, QPRStatus.REFERBACK));
        if (quarterlyProgress == null) {
            model.addAttribute("alertDanger", "You do not have permission to update this Quarterly Progress.");
            return "redirect:/coordinator/quarterly-progress/list";
        }

        List<User> approvers = userService.getApprovers(coordinator.getDivisionEgd());
        User head = coordinator.getHeadOfDivision();
        if (head == null) {
            head = userService.getHead(coordinator.getDivisionEgd());
        }
        if (head != null && !approvers.contains(head)) {
            approvers.add(0, head);
        }
        model.addAttribute("user", userDetails.getUser());
        model.addAttribute("egd", coordinator.getDivisionEgd());
        model.addAttribute("division", coordinator.getUser().getUserProfile().getDivision());
        model.addAttribute("coordinatedDivisionHead", head);
        model.addAttribute("approvers", approvers);
        model.addAttribute("quarterlyProgress", quarterlyProgress);
        return "coordinator/quarterly-progress/create";
    }

    @GetMapping("/sendForApproval/{id}")
    public String sendForApproval(@AuthenticationPrincipal CustomUserDetails userDetails, @PathVariable Long id,
            Model model) {
        QuarterlyProgress quarterlyProgress = quarterlyProgressRepository.findByIdAndSubmitterAndStatus(id,
                userDetails.getUser(), QPRStatus.SAVED);
        if (quarterlyProgress == null) {
            model.addAttribute("alertDanger",
                    "You do not have permission to send this Quarterly Progress for approval.");
            return "redirect:/coordinator/quarterly-progress/list";
        }
        quarterlyProgress.setStatus(QPRStatus.PENDING_APPROVAL);
        quarterlyProgress.setSubmitDateTime(LocalDateTime.now());
        quarterlyProgressRepository.save(quarterlyProgress);
        model.addAttribute("alertSuccess", "Quarterly Progress sent for approval successfully.");
        return "redirect:/coordinator/quarterly-progress/list";
    }

    // âœ… View quarterly progress details
    @GetMapping("/view/{id}")
    public String view(@AuthenticationPrincipal CustomUserDetails userDetails, @PathVariable @NonNull Long id,
            Model model, RedirectAttributes redirectAttributes) {
        DivisionCoordinator coordinator = divisionCoordinatorRepository.findByUsername(userDetails.getUsername()).get();
        QuarterlyProgress quarterlyProgress = quarterlyProgressRepository.findByIdAndEgd(id,
                coordinator.getDivisionEgd());
        if (quarterlyProgress == null) {
            redirectAttributes.addFlashAttribute("alertDanger",
                    "You do not have permission to view this Quarterly Progress.");
            return "redirect:/coordinator/quarterly-progress/list";
        }
        model.addAttribute("quarterlyProgress", quarterlyProgress);
        return "coordinator/quarterly-progress/view";
    }

    @GetMapping("/download/proofOfExpenditure/{id}")
    public org.springframework.http.ResponseEntity<byte[]> downloadProof(
            @AuthenticationPrincipal CustomUserDetails userDetails, @PathVariable Long id) {
        QuarterlyProgress qp = quarterlyProgressRepository.findById(id).orElse(null);
        if (qp != null && qp.getProofOfExpenditureFileContent() != null) {
            return org.springframework.http.ResponseEntity.ok()
                    .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + qp.getProofOfExpenditureFileName() + "\"")
                    .body(qp.getProofOfExpenditureFileContent());
        }
        return org.springframework.http.ResponseEntity.notFound().build();
    }

}
