package com.inventori.fnb.service;

import com.inventori.fnb.entity.Item;
import com.inventori.fnb.entity.Role;
import com.inventori.fnb.entity.User;
import com.inventori.fnb.repository.ItemRepository;
import com.inventori.fnb.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LowStockEmailServiceTest {
    @Mock ItemRepository items;
    @Mock UserRepository users;
    @Mock ResendEmailService resend;

    @Test
    void criticalStockEmailGoesToInventoryRolesAndExcludesSuppliers() {
        Item item = mock(Item.class);
        when(item.getSku()).thenReturn("RAW-1");
        when(item.getName()).thenReturn("Coffee beans");
        when(item.getBaseUnit()).thenReturn("g");
        when(item.getCurrentStock()).thenReturn(new BigDecimal("2"));
        when(item.getMinimumStock()).thenReturn(new BigDecimal("5"));
        when(items.findById("RAW-1")).thenReturn(Optional.of(item));
        when(resend.isConfigured()).thenReturn(true);
        User admin = user("admin@example.com", "ROLE_SUPER_ADMIN");
        User supplier = user("supplier@example.com", "ROLE_SUPPLIER");
        when(users.findAllByOrderByUsernameAsc()).thenReturn(List.of(admin, supplier));
        LowStockEmailService service = new LowStockEmailService(items, users, resend, "");

        service.sendLowStockWarning("RAW-1");

        verify(resend).send(eq("admin@example.com"), contains("stok kritis"), anyString());
        verify(resend, never()).send(eq("supplier@example.com"), anyString(), anyString());
    }

    @Test
    void doesNotSendIfStockIsAboveMinimum() {
        Item item = mock(Item.class);
        when(item.getCurrentStock()).thenReturn(new BigDecimal("6"));
        when(item.getMinimumStock()).thenReturn(new BigDecimal("5"));
        when(items.findById("RAW-1")).thenReturn(Optional.of(item));
        LowStockEmailService service = new LowStockEmailService(items, users, resend, "");

        assertThrows(IllegalStateException.class, () -> service.sendLowStockWarning("RAW-1"));
        verifyNoInteractions(resend);
    }

    private User user(String email, String role) {
        User user = mock(User.class);
        when(user.isEnabled()).thenReturn(true);
        when(user.getEmail()).thenReturn(email);
        when(user.getRoles()).thenReturn(Set.of(new Role(role, role)));
        return user;
    }
}
