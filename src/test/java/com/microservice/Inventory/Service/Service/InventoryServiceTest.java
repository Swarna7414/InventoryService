
package com.microservice.Inventory.Service.Service;

import com.microservice.Inventory.Service.Model.Inventory;
import com.microservice.Inventory.Service.Repository.InventoryRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private InventoryRepository repository;

    @InjectMocks
    private InventoryService service;

    private Inventory inventory;

    @BeforeEach
    void setUp() {
        inventory = new Inventory(1L, 101L, 100);
    }


    @Test
    void addInventoryTest() {

        when(repository.save(inventory))
                .thenReturn(inventory);

        Inventory result = service.addInventory(inventory);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(101L, result.getProductId());
        assertEquals(100, result.getQuantity());

        verify(repository, times(1)).save(inventory);
    }

    @Test
    void checkStockTest() {

        when(repository.findByProductId(101L))
                .thenReturn(Optional.of(inventory));

        Inventory result = service.checkStock(101L);

        assertNotNull(result);
        assertEquals(101L, result.getProductId());
        assertEquals(100, result.getQuantity());

        verify(repository, times(1)).findByProductId(101L);
    }


    @Test
    void checkStockNotFoundTest() {

        when(repository.findByProductId(999L))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.checkStock(999L)
        );

        assertEquals(
                "Inventory not found for product: 999",
                exception.getMessage()
        );

        verify(repository, times(1)).findByProductId(999L);
    }


    @Test
    void reduceStockTest() {

        when(repository.findByProductId(101L))
                .thenReturn(Optional.of(inventory));

        when(repository.save(inventory))
                .thenReturn(inventory);

        Inventory result = service.reduceStock(101L, 10);

        assertNotNull(result);
        assertEquals(101L, result.getProductId());
        assertEquals(90, result.getQuantity());

        verify(repository, times(1)).findByProductId(101L);
        verify(repository, times(1)).save(inventory);
    }


    @Test
    void reduceStockInsufficientQuantityTest() {

        when(repository.findByProductId(101L))
                .thenReturn(Optional.of(inventory));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.reduceStock(101L, 150)
        );

        assertEquals("Insufficient stock!", exception.getMessage());

        assertEquals(100, inventory.getQuantity());

        verify(repository, times(1)).findByProductId(101L);
        verify(repository, never()).save(any(Inventory.class));
    }

    @Test
    void reduceEntireStockTest() {

        when(repository.findByProductId(101L))
                .thenReturn(Optional.of(inventory));

        when(repository.save(inventory))
                .thenReturn(inventory);

        Inventory result = service.reduceStock(101L, 100);

        assertEquals(0, result.getQuantity());

        verify(repository, times(1)).save(inventory);
    }
}
