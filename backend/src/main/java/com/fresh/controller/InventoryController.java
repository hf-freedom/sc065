package com.fresh.controller;

import com.fresh.entity.ProductInventory;
import com.fresh.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/inventories")
@CrossOrigin(origins = "*")
public class InventoryController {

    @Autowired
    private InventoryService inventoryService;

    @GetMapping
    public List<ProductInventory> getAllInventories() {
        return inventoryService.getAllInventories();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductInventory> getInventoryById(@PathVariable String id) {
        return inventoryService.getInventoryById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/product/{productId}")
    public List<ProductInventory> getInventoriesByProductId(@PathVariable String productId) {
        return inventoryService.getInventoriesByProductId(productId);
    }

    @GetMapping("/product/{productId}/available")
    public List<ProductInventory> getAvailableInventories(
            @PathVariable String productId,
            @RequestParam(required = false) String deliveryDate) {
        LocalDate date = deliveryDate != null ? LocalDate.parse(deliveryDate) : LocalDate.now();
        return inventoryService.getAvailableInventories(productId, date);
    }

    @GetMapping("/product/{productId}/quantity")
    public BigDecimal getAvailableQuantity(
            @PathVariable String productId,
            @RequestParam(required = false) String deliveryDate) {
        LocalDate date = deliveryDate != null ? LocalDate.parse(deliveryDate) : LocalDate.now();
        return inventoryService.getAvailableQuantity(productId, date);
    }

    @GetMapping("/check")
    public boolean checkInventoryAvailable(
            @RequestParam String productId,
            @RequestParam BigDecimal requiredQuantity,
            @RequestParam(required = false) String deliveryDate) {
        LocalDate date = deliveryDate != null ? LocalDate.parse(deliveryDate) : LocalDate.now();
        return inventoryService.checkInventoryAvailable(productId, requiredQuantity, date);
    }

    @PostMapping
    public ProductInventory createInventory(@RequestBody ProductInventory inventory) {
        return inventoryService.createInventory(inventory);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductInventory> updateInventory(
            @PathVariable String id,
            @RequestBody ProductInventory inventoryDetails) {
        return inventoryService.updateInventory(id, inventoryDetails)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
