package com.freshmart.exception;

/** Thrown when an order breaks a business rule, or an order status change is not allowed. */
public class K2635743_OrderException extends K2635743_FreshMartException {

    public K2635743_OrderException(String message) {
        super(message);
    }
}
