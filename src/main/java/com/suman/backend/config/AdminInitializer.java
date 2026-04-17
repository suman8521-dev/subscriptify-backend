package com.suman.backend.config;

import com.suman.backend.entity.Role;
import com.suman.backend.entity.User;
import com.suman.backend.entity.VerificationCode;
import com.suman.backend.mfa.MFAServices;
import com.suman.backend.repository.UserRepository;
import com.suman.backend.service.EmailService;
import com.suman.backend.service.UserService;
import com.suman.backend.service.VerificationCodeService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AdminInitializer implements ApplicationRunner {

  private final UserRepository userRepository;
  private final UserService userService; // saveUser method
  private final MFAServices mfaServices;
  private final VerificationCodeService verificationCodeService;
  private final EmailService emailService;
  private final PasswordEncoder encoder;

  @Value("${admin.username}")
  private String adminUsername;

  @Value("${admin.password}")
  private String adminPassword;

  private User buildAdminUser() {
    return User.builder()
        .firstName("SUMIT")
        .lastName("JHA")
        .email(adminUsername)
        .password(encoder.encode(adminPassword))
        .confirmPassword(encoder.encode(adminPassword))
        .enabled(true)
        .accountNonLocked(true)
        .role(Role.ROLE_ADMIN) // set admin role upfront
        .mfa(true) // default false, can enable if needed
        .build();
  }

  @Override
  public void run(ApplicationArguments args) throws Exception {
    if (userRepository.existsByEmail(adminUsername)) {
      log.info("Admin user already exists. username: {}", adminUsername);
      return;
    }

    try {
      // 1️⃣ Build the admin object
      User admin = buildAdminUser();

      // 2️⃣ Save the admin using the existing saveUser logic

      // 3️⃣ Optional: enable MFA for admin (if needed)
      if (admin.isMfa()) {
        admin.setScreat(mfaServices.generateNewSecret());
        User savedAdmin = userRepository.save(admin);
        // Generate QR code for admin MFA
        String qrCodeUri = mfaServices.generateQrCodeImageUri(savedAdmin.getScreat());
        log.info("Admin MFA QR code URI: {}", qrCodeUri);

        // Generate activation code and optionally send email
        VerificationCode verificationCode =
            verificationCodeService.createVerificationCode(
                adminUsername, VerificationCode.CodeType.ACCOUNT_ACTIVATION);

        emailService.sendActivationCode(
            adminUsername, savedAdmin.getFirstName(), verificationCode.getCode());
      }

      log.info("Admin user created successfully. username: {}", adminUsername);

    } catch (Exception e) {
      log.error("Failed to create admin user", e);
    }
  }
}
