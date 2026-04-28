package com.fresh.store;

import com.fresh.entity.*;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class InMemoryStore {
    private final Map<String, Product> products = new ConcurrentHashMap<>();
    private final Map<String, ProductInventory> inventories = new ConcurrentHashMap<>();
    private final Map<String, PackagePlan> packagePlans = new ConcurrentHashMap<>();
    private final Map<String, PackageOrder> orders = new ConcurrentHashMap<>();
    private final Map<String, DeliveryOrder> deliveryOrders = new ConcurrentHashMap<>();
    private final Map<String, SubstitutionRecord> substitutions = new ConcurrentHashMap<>();
    private final Map<String, RefundRecord> refunds = new ConcurrentHashMap<>();
    private final Map<String, DailyStatistics> statistics = new ConcurrentHashMap<>();

    private final AtomicLong productIdCounter = new AtomicLong(1);
    private final AtomicLong inventoryIdCounter = new AtomicLong(1);
    private final AtomicLong packageIdCounter = new AtomicLong(1);
    private final AtomicLong orderIdCounter = new AtomicLong(1);
    private final AtomicLong deliveryIdCounter = new AtomicLong(1);
    private final AtomicLong substitutionIdCounter = new AtomicLong(1);
    private final AtomicLong refundIdCounter = new AtomicLong(1);
    private final AtomicLong statsIdCounter = new AtomicLong(1);

    public String generateProductId() {
        return "P" + String.format("%06d", productIdCounter.getAndIncrement());
    }

    public String generateInventoryId() {
        return "INV" + String.format("%06d", inventoryIdCounter.getAndIncrement());
    }

    public String generatePackageId() {
        return "PKG" + String.format("%06d", packageIdCounter.getAndIncrement());
    }

    public String generateOrderId() {
        return "ORD" + String.format("%06d", orderIdCounter.getAndIncrement());
    }

    public String generateDeliveryId() {
        return "DEL" + String.format("%06d", deliveryIdCounter.getAndIncrement());
    }

    public String generateSubstitutionId() {
        return "SUB" + String.format("%06d", substitutionIdCounter.getAndIncrement());
    }

    public String generateRefundId() {
        return "REF" + String.format("%06d", refundIdCounter.getAndIncrement());
    }

    public String generateStatsId() {
        return "ST" + String.format("%06d", statsIdCounter.getAndIncrement());
    }

    public Map<String, Product> getProducts() {
        return products;
    }

    public Map<String, ProductInventory> getInventories() {
        return inventories;
    }

    public Map<String, PackagePlan> getPackagePlans() {
        return packagePlans;
    }

    public Map<String, PackageOrder> getOrders() {
        return orders;
    }

    public Map<String, DeliveryOrder> getDeliveryOrders() {
        return deliveryOrders;
    }

    public Map<String, SubstitutionRecord> getSubstitutions() {
        return substitutions;
    }

    public Map<String, RefundRecord> getRefunds() {
        return refunds;
    }

    public Map<String, DailyStatistics> getStatistics() {
        return statistics;
    }

    public List<Product> getAllProducts() {
        return new ArrayList<>(products.values());
    }

    public List<ProductInventory> getAllInventories() {
        return new ArrayList<>(inventories.values());
    }

    public List<PackagePlan> getAllPackagePlans() {
        return new ArrayList<>(packagePlans.values());
    }

    public List<PackageOrder> getAllOrders() {
        return new ArrayList<>(orders.values());
    }

    public List<DeliveryOrder> getAllDeliveryOrders() {
        return new ArrayList<>(deliveryOrders.values());
    }

    public List<SubstitutionRecord> getAllSubstitutions() {
        return new ArrayList<>(substitutions.values());
    }

    public List<RefundRecord> getAllRefunds() {
        return new ArrayList<>(refunds.values());
    }

    public List<DailyStatistics> getAllStatistics() {
        return new ArrayList<>(statistics.values());
    }
}
