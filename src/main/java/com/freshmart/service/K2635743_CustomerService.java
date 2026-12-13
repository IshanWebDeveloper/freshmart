package com.freshmart.service;

import com.freshmart.exception.K2635743_NotFoundException;
import com.freshmart.exception.K2635743_ValidationException;
import com.freshmart.model.K2635743_Customer;
import com.freshmart.repository.K2635743_InMemoryCustomerRepository;
import com.freshmart.validation.K2635743_CustomerValidator;

/** Customer registration and account maintenance. */
public class K2635743_CustomerService {

    private final K2635743_InMemoryCustomerRepository customers;
    private final K2635743_CustomerValidator validator;

    public K2635743_CustomerService(K2635743_InMemoryCustomerRepository customers, K2635743_CustomerValidator validator) {
        this.customers = customers;
        this.validator = validator;
    }

    public K2635743_Customer register(String nic, String fullName, String contactNumber, String deliveryAddress,
                                      String email) {
        String checkedNic = validator.checkNic(nic);
        if (customers.existsById(checkedNic)) {
            throw new K2635743_ValidationException("A customer with NIC " + checkedNic + " is already registered");
        }
        K2635743_Customer customer = new K2635743_Customer(checkedNic,
                validator.checkFullName(fullName),
                validator.checkContactNumber(contactNumber),
                validator.checkDeliveryAddress(deliveryAddress),
                validator.checkEmail(email));
        customers.save(customer);
        return customer;
    }

    public K2635743_Customer updateDetails(String nic, String fullName, String contactNumber, String deliveryAddress,
                                           String email) {
        K2635743_Customer customer = findByNic(nic);
        // Every field is checked before any is changed, so a bad value leaves the account as it was.
        String checkedName = validator.checkFullName(fullName);
        String checkedContact = validator.checkContactNumber(contactNumber);
        String checkedAddress = validator.checkDeliveryAddress(deliveryAddress);
        String checkedEmail = validator.checkEmail(email);
        customer.updateDetails(checkedName, checkedContact, checkedAddress, checkedEmail);
        return customer;
    }

    public K2635743_Customer findByNic(String nic) {
        String checkedNic = validator.checkNic(nic);
        K2635743_Customer customer = customers.findById(checkedNic);
        if (customer == null) {
            throw new K2635743_NotFoundException("No customer is registered with NIC " + checkedNic);
        }
        return customer;
    }
}
