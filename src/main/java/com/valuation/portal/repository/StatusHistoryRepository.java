package com.valuation.portal.repository;

import com.valuation.portal.entity.StatusHistory;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StatusHistoryRepository extends JpaRepository<StatusHistory, Long> {
    List<StatusHistory> findByOrderTrackingIdOrderByUpdatedAtAsc(String trackingId);

    List<StatusHistory> findByOrderIdOrderByUpdatedAtAsc(Long orderId);
}
