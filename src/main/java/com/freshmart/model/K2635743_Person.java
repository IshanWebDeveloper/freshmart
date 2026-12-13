package com.freshmart.model;

import com.freshmart.exception.K2635743_ValidationException;

/** Common parent of every person who uses the system: customers and administrators. */
public abstract class K2635743_Person {

    private String fullName;

    protected K2635743_Person(String fullName) {
        this.fullName = requireText(fullName, "Full name");
    }

    public String getFullName() {
        return fullName;
    }

    protected void setFullName(String fullName) {
        this.fullName = requireText(fullName, "Full name");
    }

    /** The identifier a person is looked up by: NIC for a customer, username for an administrator. */
    public abstract String getId();

    public abstract String getRole();

    protected static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new K2635743_ValidationException(fieldName + " is required");
        }
        return value.trim();
    }

    @Override
    public String toString() {
        return getRole() + " " + fullName + " (" + getId() + ")";
    }
}
