/*
 * Copyright © 2025  Technologies
 * All rights reserved.
 */
package com.suman.backend.service;

import com.suman.backend.common.PlanType;
import com.suman.backend.common.UUIDGeneratorService;
import com.suman.backend.entity.*;
import com.suman.backend.exception.AccountLockedException;
import com.suman.backend.exception.EmailAlreadyExistsException;
import com.suman.backend.exception.PasswordDontMatchException;
import com.suman.backend.exception.UserNotFoundException;
import com.suman.backend.repository.EmailOtpRepository;
import com.suman.backend.repository.SubscriptionRepository;
import com.suman.backend.repository.TokenRepository;
import com.suman.backend.repository.UserRepository;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;

import com.suman.backend.requests.UpdateEmail;
import com.suman.backend.requests.UpdateUserProfile;
import com.suman.backend.utills.ImageUtils;
import com.suman.backend.utills.LoginUtils;
import com.suman.backend.utills.profileimageprocess.PhotoDimension;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import javax.imageio.ImageIO;
import static com.suman.backend.common.ApplicationConstants.LOCK_TIME_DURATION;

/**
 * The UserService class handles business logic related to user accounts, such as saving and
 * retrieving users, updating passwords, and validating user credentials.
 */
@Slf4j
@Service
@AllArgsConstructor
public class UserService implements UserDetailsService {

  public static final int MAX_FAILED_ATTEMPTS = 5;
  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final TokenRepository tokenRepository;
  private  final UUIDGeneratorService uuidGeneratorService;
  private  final ImageUtils imageUtils;
  private final SubscriptionRepository subscriptionRepository;
  private final EmailService emailService;
  /**
   * Loads a user from the database by their email address.
   *
   * @param username the username identifying the user whose data is required.
   * @return a UserDetailsImpl object containing the user's data.
   * @throws UsernameNotFoundException if no user with the specified email address is found.
   */
  @Override
  public UserDetailsImpl loadUserByUsername(String username) throws UsernameNotFoundException {
    log.info("loading user by username: {}", username);
    User user =
        userRepository
            .findByEmail(username) // find the user by email
            .orElseThrow(
                () ->
                    new UsernameNotFoundException(
                        "user not found")); // if the user is not found, throw an exception
    return new UserDetailsImpl(user);
  }

    public List<User> getAllUsers(String search, boolean enable) {
        Specification<User> spec = UserSpecification.build(search, enable);
        return userRepository.findAll(spec);
    }


  /**
   * Determines whether a user account with the specified email address already exists.
   *
   * @param email the email address to check for
   * @return true if a user account with the specified email address exists, false otherwise
   */
  public boolean emailExists(String email) {
    return userRepository.existsByEmail(email);
  }

  /**
   * Finds a user account by the specified email address.
   *
   * @param email the email address to search for
   * @return the User object corresponding to the specified email address
   * @throws UserNotFoundException if no user account with the specified email address exists
   */
  public User findUserByEmail(String email) {
    return userRepository
        .findByEmail(email)
        .orElseThrow(() -> new UserNotFoundException("no user with email: " + email + " found"));
  }

  public User updateUserProfile(UpdateUserProfile userProfile){

      User user=findById(userProfile.getUserId());
      if (user==null){
          throw new UserNotFoundException("user not exist ");
      }
      if (userProfile.getFirstName()!=null){
          user.setFirstName(userProfile.getFirstName());
      }
      if (userProfile.getLastName()!=null){
          user.setLastName(userProfile.getLastName());
      }
      userRepository.save(user);
      return user;
  }

  /**
   * Saves a new user account to the database, after checking that no other account with the same
   * email address exists.
   *
   * @param user the User object to save
   * @throws EmailAlreadyExistsException if a user account with the same email address already
   *     exists
   */
  public User saveUser(User user) {

      String email = user.getEmail();

      if (emailExists(email)) {
          throw new EmailAlreadyExistsException();
      }

      user.setPassword(passwordEncoder.encode(user.getPassword()));
      user.setId(uuidGeneratorService.generateUUID(1));
      user.setRole(Role.ROLE_USER);

      try {
          // Generate initials
          String initials =
                  (user.getFirstName() != null ? user.getFirstName().substring(0, 1) : "") +
                          (user.getLastName() != null ? user.getLastName().substring(0, 1) : "");

          BufferedImage avatar =
                  imageUtils.generateImages(initials.toUpperCase(), PhotoDimension.SMALL, true);

          // Convert image to byte[]
          ByteArrayOutputStream baos = new ByteArrayOutputStream();
          ImageIO.write(avatar, "png", baos);
          byte[] avatarBytes = baos.toByteArray();

          // Save image to filesystem
          Path avatarDir = Paths.get("avatars");
          Files.createDirectories(avatarDir);

          String fileName = user.getId() + ".png";
          Path avatarPath = avatarDir.resolve(fileName);
          Files.write(avatarPath, avatarBytes);

          //Store path in DB
          user.setProfileImagePath(avatarPath.toString());



      } catch (Exception e) {
          throw new RuntimeException("Failed to generate default avatar", e);
      }

      User savedUser= userRepository.save(user);

      Subscription subscription = new Subscription();
      subscription.setId(uuidGeneratorService.generateUUID(1));
      subscription.setPlanType(PlanType.FREE);
      subscription.setStartDate(LocalDate.now());
      subscription.setEndDate(LocalDate.now().plusMonths(1));
      subscription.setActive(true);
      subscription.setUser(savedUser);
      subscriptionRepository.save(subscription);
      return savedUser;
  }


    /**
   * Updates the password for the user account with the specified email address, after validating
   * that the new password and the confirmation password match.
   *
   * @param email the email address of the user account to update
   * @param password the new password to set
   * @param confirmPassword the confirmation password to match against the new password
   * @throws UserNotFoundException if no user account with the specified email address exists
   * @throws PasswordDontMatchException if the new password and the confirmation password do not
   *     match
   */
  public void updatePassword(String email, String password, String confirmPassword) {

    if (emailExists(email)) { // check if the email exists
      User user = findUserByEmail(email); // get the user

      if (password.equals(
          confirmPassword)) { // check if the password and the confirmPassword matches.
        user.setPassword(passwordEncoder.encode(confirmPassword)); // encode the new password
        userRepository.save(user); // save the user
      } else { // if the password doesn't match, throw an exception
        throw new PasswordDontMatchException();
      }
    } else { // if the email doesn't exist, throw an exception
      throw new UserNotFoundException("no user with email: " + email + " found");
    }
  }

  /**
   * Validates the specified email address and password, and returns the corresponding User object
   * if the credentials are valid.
   *
   * @param email the email address to validate
   * @param password the password to validate
   * @return the User object corresponding to the specified email address and password
   * @throws BadCredentialsException if the specified email address and password are invalid
   * @throws AccountLockedException if the user account is locked due to multiple failed login
   *     attempts
   */
  public User validateCredentials(String email, String password,HttpServletRequest httpServletRequest) {
    User user =
        userRepository
            .findByEmail(email)
            .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));

      //Check if account is locked & unlock if 10 min passed
      if (!unlockWhenTimeExpired(user)) {
          throw new AccountLockedException();
      }

    if (!passwordEncoder.matches(password, user.getPassword())) { // If the password is incorrect
      // Increment failed attempts
      user.setFailedAttempts(user.getFailedAttempts() + 1);
      userRepository.save(user);

        Map<String, String> loginInfo = LoginUtils.getLoginInfo(httpServletRequest);
        String ipAddress = loginInfo.get("ipAddress");
        String device = loginInfo.get("device");
        String location = loginInfo.get("location");

        if (user.getFailedAttempts() == MAX_FAILED_ATTEMPTS - 1) {
            emailService.sendFailedLoginAlertEmail(
                    user.getEmail(),
                    user.getFirstName(),
                    ipAddress,
                    device,
                    location,
                    user.getFailedAttempts(),
                    LocalDateTime.now()
            );
        }

      if (user.getFailedAttempts()
          >= MAX_FAILED_ATTEMPTS) { // If the user has failed to log in 5 times
        // Lock the account
        log.info("Locking account for user: {}", email);
        user.setAccountNonLocked(false);
        user.setLockTime(new Date());
        userRepository.save(user);

        throw new AccountLockedException();
      }

      throw new BadCredentialsException("Invalid credentials");
    }

    // Reset failed attempts on successful login
      user.setFailedAttempts(0);
      user.setLockTime(null);
      userRepository.save(user);

    return user;
  }

  /**
   * Enables the user account with the specified email address.
   *
   * @param email the email address of the user account to enable
   * @throws UserNotFoundException if no user account with the specified email address exists
   */
  public void enableUser(String email) {
    User user = findUserByEmail(email);
    user.setEnabled(true);
    userRepository.save(user);
  }

  public void lockUser(String email) {
    // get the user by email
    User user = findUserByEmail(email);
    // lock the user
    user.setAccountNonLocked(false);
    // save the user
    userRepository.save(user);
  }

  public void unlockUser(String email) {
    // get the user by email
    User user = findUserByEmail(email);
    // unlock the user
    user.setAccountNonLocked(true);
    user.setFailedAttempts(0);
    // save the user
    userRepository.save(user);
  }

  public List<User> getAllUsers() {
    return userRepository.findAllUsers();
  }

  public List<User> getLockedUsers() {
    return userRepository.findLockedUsers();
  }

  public List<User> getUnlockedUsers() {
    return userRepository.findUnlockedUsers();
  }

  @Transactional
  public void deleteUser(String email) {
    // get the user by email
    User user = findUserByEmail(email);
    String userId = user.getId();

    // First, delete the tokens associated with the user
    tokenRepository.deleteAllByUser(userId);

    // Then, delete the user
    userRepository.delete(user);
  }

    public User findById(String id) {
        return userRepository
                .findById(id)
                .orElseThrow(() -> new UserNotFoundException("no user with id: " + id + " found"));
    }



    private boolean unlockWhenTimeExpired(User user) {
        if (user.isAccountNonLocked()) {
            return true;
        }

        Date lockTime = user.getLockTime();
        if (lockTime == null) {
            return false;
        }

        long lockTimeInMillis = lockTime.getTime();
        long currentTimeInMillis = System.currentTimeMillis();

        if (lockTimeInMillis + LOCK_TIME_DURATION <= currentTimeInMillis) {
            user.setAccountNonLocked(true);
            user.setFailedAttempts(0);
            user.setLockTime(null);
            userRepository.save(user);
            return true;
        }
        return false;
    }

    private final EmailOtpRepository emailOtpRepository;

    public String updateUserEmail(UpdateEmail updateEmail) {

        User user = userRepository.findById(updateEmail.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        EmailOtp emailOtp = emailOtpRepository.findByEmail(updateEmail.getNewEmail())
                .orElseThrow(() -> new RuntimeException("OTP verification required"));

        if (!emailOtp.isVerified()) {
            throw new RuntimeException("OTP not verified");
        }
        user.setEmail(updateEmail.getNewEmail());
        userRepository.save(user);
        emailOtpRepository.delete(emailOtp);
        return "Email updated successfully";
    }

    public String verifyEmailChangeOtp(String newEmail, String otp) {

        EmailOtp emailOtp = emailOtpRepository.findByEmail(newEmail)
                .orElseThrow(() -> new RuntimeException("OTP not found"));

        if (emailOtp.getExpiryTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("OTP expired");
        }

        if (!emailOtp.getOtp().equals(otp)) {
            throw new RuntimeException("Invalid OTP");
        }

        emailOtp.setVerified(true);
        emailOtpRepository.save(emailOtp);

        return "OTP verified successfully";
    }

}
