package com.inventori.fnb.service;

import com.inventori.fnb.entity.Role;
import com.inventori.fnb.repository.RoleRepository;
import com.inventori.fnb.repository.SupplierRepository;
import com.inventori.fnb.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SupplierUserLinkTest {
    @Mock UserRepository users;
    @Mock RoleRepository roles;
    @Mock SupplierRepository suppliers;
    @Mock PasswordEncoder passwordEncoder;

    @Test
    void supplierRoleCannotBeCreatedWithoutSupplierLink() {
        when(users.existsByUsername("portal.supplier")).thenReturn(false);
        when(roles.findById(5L)).thenReturn(Optional.of(new Role("ROLE_SUPPLIER", "Supplier")));
        var service = new UserAdministrationService(users, roles, suppliers, passwordEncoder);

        assertThrows(IllegalArgumentException.class,
                () -> service.createUser("portal.supplier", "Passw0rd!", 5L));

        verifyNoInteractions(suppliers, passwordEncoder);
        verify(users, never()).saveAndFlush(any());
    }
}
