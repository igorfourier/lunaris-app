package com.igor.lunaris.verification;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.igor.lunaris.common.exception.VerificationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@Profile("prod")
@RequiredArgsConstructor
@Slf4j
public class TwilioPhoneVerificationProvider implements PhoneVerificationProvider {

    private static final String TWILIO_VERIFY_BASE_URL = "https://verify.twilio.com/v2/Services/";
    private static final String E164_REGEX = "^\\+[1-9]\\d{7,14}$";

    private final ObjectMapper objectMapper;
    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Value("${twilio.account-sid:}")
    private String accountSid;

    @Value("${twilio.auth-token:}")
    private String authToken;

    @Value("${twilio.verify-service-sid:}")
    private String verifyServiceSid;

    @Value("${twilio.template-sid:}")
    private String templateSid;

    @Override
    public void startVerification(String phoneNumber, VerificationChannel channel) {
        validateConfiguration();
        String normalizedPhone = normalizeAndValidatePhone(phoneNumber);

        Map<String, String> form = new LinkedHashMap<>();
        form.put("To", normalizedPhone);
        form.put("Channel", mapChannel(channel));

        if (StringUtils.hasText(templateSid)) {
            form.put("TemplateSid", templateSid);
        }

        JsonNode response = postForm(
                TWILIO_VERIFY_BASE_URL + verifyServiceSid + "/Verifications",
                form,
                "iniciar verificacion"
        );

        String status = response.path("status").asText();
        if (!"pending".equalsIgnoreCase(status)) {
            throw new VerificationException("Twilio no pudo iniciar la verificacion por SMS");
        }

        String sid = response.path("sid").asText("N/A");
        log.info("Twilio verification started. sid={}, phone={}, channel={}", sid, maskPhone(normalizedPhone), channel);
    }

    @Override
    public boolean checkVerification(String phoneNumber, String code) {
        validateConfiguration();
        String normalizedPhone = normalizeAndValidatePhone(phoneNumber);

        Map<String, String> form = new LinkedHashMap<>();
        form.put("To", normalizedPhone);
        form.put("Code", code);

        JsonNode response = postForm(
                TWILIO_VERIFY_BASE_URL + verifyServiceSid + "/VerificationCheck",
                form,
                "verificar codigo"
        );

        String status = response.path("status").asText();
        boolean approved = "approved".equalsIgnoreCase(status);
        log.info("Twilio verification checked. phone={}, status={}", maskPhone(normalizedPhone), status);
        return approved;
    }

    private JsonNode postForm(String url, Map<String, String> formData, String action) {
        String requestBody = encodeForm(formData);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", basicAuthHeader())
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new VerificationException("Error Twilio al " + action + ": " + extractTwilioError(response.body()));
            }
            return objectMapper.readTree(response.body());
        } catch (IOException e) {
            throw new VerificationException("No se pudo procesar la respuesta de Twilio");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new VerificationException("La llamada a Twilio fue interrumpida");
        }
    }

    private void validateConfiguration() {
        if (!StringUtils.hasText(accountSid) || !StringUtils.hasText(authToken) || !StringUtils.hasText(verifyServiceSid)) {
            throw new VerificationException("Twilio no esta configurado. Revisa TWILIO_ACCOUNT_SID, TWILIO_AUTH_TOKEN y TWILIO_VERIFY_SERVICE_SID");
        }
    }

    private String normalizeAndValidatePhone(String phoneNumber) {
        if (!StringUtils.hasText(phoneNumber)) {
            throw new VerificationException("El telefono es obligatorio");
        }

        String normalized = phoneNumber.replace(" ", "").replace("-", "");
        if (normalized.startsWith("00")) {
            normalized = "+" + normalized.substring(2);
        }

        if (!normalized.matches(E164_REGEX)) {
            throw new VerificationException("El telefono debe estar en formato internacional E.164, por ejemplo +34600111222");
        }
        return normalized;
    }

    private String mapChannel(VerificationChannel channel) {
        return switch (channel) {
            case SMS -> "sms";
            case WHATSAPP -> "whatsapp";
            case CALL -> "call";
        };
    }

    private String basicAuthHeader() {
        String credentials = accountSid + ":" + authToken;
        String encoded = Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
        return "Basic " + encoded;
    }

    private String encodeForm(Map<String, String> formData) {
        return formData.entrySet().stream()
                .map(entry -> URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8)
                        + "="
                        + URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8))
                .reduce((left, right) -> left + "&" + right)
                .orElse("");
    }

    private String extractTwilioError(String responseBody) {
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            if (root.hasNonNull("message")) {
                return root.get("message").asText();
            }
        } catch (Exception ignored) {
            // Ignore parsing errors and return raw body fallback.
        }
        return responseBody;
    }

    private String maskPhone(String phoneNumber) {
        if (phoneNumber.length() <= 4) {
            return "****";
        }
        return "***" + phoneNumber.substring(phoneNumber.length() - 4);
    }
}