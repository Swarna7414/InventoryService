package com.microservice.Inventory.Service.Controller;

import com.microservice.Inventory.Service.Model.Inventory;
import com.microservice.Inventory.Service.Service.InventoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {
    private final InventoryService service;

    public InventoryController(InventoryService service) {
        this.service = service;
    }


    @GetMapping("/inventory/check")
    public ResponseEntity<String> checkingInventory(){
        return ResponseEntity.ok("This is working");
    }

    @PostMapping
    public Inventory addInventory(
            @RequestBody Inventory inventory) {

        return service.addInventory(inventory);
    }


    @GetMapping("/{productId}")
    public Inventory checkStock(
            @PathVariable Long productId) {

        return service.checkStock(productId);
    }


    @PutMapping("/{productId}/reduce")
    public Inventory reduceStock(
            @PathVariable Long productId,
            @RequestParam Integer quantity) {

        return service.reduceStock(productId, quantity);
    }
}