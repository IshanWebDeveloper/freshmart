package com.freshmart.repository;

import com.freshmart.model.K2635743_Customer;

import java.util.ArrayList;
import java.util.List;

/** Registered customers kept in memory in an ArrayList, looked up by NIC. */
public class K2635743_InMemoryCustomerRepository {

    private final List<K2635743_Customer> customers = new ArrayList<>();

    /** Adds the customer, or replaces the stored customer with the same NIC. */
    public void save(K2635743_Customer customer) {
        int index = indexOf(customer.getNic());
        if (index >= 0) {
            customers.set(index, customer);
        } else {
            customers.add(customer);
        }
    }

    /** The customer with this NIC, or null if there is none. */
    public K2635743_Customer findById(String nic) {
        int index = indexOf(nic);
        if (index < 0) {
            return null;
        }
        return customers.get(index);
    }

    public List<K2635743_Customer> findAll() {
        return new ArrayList<>(customers);
    }

    public boolean existsById(String nic) {
        return indexOf(nic) >= 0;
    }

    /** @return true if a customer was removed */
    public boolean deleteById(String nic) {
        int index = indexOf(nic);
        if (index < 0) {
            return false;
        }
        customers.remove(index);
        return true;
    }

    private int indexOf(String nic) {
        for (int i = 0; i < customers.size(); i++) {
            if (customers.get(i).getNic().equals(nic)) {
                return i;
            }
        }
        return -1;
    }
}
