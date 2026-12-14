
package com.microservice.Inventory.Service.Model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InventoryTest {

    @Test
    void noArgsConstructorTest() {

        Inventory inventory = new Inventory();

        assertNotNull(inventory);
        assertNull(inventory.getId());
        assertNull(inventory.getProductId());
        assertNull(inventory.getQuantity());
    }


    @Test
    void allArgsConstructorTest() {

        Inventory inventory = new Inventory(1L, 101L, 100);

        assertEquals(1L, inventory.getId());
        assertEquals(101L, inventory.getProductId());
        assertEquals(100, inventory.getQuantity());
    }


    @Test
    void getterAndSetterTest() {

        Inventory inventory = new Inventory();

        inventory.setId(2L);
        inventory.setProductId(102L);
        inventory.setQuantity(200);

        assertEquals(2L, inventory.getId());
        assertEquals(102L, inventory.getProductId());
        assertEquals(200, inventory.getQuantity());
    }

    @Test
    void updateInventoryQuantityTest() {

        Inventory inventory = new Inventory(1L, 101L, 100);

        inventory.setQuantity(90);

        assertEquals(90, inventory.getQuantity());
    }


    @Test
    void updateProductIdTest() {

        Inventory inventory = new Inventory(1L, 101L, 100);

        inventory.setProductId(105L);

        assertEquals(105L, inventory.getProductId());
    }
}
