package com.fresh.config;

import com.fresh.entity.*;
import com.fresh.store.InMemoryStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private InMemoryStore store;

    @Override
    public void run(String... args) {
        initializeProducts();
        initializeInventories();
        initializePackages();
    }

    private void initializeProducts() {
        List<Product> products = Arrays.asList(
            createProduct("有机白菜", "蔬菜", new BigDecimal("3.5"), "斤", Product.WeighingType.WEIGHED, 7, Arrays.asList("P000002", "P000003")),
            createProduct("普通白菜", "蔬菜", new BigDecimal("2.0"), "斤", Product.WeighingType.WEIGHED, 5, Arrays.asList("P000001", "P000003")),
            createProduct("娃娃菜", "蔬菜", new BigDecimal("5.0"), "斤", Product.WeighingType.WEIGHED, 10, Arrays.asList("P000001", "P000002")),
            createProduct("西红柿", "蔬菜", new BigDecimal("4.5"), "斤", Product.WeighingType.WEIGHED, 5, Arrays.asList("P000005")),
            createProduct("圣女果", "水果", new BigDecimal("8.0"), "斤", Product.WeighingType.WEIGHED, 7, Arrays.asList("P000004")),
            createProduct("黄瓜", "蔬菜", new BigDecimal("3.0"), "斤", Product.WeighingType.WEIGHED, 5, Arrays.asList("P000007")),
            createProduct("丝瓜", "蔬菜", new BigDecimal("5.5"), "斤", Product.WeighingType.WEIGHED, 5, Arrays.asList("P000006")),
            createProduct("苹果", "水果", new BigDecimal("6.0"), "斤", Product.WeighingType.WEIGHED, 10, Arrays.asList("P000009")),
            createProduct("梨", "水果", new BigDecimal("4.0"), "斤", Product.WeighingType.WEIGHED, 10, Arrays.asList("P000008")),
            createProduct("鸡蛋", "蛋类", new BigDecimal("8.0"), "盒", Product.WeighingType.FIXED, 30, Arrays.asList("P000011")),
            createProduct("鸭蛋", "蛋类", new BigDecimal("12.0"), "盒", Product.WeighingType.FIXED, 30, Arrays.asList("P000010")),
            createProduct("牛奶", "乳制品", new BigDecimal("15.0"), "盒", Product.WeighingType.FIXED, 180, Arrays.asList("P000013")),
            createProduct("酸奶", "乳制品", new BigDecimal("12.0"), "盒", Product.WeighingType.FIXED, 180, Arrays.asList("P000012")),
            createProduct("猪肉", "肉类", new BigDecimal("25.0"), "斤", Product.WeighingType.WEIGHED, 3, Arrays.asList("P000015")),
            createProduct("牛肉", "肉类", new BigDecimal("45.0"), "斤", Product.WeighingType.WEIGHED, 3, Arrays.asList("P000014")),
            createProduct("鲫鱼", "水产", new BigDecimal("18.0"), "斤", Product.WeighingType.WEIGHED, 2, Arrays.asList("P000017")),
            createProduct("鲤鱼", "水产", new BigDecimal("12.0"), "斤", Product.WeighingType.WEIGHED, 2, Arrays.asList("P000016"))
        );

        for (int i = 0; i < products.size(); i++) {
            Product p = products.get(i);
            p.setId("P" + String.format("%06d", i + 1));
            store.getProducts().put(p.getId(), p);
        }
    }

    private Product createProduct(String name, String category, BigDecimal price, String unit, 
                                   Product.WeighingType weighingType, int shelfLifeDays, 
                                   List<String> alternativeProductIds) {
        Product product = new Product();
        product.setName(name);
        product.setCategory(category);
        product.setPrice(price);
        product.setUnit(unit);
        product.setWeighingType(weighingType);
        product.setShelfLifeDays(shelfLifeDays);
        product.setAlternativeProductIds(alternativeProductIds);
        product.setCreateTime(LocalDate.now());
        product.setUpdateTime(LocalDate.now());
        return product;
    }

    private void initializeInventories() {
        LocalDate today = LocalDate.now();
        
        List<ProductInventory> inventories = Arrays.asList(
            createInventory("P000001", "B2026042801", new BigDecimal("100.0"), today.minusDays(1), today.plusDays(6)),
            createInventory("P000002", "B2026042802", new BigDecimal("80.0"), today.minusDays(2), today.plusDays(3)),
            createInventory("P000003", "B2026042803", new BigDecimal("50.0"), today, today.plusDays(9)),
            createInventory("P000004", "B2026042804", new BigDecimal("60.0"), today.minusDays(1), today.plusDays(4)),
            createInventory("P000005", "B2026042805", new BigDecimal("40.0"), today, today.plusDays(6)),
            createInventory("P000006", "B2026042806", new BigDecimal("70.0"), today.minusDays(1), today.plusDays(4)),
            createInventory("P000007", "B2026042807", new BigDecimal("30.0"), today, today.plusDays(4)),
            createInventory("P000008", "B2026042808", new BigDecimal("120.0"), today.minusDays(2), today.plusDays(8)),
            createInventory("P000009", "B2026042809", new BigDecimal("90.0"), today.minusDays(1), today.plusDays(9)),
            createInventory("P000010", "B2026042810", new BigDecimal("200"), today.minusDays(5), today.plusDays(25)),
            createInventory("P000011", "B2026042811", new BigDecimal("150"), today.minusDays(3), today.plusDays(27)),
            createInventory("P000012", "B2026042812", new BigDecimal("100"), today.minusDays(10), today.plusDays(170)),
            createInventory("P000013", "B2026042813", new BigDecimal("120"), today.minusDays(5), today.plusDays(175)),
            createInventory("P000014", "B2026042814", new BigDecimal("50.0"), today, today.plusDays(2)),
            createInventory("P000015", "B2026042815", new BigDecimal("30.0"), today, today.plusDays(2)),
            createInventory("P000016", "B2026042816", new BigDecimal("40.0"), today, today.plusDays(1)),
            createInventory("P000017", "B2026042817", new BigDecimal("35.0"), today, today.plusDays(1))
        );

        for (ProductInventory inv : inventories) {
            inv.setId(store.generateInventoryId());
            store.getInventories().put(inv.getId(), inv);
        }
    }

    private ProductInventory createInventory(String productId, String batchNo, BigDecimal quantity,
                                              LocalDate productionDate, LocalDate expiryDate) {
        ProductInventory inventory = new ProductInventory();
        inventory.setProductId(productId);
        inventory.setBatchNo(batchNo);
        inventory.setQuantity(quantity);
        inventory.setProductionDate(productionDate);
        inventory.setExpiryDate(expiryDate);
        inventory.setStatus(ProductInventory.InventoryStatus.AVAILABLE);
        inventory.setCreateTime(LocalDate.now());
        inventory.setUpdateTime(LocalDate.now());
        return inventory;
    }

    private void initializePackages() {
        PackagePlan weeklyPackage = createWeeklyPackage();
        PackagePlan monthlyPackage = createMonthlyPackage();
        
        store.getPackagePlans().put(weeklyPackage.getId(), weeklyPackage);
        store.getPackagePlans().put(monthlyPackage.getId(), monthlyPackage);
    }

    private PackagePlan createWeeklyPackage() {
        PackagePlan pkg = new PackagePlan();
        pkg.setId(store.generatePackageId());
        pkg.setName("周卡生鲜套餐");
        pkg.setType(PackagePlan.PackageType.WEEKLY);
        pkg.setDeliveryCount(2);
        pkg.setOriginalPrice(new BigDecimal("198.00"));
        pkg.setDiscountPrice(new BigDecimal("168.00"));
        pkg.setDescription("每周配送2次，包含新鲜蔬菜、水果、蛋类和肉类");
        pkg.setStatus(PackagePlan.PackageStatus.ACTIVE);
        pkg.setCreateTime(LocalDate.now());
        pkg.setUpdateTime(LocalDate.now());

        List<PackagePlan.DeliveryDayPlan> dayPlans = new ArrayList<>();
        
        PackagePlan.DeliveryDayPlan day1 = new PackagePlan.DeliveryDayPlan();
        day1.setDayNumber(1);
        day1.setItems(Arrays.asList(
            createPackageItem("P000001", "有机白菜", new BigDecimal("2.0"), new BigDecimal("15.0")),
            createPackageItem("P000004", "西红柿", new BigDecimal("1.5"), new BigDecimal("10.0")),
            createPackageItem("P000008", "苹果", new BigDecimal("2.0"), new BigDecimal("20.0")),
            createPackageItem("P000010", "鸡蛋", new BigDecimal("1.0"), new BigDecimal("15.0")),
            createPackageItem("P000014", "猪肉", new BigDecimal("1.0"), new BigDecimal("35.0"))
        ));
        
        PackagePlan.DeliveryDayPlan day2 = new PackagePlan.DeliveryDayPlan();
        day2.setDayNumber(2);
        day2.setItems(Arrays.asList(
            createPackageItem("P000006", "黄瓜", new BigDecimal("1.5"), new BigDecimal("8.0")),
            createPackageItem("P000003", "娃娃菜", new BigDecimal("2.0"), new BigDecimal("12.0")),
            createPackageItem("P000009", "梨", new BigDecimal("2.0"), new BigDecimal("15.0")),
            createPackageItem("P000012", "牛奶", new BigDecimal("1.0"), new BigDecimal("18.0")),
            createPackageItem("P000016", "鲫鱼", new BigDecimal("1.0"), new BigDecimal("25.0"))
        ));

        dayPlans.add(day1);
        dayPlans.add(day2);
        pkg.setDeliveryDayPlans(dayPlans);
        
        return pkg;
    }

    private PackagePlan createMonthlyPackage() {
        PackagePlan pkg = new PackagePlan();
        pkg.setId(store.generatePackageId());
        pkg.setName("月卡生鲜套餐");
        pkg.setType(PackagePlan.PackageType.MONTHLY);
        pkg.setDeliveryCount(8);
        pkg.setOriginalPrice(new BigDecimal("792.00"));
        pkg.setDiscountPrice(new BigDecimal("598.00"));
        pkg.setDescription("每月配送8次，每周2次，包含新鲜蔬菜、水果、蛋类、肉类和水产");
        pkg.setStatus(PackagePlan.PackageStatus.ACTIVE);
        pkg.setCreateTime(LocalDate.now());
        pkg.setUpdateTime(LocalDate.now());

        List<PackagePlan.DeliveryDayPlan> dayPlans = new ArrayList<>();
        
        for (int i = 1; i <= 8; i++) {
            PackagePlan.DeliveryDayPlan dayPlan = new PackagePlan.DeliveryDayPlan();
            dayPlan.setDayNumber(i);
            
            if (i % 2 == 1) {
                dayPlan.setItems(Arrays.asList(
                    createPackageItem("P000001", "有机白菜", new BigDecimal("2.0"), new BigDecimal("15.0")),
                    createPackageItem("P000004", "西红柿", new BigDecimal("1.5"), new BigDecimal("10.0")),
                    createPackageItem("P000008", "苹果", new BigDecimal("2.0"), new BigDecimal("20.0")),
                    createPackageItem("P000010", "鸡蛋", new BigDecimal("1.0"), new BigDecimal("15.0")),
                    createPackageItem("P000014", "猪肉", new BigDecimal("1.0"), new BigDecimal("35.0"))
                ));
            } else {
                dayPlan.setItems(Arrays.asList(
                    createPackageItem("P000006", "黄瓜", new BigDecimal("1.5"), new BigDecimal("8.0")),
                    createPackageItem("P000003", "娃娃菜", new BigDecimal("2.0"), new BigDecimal("12.0")),
                    createPackageItem("P000009", "梨", new BigDecimal("2.0"), new BigDecimal("15.0")),
                    createPackageItem("P000012", "牛奶", new BigDecimal("1.0"), new BigDecimal("18.0")),
                    createPackageItem("P000016", "鲫鱼", new BigDecimal("1.0"), new BigDecimal("25.0"))
                ));
            }
            
            dayPlans.add(dayPlan);
        }
        
        pkg.setDeliveryDayPlans(dayPlans);
        return pkg;
    }

    private PackagePlan.PackageItem createPackageItem(String productId, String productName, 
                                                    BigDecimal estimatedWeight, BigDecimal estimatedPrice) {
        PackagePlan.PackageItem item = new PackagePlan.PackageItem();
        item.setProductId(productId);
        item.setProductName(productName);
        item.setEstimatedQuantity(new BigDecimal("1.0"));
        item.setEstimatedWeight(estimatedWeight);
        item.setEstimatedPrice(estimatedPrice);
        return item;
    }
}
