/*
 * Copyright © 2025 Guzloo Technologies
 * All rights reserved.
 */
package com.suman.backend.service;

import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.Calendar;
import com.suman.backend.common.UUIDGeneratorService;
import com.suman.backend.entity.EmailOtp;
import com.suman.backend.repository.EmailOtpRepository;
import com.suman.backend.repository.UserRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

/** Service class for sending emails to users. Uses JavaMailSender to send emails using SMTP. */
@Slf4j
@Service
public class EmailService {

  private final JavaMailSender javaMailSender;
  private final String senderEmail;
  private final EmailOtpRepository emailOtpRepository;
  private final UUIDGeneratorService uuidGeneratorService;

  public EmailService(
          JavaMailSender javaMailSender, @Value("${spring.mail.username}") String senderEmail, UserRepository repository, EmailOtpRepository emailOtpRepository, UUIDGeneratorService uuidGeneratorService) {
    this.javaMailSender = javaMailSender;
    this.senderEmail = senderEmail;
      this.emailOtpRepository = emailOtpRepository;
      this.uuidGeneratorService = uuidGeneratorService;
  }

  @Value("${verification-code.expiration.account-activation}")
  private int activationCodeExpirationTimeInMinutes;

  @Value("${verification-code.expiration.reset-password}")
  private int resetPasswordCodeExpirationTimeInMinutes;

  /**
   * Sends an activation code email to the specified user
   *
   * @param email the email address of the user
   * @param firstName the first name of the user
   * @param code the verification code
   */
  public void sendActivationCode(String email, String firstName, String code) {
    String ACTIVATION_EMAIL_TEMPLATE = "templates/activate-account-code.html";
    String subject = "Verify Your Account";

    sendEmailWithVerificationCode(
        email,
        firstName,
        subject,
        code,
        ACTIVATION_EMAIL_TEMPLATE,
        activationCodeExpirationTimeInMinutes);
  }

    public void sendEmailChangeCode(String email, String firstName, String code) {
        String ACTIVATION_EMAIL_TEMPLATE = "templates/change-email-code.html";
        String subject = "Change Your Email";

        sendEmailWithVerificationCode(
                email,
                firstName,
                subject,
                code,
                ACTIVATION_EMAIL_TEMPLATE,
                activationCodeExpirationTimeInMinutes);
    }

    public void sendFailedLoginAlertEmail(
            String email,
            String firstName,
            String ipAddress,
            String device,
            String location,
            int failedAttempts,
            LocalDateTime lastAttemptTime
    ) {
        String FAILED_LOGIN_TEMPLATE = "templates/alert-multiple-failed-login.html";
        String subject = "⚠ Multiple Failed Login Attempts on Your Account";

        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(senderEmail, "Spring Boot 3 Team");
            helper.setTo(email);
            helper.setSubject(subject);

            // Load HTML template
            ClassPathResource resource = new ClassPathResource(FAILED_LOGIN_TEMPLATE);
            String content = new String(Files.readAllBytes(resource.getFile().toPath()));

            // Replace placeholders
            content = content.replace("{{firstName}}", firstName);
            content = content.replace("{{ipAddress}}", ipAddress);
            content = content.replace("{{device}}", device);
            content = content.replace("{{location}}", location);
            content = content.replace("{{failedAttempts}}", String.valueOf(failedAttempts));
            content = content.replace("{{lastAttemptTime}}", lastAttemptTime.toString());
            content = content.replace("{{currentYear}}", String.valueOf(Year.now().getValue()));

            // Set email content
            helper.setText(content, true);

            // Send email
            javaMailSender.send(message);

            log.info("Multiple failed login alert email sent to {}", email);

        } catch (MessagingException | IOException e) {
            log.error("Failed to send multiple failed login alert email to {}", email, e);
        }
    }


    public void sendNewLoginAlertEmail(
            String email,
            String firstName,
            String ipAddress,
            String device,
            String location,
            LocalDateTime loginTime
    ) {

        String LOGIN_ALERT_TEMPLATE = "templates/alert-new-login.html";
        String subject = "New Login Detected on Your Account";

        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(senderEmail, "Spring Boot 3 Team");
            helper.setTo(email);
            helper.setSubject(subject);

            ClassPathResource resource = new ClassPathResource(LOGIN_ALERT_TEMPLATE);
            String content = new String(Files.readAllBytes(resource.getFile().toPath()));

            content = content.replace("{{firstName}}", firstName);
            content = content.replace("{{ipAddress}}", ipAddress);
            content = content.replace("{{device}}", device);
            content = content.replace("{{location}}", location);
            content = content.replace("{{loginTime}}", loginTime.toString());
            content = content.replace("{{currentYear}}", String.valueOf(Year.now().getValue()));

            helper.setText(content, true);
            javaMailSender.send(message);

            log.info("New login alert email sent to {}", email);

        } catch (MessagingException | IOException e) {
            log.error("Failed to send new login alert email to {}", email, e);
        }
    }



    /**
   * Sends a password reset code email to the specified user
   *
   * @param email the email address of the user
   * @param firstName the first name of the user
   * @param code the verification code
   */
  public void sendResetPasswordCode(String email, String firstName, String code) {
    String RESET_PASSWORD_EMAIL_TEMPLATE = "templates/reset-password-code.html";
    String subject = "Reset Your Password";

    sendEmailWithVerificationCode(
        email,
        firstName,
        subject,
        code,
        RESET_PASSWORD_EMAIL_TEMPLATE,
        resetPasswordCodeExpirationTimeInMinutes);
  }

  /** Sends an email with a verification code using the specified template */
  private void sendEmailWithVerificationCode(
      String email,
      String firstName,
      String subject,
      String code,
      String template,
      int expirationMinutes) {

    String senderName = "Spring Boot 3 Team";
    String currentYear = String.valueOf(Calendar.getInstance().get(Calendar.YEAR));

    try {
      MimeMessage message = javaMailSender.createMimeMessage();
      MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
      helper.setFrom(senderEmail, senderName);
      helper.setTo(email);
      helper.setSubject(subject);

      // Load email template from file
      ClassPathResource resource = new ClassPathResource(template);
      String content = new String(Files.readAllBytes(resource.getFile().toPath()));

      // Replace placeholders in email template with dynamic content
      content = content.replace("{{firstName}}", firstName);
      content = content.replace("{{verificationCode}}", code);
      content = content.replace("{{currentYear}}", currentYear);
      content = content.replace("{{expirationTimeInMinutes}}", String.valueOf(expirationMinutes));

      helper.setText(content, true);
      javaMailSender.send(message);
      log.info("Verification code email sent to {}", email);
    } catch (MessagingException | IOException exception) {
      log.error("Failed to send email to {}", email, exception);
    }
  }

  @Value("${jwt.expiration.enable-account}")
  long enableAccountExpirationTimeInMs;

  @Value("${jwt.expiration.reset-password}")
  private long resetPasswordExpirationTimeInMs;

  /**
   * Sends an activation link email to the specified user email address, using the provided
   * activation link URL and
   *
   * <p>first name of the user.
   *
   * @param email the email address of the user
   * @param firstName the first name of the user
   * @param activationLink the activation link URL
   */
  public void sendActivationLink(String email, String firstName, String activationLink) {
    String ACTIVATION_EMAIL_TEMPLATE = "templates/activate-account.html";
    String subject = "Activate Your Account";

    sentEmailWithTemplate(
        email,
        firstName,
        subject,
        activationLink,
        ACTIVATION_EMAIL_TEMPLATE,
        enableAccountExpirationTimeInMs);
  }

  /**
   * Sends a password reset request email to the specified user email address, using the provided
   * reset password link
   *
   * <p>URL and first name of the user.
   *
   * @param email the email address of the user
   * @param firstName the first name of the user
   * @param resetPasswordLink the reset password link URL
   */
  public void sendResetPasswordRequestToUser(
      String email, String firstName, String resetPasswordLink) {
    String RESET_PASSWORD_EMAIL_TEMPLATE = "templates/reset-password.html";
    String subject = "Reset Your Password";

    sentEmailWithTemplate(
        email,
        firstName,
        subject,
        resetPasswordLink,
        RESET_PASSWORD_EMAIL_TEMPLATE,
        resetPasswordExpirationTimeInMs);
  }

  /**
   * Sends an email with a specified HTML template to the specified user email address, using the
   * provided email subject,
   *
   * <p>URL and template.
   *
   * @param email the email address of the user
   * @param firstName the first name of the user
   * @param subject the email subject
   * @param url the URL used in the email template
   * @param template the email HTML template
   */
  public void sentEmailWithTemplate(
      String email,
      String firstName,
      String subject,
      String url,
      String template,
      long expirationTimeInMs) {

    String senderName = "Spring Boot 3 Team";
    String currentYear = String.valueOf(Calendar.getInstance().get(Calendar.YEAR));
    int expirationTimeInMinutes = (int) (expirationTimeInMs / 60000);

    try {
      MimeMessage message = javaMailSender.createMimeMessage();
      MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

      helper.setFrom(senderEmail, senderName);
      helper.setTo(email);
      helper.setSubject(subject);

      // Load email template from file
      ClassPathResource resource = new ClassPathResource(template);
      String content = new String(Files.readAllBytes(resource.getFile().toPath()));

      // Replace placeholders in email template with dynamic content
      content = content.replace("{{firstName}}", firstName);
      content = content.replace("{{activationLink}}", url);
      content = content.replace("{{currentYear}}", currentYear);
      content =
          content.replace("{{expirationTimeInMinutes}}", String.valueOf(expirationTimeInMinutes));

      helper.setText(content, true);
      javaMailSender.send(message);

    } catch (MessagingException | IOException exception) {
      log.error("Failed to send email to {}", email, exception);
    }
  }

    public String sendOtpForEmailChange(String newEmail, String firstName) {

        // Delete expired OTPs or old OTP for this email
        emailOtpRepository.deleteByEmail(newEmail);  // cleanup previous OTP

        String otp = String.valueOf((int) (Math.random() * 900000) + 100000);

        String emailId=uuidGeneratorService.generateUUID(1);
        EmailOtp emailOtp = new EmailOtp();
        emailOtp.setId(emailId);
        emailOtp.setEmail(newEmail);
        emailOtp.setOtp(otp);
        emailOtp.setExpiryTime(LocalDateTime.now().plusMinutes(5));
        emailOtp.setVerified(false);

        emailOtpRepository.save(emailOtp);

        sendEmailChangeCode(newEmail, firstName, otp);

        return "OTP sent to new email";
    }


}
