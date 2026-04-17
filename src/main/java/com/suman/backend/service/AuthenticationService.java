/*
 * Copyright © 2025 Guzloo Technologies
 * All rights reserved.
 */
package com.suman.backend.service;
import static jakarta.servlet.http.HttpServletResponse.SC_UNAUTHORIZED;
import com.suman.backend.entity.LoginHistory;
import com.suman.backend.entity.User;
import com.suman.backend.entity.VerificationCode;
import com.suman.backend.exception.EmailAlreadyExistsException;
import com.suman.backend.exception.PasswordDontMatchException;
import com.suman.backend.mfa.MFAServices;
import com.suman.backend.repository.UserRepository;
import com.suman.backend.requests.*;
import com.suman.backend.service.loginhistory.LoginHistoryService;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Optional;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.MailSendException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

/**
 * The AuthenticationService class is responsible for user authentication and registration
 * processes.
 *
 * <p>It provides methods to authenticate users, register new users, send reset password requests,
 * update passwords, enable user accounts, and refresh authentication tokens.
 */
@Slf4j
@Service
@AllArgsConstructor
public class AuthenticationService {

  private final AuthenticationManager authenticationManager;
  private final UserService userService;
  private final EmailService emailService;
  private final JwtService jwtService;
  private final TokenService tokenService;
  private final VerificationCodeService verificationCodeService;
  private final MFAServices mfaServices;
  private final UserRepository userRepository;
  private  final LoginHistoryService loginHistory;


  /**
   * Authenticates the user and generates a JWT token.
   *
   * @param request the authentication request containing email and password
   * @return the authentication response containing the JWT token
   * @throws BadCredentialsException if the credentials are invalid
   */
  public AuthenticationResponse authenticate(AuthenticationRequest request, HttpServletRequest httprequest) {

      // If the authentication is successful, retrieves the user from the database and generates a JWT
      User user = userService.validateCredentials(request.email(), request.password(),httprequest);

      authenticationManager.authenticate(
              new UsernamePasswordAuthenticationToken(
                      request.email(),
                      request.password()
              )
      );

      String ipAddress = httprequest.getRemoteAddr();
      String device = httprequest.getHeader("User-Agent");
      String location = "Unknown";

      Optional<LoginHistory> lastLogin =
              loginHistory.getLastLogin(user.getId());

      boolean isSameLogin = lastLogin.isPresent()
              && lastLogin.get().getIpAddress().equals(ipAddress)
              && lastLogin.get().getDevice().equals(device);

      if (!isSameLogin) {

          loginHistory.saveLoginHistory(
                  user.getId(),
                  ipAddress,
                  device,
                  location
          );
      }

      if (!lastLogin.isPresent()) {
          emailService.sendNewLoginAlertEmail(
                  user.getEmail(),
                  user.getFirstName(),
                  ipAddress,
                  device,
                  location,
                  LocalDateTime.now()
          );
      }

    log.info(
        "User {} successfully authenticated with role {}", user.getFirstName(), user.getRole());


    if (user.isMfa()) {
      return new AuthenticationResponse("", "", true);
    }

    String accessToken = jwtService.generateAccessToken(user);
    String refreshToken = jwtService.generateRefreshToken(user.getEmail());

    tokenService.revokeAllUserTokens(user);
    tokenService.saveUserToken(user, accessToken);

    // Returns an authentication response containing the JWT token
    return new AuthenticationResponse(accessToken, refreshToken, false);
  }

  /**
   * Registers a new user with the provided registration details.
   *
   * <p>This method performs the following steps: 1. Validates the password and password
   * confirmation to ensure they match. 2. Checks if an account with the given email already exists.
   * 3. Creates a new user based on the information in the registration request. 4. Saves the new
   * user in the database. 5. Generates a JWT token for enabling the user account. 6. Creates an
   * activation link using the generated JWT token. 7. Sends the activation link to the user's email
   * address.
   *
   * @param registerRequest The registration details of the user. It contains information such as
   *     email, password, first name, etc.
   * @throws PasswordDontMatchException If the password and password confirmation do not match.
   * @throws EmailAlreadyExistsException If an account with the provided email already exists.
   * @throws MailSendException If there is an error while sending the activation link to the user.
   */
  public MFAImageResponse registerUser(RegisterRequest registerRequest) {
    // If the password and password confirm do not match, throws an exception
    if (!isPasswordAndPasswordConfirmMatches(registerRequest)) {
      log.error("Password and password confirm doesn't match");
      throw new PasswordDontMatchException();
    }

    // If an account with the given email already exists, throws an exception
    if (userService.emailExists(registerRequest.email())) {
      log.error("Email already exists");
      throw new EmailAlreadyExistsException();
    }

    try {
      // Create the user

        User user = registerRequest.toUser();
      user.setMfa(registerRequest.mfaenabled());
      if (user.isMfa()) {
        user.setScreat(mfaServices.generateNewSecret());
      }
      var savedUser = userService.saveUser(user);

      // Generate a verification code
      VerificationCode verificationCode =
          verificationCodeService.createVerificationCode(
              registerRequest.email(), VerificationCode.CodeType.ACCOUNT_ACTIVATION);
      MFAImageResponse response = new MFAImageResponse();
      response.setImageUri(mfaServices.generateQrCodeImageUri(user.getScreat()));
      response.setEnabled(user.isMfa());
      log.info("Sending image uri {}", mfaServices.generateQrCodeImageUri(user.getScreat()));
      // Send the verification code email
      log.info(
          "Sending activation code {} to user {}",
          verificationCode.getCode(),
          registerRequest.email());

      emailService.sendActivationCode(
          registerRequest.email(), registerRequest.firstName(), verificationCode.getCode());
      log.info("User successfully registered with request {}", registerRequest);

      return response;
    } catch (Exception e) {
      log.error("Cannot create user with request {}", registerRequest);
      log.error("Error: {}", e.getMessage());
      throw e;
    }
  }

  public void verifyUserAccount(String email, String code) {
    // Verify the code
    verificationCodeService.verifyCode(email, code, VerificationCode.CodeType.ACCOUNT_ACTIVATION);

    // Enable the user
    userService.enableUser(email);

    // Invalidate all activation codes for this email
    verificationCodeService.invalidateAllCodes(email, VerificationCode.CodeType.ACCOUNT_ACTIVATION);
  }

  public void sendResetPasswordCodeToUser(String email) {
    // Find user
    var user = userService.findUserByEmail(email);

    // Generate a verification code
    VerificationCode verificationCode =
        verificationCodeService.createVerificationCode(
            email, VerificationCode.CodeType.PASSWORD_RESET);

    try {
      log.info("Sending reset password code to user with email {}", email);
      emailService.sendResetPasswordCode(email, user.getFirstName(), verificationCode.getCode());
    } catch (Exception e) {
      log.warn("Error while sending reset password code to user with email {}", email);
      log.info(
          "If you didn't receive the email, note that the verification code is: {}",
          verificationCode.getCode());
      throw new MailSendException(
          "Error while sending reset password code to user with email: " + email);
    }

    log.info("Reset password code sent to user with email {}", email);
  }

  public void resetPassword(String email, String code, String newPassword, String confirmPassword) {
    // Verify the code
    verificationCodeService.verifyCode(email, code, VerificationCode.CodeType.PASSWORD_RESET);

    // Update the password
    userService.updatePassword(email, newPassword, confirmPassword);

    // Invalidate all password reset codes for this email
    verificationCodeService.invalidateAllCodes(email, VerificationCode.CodeType.PASSWORD_RESET);
  }

  public void sendResetPasswordRequestToUser(String email) {
    // If an account with the given email already exists, throws an exception
    var user = userService.findUserByEmail(email);

    var jwtToken = jwtService.generateTokenForResetPassword(user.getEmail());

    // create the link for the account activation & set the token as a param
    String resetPasswordLink = "http://localhost:5173/reset-password?token=" + jwtToken;

    // Send activation link.
    try {
      log.info("Sending reset password link to user with email {}", email);
      emailService.sendResetPasswordRequestToUser(email, user.getFirstName(), resetPasswordLink);
    } catch (Exception e) {
      log.warn("Error while sending reset password link to user with email {}", email);
      log.info(
          "If u didn't receive the email, due to the fact that we are in dev mode, we can pretend that the following link is sent : {}",
          resetPasswordLink);
      throw new MailSendException(
          "Error while sending reset password link to user with email :" + email);
    }
    log.info("Reset password link sent to user with email {}", email);
  }

  public void upDatePassword(String token, String password, String passwordConfirm) {
    // retrieve the email from the token
    String email = jwtService.extractUsername(token);
    // update the password
    userService.updatePassword(email, password, passwordConfirm);
  }

  public void enableUser(String token) {
    // retrieve the email from the token
    String email = jwtService.extractUsername(token);
    // enable the user
    userService.enableUser(email);
  }

  public boolean isPasswordAndPasswordConfirmMatches(RegisterRequest registerRequest) {
    // checks if the password and password confirm are the same
    return registerRequest.password().equals(registerRequest.confirmPassword());
  }

  /**
   * Refreshes the JWT token.
   *
   * @param request HTTP request.
   * @param response HTTP response.
   * @return The new JWT token.
   * @throws IOException If an error occurs while writing the response.
   */
  public AuthenticationResponse refreshToken(
      HttpServletRequest request, HttpServletResponse response) throws IOException {
    // initialize the result
    AuthenticationResponse result = null;

    // extract the token from the request header
    final String authHeader = request.getHeader("Authorization");

    // if the token is null or does not start with "Bearer ", return an error
    if (authHeader == null || !authHeader.startsWith("Bearer ")) {
      response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
      response.getWriter().write("Missing or invalid Authorization header.");
      log.error("Missing or invalid Authorization header.");
    } else { // else, try to refresh the token
      try {
        // extract the refresh token
        log.info("Refreshing token for request {}", request.getHeader("Authorization"));
        final String refreshToken = authHeader.substring(7);

        // extract the user email from the refresh token
        var username = jwtService.extractUsername(refreshToken);
        log.info("User email is {}", username);

        // if the user email is not null, find the user in the database
        if (username != null) {
          // find the user in the database
          var userDetails = userService.loadUserByUsername(username);
          log.info("User is {}", userDetails);

          // if the user is not null and the refresh token is valid, generate a new access token
          if (jwtService.isTokenValid(refreshToken, userDetails)) {
            var accessToken =
                jwtService.generateAccessToken(userDetails.user()); // generate a new access token
            log.info("Access token is {}", accessToken);
            tokenService.revokeAllUserTokens(userDetails.user()); // revoke all user tokens
            tokenService.saveUserToken(
                userDetails.user(), accessToken); // save the new access token

            // set the result
            result = new AuthenticationResponse(accessToken, refreshToken, false);
          }
        }
      } catch (ExpiredJwtException ex) { // if the refresh token is expired, return an error
        log.warn("refresh token expired: {}", ex.getMessage());
        response.sendError(SC_UNAUTHORIZED, "refresh token expired");
      } catch (MalformedJwtException e) { // if the refresh token is invalid, return an error
        log.warn("refresh token expired: {}", e.getMessage());
        response.sendError(SC_UNAUTHORIZED, "invalid refresh token.");
      }
    }
    return result;
  }

  public AuthenticationResponse veryfyCode(VerifyCodeRequest request) {
    User user = userService.findUserByEmail(request.getEmail());

    if (mfaServices.isOtpNotValid(user.getScreat(), request.getCode())) {
      throw new RuntimeException("Code is not valid.....!!");
    }
    var accessToken  = jwtService.generateAccessToken(user);
    var refreshToken = jwtService.generateRefreshToken(user.getEmail());
      tokenService.saveUserToken(user, accessToken); // save new token
    return new AuthenticationResponse(
            accessToken, // accessToken
        null, // refreshToken (agar use nahi kar rahe to null ya generate karo)
        user.isMfa() // mfaEnabled
        );
  }

    @Transactional
    public MFAImageResponse enableMFA(String email) {
        User user = userService.findUserByEmail(email);
        if (user == null) {
            throw new RuntimeException("User not found with email: " + email);
        }

        if (user.isMfa()) {
            throw new RuntimeException("MFA is already enabled for this user.");
        }

        String secret = mfaServices.generateNewSecret();
        String qrUri = mfaServices.generateQrCodeImageUri(secret);

        MFAImageResponse response = new MFAImageResponse();
        response.setImageUri(qrUri);
        response.setEnabled(true);
        user.setScreat(secret);
        user.setMfa(true);
        userRepository.save(user);

        log.info("MFA enabled for user {} with secret {}", email, secret);
        return response;
    }

    @Transactional
    public String disableMFA(String email) {

        User user = userService.findUserByEmail(email);
        if (user == null) {
            throw new RuntimeException("User not found with email: " + email);
        }
        if (!user.isMfa()) {
            throw new RuntimeException("MFA is already disabled for this user.");
        }
        // Disable MFA
        user.setMfa(false);
        user.setScreat(null);
        userRepository.save(user);

        log.info("MFA disabled for user {}", email);
        return "MFA disabled for user"+email;
    }



}
