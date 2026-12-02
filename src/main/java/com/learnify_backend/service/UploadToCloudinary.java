package com.learnify_backend.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.HashMap;

@Service
public class UploadToCloudinary {

    @Autowired
    private Cloudinary cloudinary;


    // =====================================================
    // 1. PUBLIC FILE UPLOAD
    // Used for thumbnails and profile pictures
    // =====================================================

    public String uploadFile(MultipartFile file) {

        try {

            if (file == null || file.isEmpty()) {

                throw new IllegalArgumentException(
                        "File cannot be empty"
                );
            }

            Map<?, ?> uploadResult =
                    cloudinary.uploader().upload(
                            file.getBytes(),
                            ObjectUtils.asMap(
                                    "resource_type", "auto"
                            )
                    );

            return uploadResult
                    .get("secure_url")
                    .toString();

        } catch (IOException e) {

            throw new RuntimeException(
                    "File upload failed", e
            );
        }
    }


    // =====================================================
    // 2. AUTHENTICATED VIDEO UPLOAD
    // Used for all lecture videos
    // =====================================================

    public Map<?, ?> uploadProtectedVideo(
            MultipartFile file) {

        try {

            if (file == null || file.isEmpty()) {

                throw new IllegalArgumentException(
                        "Video file cannot be empty"
                );
            }

            return cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "resource_type", "video",
                            "type", "authenticated",
                            "folder", "learnify/lectures"
                    )
            );

        } catch (IOException e) {

            throw new RuntimeException(
                    "Video upload failed", e
            );
        }
    }


    // =====================================================
    // 3. GENERATE TEMPORARY VIDEO ACCESS URL
    // =====================================================

    public String generateVideoAccessUrl(
            String publicId,
            String format) {

        if (publicId == null || publicId.isBlank()) {

            throw new IllegalArgumentException(
                    "Video public ID is required"
            );
        }

        if (format == null || format.isBlank()) {

            throw new IllegalArgumentException(
                    "Video format is required"
            );
        }

        // URL expires after 60 minutes

        long expiresAt = Instant.now()
                .plusSeconds(3600)
                .getEpochSecond();

        try {

            Map<String, Object> options =
                    new HashMap<>();

            options.put("resource_type", "video");

            options.put("type", "authenticated");

            options.put("expires_at", expiresAt);

            options.put("attachment", false);

            return cloudinary.privateDownload(
                    publicId,
                    format,
                    options
            );

        } catch (Exception e) {

            throw new RuntimeException(
                    "Failed to generate video access URL",
                    e
            );
        }
    }
}