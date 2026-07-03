package com.valuation.portal.repository;

import com.valuation.portal.entity.Report;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReportRepository extends JpaRepository<Report, Long> {
    Optional<Report> findByOrderId(Long orderId);
}
