package com.suman.backend.service.s3storage; ///*
// * Nyusta Technologies (C) 2024 | All Rights Reserved
// */
//package com.suman.backend.service.s3storage;
//
//import com.amazonaws.services.s3.AmazonS3;
//import com.amazonaws.services.s3.model.PutObjectRequest;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Service;
//import org.springframework.web.multipart.MultipartFile;
//
//import java.io.ByteArrayInputStream;
//import java.io.IOException;
//import java.nio.charset.StandardCharsets;
//
//@Slf4j
//@Service
//public class S3StorageService {
//  @Autowired private AmazonS3 amazonS3;
//
//  @Value("${dpdp.aws.s3.bucketName}")
//  private String bucketName;
//
//  public void uploadFile(String key, MultipartFile file) throws IOException {
//    log.info("uploading file to s3 " + key);
//    PutObjectRequest putObjectRequest =
//        new PutObjectRequest(bucketName, key, file.getInputStream(), null);
//    amazonS3.putObject(putObjectRequest);
//  }
//
//  public void uploadJson(String key, String jsonString) {
//    log.info("Uploading JSON string to S3 with key " + key + " bucket " + bucketName);
//    ByteArrayInputStream inputStream =
//        new ByteArrayInputStream(jsonString.getBytes(StandardCharsets.UTF_8));
//    PutObjectRequest putObjectRequest = new PutObjectRequest(bucketName, key, inputStream, null);
//    amazonS3.putObject(putObjectRequest);
//  }
//}
