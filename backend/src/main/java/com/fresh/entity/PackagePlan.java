package com.fresh.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class PackagePlan {
    private String id;
    private String name;
    private PackageType type;
    private Integer deliveryCount;
    private BigDecimal originalPrice;
    private BigDecimal discountPrice;
    private String description;
    private List<DeliveryDayPlan> deliveryDayPlans;
    private PackageStatus status;
    private java.time.LocalDate createTime;
    private java.time.LocalDate updateTime;

    public enum PackageType {
        WEEKLY,
        MONTHLY
    }

    public enum PackageStatus {
        ACTIVE,
        INACTIVE
    }

    @Data
    public static class DeliveryDayPlan {
        private Integer dayNumber;
        private List<PackageItem> items;
    }

    @Data
    public static class PackageItem {
        private String productId;
        private String productName;
        private BigDecimal estimatedQuantity;
        private BigDecimal estimatedWeight;
        private BigDecimal estimatedPrice;
    }
}
