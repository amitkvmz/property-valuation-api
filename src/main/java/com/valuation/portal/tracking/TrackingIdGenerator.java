package com.valuation.portal.tracking;

import com.valuation.portal.repository.ValuationOrderRepository;
import java.time.Year;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TrackingIdGenerator {
    private final ValuationOrderRepository orderRepository;

    public String nextTrackingId() {
        int year = Year.now().getValue();
        long sequence = orderRepository.count() + 1;
        String candidate;
        do {
            candidate = "PV" + year + String.format("%06d", sequence++);
        } while (orderRepository.existsByTrackingId(candidate));
        return candidate;
    }
}
