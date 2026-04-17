package com.suman.backend.service.s3storage; ///*
// * Nyusta Technologies (C) 2024 | All Rights Reserved
// */
//package com.suman.backend.service.s3storage;
//
//import com.amazonaws.auth.AWSStaticCredentialsProvider;
//import com.amazonaws.auth.BasicSessionCredentials;
//import com.amazonaws.services.s3.AmazonS3;
//import com.amazonaws.services.s3.AmazonS3Client;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
//@Configuration
//public class AmazonS3Config {
//  @Value("${dpdp.aws.accessKey}")
//  public String accessKey;
//
//  @Value("${dpdp.aws.secretKey}")
//  public String secretKey;
//
//  @Value("${dpdp.aws.sessionToken}")
//  public String sessionToken;
//
//  @Value("${dpdp.aws.s3.region}")
//  public String region;
//
//  @Bean
//  public AmazonS3 amazonS3() {
//    BasicSessionCredentials credentials =
//        new BasicSessionCredentials(accessKey, secretKey, sessionToken);
//    return AmazonS3Client.builder()
//        .withRegion(region)
//        .withCredentials(new AWSStaticCredentialsProvider(credentials))
//        .build();
//  }
//}
