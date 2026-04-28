package com.fresh.service;

import com.fresh.entity.ProductInventory;
import com.fresh.store.InMemoryStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class InventoryService {

    @Autowired
    private InMemoryStore store;

    public List<ProductInventory> getAllInventories() {
        return store.getAllInventories();
    }

    public Optional<ProductInventory> getInventoryById(String id) {
        return Optional.ofNullable(store.getInventories().get(id));
    }

    public List<ProductInventory> getInventoriesByProductId(String productId) {
        return store.getAllInventories().stream()
                .filter(inv -> productId.equals(inv.getProductId()))
                .collect(Collectors.toList());
    }

    public List<ProductInventory> getAvailableInventories(String productId, LocalDate deliveryDate) {
        return store.getAllInventories().stream()
                .filter(inv -> productId.equals(inv.getProductId()))
                .filter(inv -> inv.getStatus() == ProductInventory.InventoryStatus.AVAILABLE)
                .filter(inv -> inv.getExpiryDate() == null || 
                        inv.getExpiryDate().isAfter(deliveryDate) || 
                        inv.getExpiryDate().isEqual(deliveryDate))
                .filter(inv -> inv.getQuantity().compareTo(BigDecimal.ZERO) > 0)
                .sorted((inv1, inv2) -> {
                    if (inv1.getExpiryDate() == null && inv2.getExpiryDate() == null) return 0;
                    if (inv1.getExpiryDate() == null) return 1;
                    if (inv2.getExpiryDate() == null) return -1;
                    return inv1.getExpiryDate().compareTo(inv2.getExpiryDate());
                })
                .collect(Collectors.toList());
    }

    public BigDecimal getAvailableQuantity(String productId, LocalDate deliveryDate) {
        return getAvailableInventories(productId, deliveryDate).stream()
                .map(ProductInventory::getQuantity)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public boolean checkInventoryAvailable(String productId, BigDecimal requiredQuantity, LocalDate deliveryDate) {
        BigDecimal available = getAvailableQuantity(productId, deliveryDate);
        return available.compareTo(requiredQuantity) >= 0;
    }

    public ProductInventory createInventory(ProductInventory inventory) {
        String id = store.generateInventoryId();
        inventory.setId(id);
        inventory.setStatus(ProductInventory.InventoryStatus.AVAILABLE);
        inventory.setCreateTime(LocalDate.now());
        inventory.setUpdateTime(LocalDate.now());
        store.getInventories().put(id, inventory);
        return inventory;
    }

    public Optional<ProductInventory> updateInventory(String id, ProductInventory inventoryDetails) {
        ProductInventory inventory = store.getInventories().get(id);
        if (inventory == null) {
            return Optional.empty();
        }
        
        inventory.setProductId(inventoryDetails.getProductId());
        inventory.setBatchNo(inventoryDetails.getBatchNo());
        inventory.setQuantity(inventoryDetails.getQuantity());
        inventory.setProductionDate(inventoryDetails.getProductionDate());
        inventory.setExpiryDate(inventoryDetails.getExpiryDate());
        inventory.setStatus(inventoryDetails.getStatus());
        inventory.setUpdateTime(LocalDate.now());
        
        return Optional.of(inventory);
    }

    public void reserveInventory(String productId, BigDecimal quantity, LocalDate deliveryDate) {
        BigDecimal remaining = quantity;
        List<ProductInventory> inventories = getAvailableInventories(productId, deliveryDate);
        
        for (ProductInventory inventory : inventories) {
            if (remaining.compareTo(BigDecimal.ZERO) <= 0) break;
            
            if (inventory.getQuantity().compareTo(remaining) >= 0) {
                inventory.setQuantity(inventory.getQuantity().subtract(remaining));
                if (inventory.getQuantity().compareTo(BigDecimal.ZERO) == 0) {
                    inventory.setStatus(ProductInventory.InventoryStatus.RESERVED);
                }
                remaining = BigDecimal.ZERO;
            } else {
                remaining = remaining.subtract(inventory.getQuantity());
                inventory.setQuantity(BigDecimal.ZERO);
                inventory.setStatus(ProductInventory.InventoryStatus.RESERVED);
            }
            
            inventory.setUpdateTime(LocalDate.now());
        }
    }

    public List<ProductInventory> getExpiredInventories(LocalDate checkDate) {
        return store.getAllInventories().stream()
                .filter(inv -> inv.getStatus() == ProductInventory.InventoryStatus.AVAILABLE)
                .filter(inv -> inv.getExpiryDate() != null)
                .filter(inv -> inv.getExpiryDate().isBefore(checkDate))
                .collect(Collectors.toList());
    }

    public void markAsExpired(String inventoryId) {
        ProductInventory inventory = store.getInventories().get(inventoryId);
        if (inventory != null) {
            inventory.setStatus(ProductInventory.InventoryStatus.EXPIRED);
            inventory.setUpdateTime(LocalDate.now());
        }
    }
}
