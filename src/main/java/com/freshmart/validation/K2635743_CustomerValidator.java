package com.freshmart.validation;

import com.freshmart.exception.K2635743_ValidationException;

/** Checks customer details and returns them tidied up (trimmed, NIC in upper case). */
public class K2635743_CustomerValidator {

    /** Old Sri Lankan NIC: 9 digits then V or X, for example 912345678V. */
    private static final String OLD_NIC = "\\d{9}[VX]";
    /** New Sri Lankan NIC: 12 digits, for example 200012345678. */
    private static final String NEW_NIC = "\\d{12}";
    /** Letters, spaces, full stops, apostrophes and hyphens, starting with a letter. */
    private static final String NAME = "[A-Za-z][A-Za-z .'-]*";
    /** Sri Lankan number: 0 and 9 digits, or +94 and 9 digits. */
    private static final String PHONE = "(0|\\+94)\\d{9}";
    private static final String EMAIL = "[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}";

    public static final int MAX_NAME_LENGTH = 100;
    public static final int MIN_ADDRESS_LENGTH = 5;
    public static final int MAX_ADDRESS_LENGTH = 200;

    public String checkNic(String value) {
        String nic = requireText(value, "NIC").toUpperCase();
        if (!nic.matches(OLD_NIC) && !nic.matches(NEW_NIC)) {
            throw new K2635743_ValidationException(
                    "NIC must be 9 digits followed by V or X (old format) or 12 digits (new format)");
        }
        return nic;
    }

    public String checkFullName(String value) {
        String name = requireText(value, "Full name");
        if (name.length() > MAX_NAME_LENGTH) {
            throw new K2635743_ValidationException("Full name can be at most " + MAX_NAME_LENGTH + " characters");
        }
        if (!name.matches(NAME)) {
            throw new K2635743_ValidationException(
                    "Full name can contain only letters, spaces, full stops, apostrophes and hyphens");
        }
        return name;
    }

    /** Spaces and hyphens are allowed while typing and removed, so 077 123-4567 becomes 0771234567. */
    public String checkContactNumber(String value) {
        String phone = requireText(value, "Contact number").replace(" ", "").replace("-", "");
        if (!phone.matches(PHONE)) {
            throw new K2635743_ValidationException(
                    "Contact number must be 10 digits starting with 0, or +94 followed by 9 digits");
        }
        return phone;
    }

    public String checkDeliveryAddress(String value) {
        String address = requireText(value, "Delivery address");
        if (address.length() < MIN_ADDRESS_LENGTH) {
            throw new K2635743_ValidationException(
                    "Delivery address must be at least " + MIN_ADDRESS_LENGTH + " characters");
        }
        if (address.length() > MAX_ADDRESS_LENGTH) {
            throw new K2635743_ValidationException(
                    "Delivery address can be at most " + MAX_ADDRESS_LENGTH + " characters");
        }
        return address;
    }

    public String checkEmail(String value) {
        String email = requireText(value, "Email");
        if (!email.matches(EMAIL)) {
            throw new K2635743_ValidationException("'" + email + "' is not a valid email address");
        }
        return email;
    }

    private String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new K2635743_ValidationException(fieldName + " is required");
        }
        return value.trim();
    }
}
