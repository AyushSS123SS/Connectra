// Source code is decompiled from a .class file using FernFlower decompiler (from Intellij IDEA).
package com.connectra.userservice.service;

import java.io.IOException;
import java.util.UUID;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Service
public class S3Service {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(S3Service.class);
    private final S3Client s3Client;
    @Value("${aws.s3.bucket-name}")
    private String bucketName;
    @Value("${aws.region}")
    private String region;

    public String uploadFile(MultipartFile file, String keyPrefix) {
        try {
            String key = keyPrefix + "/" + String.valueOf(UUID.randomUUID()) + "_" + file.getOriginalFilename();
            PutObjectRequest request = (PutObjectRequest)PutObjectRequest.builder().bucket(this.bucketName).key(key).contentType(file.getContentType()).build();
            this.s3Client.putObject(request, RequestBody.fromBytes(file.getBytes()));
            String url = "https://" + this.bucketName + ".s3." + this.region + ".amazonaws.com/" + key;
            log.info("File uploaded to S3: {}", url);
            return url;
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload file to S3: " + e.getMessage());
        }
    }

    @Generated
    public S3Service(final S3Client s3Client) {
        this.s3Client = s3Client;
    }
}
