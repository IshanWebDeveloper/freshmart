package com.freshmart.model;

/** The store administrator, who manages products and dispatches orders. */
public class K2635743_Admin extends K2635743_Person {

    private final String username;
    private final String password;

    public K2635743_Admin(String username, String fullName, String password) {
        super(fullName);
        this.username = requireText(username, "Username");
        this.password = requireText(password, "Password");
    }

    public String getUsername() {
        return username;
    }

    public boolean isPasswordCorrect(String attempt) {
        return password.equals(attempt);
    }

    @Override
    public String getId() {
        return username;
    }

    @Override
    public String getRole() {
        return "Admin";
    }
}
