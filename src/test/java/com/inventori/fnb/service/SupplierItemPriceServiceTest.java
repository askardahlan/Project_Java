package com.inventori.fnb.service;

import com.inventori.fnb.entity.Item;
import com.inventori.fnb.entity.Supplier;
import com.inventori.fnb.repository.ItemRepository;
import com.inventori.fnb.repository.SupplierItemPriceRepository;
import com.inventori.fnb.repository.SupplierRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SupplierItemPriceServiceTest {
    @Mock SupplierItemPriceRepository prices;
    @Mock SupplierRepository suppliers;
    @Mock ItemRepository items;
    @InjectMocks SupplierItemPriceService service;

    @Test
    void storesPurchasePriceAgainstSupplierAndSkuWithoutChangingMasterPrice() {
        Supplier supplier = new Supplier("Supplier", null, null, "supplier@gmail.com", 1);
        Item item = new Item("SKU-1", "Barang", Item.Category.RAW_MATERIAL,
                "Pcs", "Pcs", BigDecimal.ONE, BigDecimal.ZERO, false);
        item.setUnitPrice(new BigDecimal("2500.00"));
        when(suppliers.findById(4L)).thenReturn(Optional.of(supplier));
        when(items.findById("SKU-1")).thenReturn(Optional.of(item));
        when(prices.findBySupplier_IdAndItem_Sku(4L, "SKU-1")).thenReturn(Optional.empty());
        when(prices.saveAndFlush(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var saved = service.setPrice(4L, "SKU-1", new BigDecimal("2100.00"));

        assertEquals(new BigDecimal("2100.00"), saved.getUnitPrice());
        assertEquals(new BigDecimal("2500.00"), item.getUnitPrice());
        assertSame(supplier, saved.getSupplier());
        assertSame(item, saved.getItem());
    }

    @Test
    void rejectsNegativeSupplierPrice() {
        Supplier supplier = new Supplier("Supplier", null, null, "supplier@gmail.com", 1);
        Item item = new Item("SKU-1", "Barang", Item.Category.RAW_MATERIAL,
                "Pcs", "Pcs", BigDecimal.ONE, BigDecimal.ZERO, false);
        when(suppliers.findById(4L)).thenReturn(Optional.of(supplier));
        when(items.findById("SKU-1")).thenReturn(Optional.of(item));
        assertThrows(IllegalArgumentException.class, () -> service.setPrice(4L, "SKU-1", BigDecimal.ONE.negate()));
        verify(prices, never()).saveAndFlush(any());
    }
}
