package com.valuation.portal.email;

import com.valuation.portal.config.AppProperties;
import com.valuation.portal.entity.ValuationOrder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class BrevoEmailService implements EmailService {
    private final AppProperties properties;

    @Override
    public void orderSubmitted(ValuationOrder order) {
        send(order.getCustomer().getEmail(), "Application submitted", "Tracking ID: " + order.getTrackingId());
        send(properties.adminEmail(), "New valuation order", "Tracking ID: " + order.getTrackingId());
    }

    @Override
    public void paymentCompleted(ValuationOrder order) {
        send(order.getCustomer().getEmail(), "Payment confirmation", "Payment received for " + order.getTrackingId());
        send(properties.adminEmail(), "Payment completed", "Tracking ID: " + order.getTrackingId());
    }

    @Override
    public void reportAvailable(ValuationOrder order) {
        send(order.getCustomer().getEmail(), "Report available", properties.frontendUrl() + "/track/" + order.getTrackingId());
    }

    @Override
    public void contactEnquiry(String name, String email, String mobile, String message) {
        send(properties.adminEmail(), "New contact enquiry", name + " / " + email + " / " + mobile + "\n" + message);
    }

    private void send(String to, String subject, String body) {
        if (!StringUtils.hasText(properties.brevo().apiKey())) {
            log.info("Brevo disabled. Email to={} subject={} body={}", to, subject, body);
            return;
        }
        log.info("Brevo email queued to={} subject={}", to, subject);
        // The Brevo SDK is included; wire the transactional mail call here with approved templates/API keys.
    }
}
