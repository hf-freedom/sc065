package com.fresh.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ProductInventory {
    private String id;
    private String productId;
    private String batchNo;
    private BigDecimal quantity;
    private LocalDate productionDate;
    private LocalDate expiryDate;
    private InventoryStatus status;
    private LocalDate createTime;
    private LocalDate updateTime;

    public enum InventoryStatus {
        AVAILABLE,
        RESERVED,
        SOLD,
        EXPIRED,
        DAMAGED
    }
}
