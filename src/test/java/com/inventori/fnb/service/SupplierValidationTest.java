package com.inventori.fnb.service;

import com.inventori.fnb.repository.ItemBatchRepository;
import com.inventori.fnb.repository.ItemRepository;
import com.inventori.fnb.repository.SupplierRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SupplierValidationTest {
    @Mock ItemRepository items;
    @Mock SupplierRepository suppliers;
    @Mock ItemBatchRepository batches;
    @Mock InventoryService inventory;
    @InjectMocks MasterDataService service;

    @Test
    void rejectsTelephoneContainingNonDigits() {
        assertThrows(IllegalArgumentException.class,
                () -> service.createSupplier("Supplier", null, "0812ABC", "test@gmail.com", 0));
        verifyNoInteractions(suppliers);
    }

    @Test
    void rejectsTelephoneLongerThanFifteenDigits() {
        assertThrows(IllegalArgumentException.class,
                () -> service.createSupplier("Supplier", null, "1234567890123456", "test@gmail.com", 0));
        verifyNoInteractions(suppliers);
    }

    @Test
    void rejectsEmailOutsideGmailDomain() {
        assertThrows(IllegalArgumentException.class,
                () -> service.createSupplier("Supplier", null, "08123456789", "test@example.com", 0));
        verifyNoInteractions(suppliers);
    }

    @Test
    void acceptsFifteenDigitTelephoneAndGmailAddress() {
        when(suppliers.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        var supplier = service.createSupplier("Supplier", null, "123456789012345", "test@gmail.com", 3);
        assertEquals("123456789012345", supplier.getPhone());
        assertEquals("test@gmail.com", supplier.getEmail());
    }
}
