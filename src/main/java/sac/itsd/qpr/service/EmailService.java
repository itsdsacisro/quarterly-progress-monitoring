package sac.itsd.qpr.service;

import java.io.File;
import java.io.UnsupportedEncodingException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    @Value("${app.email-enabled}")
    private boolean emailEnabled;
    
    @Value("${spring.mail.from.email}")
    private String fromEmail;

    @Value("${spring.mail.from.name}")
    private String fromName;

    @Autowired
    private JavaMailSender mailSender;

    public void sendSimpleEmail(String to, String subject, String body) {

        if (!emailEnabled) {
            System.out.println("Email is disabled");
            return;
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromName + " <" + fromEmail + ">");
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);

        mailSender.send(message);
    }

    public void sendHtmlEmail(String to, String subject, String htmlBody)
            throws MessagingException {

        if (!emailEnabled) {
            System.out.println("Email is disabled");
            return;
        }

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);

        try {
            helper.setFrom(fromEmail, fromName);
        } catch (UnsupportedEncodingException e) {
            helper.setFrom(fromEmail);
        }

        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(htmlBody, true);

        mailSender.send(message);
    }

    public void sendEmailWithAttachment(
            String to, String subject, String body, String filePath)
            throws MessagingException {

        if (!emailEnabled) {
            System.out.println("Email is disabled");
            return;
        }

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);

        try {
            helper.setFrom(fromEmail, fromName);
        } catch (UnsupportedEncodingException e) {
            helper.setFrom(fromEmail);
        }

        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(body);

        FileSystemResource file = new FileSystemResource(new File(filePath));
        String rawFilename = file.getFilename();
        helper.addAttachment(rawFilename != null ? rawFilename : "attachment", file);

        mailSender.send(message);
    }

    @Async
    public void sendAsyncEmail(String to, String subject, String body) {
        if (!emailEnabled) {
            System.out.println("Email is disabled");
            return;
        }
        sendSimpleEmail(to, subject, body);
    }
    @Async
    public void sendAsyncHtmlEmail(String to, String subject, String body) {
        if (!emailEnabled) {
            System.out.println("Email is disabled");
            return;
        }
        try {
            sendHtmlEmail(to, subject, body);
        } catch (MessagingException e) {
            System.getLogger(EmailService.class.getName()).log(System.Logger.Level.ERROR, (String) null, e);
        }
    }

}

