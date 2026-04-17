package com.suman.backend.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ProfilePictureResponse {
    private String userId;
    private byte[] profilePicture;
}
