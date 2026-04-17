package com.suman.backend.requests;

import lombok.Data;

@Data
public class UpdateUserProfile {
  private String userId;
  private String firstName;
  private String lastName;
}
