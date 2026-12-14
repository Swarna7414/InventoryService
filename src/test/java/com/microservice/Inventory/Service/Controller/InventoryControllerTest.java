
package com.microservice.Inventory.Service.Controller;

import com.microservice.Inventory.Service.Model.Inventory;
import com.microservice.Inventory.Service.Service.InventoryService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryControllerTest {

    @Mock
    private InventoryService service;

    @InjectMocks
    private InventoryController controller;

    private Inventory inventory;

    @BeforeEach
    void setUp() {
        inventory = new Inventory();

        // Update these fields according to your Inventory model
        // Example:
        // inventory.setProductId(1L);
        // inventory.setQuantity(100);
    }

    // Test 1: Check inventory endpoint
    @Test
    void checkingInventoryTest() {

        ResponseEntity<String> response =
                controller.checkingInventory();

        assertEquals(200, response.getStatusCode().value());
        assertEquals("This is working", response.getBody());
    }

    // Test 2: Add inventory
    @Test
    void addInventoryTest() {

        when(service.addInventory(inventory))
                .thenReturn(inventory);

        Inventory result = controller.addInventory(inventory);

        assertNotNull(result);
        assertEquals(inventory, result);

        verify(service, times(1)).addInventory(inventory);
    }

    // Test 3: Check stock
    @Test
    void checkStockTest() {

        Long productId = 1L;

        when(service.checkStock(productId))
                .thenReturn(inventory);

        Inventory result = controller.checkStock(productId);

        assertNotNull(result);
        assertEquals(inventory, result);

        verify(service, times(1)).checkStock(productId);
    }

    // Test 4: Reduce stock
    @Test
    void reduceStockTest() {

        Long productId = 1L;
        Integer quantity = 10;

        when(service.reduceStock(productId, quantity))
                .thenReturn(inventory);

        Inventory result =
                controller.reduceStock(productId, quantity);

        assertNotNull(result);
        assertEquals(inventory, result);

        verify(service, times(1))
                .reduceStock(productId, quantity);
    }
}
