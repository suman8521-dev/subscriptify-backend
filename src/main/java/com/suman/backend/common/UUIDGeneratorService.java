package com.suman.backend.common;

import static com.suman.backend.common.ApplicationConstants.EMPTY_STRING;
import static com.suman.backend.common.ApplicationConstants.HYPHEN;

import java.util.UUID;

import org.springframework.stereotype.Service;

@Service
public class UUIDGeneratorService {

  public String generateUUID(int count) {
    String generatedUUID = EMPTY_STRING;
    for (int i = 0; i < count; i++) {
      String uuid = UUID.randomUUID().toString().replace(HYPHEN, EMPTY_STRING);
      generatedUUID = generatedUUID.concat(uuid);
    }
    return generatedUUID;
  }

  public String getUniqueId() {
    return generateUUID(2);
  }
}
