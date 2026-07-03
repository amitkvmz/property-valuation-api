package com.valuation.portal.validation;

import com.valuation.portal.constants.FileType;
import com.valuation.portal.exception.BadRequestException;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class FileValidator {
    private static final long MAX_BYTES = 20L * 1024L * 1024L;
    private static final Set<String> ALLOWED = Set.of("pdf", "png", "jpg", "jpeg");

    public FileType validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("File is required");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new BadRequestException("File exceeds maximum size of 20MB");
        }
        String name = file.getOriginalFilename();
        String extension = extension(name);
        if (!ALLOWED.contains(extension)) {
            throw new BadRequestException("Unsupported file extension");
        }
        return FileType.valueOf(extension.toUpperCase(Locale.ROOT));
    }

    private String extension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            throw new BadRequestException("File extension is required");
        }
        return fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }
}
