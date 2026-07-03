package com.valuation.portal.entity;

import com.valuation.portal.constants.FileType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import jakarta.persistence.EntityListeners;

@Getter
@Setter
@Entity
@Table(name = "uploaded_documents")
@EntityListeners(AuditingEntityListener.class)
public class UploadedDocument {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private ValuationOrder order;

    @Column(nullable = false, length = 180)
    private String fileName;

    @Column(nullable = false, length = 180)
    private String originalName;

    @Column(nullable = false, length = 800)
    private String cloudinaryUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FileType fileType;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private Instant uploadedAt;
}
