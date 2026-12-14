package com.microservice.Inventory.Service.Service;

import com.microservice.Inventory.Service.Model.Inventory;
import com.microservice.Inventory.Service.Repository.InventoryRepository;
import org.springframework.stereotype.Service;

@Service
public class InventoryService {

    private final InventoryRepository repository;

    public InventoryService(InventoryRepository repository) {
        this.repository = repository;
    }


    public Inventory addInventory(Inventory inventory) {

        return repository.save(inventory);
    }


    public Inventory checkStock(Long productId) {

        return repository.findByProductId(productId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Inventory not found for product: "
                                        + productId));
    }


    public Inventory reduceStock(Long productId, Integer quantity) {

        Inventory inventory = checkStock(productId);

        if (inventory.getQuantity() < quantity) {
            throw new RuntimeException("Insufficient stock!");
        }

        inventory.setQuantity(
                inventory.getQuantity() - quantity);

        return repository.save(inventory);
    }
}
