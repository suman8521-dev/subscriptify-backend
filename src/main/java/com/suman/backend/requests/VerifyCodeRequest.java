package com.suman.backend.requests;

import lombok.Data;

@Data
public class VerifyCodeRequest {

  private String email;
  private String code;
}
