package com.valuation.portal.repository;

import com.valuation.portal.constants.OrderStatus;
import com.valuation.portal.entity.ValuationOrder;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ValuationOrderRepository extends JpaRepository<ValuationOrder, Long>, JpaSpecificationExecutor<ValuationOrder> {
    Optional<ValuationOrder> findByTrackingId(String trackingId);

    boolean existsByTrackingId(String trackingId);

    long countByCurrentStatus(OrderStatus status);

    long countByCreatedAtBetween(Instant from, Instant to);
}
