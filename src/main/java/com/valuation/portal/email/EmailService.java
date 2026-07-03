package com.valuation.portal.email;

import com.valuation.portal.entity.ValuationOrder;

public interface EmailService {
    void orderSubmitted(ValuationOrder order);

    void paymentCompleted(ValuationOrder order);

    void reportAvailable(ValuationOrder order);

    void contactEnquiry(String name, String email, String mobile, String message);
}
