package com.freshmart.service;

import com.freshmart.exception.K2635743_NotFoundException;
import com.freshmart.exception.K2635743_ValidationException;
import com.freshmart.model.K2635743_Customer;
import com.freshmart.repository.K2635743_InMemoryCustomerRepository;
import com.freshmart.validation.K2635743_CustomerValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Customer registration and account maintenance, with the validation rules. */
class K2635743_CustomerServiceTest {

    private K2635743_CustomerService service;

    @BeforeEach
    void setUp() {
        service = new K2635743_CustomerService(new K2635743_InMemoryCustomerRepository(), new K2635743_CustomerValidator());
    }

    private K2635743_Customer registerNimal() {
        return service.register("200012345678", "Nimal Perera", "077 123 4567", "No. 12, Galle Road, Colombo 03",
                "nimal@example.com");
    }

    @Test
    void registerStoresTidiedDetails() {
        K2635743_Customer customer = registerNimal();
        assertEquals("0771234567", customer.getContactNumber());
        assertEquals(customer, service.findByNic("200012345678"));
    }

    @Test
    void oldNicFormatIsAcceptedInEitherCase() {
        assertEquals("912345678V", service.register("912345678v", "Kumari Silva", "+94712345678",
                "45 Temple Road, Kandy", "kumari@example.lk").getNic());
    }

    @Test
    void duplicateNicIsRejected() {
        registerNimal();
        assertThrows(K2635743_ValidationException.class, this::registerNimal);
    }

    @Test
    void invalidNicIsRejected() {
        assertThrows(K2635743_ValidationException.class, () -> service.register("12345", "Nimal Perera", "0771234567",
                "No. 12, Galle Road", "nimal@example.com"));
        assertThrows(K2635743_ValidationException.class, () -> service.register("12345678V", "Nimal Perera", "0771234567",
                "No. 12, Galle Road", "nimal@example.com"));
    }

    @Test
    void invalidNameContactAddressOrEmailIsRejected() {
        assertThrows(K2635743_ValidationException.class, () -> service.register("200012345678", "N1mal", "0771234567",
                "No. 12, Galle Road", "nimal@example.com"));
        assertThrows(K2635743_ValidationException.class, () -> service.register("200012345678", "Nimal", "077123456",
                "No. 12, Galle Road", "nimal@example.com"));
        assertThrows(K2635743_ValidationException.class, () -> service.register("200012345678", "Nimal", "0771234567",
                "No 1", "nimal@example.com"));
        assertThrows(K2635743_ValidationException.class, () -> service.register("200012345678", "Nimal", "0771234567",
                "No. 12, Galle Road", "nimal.example.com"));
    }

    @Test
    void addressOfMinimumAndMaximumLengthIsAccepted() {
        K2635743_CustomerValidator validator = new K2635743_CustomerValidator();
        assertEquals("No. 1", validator.checkDeliveryAddress("No. 1"));
        String longest = "a".repeat(K2635743_CustomerValidator.MAX_ADDRESS_LENGTH);
        assertEquals(longest, validator.checkDeliveryAddress(longest));
        assertThrows(K2635743_ValidationException.class, () -> validator.checkDeliveryAddress(longest + "a"));
    }

    @Test
    void updateChangesDetailsButKeepsNic() {
        registerNimal();
        K2635743_Customer updated = service.updateDetails("200012345678", "Nimal K. Perera", "0719876543",
                "22 Flower Road, Colombo 07", "nimal.p@example.com");
        assertEquals("Nimal K. Perera", updated.getFullName());
        assertEquals("22 Flower Road, Colombo 07", updated.getDeliveryAddress());
        assertEquals("200012345678", updated.getNic());
    }

    @Test
    void failedUpdateLeavesAccountUnchanged() {
        registerNimal();
        assertThrows(K2635743_ValidationException.class, () -> service.updateDetails("200012345678", "Nimal K. Perera",
                "0719876543", "22 Flower Road", "not-an-email"));
        assertEquals("Nimal Perera", service.findByNic("200012345678").getFullName());
    }

    @Test
    void unknownNicIsNotFound() {
        assertThrows(K2635743_NotFoundException.class, () -> service.findByNic("199912345678"));
    }
}
