package com.suman.backend.requests;

import lombok.Data;

@Data
public class UpdateEmail {

  private String userId;
  private String newEmail;
}
