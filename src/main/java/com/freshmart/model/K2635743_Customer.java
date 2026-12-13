package com.freshmart.model;

import java.util.LinkedList;
import java.util.List;

/**
 * A registered customer, identified by NIC. The customer also keeps an inbox of
 * order status messages, which the Observer pattern fills in.
 * <p>
 * The inbox is a LinkedList because every new message goes to the front (newest first):
 * adding at the front of a LinkedList takes the same time however long the inbox is,
 * whereas an ArrayList would have to shift every existing message along by one.
 */
public class K2635743_Customer extends K2635743_Person {

    private final String nic;
    private String contactNumber;
    private String deliveryAddress;
    private String email;
    private final LinkedList<String> notifications = new LinkedList<>();

    public K2635743_Customer(String nic, String fullName, String contactNumber, String deliveryAddress, String email) {
        super(fullName);
        this.nic = requireText(nic, "NIC");
        this.contactNumber = requireText(contactNumber, "Contact number");
        this.deliveryAddress = requireText(deliveryAddress, "Delivery address");
        this.email = requireText(email, "Email");
    }

    public String getNic() {
        return nic;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public String getEmail() {
        return email;
    }

    /** Replaces every editable detail at once. The NIC cannot change because it identifies the customer. */
    public void updateDetails(String fullName, String contactNumber, String deliveryAddress, String email) {
        String newContact = requireText(contactNumber, "Contact number");
        String newAddress = requireText(deliveryAddress, "Delivery address");
        String newEmail = requireText(email, "Email");
        setFullName(fullName);
        this.contactNumber = newContact;
        this.deliveryAddress = newAddress;
        this.email = newEmail;
    }

    /** Puts the message at the front of the inbox, so the newest message is always first. */
    public void addNotification(String message) {
        notifications.addFirst(requireText(message, "Notification"));
    }

    /** A copy of the inbox, newest message first. */
    public List<String> getNotifications() {
        return new LinkedList<>(notifications);
    }

    @Override
    public String getId() {
        return nic;
    }

    @Override
    public String getRole() {
        return "Customer";
    }
}
