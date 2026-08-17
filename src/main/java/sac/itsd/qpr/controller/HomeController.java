package sac.itsd.qpr.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import sac.itsd.qpr.entity.QPRStatus;
import sac.itsd.qpr.login.CustomUserDetails;
import sac.itsd.qpr.login.User;
import sac.itsd.qpr.login.UserRepository;
import sac.itsd.qpr.repository.DivisionCoordinatorRepository;
import sac.itsd.qpr.repository.QuarterlyProgressRepository;
import sac.itsd.qpr.service.UtilityService;

@Controller
public class HomeController {

    @Autowired
    private QuarterlyProgressRepository quarterlyProgressRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DivisionCoordinatorRepository divisionCoordinatorRepository;

    @Autowired
    private UtilityService utilityService;

    @GetMapping("/")
    public String home(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {

        User user = userDetails.getUser();
        LocalDate quarterStartDate = utilityService.getPreviousQuarterStartDate();

        Long quarterNumber = utilityService.getPreviousQuarterNo();
        Long year = utilityService.getPreviousQuarterYear();

//Coordinator statistics
        model.addAttribute("coordinatorTotalReports", quarterlyProgressRepository.countBySubmitter(user));
        model.addAttribute("coordinatorSavedReports", quarterlyProgressRepository.countByStatusAndSubmitter(QPRStatus.SAVED, user));
        model.addAttribute("coordinatorPendingReports", quarterlyProgressRepository.countByStatusAndSubmitter(QPRStatus.PENDING_APPROVAL, user));
        model.addAttribute("coordinatorApprovedReports", quarterlyProgressRepository.countByStatusAndSubmitter(QPRStatus.APPROVED, user));
        model.addAttribute("coordinatorReferbackReports", quarterlyProgressRepository.countByStatusAndSubmitter(QPRStatus.REFERBACK, user));
        model.addAttribute("coordinatorAcceptedReports", quarterlyProgressRepository.countByStatusAndSubmitter(QPRStatus.ACCEPTED, user));

//Approver statistics
        model.addAttribute("approverTotalReports", quarterlyProgressRepository.countByApprover(user));
        model.addAttribute("approverSavedReports", quarterlyProgressRepository.countByStatusAndApprover(QPRStatus.SAVED, user));
        model.addAttribute("approverPendingReports", quarterlyProgressRepository.countByStatusAndApprover(QPRStatus.PENDING_APPROVAL, user));
        model.addAttribute("approverApprovedReports", quarterlyProgressRepository.countByStatusAndApprover(QPRStatus.APPROVED, user));
        model.addAttribute("approverReferbackReports", quarterlyProgressRepository.countByStatusAndApprover(QPRStatus.REFERBACK, user));
        model.addAttribute("approverAcceptedReports", quarterlyProgressRepository.countByStatusAndApprover(QPRStatus.ACCEPTED, user));

// Administrator statistics
        // previous quarter statistics
        // Calculate pending submission and pending approval for previous quarter
        long totalCoordinators = divisionCoordinatorRepository.count();
        long submittedCount = quarterlyProgressRepository.countByQuarterStartDate(quarterStartDate);

        long prevQpendingSubmission = totalCoordinators - submittedCount;
        if (prevQpendingSubmission < 0) {
            prevQpendingSubmission = 0;
        }

        model.addAttribute("prevQuarter", "Q" + quarterNumber + " " + year);
        model.addAttribute("prevQuarterPendingSubmission", prevQpendingSubmission);
        model.addAttribute("prevQuarterSavedReports", quarterlyProgressRepository.countByStatusAndQuarterStartDate(QPRStatus.SAVED, quarterStartDate));
        model.addAttribute("prevQuarterPendingReports", quarterlyProgressRepository.countByStatusAndQuarterStartDate(QPRStatus.PENDING_APPROVAL, quarterStartDate));
        model.addAttribute("prevQuarterReferbackReports", quarterlyProgressRepository.countByStatusAndQuarterStartDate(QPRStatus.REFERBACK, quarterStartDate));
        model.addAttribute("prevQuarterApprovedReports", quarterlyProgressRepository.countByStatusAndQuarterStartDate(QPRStatus.APPROVED, quarterStartDate));
        model.addAttribute("prevQuarterAcceptedReports", quarterlyProgressRepository.countByStatusAndQuarterStartDate(QPRStatus.ACCEPTED, quarterStartDate));
        model.addAttribute("prevQuarterTotalReports", quarterlyProgressRepository.countByQuarterStartDate(quarterStartDate));

        //All reports statistics
        model.addAttribute("totalReports", quarterlyProgressRepository.countAllReports());
        model.addAttribute("savedReports", quarterlyProgressRepository.countByStatus(QPRStatus.SAVED));
        model.addAttribute("pendingReports", quarterlyProgressRepository.countByStatus(QPRStatus.PENDING_APPROVAL));
        model.addAttribute("approvedReports", quarterlyProgressRepository.countByStatus(QPRStatus.APPROVED));
        model.addAttribute("referbackReports", quarterlyProgressRepository.countByStatus(QPRStatus.REFERBACK));
        model.addAttribute("acceptedReports", quarterlyProgressRepository.countByStatus(QPRStatus.ACCEPTED));

        // Reports per Quarter for bar chart
        List<Object[]> quarterStats = quarterlyProgressRepository.countReportsPerQuarter();
        model.addAttribute("quarterLabels", quarterStats.stream().map(q -> q[0]).collect(Collectors.toList()));
        model.addAttribute("quarterData", quarterStats.stream().map(q -> ((Long) q[1]).intValue()).collect(Collectors.toList()));

        // ── User statistics for SUPERADMIN ───────────────────────────────────────
        model.addAttribute("totalUsers", userRepository.count());
        model.addAttribute("enabledUsers", userRepository.countByEnabledTrue());
        model.addAttribute("disabledUsers", userRepository.countByEnabledFalse());
        model.addAttribute("adminUsers", userRepository.countByAuthorityName("ADMIN"));
        model.addAttribute("superadminUsers", userRepository.countByAuthorityName("SUPERADMIN"));
        model.addAttribute("approverUsers", userRepository.countByAuthorityName("APPROVER"));
        model.addAttribute("coordinatorUsers", userRepository.countByAuthorityName("COORDINATOR"));
        model.addAttribute("activeProfileUsers", userRepository.countActiveProfileUsers());

        return "dashboard";
    }
}
