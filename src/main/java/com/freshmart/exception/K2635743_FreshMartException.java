package com.freshmart.exception;

/**
 * Base type for every error the application reports to the user.
 * It is unchecked, so the menus can catch it in one place and print its message.
 */
public abstract class K2635743_FreshMartException extends RuntimeException {

    protected K2635743_FreshMartException(String message) {
        super(message);
    }
}
