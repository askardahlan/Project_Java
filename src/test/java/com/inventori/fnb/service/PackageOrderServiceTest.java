package com.inventori.fnb.service;

import com.inventori.fnb.entity.Item;
import com.inventori.fnb.entity.MenuPackage;
import com.inventori.fnb.repository.CashierTransactionRepository;
import com.inventori.fnb.repository.MenuPackageRepository;
import com.inventori.fnb.repository.StockMovementRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PackageOrderServiceTest {
    @Mock InventoryService inventory;
    @Mock MenuPackageRepository packages;
    @Mock CashierTransactionRepository transactions;
    @Mock StockMovementRepository movements;
    @InjectMocks PackageOrderService service;

    @Test
    void assignsDatabaseIdBasedReceiptAndUsesItForStockMovements() throws Exception {
        MenuPackage recipe = new MenuPackage("Menu uji");
        Item item = new Item("SKU-1", "Barang uji", Item.Category.RAW_MATERIAL,
                "Pcs", "Pcs", BigDecimal.ONE, BigDecimal.ZERO, false);
        recipe.addComponent(new com.inventori.fnb.entity.PackageComponent(item, BigDecimal.ONE));
        when(packages.findByIdWithComponents(7L)).thenReturn(Optional.of(recipe));
        when(transactions.saveAndFlush(any())).thenAnswer(invocation -> {
            var tx = invocation.<com.inventori.fnb.entity.CashierTransaction>getArgument(0);
            Field id = tx.getClass().getDeclaredField("id");
            id.setAccessible(true);
            id.set(tx, 42L);
            return tx;
        });
        when(inventory.consumeRecipe(eq(7L), any(), anyString())).thenReturn(List.of());

        var result = service.processOrder(7L, new BigDecimal("2"), "12");

        assertTrue(Pattern.matches("TRX-\\d{8}-00000042", result.getNomorStruk()));
        verify(inventory).consumeRecipe(eq(7L), eq(new BigDecimal("2")), eq(result.getNomorStruk()));
        verify(transactions, times(2)).saveAndFlush(any());
    }

    @Test
    void rejectsBlankTableBeforePersisting() {
        assertThrows(IllegalArgumentException.class,
                () -> service.processOrder(7L, BigDecimal.ONE, " "));
        verifyNoInteractions(transactions);
    }
}
