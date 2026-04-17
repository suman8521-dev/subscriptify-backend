package com.suman.backend.controller;
import com.suman.backend.entity.Subscription;
import com.suman.backend.entity.User;
import com.suman.backend.mfa.context.CurrentUser;
import com.suman.backend.repository.PaymentRepository;
import com.suman.backend.repository.SubscriptionRepository;
import com.suman.backend.repository.UserRepository;
import com.suman.backend.requests.SubscriptionUpgradeRequest;
import com.suman.backend.requests.UpdateEmail;
import com.suman.backend.requests.UpdateUserProfile;
import com.suman.backend.service.*;
import com.suman.backend.service.payment.PaymentService;
import com.suman.backend.utills.profileimageprocess.UserProfileService;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class UserController {

  private final UserProfileService profileImageService;
  private final UserRepository repository;
  private final AuthenticationService authenticationService;
  private final JwtService jwtService;
  private final UserService userService;
  private final EmailService emailService;
  private final SubscriptionService subscriptionService;
  private final SubscriptionRepository subscriptionRepository;
  private final PaymentService paymentService;
  private final PaymentRepository paymentRepository;

  @GetMapping("/user")
  public ResponseEntity<String> userGreeting() {
    return ResponseEntity.ok(
        "Hello user u are reading this message from a protected endpoint. Only users can access this endpoint.");
  }

  @PostMapping("/upload-picture")
  public ResponseEntity<?> uploadProfilePic(
      @RequestParam String id, @RequestParam("file") MultipartFile file) {
    profileImageService.uploadProfilePic(id, file);
    return ResponseEntity.ok("Profile picture updated successfully");
  }

  @GetMapping("/{id}/image")
  public ResponseEntity<byte[]> getUserProfileImage(@PathVariable String id) {
    User user = repository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
    try {
      String imagePath = user.getProfileImagePath();

      if (imagePath == null || imagePath.isBlank()) {
        throw new RuntimeException("Profile image not found");
      }
      Path path = Paths.get(imagePath);
      if (!Files.exists(path)) {
        throw new RuntimeException("Profile image file missing");
      }
      byte[] imageBytes = Files.readAllBytes(path);
      return ResponseEntity.ok()
          .header("Content-Type", "image/png") // ya "image/jpeg" agar jpg ho
          .body(imageBytes);

    } catch (IOException e) {
      throw new RuntimeException("Failed to read profile image", e);
    }
  }

  // UPDATE PASSWORD
  @PostMapping("/update-password")
  public ResponseEntity<String> updatePassword(
      @RequestParam String token,
      @RequestParam String password,
      @RequestParam String passwordConfirm) {
    // String token1 = token.substring(7);
    // retrieve the email from the token
    String email = jwtService.extractUsername(token);
    // update the password
    authenticationService.upDatePassword(email, password, passwordConfirm);

    return ResponseEntity.ok("Password updated successfully");
  }

  // update profile

  @PutMapping("/profile")
  public ResponseEntity<User> updateUserProfile(@RequestBody UpdateUserProfile userProfile) {
    User updatedUser = userService.updateUserProfile(userProfile);
    return ResponseEntity.ok(updatedUser);
  }

  @PostMapping("/email/send-otp")
  public ResponseEntity<String> sendOtp(
      @RequestParam String newEmail, @AuthenticationPrincipal UserDetails userDetails) {
    return ResponseEntity.ok(
        emailService.sendOtpForEmailChange(newEmail, userDetails.getUsername()));
  }

  @PostMapping("/email/verify-otp")
  public ResponseEntity<String> verifyOtp(@RequestParam String newEmail, @RequestParam String otp) {
    return ResponseEntity.ok(userService.verifyEmailChangeOtp(newEmail, otp));
  }

  @PostMapping("/email/update")
  public ResponseEntity<String> updateEmail(@RequestBody UpdateEmail updateEmail) {
    return ResponseEntity.ok(userService.updateUserEmail(updateEmail));
  }
    @PostMapping("/upgrade")
    public ResponseEntity<JSONObject> upgradePlan(
            @CurrentUser User user,
            @RequestBody SubscriptionUpgradeRequest request
    ) {
        JSONObject response = subscriptionService.activateOrUpgradePlan(
                request.getPlanType(),
                user,
                request.getCouponCode()
        );
        return ResponseEntity.ok(response);
    }

  @GetMapping("/premium-data")
  public String getPremiumData(@CurrentUser User user) {

    Subscription sub =
        subscriptionRepository
            .findByUserAndActiveTrue(user)
            .orElseThrow(() -> new IllegalStateException("No active subscription"));

    if (!hasAccess(sub, 2)) { // 2 = PREMIUM tier
      throw new AccessDeniedException("Premium plan required");
    }

    return "This is premium data";
  }

  @GetMapping("/basic-data")
  public String getBasicData(@CurrentUser User user) {

    Subscription sub =
        subscriptionRepository
            .findByUserAndActiveTrue(user)
            .orElseThrow(() -> new IllegalStateException("No active subscription"));

    if (!hasAccess(sub, 1)) { // 1 = BASIC tier
      throw new AccessDeniedException("Basic plan required");
    }

    return "This is basic data";
  }

  @GetMapping("/free-data")
  public String getFreeData(@CurrentUser User user) {

    Subscription sub =
        subscriptionRepository
            .findByUserAndActiveTrue(user)
            .orElseThrow(() -> new IllegalStateException("No active subscription"));

    if (!hasAccess(sub, 0)) { // 0 = FREE tier
      throw new AccessDeniedException("Upgrade required for FREE API");
    }

    return "This is free data";
  }
    @PostMapping("/payment/verify")
    public ResponseEntity<String> verifyPayment(
            @RequestParam String subscriptionId,
            @RequestParam String paymentIntentId) {

        boolean success = paymentService.verifyPayment(paymentIntentId);
        if (!success) throw new IllegalStateException("Payment failed");

        Subscription sub = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid subscription"));

        sub.setActive(true);
        sub.setStartDate(LocalDate.now());
        sub.setEndDate(LocalDate.now().plusMonths(sub.getPlanType().getDurationMonths()));
        subscriptionRepository.save(sub);

        return ResponseEntity.ok("Payment success & subscription activated");
    }

    @GetMapping
    public List<User> getAllUsers(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "false") boolean enable
    ) {
        return userService.getAllUsers(search, enable);
    }



    public boolean hasAccess(Subscription sub, int requiredTier) {
    return sub.getPlanType().getTier() >= requiredTier;
  }
}
