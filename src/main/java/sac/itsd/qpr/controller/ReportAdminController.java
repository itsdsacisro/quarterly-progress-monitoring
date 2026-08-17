package sac.itsd.qpr.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import sac.itsd.qpr.config.OrganizationProperties;
import sac.itsd.qpr.entity.AnnualMulyankanReport;
import sac.itsd.qpr.entity.DavaReport;
import sac.itsd.qpr.entity.OrganizationDetails;
import sac.itsd.qpr.entity.QuarterlyReport;
import sac.itsd.qpr.entity.TolicReport;
import sac.itsd.qpr.repository.AnnualMulyankanReportRepository;
import sac.itsd.qpr.repository.DavaReportRepository;
import sac.itsd.qpr.repository.OrganizationDetailsRepository;
import sac.itsd.qpr.repository.QuarterlyProgressRepository;
import sac.itsd.qpr.repository.QuarterlyReportRepository;
import sac.itsd.qpr.repository.TolicReportRepository;
import sac.itsd.qpr.service.ReportsService;
import sac.itsd.qpr.service.UtilityService;

@Controller
@RequestMapping("/report/admin")
public class ReportAdminController {
    @Autowired
    private QuarterlyProgressRepository quarterlyProgressRepository;

    @Autowired
    private UtilityService utilityService;
    @Autowired
    private OrganizationDetailsRepository organizationDetailsRepository;

    @Autowired
    private QuarterlyReportRepository quarterlyReportRepository;

    @Autowired
    private AnnualMulyankanReportRepository annualMulyankanReportRepository;

    @Autowired
    private TolicReportRepository tolicReportRepository;

    @Autowired
    private DavaReportRepository davaReportRepository;

    @Autowired
    private ReportsService reportsService;

    @Autowired
    private OrganizationProperties organizationProperties;

    @GetMapping("/quaterly-report")
    public String quarterlyReport(@RequestParam(required = false) LocalDate quarterStartDate, Model model) {
        QuarterlyReport report = null;
        LocalDate endQuarterStartDate = null;
        LocalDate startQuarterStartDate = null;
        if (quarterStartDate != null) {
            startQuarterStartDate = quarterStartDate;
            endQuarterStartDate = startQuarterStartDate;
        } else {
            startQuarterStartDate = utilityService.getPreviousQuarterStartDate();
            endQuarterStartDate = utilityService.getPreviousQuarterStartDate();
        }
        OrganizationDetails organizationDetails = organizationDetailsRepository.findById(1L).get();
        report = reportsService.getQuarterlyReport(startQuarterStartDate,
                endQuarterStartDate, organizationDetails);

        model.addAttribute("report", report);
        System.out.println(report.getId());
        return "admin/quarterly-progress/reports/quaterly_report_form";
    }

    @PostMapping("/quaterly-report")
    public String saveQuarterlyReport(@ModelAttribute("report") QuarterlyReport report,
            RedirectAttributes redirectAttributes) {
        quarterlyReportRepository.save(report);
        redirectAttributes.addFlashAttribute("alertSuccess", "Quarterly Progress Report successfully saved.");
        return "redirect:/report/admin/quaterly-reports";
    }

    @GetMapping("/quaterly-reports")
    public String listQuarterlyReports(Model model) {
        List<LocalDate> quarterStartDates = quarterlyProgressRepository.findQuarterStartDate();
        model.addAttribute("quarterStartDates", quarterStartDates);
        model.addAttribute("reports", quarterlyReportRepository.findAll());
        return "admin/quarterly-progress/reports/quarterly_reports";
    }

    @GetMapping("/view-quaterly-report/{id}")
    public String viewQuarterlyReport(@PathVariable String id, Model model) {
        QuarterlyReport report = quarterlyReportRepository.findById(id).orElse(null);
        model.addAttribute("report", report);
        return "admin/quarterly-progress/reports/quaterly_report";
    }

    @GetMapping("/edit-quaterly-report/{id}")
    public String editQuarterlyReport(@PathVariable String id, Model model) {
        QuarterlyReport report = quarterlyReportRepository.findById(id).orElse(null);
        model.addAttribute("report", report);
        return "admin/quarterly-progress/reports/quaterly_report_form";
    }

    @GetMapping("/delete-quaterly-report/{id}")
    public String deleteQuarterlyReport(@PathVariable String id, RedirectAttributes redirectAttributes) {
        quarterlyReportRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("alertSuccess", "Quarterly Progress Report successfully deleted.");
        return "redirect:/report/admin/quaterly-reports";
    }

    @GetMapping("/tolic-report")
    public String tolicReport(@RequestParam(required = false) LocalDate quarterStartDate, Model model) {
        TolicReport report = null;
        LocalDate endQuarterStartDate = null;
        LocalDate startQuarterStartDate = null;
        if (quarterStartDate != null) {
            startQuarterStartDate = quarterStartDate;
            endQuarterStartDate = quarterStartDate.plusMonths(5);
        } else {
            startQuarterStartDate = utilityService.getPreviousQuarterStartDate();
            endQuarterStartDate = utilityService.getPreviousQuarterStartDate().plusMonths(5);
        }
        OrganizationDetails organizationDetails = organizationDetailsRepository.findById(1L).get();
        report = reportsService.getTolicReport(startQuarterStartDate,
                endQuarterStartDate, organizationDetails);
        model.addAttribute("report", report);
        return "admin/quarterly-progress/reports/tolic_report_form";
    }

    @PostMapping("/tolic-report")
    public String saveTolicReport(
            @ModelAttribute("report") TolicReport report,
            RedirectAttributes redirectAttributes) {
        tolicReportRepository.save(report);
        redirectAttributes.addFlashAttribute("alertSuccess", "TOLIC Six Month QPR Report successfully saved.");
        return "redirect:/report/admin/tolic-reports";
    }

    @GetMapping("/tolic-reports")
    public String listTolicReports(Model model) {
        List<Integer> months = List.of(4, 10);
        List<LocalDate> tolicQuarterStartDates = quarterlyProgressRepository.findQuarterStartDateByMonthsIn(months);
        model.addAttribute("tolicQuarterStartDates", tolicQuarterStartDates);
        model.addAttribute("reports", tolicReportRepository.findAll());
        return "admin/quarterly-progress/reports/tolic_reports";
    }

    @GetMapping("/tolic-report/{id}")
    public String viewTolicReport(@PathVariable String id, Model model) {
        TolicReport report = tolicReportRepository.findById(id).orElse(null);
        model.addAttribute("report", report);
        return "admin/quarterly-progress/reports/tolic_report";
    }

    @GetMapping("/edit-tolic-report/{id}")
    public String editTolicReport(@PathVariable String id, Model model) {
        TolicReport report = tolicReportRepository.findById(id).orElse(null);
        model.addAttribute("report", report);
        return "admin/quarterly-progress/reports/tolic_report_form";
    }

    @GetMapping("/delete-tolic-report/{id}")
    public String deleteTolicReport(@PathVariable String id, RedirectAttributes redirectAttributes) {
        tolicReportRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("alertSuccess", "TOLIC Six Month QPR Report successfully deleted.");
        return "redirect:/report/admin/tolic-reports";
    }

    @GetMapping("/annual-mulyankan-report")
    public String mulyankanReport(@RequestParam(required = false) LocalDate quarterStartDate, Model model) {
        LocalDate startQuarterStartDate = null;
        if (quarterStartDate != null) {
            startQuarterStartDate = quarterStartDate;
        } else {
            startQuarterStartDate = LocalDate.now().withMonth(4).withDayOfMonth(1).minusYears(1);
        }
        LocalDate endQuarterStartDate = startQuarterStartDate.plusYears(1).minusMonths(3);
        OrganizationDetails organizationDetails = organizationDetailsRepository.findById(1L).get();
        AnnualMulyankanReport report = reportsService.getAnnualMulyankanReport(startQuarterStartDate,
                endQuarterStartDate, organizationDetails);
        model.addAttribute("report", report);
        return "admin/quarterly-progress/reports/annual_mulyankan_report_form";
    }

    @PostMapping("/annual-mulyankan-report")
    public String saveMulyankanReport(
            @ModelAttribute("report") AnnualMulyankanReport report,
            RedirectAttributes redirectAttributes) {
        annualMulyankanReportRepository.save(report);
        redirectAttributes.addFlashAttribute("alertSuccess", "Evaluation Report successfully saved.");
        return "redirect:/report/admin/annual-mulyankan-reports";
    }

    @GetMapping("/annual-mulyankan-reports")
    public String listAnnualReports(Model model) {
        List<Integer> months = List.of(4);
        List<LocalDate> annualQuarterStartDates = quarterlyProgressRepository.findQuarterStartDateByMonthsIn(months);
        model.addAttribute("annualQuarterStartDates", annualQuarterStartDates);
        model.addAttribute("reports", annualMulyankanReportRepository.findAll());
        return "admin/quarterly-progress/reports/annual_mulyankan_reports";
    }

    @GetMapping("/annual-mulyankan-report/{id}")
    public String viewAnnualMulyankanReport(@PathVariable String id, Model model) {
        AnnualMulyankanReport report = annualMulyankanReportRepository.findById(id).orElse(null);
        model.addAttribute("report", report);
        return "admin/quarterly-progress/reports/annual_mulyankan_report";
    }

    @GetMapping("/edit-annual-mulyankan-report/{id}")
    public String editAnnualMulyankanReport(@PathVariable String id, Model model) {
        AnnualMulyankanReport report = annualMulyankanReportRepository.findById(id).orElse(null);
        model.addAttribute("report", report);
        return "admin/quarterly-progress/reports/annual_mulyankan_report_form";
    }

    @GetMapping("/delete-annual-mulyankan-report/{id}")
    public String deleteAnnualMulyankanReport(@PathVariable String id, RedirectAttributes redirectAttributes) {
        annualMulyankanReportRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("alertSuccess", "Evaluation Report successfully deleted.");
        return "redirect:/report/admin/annual-mulyankan-reports";
    }
    // ===================== DAVA REPORT =====================

    @GetMapping("/dava-report")
    public String showDavaReportForm(@RequestParam(required = false) LocalDate quarterStartDate, Model model) {
        LocalDate startQuarterStartDate;
        if (quarterStartDate != null) {
            startQuarterStartDate = quarterStartDate;
        } else {
            startQuarterStartDate = LocalDate.now().withMonth(4).withDayOfMonth(1).minusYears(1);
        }
        LocalDate endQuarterStartDate = startQuarterStartDate.plusYears(1).minusMonths(3);
        OrganizationDetails organizationDetails = organizationDetailsRepository.findById(1L).get();
        DavaReport report = reportsService.getDavaReport(startQuarterStartDate,
                endQuarterStartDate, organizationDetails);
        model.addAttribute("report", report);
        return "admin/quarterly-progress/reports/dava_report_form";
    }

    @PostMapping("/dava-report")
    public String saveDavaReport(@ModelAttribute DavaReport report, RedirectAttributes ra) {
        davaReportRepository.save(report);
        ra.addFlashAttribute("alertSuccess", "Dava Report saved successfully.");
        return "redirect:/report/admin/dava-reports";
    }

    @GetMapping("/dava-reports")
    public String listDavaReports(Model model) {
        List<Integer> months = List.of(4);
        List<LocalDate> davaQuarterStartDates = quarterlyProgressRepository.findQuarterStartDateByMonthsIn(months);
        model.addAttribute("davaQuarterStartDates", davaQuarterStartDates);
        model.addAttribute("reports", davaReportRepository.findAll());
        return "admin/quarterly-progress/reports/dava_reports";
    }

    @GetMapping("/dava-report/{id}")
    public String viewDavaReport(@PathVariable String id, Model model) {
        davaReportRepository.findById(id).ifPresent(r -> model.addAttribute("report", r));
        return "admin/quarterly-progress/reports/dava_report";
    }

    @GetMapping("/edit-dava-report/{id}")
    public String editDavaReport(@PathVariable String id, Model model) {
        davaReportRepository.findById(id).ifPresent(r -> model.addAttribute("report", r));
        return "admin/quarterly-progress/reports/dava_report_form";
    }

    @GetMapping("/delete-dava-report/{id}")
    public String deleteDavaReport(@PathVariable String id, RedirectAttributes redirectAttributes) {
        davaReportRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("alertSuccess", "Dava Report deleted successfully.");
        return "redirect:/report/admin/dava-reports";
    }
    @GetMapping("/organization-details")
    public String organizationDetailsForm(Model model) {
        OrganizationDetails orgDetails =  getOrCreateOrganizationDetails();
        System.out.println("orgDetails from database: "+orgDetails.toString());
        model.addAttribute("orgDetails", getOrCreateOrganizationDetails());
        return "admin/quarterly-progress/organization-details";
    }

    @PostMapping("/organization-details")
    public String organizationDetailsSubmit(OrganizationDetails orgDetails,
            RedirectAttributes redirectAttributes) {
        organizationDetailsRepository.save(orgDetails);
        redirectAttributes.addFlashAttribute("alertSuccess", "Organization Details successfully updated.");
        return "redirect:/report/admin/organization-details";
    }

    private OrganizationDetails getOrCreateOrganizationDetails() {
        return organizationDetailsRepository.findAll().stream().findFirst().orElseGet(() -> {
            OrganizationDetails newDetails = new OrganizationDetails();
            newDetails.setMinistryDepartmentNameHindi(organizationProperties.getMinistryHindi());
            newDetails.setMinistryDepartmentNameEnglish(organizationProperties.getMinistryEnglish());
            newDetails.setOfficeNameAndAddressHindi(organizationProperties.getOfficeHindi());
            newDetails.setOfficeNameAndAddressEnglish(organizationProperties.getOfficeEnglish());
            newDetails.setRajbhashaOfficerPhoneNumber(organizationProperties.getOfficerPhone());
            newDetails.setRajbhashaOfficerEmail(organizationProperties.getOfficerEmail());
            newDetails.setChairmanNameHindi(organizationProperties.getChairmanNameHindi());
            newDetails.setChairmanNameEnglish(organizationProperties.getChairmanNameEnglish());
            newDetails.setChairmanDesignationHindi(organizationProperties.getChairmanDesignationHindi());
            newDetails.setChairmanDesignationEnglish(organizationProperties.getChairmanDesignationEnglish());
            newDetails.setChairmanPhoneNumber(organizationProperties.getChairmanPhone());
            newDetails.setChairmanFaxNumber(organizationProperties.getChairmanFax());
            newDetails.setChairmanEmail(organizationProperties.getChairmanEmail());
            newDetails.setRegionHindi(organizationProperties.getRegionHindi());
            newDetails.setRegionEnglish(organizationProperties.getRegionEnglish());
            System.out.println("newDetails from property files: "+newDetails.toString());
            return organizationDetailsRepository.save(newDetails);
        });
    }


}
