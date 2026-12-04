
package com.vms_backend.vms_backend.service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class WhatsAppService {

    private final RestTemplate omixoRestTemplate;
    private final EncryptionService encryptionService;

    @Value("${omixo.whatsapp.base-url}")
    private String baseUrl;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    private static final String SEND_ENDPOINT = "/messages/send";

    private static final String HOST_APPROVAL_TEMPLATE = "vms_request";

    private static final String TEMPLATE_LANGUAGE = "en";

    public WhatsAppService(
            @Qualifier("omixoRestTemplate") RestTemplate omixoRestTemplate,
            EncryptionService encryptionService) {

        this.omixoRestTemplate = omixoRestTemplate;
        this.encryptionService = encryptionService;
    }

    /**
     * Sends an approved WhatsApp host meeting approval request.
     *
     * Template: vms_request
     *
     * Variables:
     * {{1}} Host name
     * {{2}} Visitor name
     * {{3}} Registration date
     * {{4}} Meeting date
     * {{5}} Meeting time
     * {{6}} Encrypted approval URL
     */
    public void sendHostApprovalWhatsApp(
            String hostMobile,
            String visitorName,
            String hostName,
            String registeredDate,
            String meetingDate,
            String meetingTime,
            String hostId) throws Exception {

        // 1. Validate recipient mobile number
        if (hostMobile == null || hostMobile.isBlank()) {
            throw new IllegalArgumentException(
                    "Host WhatsApp mobile number is missing"
            );
        }

        // 2. Validate host ID
        if (hostId == null || hostId.isBlank()) {
            throw new IllegalArgumentException(
                    "Host ID is missing"
            );
        }

        // 3. Generate encrypted approval URL
        String payload = "hostId=" + hostId;

        String encryptedData = encryptionService.encrypt(payload);

        String actionUrl = frontendUrl
                + "/HostApproval?token="
                + URLEncoder.encode(
                        encryptedData,
                        StandardCharsets.UTF_8
                );

        // 4. Prepare template variables in exact approved order
        List<String> variables = List.of(
                safeValue(hostName),
                safeValue(visitorName),
                safeValue(registeredDate),
                safeValue(meetingDate),
                safeValue(meetingTime),
                actionUrl
        );

        // 5. Construct Omixo API request
        Map<String, Object> requestBody = new LinkedHashMap<>();

        requestBody.put("to", hostMobile.trim());
        requestBody.put("type", "template");
        requestBody.put("template", HOST_APPROVAL_TEMPLATE);
        requestBody.put("lang", TEMPLATE_LANGUAGE);
        requestBody.put("variables", variables);

        // 6. Set request headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(
                List.of(MediaType.APPLICATION_JSON)
        );

        HttpEntity<Map<String, Object>> request =
                new HttpEntity<>(requestBody, headers);

        // 7. Send WhatsApp message
        String apiUrl = baseUrl + SEND_ENDPOINT;

        try {

            ResponseEntity<String> response =
                    omixoRestTemplate.postForEntity(
                            apiUrl,
                            request,
                            String.class
                    );

            System.out.println(
                    "WhatsApp host approval message sent successfully."
            );

            System.out.println(
                    "Omixo API response: " + response.getBody()
            );

        } catch (RestClientResponseException e) {

            System.err.println(
                    "Omixo WhatsApp API error. HTTP Status: "
                            + e.getStatusCode()
            );

            System.err.println(
                    "Omixo error response: " + e.getResponseBodyAsString()
            );

            throw new IllegalStateException(
                    "Failed to send host approval WhatsApp message",
                    e
            );

        } catch (RestClientException e) {

            System.err.println(
                    "Unable to connect to Omixo WhatsApp API: "
                            + e.getMessage()
            );

            throw new IllegalStateException(
                    "Omixo WhatsApp API connection failed",
                    e
            );
        }
    }

    /**
     * Prevent null or blank values from being passed
     * into WhatsApp template variables.
     */
    private String safeValue(String value) {

        if (value == null || value.isBlank()) {
            return "-";
        }

        return value.trim();
    }
    

	/**
	 * Sends an approved WhatsApp notification when a visitor meeting
	 * has been approved.
	 *
	 * Template: meetingapproved
	 *
	 * Variables:
	 * {{1}} Visitor Pass Number
	 * {{2}} Visitor Pass URL
	 */
//	public void sendHostApprovedWhatsApp(
//	        String hostMobile,
//	        String passNo,
//	        String passLink) {
//	
//	    // 1. Validate recipient
//	    if (hostMobile == null || hostMobile.isBlank()) {
//	        throw new IllegalArgumentException(
//	                "Host WhatsApp mobile number is missing"
//	        );
//	    }
//	
//	    // 2. Validate template values
//	    if (passNo == null || passNo.isBlank()) {
//	        throw new IllegalArgumentException(
//	                "Visitor pass number is missing"
//	        );
//	    }
//	
//	    if (passLink == null || passLink.isBlank()) {
//	        throw new IllegalArgumentException(
//	                "Visitor pass link is missing"
//	        );
//	    }
//	
//	    // 3. Prepare variables in approved template order
//	    List<String> variables = List.of(
//	            passNo.trim(),
//	            passLink.trim()
//	    );
//	
//	    // 4. Construct Omixo request
//	    Map<String, Object> requestBody = new LinkedHashMap<>();
//	
//	    requestBody.put("to", normalizeMobileNumber(hostMobile));
//	    requestBody.put("type", "template");
//	    requestBody.put("template", "meetingapproved");
//	    requestBody.put("lang", "en");
//	    requestBody.put("variables", variables);
//	
//	    // 5. Prepare headers
//	    HttpHeaders headers = new HttpHeaders();
//	    headers.setContentType(MediaType.APPLICATION_JSON);
//	    headers.setAccept(
//	            List.of(MediaType.APPLICATION_JSON)
//	    );
//	
//	    HttpEntity<Map<String, Object>> request =
//	            new HttpEntity<>(requestBody, headers);
//	
//	    // 6. Send through Omixo
//	    String apiUrl = baseUrl + SEND_ENDPOINT;
//	
//	    try {
//	
//	        ResponseEntity<String> response =
//	                omixoRestTemplate.postForEntity(
//	                        apiUrl,
//	                        request,
//	                        String.class
//	                );
//	
//	        System.out.println(
//	                "Omixo accepted meeting-approved WhatsApp request."
//	        );
//	
//	        System.out.println(
//	                "Omixo API response: " + response.getBody()
//	        );
//	
//	    } catch (RestClientResponseException e) {
//	
//	        System.err.println(
//	                "Meeting-approved WhatsApp API error. HTTP Status: "
//	                        + e.getStatusCode()
//	        );
//	
//	        System.err.println(
//	                "Omixo error response: " + e.getResponseBodyAsString()
//	        );
//	
//	        throw new IllegalStateException(
//	                "Failed to send meeting-approved WhatsApp message",
//	                e
//	        );
//	
//	    } catch (RestClientException e) {
//	
//	        System.err.println(
//	                "Unable to connect to Omixo: " + e.getMessage()
//	        );
//	
//	        throw new IllegalStateException(
//	                "Omixo WhatsApp connection failed",
//	                e
//	        );
//	    }
//	}

    public void sendVisitorApprovedWhatsApp(
            String visitorMobile,
            String passNo,
            String passLink) {

        if (visitorMobile == null || visitorMobile.isBlank()) {
            throw new IllegalArgumentException(
                    "Visitor WhatsApp number is missing"
            );
        }

        List<String> variables = List.of(
                passNo.trim(),
                passLink.trim()
        );

        Map<String, Object> requestBody = new LinkedHashMap<>();

        requestBody.put("to", normalizeMobileNumber(visitorMobile));
        requestBody.put("type", "template");
        requestBody.put("template", "meetingapproved");
        requestBody.put("lang", "en");
        requestBody.put("variables", variables);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> request =
                new HttpEntity<>(requestBody, headers);

        try {
            ResponseEntity<String> response =
                    omixoRestTemplate.postForEntity(
                            baseUrl + SEND_ENDPOINT,
                            request,
                            String.class
                    );

            System.out.println(
                    "Visitor approval WhatsApp accepted: "
                            + response.getBody()
            );

        } catch (RestClientException e) {
            System.err.println(
                    "Failed to send visitor approval WhatsApp: "
                            + e.getMessage()
            );

            throw new IllegalStateException(
                    "Visitor WhatsApp notification failed", e
            );
        }
    }
	
	/**
	 * Normalizes Indian mobile numbers for Omixo API.
	 */
	private String normalizeMobileNumber(String mobile) {
	
	    if (mobile == null || mobile.isBlank()) {
	        throw new IllegalArgumentException(
	                "Mobile number is required"
	        );
	    }
	
	    mobile = mobile.trim().replaceAll("[\\s-]", "");
	
	    // Remove + from international format
	    if (mobile.startsWith("+")) {
	        mobile = mobile.substring(1);
	    }
	
	    // Add India country code for 10-digit numbers
	    if (mobile.length() == 10) {
	        return "91" + mobile;
	    }
	
	    // Already contains India's country code
	    if (mobile.length() == 12 && mobile.startsWith("91")) {
	        return mobile;
	    }
	
	    throw new IllegalArgumentException(
	            "Invalid Indian mobile number: " + mobile
	    );
	}
	

/**
 * Sends WhatsApp notification when a meeting is put on hold.
 *
 * Reuses template: meetingapproved
 *
 * Variables:
 * {{1}} Visitor Pass Number
 * {{2}} Visitor Pass URL
 */
public void sendVisitorHoldWhatsApp(
        String visitorMobile,
        String passNo,
        String passLink) {

    if (visitorMobile == null || visitorMobile.isBlank()) {
        throw new IllegalArgumentException(
                "Visitor WhatsApp number is missing"
        );
    }

    if (passNo == null || passNo.isBlank()) {
        throw new IllegalArgumentException(
                "Visitor pass number is missing"
        );
    }

    if (passLink == null || passLink.isBlank()) {
        throw new IllegalArgumentException(
                "Visitor pass link is missing"
        );
    }

    // Template variables in approved order
    List<String> variables = List.of(
            passNo.trim(),
            passLink.trim()
    );

    Map<String, Object> requestBody = new LinkedHashMap<>();

    requestBody.put(
            "to",
            normalizeMobileNumber(visitorMobile)
    );

    requestBody.put("type", "template");
    requestBody.put("template", "meetingapproved");
    requestBody.put("lang", "en");
    requestBody.put("variables", variables);

    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    headers.setAccept(List.of(MediaType.APPLICATION_JSON));

    HttpEntity<Map<String, Object>> request =
            new HttpEntity<>(requestBody, headers);

    try {

        ResponseEntity<String> response =
                omixoRestTemplate.postForEntity(
                        baseUrl + SEND_ENDPOINT,
                        request,
                        String.class
                );

        System.out.println(
                "Omixo accepted visitor hold WhatsApp request."
        );

        System.out.println(
                "Omixo API response: " + response.getBody()
        );

    } catch (RestClientResponseException e) {

        System.err.println(
                "Visitor hold WhatsApp API error. HTTP Status: "
                        + e.getStatusCode()
        );

        System.err.println(
                "Omixo error response: "
                        + e.getResponseBodyAsString()
        );

        throw new IllegalStateException(
                "Failed to send visitor hold WhatsApp message",
                e
        );

    } catch (RestClientException e) {

        System.err.println(
                "Unable to connect to Omixo: " + e.getMessage()
        );

        throw new IllegalStateException(
                "Omixo WhatsApp connection failed",
                e
        );
    }
}

public void sendVisitorRejectedWhatsApp(
        String visitorMobile,
        String visitorName,
        String hostName,
        String meetingDate,
        String meetingTime,
        String rejectionReason) {

    Map<String, Object> body = new LinkedHashMap<>();
    body.put("to", normalizeMobileNumber(visitorMobile));
    body.put("type", "template");
    body.put("template", "visitor_meeting_rejection");
    body.put("lang", "en");

    body.put("variables", List.of(
            visitorName,
            hostName,
            meetingDate,
            meetingTime,
            rejectionReason
    ));

    HttpEntity<Map<String, Object>> entity =
            new HttpEntity<>(body);

    ResponseEntity<String> response = omixoRestTemplate.postForEntity(
            baseUrl + SEND_ENDPOINT,
            entity,
            String.class
    );

    log.info("Visitor rejection WhatsApp sent. Response: {}",
            response.getBody());
}

public void sendEmployeeMeetingInviteWhatsApp(
        String participantMobile,
        String participantName,
        String organizerName,
        String chairedBy,
        String venue,
        String meetingDate,
        String meetingTime,
        String meetingPurpose,
        String selfieUrl) {

    Map<String, Object> body = new LinkedHashMap<>();

    body.put("to", normalizeMobileNumber(participantMobile));
    body.put("type", "template");
    body.put("template", "vms_meeting_scheduling");
    body.put("lang", "en");

    body.put("variables", List.of(
            participantName,       // {{1}}
            organizerName,         // {{2}}
            chairedBy,             // {{3}}
            venue,                 // {{4}}
            meetingDate,           // {{5}}
            meetingTime,           // {{6}}
            meetingPurpose,        // {{7}}
            selfieUrl              // {{8}}
    ));

    HttpEntity<Map<String, Object>> entity =
            new HttpEntity<>(body);

    ResponseEntity<String> response =
            omixoRestTemplate.postForEntity(
                    baseUrl + SEND_ENDPOINT,
                    entity,
                    String.class
            );

    System.out.println(
            "Employee meeting WhatsApp response: "
                    + response.getBody()
    );
}
	    
}
