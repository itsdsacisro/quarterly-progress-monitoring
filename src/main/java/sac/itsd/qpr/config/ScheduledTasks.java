package sac.itsd.qpr.config;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import sac.itsd.qpr.entity.DivisionCoordinator;
import sac.itsd.qpr.entity.QPRStatus;
import sac.itsd.qpr.login.User;
import sac.itsd.qpr.login.UserService;
import sac.itsd.qpr.repository.DivisionCoordinatorRepository;
import sac.itsd.qpr.service.EmailService;
import sac.itsd.qpr.service.UtilityService;

@Component
public class ScheduledTasks {

	@Value("${app.service-url}")
	private String serviceUrl;
	/*
	 * @Autowired PersonList personList;
	 */

	@Autowired
	private EmailService emailService;
	@Autowired
	private UserService userService;
	@Autowired
	private TemplateEngine templateEngine;
	@Autowired
	private DivisionCoordinatorRepository divisionCoordinatorRepository;
	@Autowired
	private UtilityService utilityService;

	@Scheduled(cron = "0 0 0 1,5,7,9 1,4,7,10 *")
	public void scheduledTaskOnQuarterDates() {

		System.out.println("Scheduled task for 1st, 5th, 7th, 9th of every quarter - " + System.currentTimeMillis());
		LocalDate quarterStartDate = utilityService.getPreviousQuarterStartDate();
		List<DivisionCoordinator> coordinators = divisionCoordinatorRepository
				.findCoordinatorsWithNoReportForQuarter(quarterStartDate);
		for (DivisionCoordinator coordinator : coordinators) {
			User coordinatorUser = coordinator.getUser();
			User coordinatorHead = coordinator.getHeadOfDivision();

			// Send mail to coordinator
			String to = coordinatorUser.getUserProfile().getEmail();
			String subject = "QPR Reminder Email";

			Context context = new Context();
			context.setVariable("fullName", coordinatorUser.getUserProfile().getFullName());
			context.setVariable("lastDate", LocalDate.now().withDayOfMonth(9).toString());
			context.setVariable("status", "Not Submitted");
			context.setVariable("action", "Submit");
			context.setVariable("link", serviceUrl);
			String body = templateEngine.process("email-template", context);
			emailService.sendAsyncHtmlEmail(to, subject, body);

			// Send mail to head of division
			to = coordinatorHead.getUserProfile().getEmail();
			subject = "QPR Reminder Email";

			context = new Context();
			context.setVariable("fullName", coordinatorHead.getUserProfile().getFullName());
			context.setVariable("lastDate", LocalDate.now().withDayOfMonth(9).toString());
			context.setVariable("status", "Pending for Approval");
			context.setVariable("action", "Approve");
			context.setVariable("link", serviceUrl);
			body = templateEngine.process("email-template", context);
			emailService.sendAsyncHtmlEmail(to, subject, body);
		}

		List<DivisionCoordinator> DivisionCoordinatorPendingApproval = divisionCoordinatorRepository
				.findCoordinatorsWithStatusForQuarter(QPRStatus.PENDING_APPROVAL, quarterStartDate);
		for (DivisionCoordinator coordinator : DivisionCoordinatorPendingApproval) {
			User coordinatorHead = coordinator.getHeadOfDivision();

			// Send mail to head of division
			String to = coordinatorHead.getUserProfile().getEmail();
			String subject = "QPR Reminder Email";

			Context context = new Context();
			context.setVariable("fullName", coordinatorHead.getUserProfile().getFullName());
			context.setVariable("lastDate", LocalDate.now().withDayOfMonth(10).toString());
			context.setVariable("status", "Pending for Approval");
			context.setVariable("action", "Approve");
			context.setVariable("link", serviceUrl);
			String body = templateEngine.process("email-template", context);
			emailService.sendAsyncHtmlEmail(to, subject, body);
		}

	}

	//@Scheduled(cron = "0 0/5 * * * *")
	void testEmail() {
		String to = "ratan.iiita@gmail.com";
		String subject = "QPR Reminder Email";

		Context context = new Context();
		context.setVariable("fullName", "Ratan Lal Lavavanshi");
		context.setVariable("lastDate", LocalDate.now().withDayOfMonth(9).toString());
		context.setVariable("status", "Not Submitted");
		context.setVariable("action", "Submit");
		context.setVariable("link", serviceUrl);
		String body = templateEngine.process("email-template", context);
		emailService.sendAsyncHtmlEmail(to, subject, body);
		System.out.println("Email sent to " + to);
	}

	@Scheduled(cron = "0 0 0 * * *")
	void updateUserProfileFromCowaaTask() {
		userService.updateUserProfileFromCowaa();
	}
}
