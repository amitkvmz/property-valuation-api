package com.valuation.portal.repository;

import com.valuation.portal.entity.UploadedDocument;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UploadedDocumentRepository extends JpaRepository<UploadedDocument, Long> {
    List<UploadedDocument> findByOrderId(Long orderId);
}
