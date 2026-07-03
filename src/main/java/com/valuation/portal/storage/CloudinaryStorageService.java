package com.valuation.portal.storage;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.valuation.portal.config.AppProperties;
import com.valuation.portal.exception.StorageException;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Service
public class CloudinaryStorageService implements StorageService {
    private final Cloudinary cloudinary;
    private final boolean configured;

    public CloudinaryStorageService(AppProperties properties) {
        AppProperties.Cloudinary config = properties.cloudinary();
        this.configured = StringUtils.hasText(config.cloudName())
                && StringUtils.hasText(config.apiKey())
                && StringUtils.hasText(config.apiSecret());
        this.cloudinary = new Cloudinary(ObjectUtils.asMap(
                "cloud_name", config.cloudName(),
                "api_key", config.apiKey(),
                "api_secret", config.apiSecret()));
    }

    @Override
    public StoredFile upload(MultipartFile file, String folder) {
        String uniqueName = UUID.randomUUID() + "-" + StringUtils.cleanPath(file.getOriginalFilename());
        if (!configured) {
            log.warn("Cloudinary is not configured; returning deterministic placeholder URL for {}", uniqueName);
            return new StoredFile(uniqueName, file.getOriginalFilename(), "cloudinary://placeholder/" + folder + "/" + uniqueName);
        }
        try {
            Map<?, ?> result = cloudinary.uploader().upload(file.getBytes(), ObjectUtils.asMap(
                    "folder", folder,
                    "public_id", uniqueName,
                    "resource_type", "auto"));
            return new StoredFile(uniqueName, file.getOriginalFilename(), String.valueOf(result.get("secure_url")));
        } catch (IOException exception) {
            throw new StorageException("Unable to upload file");
        }
    }
}
