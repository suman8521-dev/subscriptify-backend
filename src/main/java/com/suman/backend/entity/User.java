package com.suman.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.Date;
import java.util.List;

import jakarta.persistence.*;

import lombok.*;

import org.hibernate.annotations.GenericGenerator;

@Getter
@Setter
@Builder
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(
    name = "user_app",
    uniqueConstraints = {@UniqueConstraint(columnNames = "email")})
public class User {
  @Id
  @GeneratedValue(generator = "uuid")
  @GenericGenerator(name = "uuid", strategy = "uuid2")
  private String id;

  @Column(length = 30)
  private String firstName;

  @Column(length = 30)
  private String lastName;

  @Column( unique = true, length = 100)
  private String email;

  @JsonIgnore // to prevent the password from being returned in the response body.
  private String password;

  @JsonIgnore @Transient private String confirmPassword;

  @Enumerated(EnumType.STRING)
  private Role role;

  @Column(name = "profile_picture")
  private String profileImagePath;

  /** the user by default is not enable, until he activates his account. */
  @Column(name = "enabled")
  private boolean enabled =
      false; // by default is false, until the user activates his account via email verification.

  private boolean accountNonLocked =
      true; // by default is true, until the user is blocked by the admin.

  private int failedAttempts = 0;

  private Date lockTime;

  @ManyToOne private Tenant tenant;

  @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
  private Subscription subscription;

  private Date createdAt;

  private Date updatedAt;

  @Column(nullable = false)
  private boolean mfa = false;

  private String screat;

  @PrePersist
  protected void onCreate() {
    createdAt = new Date();
    updatedAt = new Date();
  }

  @PreUpdate
  protected void onUpdate() {
    updatedAt = new Date();
  }

  @JsonIgnore
  @OneToMany(mappedBy = "user")
  private List<Token> tokens;
}
