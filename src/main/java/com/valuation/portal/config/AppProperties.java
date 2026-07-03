package com.valuation.portal.config;

import java.time.Duration;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(
        String frontendUrl,
        String adminEmail,
        Jwt jwt,
        Cors cors,
        Cloudinary cloudinary,
        Brevo brevo,
        Razorpay razorpay
) {
    public record Jwt(String secret, long expirationMinutes) {
        public Duration expiration() {
            return Duration.ofMinutes(expirationMinutes);
        }
    }

    public record Cors(List<String> allowedOrigins) {
    }

    public record Cloudinary(String cloudName, String apiKey, String apiSecret) {
    }

    public record Brevo(String apiKey, String senderEmail, String senderName) {
    }

    public record Razorpay(String keyId, String keySecret, String webhookSecret) {
    }
}
