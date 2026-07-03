package com.valuation.portal.storage;

import org.springframework.web.multipart.MultipartFile;

public interface StorageService {
    StoredFile upload(MultipartFile file, String folder);
}
