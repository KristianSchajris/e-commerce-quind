package com.ecommerce.notification.infrastructure.persistence.mapper;

import com.ecommerce.notification.domain.valueobject.RecipientInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Recipient Information Mapper
 * 
 * Specialized mapper for recipient information with integer customer ID support.
 * Handles conversion between domain recipient objects and various persistence formats.
 * 
 * Infrastructure Layer:
 * - Recipient-specific mapping logic
 * - Integer customer ID conversion and validation
 * - Name parsing and formatting utilities
 * - Contact information validation
 */
@Component
public class RecipientInfoMapper {
    
    private static final Logger logger = LoggerFactory.getLogger(RecipientInfoMapper.class);
    
    // Validation patterns
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );
    
    private static final Pattern PHONE_PATTERN = Pattern.compile(
        "^\\+?[1-9]\\d{1,14}$" // E.164 format
    );
    
    /**
     * Convert recipient information to persistence map format
     * 
     * @param recipientInfo domain recipient information
     * @return map representation for persistence
     * @throws IllegalArgumentException if recipient info contains invalid data
     */
    public Map<String, Object> toMap(RecipientInfo recipientInfo) {
        if (recipientInfo == null) {
            logger.debug("Received null recipient info for map conversion");
            return new HashMap<>();
        }
        
        try {
            logger.debug("Converting recipient info to map: customerId={}", recipientInfo.customerId());
            
            // Validate recipient information
            validateRecipientInfo(recipientInfo);
            
            Map<String, Object> recipientMap = new HashMap<>();
            recipientMap.put("customer_id", recipientInfo.customerId());
            recipientMap.put("email", recipientInfo.email());
            recipientMap.put("phone_number", recipientInfo.phoneNumber());
            recipientMap.put("first_name", recipientInfo.firstName());
            recipientMap.put("last_name", recipientInfo.lastName());
            recipientMap.put("full_name", recipientInfo.getFullName());
            recipientMap.put("preferred_language", recipientInfo.getPreferredLanguage());
            recipientMap.put("supports_email", recipientInfo.supportsEmailDelivery());
            recipientMap.put("supports_sms", recipientInfo.supportsSmsDelivery());
            
            logger.debug("Successfully converted recipient info to map");
            return recipientMap;
            
        } catch (Exception e) {
            logger.error("Failed to convert recipient info to map: customerId={}", 
                       recipientInfo.customerId(), e);
            throw new IllegalArgumentException("Failed to convert recipient info to map", e);
        }
    }
    
    /**
     * Convert persistence map format to recipient information
     * 
     * @param recipientMap map representation from persistence
     * @return domain recipient information
     * @throws IllegalArgumentException if map contains invalid data
     */
    public RecipientInfo fromMap(Map<String, Object> recipientMap) {
        if (recipientMap == null || recipientMap.isEmpty()) {
            logger.debug("Received null or empty recipient map for conversion");
            return null;
        }
        
        try {
            logger.debug("Converting map to recipient info");
            
            // Extract and validate customer ID
            Long customerId = extractCustomerId(recipientMap);
            
            // Extract contact information
            String email = extractString(recipientMap, "email");
            String phoneNumber = extractString(recipientMap, "phone_number");
            
            // Extract name information
            String firstName = extractString(recipientMap, "first_name");
            String lastName = extractString(recipientMap, "last_name");
            
            // Handle case where full name is provided but first/last are not
            if ((firstName == null || firstName.trim().isEmpty()) && 
                (lastName == null || lastName.trim().isEmpty())) {
                String fullName = extractString(recipientMap, "full_name");
                if (fullName != null && !fullName.trim().isEmpty()) {
                    String[] nameParts = parseFullName(fullName);
                    firstName = nameParts[0];
                    lastName = nameParts[1];
                }
            }
            
            // Extract preferred language
            String preferredLanguage = extractString(recipientMap, "preferred_language");
            if (preferredLanguage == null || preferredLanguage.trim().isEmpty()) {
                preferredLanguage = "en"; // default
            }
            
            RecipientInfo recipientInfo = RecipientInfo.of(
                customerId,
                email,
                phoneNumber,
                firstName != null ? firstName : "Unknown",
                lastName != null ? lastName : "",
                preferredLanguage
            );
            
            logger.debug("Successfully converted map to recipient info: customerId={}", customerId);
            return recipientInfo;
            
        } catch (Exception e) {
            logger.error("Failed to convert map to recipient info", e);
            throw new IllegalArgumentException("Failed to convert map to recipient info", e);
        }
    }
    
    /**
     * Convert recipient information from entity fields
     * 
     * @param customerId customer ID
     * @param email email address
     * @param phoneNumber phone number (optional)
     * @param fullName full name
     * @param preferredLanguage preferred language (optional)
     * @return domain recipient information
     */
    public RecipientInfo fromEntityFields(Long customerId, String email, String phoneNumber, 
                                        String fullName, String preferredLanguage) {
        try {
            logger.debug("Converting entity fields to recipient info: customerId={}", customerId);
            
            // Validate required fields
            if (customerId == null || customerId <= 0) {
                throw new IllegalArgumentException("Invalid customer ID: " + customerId);
            }
            
            if (email == null || email.trim().isEmpty()) {
                throw new IllegalArgumentException("Email cannot be null or empty");
            }
            
            // Parse full name
            String[] nameParts = parseFullName(fullName);
            String firstName = nameParts[0];
            String lastName = nameParts[1];
            
            // Set default language if not provided
            if (preferredLanguage == null || preferredLanguage.trim().isEmpty()) {
                preferredLanguage = "en";
            }
            
            RecipientInfo recipientInfo = RecipientInfo.of(
                customerId,
                email,
                phoneNumber,
                firstName,
                lastName,
                preferredLanguage
            );
            
            logger.debug("Successfully converted entity fields to recipient info");
            return recipientInfo;
            
        } catch (Exception e) {
            logger.error("Failed to convert entity fields to recipient info: customerId={}", customerId, e);
            throw new IllegalArgumentException("Failed to convert entity fields to recipient info", e);
        }
    }
    
    /**
     * Convert list of recipient information to maps
     * 
     * @param recipients list of recipient information
     * @return list of map representations
     */
    public List<Map<String, Object>> toMapList(List<RecipientInfo> recipients) {
        if (recipients == null) {
            return new ArrayList<>();
        }
        
        return recipients.stream()
            .filter(Objects::nonNull)
            .map(this::toMap)
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
    }
    
    /**
     * Convert list of maps to recipient information
     * 
     * @param recipientMaps list of map representations
     * @return list of recipient information
     */
    public List<RecipientInfo> fromMapList(List<Map<String, Object>> recipientMaps) {
        if (recipientMaps == null) {
            return new ArrayList<>();
        }
        
        return recipientMaps.stream()
            .filter(Objects::nonNull)
            .map(this::fromMap)
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
    }
    
    /**
     * Update recipient information with new contact details
     * 
     * @param original original recipient information
     * @param newEmail new email address (optional)
     * @param newPhoneNumber new phone number (optional)
     * @param newPreferredLanguage new preferred language (optional)
     * @return updated recipient information
     */
    public RecipientInfo updateContactInfo(RecipientInfo original, String newEmail, 
                                         String newPhoneNumber, String newPreferredLanguage) {
        if (original == null) {
            throw new IllegalArgumentException("Original recipient info cannot be null");
        }
        
        try {
            logger.debug("Updating contact info for customer: {}", original.customerId());
            
            String email = newEmail != null ? newEmail : original.email();
            String phoneNumber = newPhoneNumber != null ? newPhoneNumber : original.phoneNumber();
            String preferredLanguage = newPreferredLanguage != null ? newPreferredLanguage : original.getPreferredLanguage();
            
            RecipientInfo updated = RecipientInfo.of(
                original.customerId(),
                email,
                phoneNumber,
                original.firstName(),
                original.lastName(),
                preferredLanguage
            );
            
            logger.debug("Successfully updated contact info for customer: {}", original.customerId());
            return updated;
            
        } catch (Exception e) {
            logger.error("Failed to update contact info for customer: {}", original.customerId(), e);
            throw new IllegalArgumentException("Failed to update contact info", e);
        }
    }
    
    // Validation methods
    
    /**
     * Validate recipient information
     */
    private void validateRecipientInfo(RecipientInfo recipientInfo) {
        if (recipientInfo.customerId() == null || recipientInfo.customerId() <= 0) {
            throw new IllegalArgumentException("Invalid customer ID: " + recipientInfo.customerId());
        }
        
        if (recipientInfo.email() == null || recipientInfo.email().trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be null or empty");
        }
        
        if (!EMAIL_PATTERN.matcher(recipientInfo.email()).matches()) {
            throw new IllegalArgumentException("Invalid email format: " + recipientInfo.email());
        }
        
        if (recipientInfo.phoneNumber() != null && !recipientInfo.phoneNumber().trim().isEmpty()) {
            if (!PHONE_PATTERN.matcher(recipientInfo.phoneNumber().trim()).matches()) {
                throw new IllegalArgumentException("Invalid phone number format: " + recipientInfo.phoneNumber());
            }
        }
        
        if (recipientInfo.firstName() == null || recipientInfo.firstName().trim().isEmpty()) {
            throw new IllegalArgumentException("First name cannot be null or empty");
        }
    }
    
    // Utility methods
    
    /**
     * Extract customer ID from map with type conversion
     */
    private Long extractCustomerId(Map<String, Object> map) {
        Object customerIdObj = map.get("customer_id");
        if (customerIdObj == null) {
            throw new IllegalArgumentException("Customer ID is required in recipient map");
        }
        
        if (customerIdObj instanceof Long) {
            return (Long) customerIdObj;
        } else if (customerIdObj instanceof Integer) {
            return ((Integer) customerIdObj).longValue();
        } else if (customerIdObj instanceof String) {
            try {
                return Long.parseLong((String) customerIdObj);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid customer ID format: " + customerIdObj);
            }
        } else {
            throw new IllegalArgumentException("Unsupported customer ID type: " + customerIdObj.getClass());
        }
    }
    
    /**
     * Extract string value from map with null safety
     */
    private String extractString(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value != null ? value.toString().trim() : null;
    }
    
    /**
     * Parse full name into first and last name components
     */
    private String[] parseFullName(String fullName) {
        String firstName = "Unknown";
        String lastName = "";
        
        if (fullName != null && !fullName.trim().isEmpty()) {
            String[] nameParts = fullName.trim().split("\\s+");
            firstName = nameParts[0];
            if (nameParts.length > 1) {
                lastName = String.join(" ", java.util.Arrays.copyOfRange(nameParts, 1, nameParts.length));
            }
        }
        
        return new String[]{firstName, lastName};
    }
    
    /**
     * Validate email format
     */
    public boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email).matches();
    }
    
    /**
     * Validate phone number format
     */
    public boolean isValidPhoneNumber(String phoneNumber) {
        return phoneNumber == null || phoneNumber.trim().isEmpty() || 
               PHONE_PATTERN.matcher(phoneNumber.trim()).matches();
    }
    
    /**
     * Normalize phone number to E.164 format
     */
    public String normalizePhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            return null;
        }
        
        String normalized = phoneNumber.trim().replaceAll("[^+\\d]", "");
        
        // Add + prefix if not present and number doesn't start with 0
        if (!normalized.startsWith("+") && !normalized.startsWith("0")) {
            normalized = "+" + normalized;
        }
        
        return normalized;
    }
}